# GraveClient — Antigravity Follow-up Prompt (finish the build)

Continue the GraveClient work from the previous run. Read `PROGRESS.md` in the GraveClient repo first — it lists exactly what remains. Context recap: GraveClient is a rebranded, stripped fork of Polyfrost/PolyPlus (local repo `/home/amardeep/Applications/GraveClient`, commits 6b75b976, b793b034, d961fc72) with a minimal free Cloudflare Worker backend; GraveLauncher integration is done on branch `graveclient` (commit aafa91f55, cargo tests passing). Cosmetics are free; store/friends/groups/chat/parties/WebSocket/tickets/admin/voice/hosting/EOS/accounts are removed; zero-cost hosting only; no Polyfrost services at runtime (build-time repo.polyfrost.org for unmodified OneConfig/PolyCompose/plusrenderer/MediaSession artifacts is acceptable for now).

Your job in this run: **make the client compile, prove it works in-game against a local backend, and leave everything deploy-ready.** Work autonomously; verify each step before moving on; small phase-scoped commits; **no pushes to any remote, no account creation, no deploys.**

## Step 1 — Remove the leftover EOS/voice code

1. Stub or delete the 14 remaining EOS/voice source files listed in PROGRESS.md, plus `SoundboardStreamTest.kt`. Prefer deletion; stub only where cosmetics/UI code still references a symbol, and keep stubs minimal (no-op implementations with a clear comment).
2. Grep for remaining references to stripped dependencies (eos, sona, concentus, rnnoise, voicechat, PayNow, websocket/social/session classes) in source, resources, `fabric.mod.json`, mixins config, and Gradle files. Clean up dangling entrypoints, mixin entries, and lang keys for removed features.
3. Confirm no EOS native binaries remain anywhere in the repo.

## Step 2 — Get the Gradle build green

1. Run `./gradlew :26.4-fabric:build` (and the 1.21.x target if present in the build). Fix compile errors iteratively — most will be fallout from feature removal; fix by removing dead code, not by re-adding features or dependencies.
2. If a dependency download fails transiently (e.g. maven.fabricmc.net timeout), retry; if a Polyfrost Maven artifact is genuinely unavailable, check Modrinth/Maven Central for the same artifact before vendoring anything, and document what you did in PROGRESS.md.
3. Success criteria: build completes, produces the GraveClient jar(s), and the jar contains no Polyfrost branding assets, no EOS natives, and `fabric.mod.json` shows id `graveclient`, name `GraveClient`, correct dependency list (OneConfig, PolyCompose, FLK, Fabric API).

## Step 3 — Local backend + API verification

1. In `backend/`, run the Worker locally with `wrangler dev` (local D1/KV emulation; create local schema from `schema.sql`). No Cloudflare account needed for local mode — do not log in or deploy.
2. Test every endpoint with curl and record results in PROGRESS.md:
   - `GET /health`
   - `GET /v1/equipped/:uuid` (unknown UUID → empty/default response, not an error)
   - `POST /v1/equipped/batch` (multiple UUIDs, mixed known/unknown)
   - `PUT /v1/equipped` — verify Mojang `hasJoined` auth rejects invalid/absent auth, catalog validation rejects unknown cosmetic IDs, and rate limiting triggers under repeated writes. (A real successful authenticated write needs a real Minecraft session; if you can't produce one locally, verify the rejection paths thoroughly and document the success path as untested-locally with the exact manual test steps.)
3. Verify static data files are valid: `static/data/servers.json` (JPXSMP first, labelled Partner), `news.json`, `legal/tos.json`, `bad-mods.json`, `static/cosmetics/catalog.json` + textures referenced by the catalog all exist.

## Step 4 — In-game smoke test

1. Set up a clean Fabric instance (matching MC version) with the built GraveClient jar + pinned OneConfig, PolyCompose, FLK, Fabric API — the same versions GraveLauncher's `graveclient.rs` installs. Point the client at the local Worker via `-Dgraveclient.apiUrl=http://localhost:<port>`.
2. Launch and verify, documenting pass/fail for each in PROGRESS.md:
   - Game reaches main menu; GraveClient branding (coffin logo, gold accent, window title) shows; no Polyfrost branding anywhere.
   - No store, friends, groups, chat, parties, voice, tickets, or account/login UI exists anywhere.
   - Wardrobe opens; all cosmetics/emotes unlocked; equip a cape + a hat; they render on the player.
   - Equipped state is sent to the local Worker (check Worker logs / D1 local DB) and survives a game restart (re-fetched on launch).
   - Featured servers screen shows JPXSMP (jpxsmp.net, Partner label) from static data.
   - No network calls to polyfrost.org, sentry.io (DSN blank), EOS, or PayNow — verify via logs/code paths; if you can capture traffic or enable HTTP logging, do so and summarise.
   - OneConfig menu opens and GraveClient settings are present and functional.
3. Fix any crash or blocker you find; if a fix is out of scope, document it precisely (stack trace, file, suspected cause) in PROGRESS.md instead of leaving it vague.

## Step 5 — GraveLauncher end-to-end check

1. On GraveLauncher branch `graveclient`, confirm the launcher resolves the locally built GraveClient jar (local override path) and installs the pinned deps; run `cargo test -p backend` and `cargo check -p frontend -p grave_launcher` again to confirm still green.
2. If feasible locally, launch the instance through GraveLauncher once and confirm the game starts with GraveClient loaded and Rich Presence properties are passed (`-Dgraveclient.launcher`, brand/version). Discord Rich Presence itself ("In the launcher", logo, buttons) must remain unchanged — do not modify `discord_rpc.rs`.

## Step 6 — Handoff

1. Update `PROGRESS.md`: build status, smoke-test results table, API test results, every autonomous decision, and the exact remaining human-only steps in order (create Cloudflare account → deploy Worker + D1 → enable GitHub Pages for `static/` → set `DEFAULT_API_URL` → optional Sentry DSN → publish jars to GitHub Releases → push branches), each with the exact command or click-path.
2. Final grep audit across GraveClient `src/`: zero matches for `polyfrost.org`, Polyfrost Sentry DSN/`sentry.io`, EOS IDs/secrets, `paynow`, DataStorageV2 (LICENSE/NOTICE attribution exempt). Report the grep results in PROGRESS.md.
3. Commit in small phase-scoped commits with clear messages. Do not push.

## Constraints

- Do not re-add any removed feature or paid service. Free tiers only.
- Keep LICENSE.md (GPL-3.0) and attribution intact; no Polyfrost branding assets.
- If the build reveals a structural problem from the stripping (e.g. cosmetics code deeply entangled with removed systems), fix minimally and document; don't rewrite subsystems.
