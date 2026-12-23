/**
 * GraveClient minimal equipped-cosmetics API (Cloudflare Workers + D1, free tier).
 *
 * Endpoints:
 *   GET  /health               -> service health
 *   GET  /v1/equipped/:uuid    -> public read of a player's equipped cosmetics
 *   POST /v1/equipped/batch    -> public batch read (up to 128 UUIDs)
 *   PUT  /v1/equipped          -> Mojang session-server `hasJoined` authenticated write
 *
 * Cosmetics are 100% free: everyone owns everything in the catalog.
 * No user accounts, no passwords, no email, no payments, no analytics.
 */

export interface Env {
  DB: D1Database;
  CATALOG_URL: string;
  RATE_LIMIT_MAX_WRITES?: string;
  RATE_LIMIT_WINDOW_SECONDS?: string;
}

interface CatalogItem {
  id: string;
  slot: string;
}

interface Catalog {
  version: number;
  items: CatalogItem[];
}

interface MojangProfile {
  id: string;
  name: string;
}

const UUID_RE = /^[0-9a-f]{8}-?[0-9a-f]{4}-?[0-9a-f]{4}-?[0-9a-f]{4}-?[0-9a-f]{12}$/i;
const ALLOWED_SLOTS = new Set(["cape", "hat", "wings", "back", "shoulder", "face", "pet", "aura", "gloves", "feet", "emote"]);
const MAX_BATCH = 128;
const CATALOG_TTL_MS = 5 * 60 * 1000;

let cachedCatalog: { expiresAt: number; byId: Map<string, string> } | null = null;

function normalizeUuid(raw: string): string | null {
  const clean = raw.trim().toLowerCase().replace(/-/g, "");
  if (!UUID_RE.test(clean) || clean.length !== 32) return null;
  return `${clean.slice(0, 8)}-${clean.slice(8, 12)}-${clean.slice(12, 16)}-${clean.slice(16, 20)}-${clean.slice(20)}`;
}

function json(data: unknown, status = 200): Response {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json",
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, POST, PUT, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type",
      "Cache-Control": status === 200 ? "public, max-age=30" : "no-store",
    },
  });
}

async function getCatalogMap(env: Env): Promise<Map<string, string>> {
  const now = Date.now();
  if (cachedCatalog && now < cachedCatalog.expiresAt) {
    return cachedCatalog.byId;
  }
  const resp = await fetch(env.CATALOG_URL, {
    headers: { Accept: "application/json" },
  });
  if (!resp.ok) {
    if (cachedCatalog) return cachedCatalog.byId;
    throw new Error(`Catalog fetch failed with HTTP ${resp.status}`);
  }
  const data = (await resp.json()) as Catalog;
  const byId = new Map<string, string>();
  for (const item of data.items ?? []) {
    if (item && typeof item.id === "string" && typeof item.slot === "string") {
      byId.set(item.id, item.slot.toLowerCase());
    }
  }
  cachedCatalog = { expiresAt: now + CATALOG_TTL_MS, byId };
  return byId;
}

async function checkRateLimit(db: D1Database, uuid: string, maxWrites: number, windowSeconds: number): Promise<boolean> {
  const nowSec = Math.floor(Date.now() / 1000);
  const row = await db
    .prepare("SELECT window_start, count FROM rate_limits WHERE uuid = ?")
    .bind(uuid)
    .first<{ window_start: number; count: number }>();

  if (!row || nowSec - row.window_start >= windowSeconds) {
    await db
      .prepare(
        "INSERT INTO rate_limits (uuid, window_start, count) VALUES (?, ?, 1) ON CONFLICT(uuid) DO UPDATE SET window_start = excluded.window_start, count = 1",
      )
      .bind(uuid, nowSec)
      .run();
    return true;
  }

  if (row.count >= maxWrites) {
    return false;
  }

  await db
    .prepare("UPDATE rate_limits SET count = count + 1 WHERE uuid = ?")
    .bind(uuid)
    .run();
  return true;
}

