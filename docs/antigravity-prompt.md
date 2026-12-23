# GraveClient — Antigravity Work Prompt

You are building **GraveClient**, a rebranded fork of Polyfrost's open-source Minecraft client stack, plus its integration into **GraveLauncher**. Work autonomously through the phases below in order. After each phase, verify your work (builds pass, tests/smoke checks done) before moving on. If you hit a decision not covered here, choose the simplest option that keeps everything free to run and note it in PROGRESS.md.

## Context

- **GraveLauncher**: existing Minecraft launcher (Rust + GPUI, fork of Pandora Launcher). It currently ships a Fabric companion mod `grave-cosmetics-fabric.jar` for cosmetics. Repo: github.com/amardeeplakshkar/GraveLauncher (branch `master`).
- **Polyfrost stack** (all public on github.com/Polyfrost): `PolyPlus` (online-features Fabric mod: cosmetics, store, friends/groups/chat, parties, voice, hosting), `OneConfig` (config/UI framework), `PolyCompose`, plus backend repos `plus-backend`, `backend`, `DataStorageV2`, `infra`. PolyPlus requires OneConfig, PolyCompose, Fabric Language Kotlin (FLK) and Fabric API.
- A service audit already exists at `~/workspace/graveclient-audit/SERVICE_INVENTORY.md` — read it first. It catalogues every endpoint the client talks to, all 150 Polyfrost org repos, and licenses.

## Hard decisions (do not revisit)