async function verifyMojangSession(username: string, serverId: string): Promise<string | null> {
  const url = `https://sessionserver.mojang.com/session/minecraft/hasJoined?username=${encodeURIComponent(username)}&serverId=${encodeURIComponent(serverId)}`;
  const resp = await fetch(url, { headers: { Accept: "application/json" } });
  if (resp.status !== 200) return null;
  const profile = (await resp.json()) as MojangProfile;
  return normalizeUuid(profile.id);
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    if (request.method === "OPTIONS") {
      return new Response(null, {
        status: 204,
        headers: {
          "Access-Control-Allow-Origin": "*",
          "Access-Control-Allow-Methods": "GET, POST, PUT, OPTIONS",
          "Access-Control-Allow-Headers": "Content-Type",
        },
      });
    }

    const url = new URL(request.url);
    const path = url.pathname.replace(/\/+$/, "") || "/";

    if (request.method === "GET" && (path === "/" || path === "/health")) {
      return json({ status: "ok", service: "graveclient-api", free_cosmetics: true });
    }

    if (request.method === "GET" && path.startsWith("/v1/equipped/")) {
      const rawUuid = path.slice("/v1/equipped/".length);
      const uuid = normalizeUuid(rawUuid);
      if (!uuid) return json({ error: "invalid_uuid" }, 400);

      const row = await env.DB.prepare("SELECT equipped_json FROM equipped WHERE uuid = ?")
        .bind(uuid)
        .first<{ equipped_json: string }>();
      const equipped = row ? (JSON.parse(row.equipped_json) as Record<string, string>) : {};
      return json({ uuid, equipped });
    }

    if (request.method === "POST" && path === "/v1/equipped/batch") {
      let body: { uuids?: unknown };
      try {
        body = (await request.json()) as { uuids?: unknown };
      } catch {
        return json({ error: "invalid_json" }, 400);
      }
      if (!Array.isArray(body.uuids)) {
        return json({ error: "uuids must be an array" }, 400);
      }
      const uniqueUuids = Array.from(
        new Set(
          body.uuids
            .filter((u): u is string => typeof u === "string")
            .map(normalizeUuid)
            .filter((u): u is string => u !== null),
        ),
      ).slice(0, MAX_BATCH);

      const players: Record<string, Record<string, string>> = {};
      if (uniqueUuids.length > 0) {
        const placeholders = uniqueUuids.map(() => "?").join(",");
        const { results } = await env.DB.prepare(
          `SELECT uuid, equipped_json FROM equipped WHERE uuid IN (${placeholders})`,
        )
          .bind(...uniqueUuids)
          .all<{ uuid: string; equipped_json: string }>();
        for (const row of results ?? []) {
          players[row.uuid] = JSON.parse(row.equipped_json) as Record<string, string>;
        }
      }
      return json({ players });
    }

    if (request.method === "PUT" && path === "/v1/equipped") {
      let body: { username?: unknown; serverId?: unknown; equipped?: unknown };
      try {
        body = (await request.json()) as { username?: unknown; serverId?: unknown; equipped?: unknown };
      } catch {
        return json({ error: "invalid_json" }, 400);
      }

      const username = typeof body.username === "string" ? body.username.trim() : "";
      const serverId = typeof body.serverId === "string" ? body.serverId.trim() : "";
      if (!username || username.length > 16 || !serverId.startsWith("graveclient-") || serverId.length > 64) {
        return json({ error: "invalid_auth_payload" }, 400);
      }
      if (!body.equipped || typeof body.equipped !== "object" || Array.isArray(body.equipped)) {
        return json({ error: "equipped must be an object mapping slot to cosmetic id" }, 400);
      }

      const uuid = await verifyMojangSession(username, serverId);
      if (!uuid) {
        return json({ error: "mojang_verification_failed" }, 401);
      }

      const maxWrites = Number.parseInt(env.RATE_LIMIT_MAX_WRITES ?? "20", 10) || 20;
      const windowSec = Number.parseInt(env.RATE_LIMIT_WINDOW_SECONDS ?? "60", 10) || 60;
      const allowed = await checkRateLimit(env.DB, uuid, maxWrites, windowSec);
      if (!allowed) {
        return json({ error: "rate_limited" }, 429);
      }

      let catalogMap: Map<string, string>;
      try {
        catalogMap = await getCatalogMap(env);
      } catch {
        return json({ error: "catalog_unavailable" }, 502);
      }

      const validated: Record<string, string> = {};
      for (const [rawSlot, rawId] of Object.entries(body.equipped as Record<string, unknown>)) {
        if (rawId === null || rawId === "") continue;
        if (typeof rawId !== "string") {
          return json({ error: `invalid_cosmetic_id_for_${rawSlot}` }, 400);
        }
        const slot = rawSlot.toLowerCase();
        if (!ALLOWED_SLOTS.has(slot)) {
          return json({ error: `unknown_slot:${slot}` }, 400);
        }
        const catalogSlot = catalogMap.get(rawId);
        if (!catalogSlot) {
          return json({ error: `unknown_cosmetic:${rawId}` }, 400);
        }
        if (catalogSlot !== slot) {
          return json({ error: `slot_mismatch:${rawId}` }, 400);
        }
        validated[slot] = rawId;
      }

      const equippedJson = JSON.stringify(validated);
      await env.DB.prepare(
        "INSERT INTO equipped (uuid, equipped_json, updated_at) VALUES (?, ?, ?) ON CONFLICT(uuid) DO UPDATE SET equipped_json = excluded.equipped_json, updated_at = excluded.updated_at",
      )
        .bind(uuid, equippedJson, Date.now())
        .run();

      return json({ uuid, equipped: validated });
    }

    return json({ error: "not_found" }, 404);
  },
};