1. **Full rebrand**: mod ID, package names, assets path, and all user-facing branding renamed from Polyfrost/PolyPlus/OneClient to `graveclient` / GraveClient.
2. **No Polyfrost services**: GraveClient must never call plus.polyfrost.org, api.polyfrost.org, data-v2.polyfrost.org, repo.polyfrost.org, translations.r2.polyfrost.org, status.polyfrost.org, Polyfrost's Sentry DSN, or Polyfrost's EOS credentials. Replace every one with our own (below).
3. **Cosmetics are free**: everyone owns everything. No store, no payments, no entitlements/ownership checks.
4. **Removed features** (strip code + UI, don't just hide): store/marketplace, friends, groups, chat, parties, WebSocket realtime, support tickets, admin API, voice, world hosting, EOS SDK entirely, account sign-up/login/profile system, referrals, gift codes.
5. **Zero-cost hosting only**: no VPS, no paid services. Free tiers only (Cloudflare Workers/D1/KV/R2/Pages, GitHub Pages/Releases, jsDelivr, Sentry free tier). No custom domain required — `workers.dev` / `pages.dev` subdomains are fine.
6. **Licenses**: PolyPlus/backend are GPL-3.0, plus-backend AGPL-3.0, OneConfig/PolyCompose LGPL-3.0 with Polyfrost Additional Terms, Polyfrost branding assets all-rights-reserved. Keep all license files and copyright notices. Remove/replace every Polyfrost branding asset (logos, splash, backgrounds) with GraveClient assets (white line-art coffin on black; gold #FFD700 accent). GraveClient source stays open under GPL-3.0.

## Phase 1 — Fork and strip the client

1. Clone `Polyfrost/PolyPlus` (and reference `OneConfig`/`PolyCompose` as dependencies — do not fork them unless a change is strictly required; prefer using released versions from Modrinth/Maven).
2. Rename: mod ID `polyplus` → `graveclient`, packages `org.polyfrost.*` (client code) → `com.graveclient.*` or similar, assets path, lang files, config file names, window title, main-menu branding, settings headers, cape/badge assets.
3. Delete the removed features (decision 4) including their UI screens, network calls, and dependencies (EOS SDK, websocket client if unused after removal, etc.). The remaining client = cosmetics (capes, wings, hats, back/shoulder items, pets, emotes if they don't depend on removed systems) + OneConfig integration + featured servers + update check.
4. Replace hardcoded endpoints: backend base URL (was overridable via `polyplus.apiUrl` system property — keep an equivalent `graveclient.apiUrl` override), Sentry DSN (placeholder constant, clearly marked TODO with our own DSN), static data URL, artifact/update URL, translations URL (or bundle translations locally and drop the remote fetch).
5. Cosmetics wardrobe: all items unlocked/equippable by everyone; remove prices, buy buttons, "owned" states.
6. Build with Gradle; fix compile errors from deletions. Target the same Minecraft/Fabric versions PolyPlus currently supports (1.21.x line; skip 1.8.9/Ornithe unless trivial).

## Phase 2 — Minimal free backend

Build only what the stripped client needs:

1. **Equipped-cosmetics API** (Cloudflare Worker + D1 or KV, free tier):
   - `PUT /v1/equipped` — authenticated: client proves Minecraft identity via Mojang session-server join verification (standard `hasJoined` flow); store UUID → equipped cosmetic IDs per slot.
   - `GET /v1/equipped/:uuid` and batch `POST /v1/equipped/batch` (list of UUIDs) — public read, so other GraveClient users see each other's cosmetics.
   - Rate-limit writes; validate cosmetic IDs against the catalog.
   - No user accounts, no passwords, no email.
2. **Cosmetics catalog + textures**: static JSON catalog + PNG/model assets hosted free (Cloudflare R2 free tier or GitHub repo + jsDelivr). Version the catalog; client caches it.
3. **Static data** (featured servers, news, ToS/privacy text): static JSON on GitHub Pages or Cloudflare Pages. Featured servers list must be data-driven (partner servers added by editing JSON, no client update). First entry: JPXSMP (jpxsmp.net), labelled "Partner".
4. **Updates**: client/mod update manifest + jars via GitHub Releases; client checks manifest on launch.
5. Adapt the client networking layer to these endpoints (replace plus-backend REST paths with the minimal API above; delete calls for removed features).
6. Write `backend/README.md` with exact deploy steps for the Worker, D1/KV setup, and static hosting, assuming a fresh free Cloudflare + GitHub account. Include the wrangler config. Do not deploy anything or create accounts — prepare everything deploy-ready and stop at the point needing account credentials.

## Phase 3 — GraveLauncher integration

1. In GraveLauncher, create branch `graveclient` off `master`.
2. Remove `grave-cosmetics-fabric.jar` from the install/launch flow entirely; replace with the GraveClient jar.
3. Launcher auto-installs and version-pins the required Fabric dependencies alongside GraveClient: OneConfig, PolyCompose, Fabric Language Kotlin, Fabric API (download from Modrinth/Maven, verify checksums where available).
4. Pass `graveclient.apiUrl` (and any needed system properties) at launch.
5. Keep Discord Rich Presence behavior unchanged: state "In the launcher" always, large image key `logo`, Website + Discord Server buttons.
6. Build the launcher; verify a clean instance installs GraveClient + deps and launches.

## Phase 4 — Verify and document

1. Grep the whole GraveClient codebase: zero references to `polyfrost.org`, Polyfrost Sentry DSN, EOS product/client IDs or secrets, PayNow, or removed-feature endpoints. (License/attribution mentions of Polyfrost in LICENSE/NOTICE files are required and exempt.)
2. Smoke test: launch Minecraft with GraveClient in a clean Fabric instance; open wardrobe, equip a cape + hat; confirm equipped state persists via the API (local mock/dev Worker is fine) and renders; confirm no store/friends/parties UI exists; confirm featured servers shows JPXSMP.
3. Write `PROGRESS.md`: what was done per phase, every decision you made autonomously, what remains (account creation, deploys, Sentry DSN, domain if desired), and exact next steps for a human.
4. Keep commits small and phase-scoped with clear messages. Do not push to any remote or create accounts without explicit instruction.

## Constraints

- Free to run forever at small scale; if a choice risks a paid tier, pick the other option.
- No telemetry beyond Sentry crash reporting (own DSN). No analytics endpoint.
- Don't break OneConfig-ecosystem compatibility more than the rename already does; document any incompatibility in PROGRESS.md.
- If stripping a feature would destabilise the cosmetics code, disable it cleanly (no UI, no network) and flag it in PROGRESS.md instead of forcing deletion.
