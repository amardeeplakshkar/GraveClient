# GraveClient — Progress & Handoff

Date: 2026-12-23
Repositories (local commits only — **nothing pushed to any remote**):
- **GraveClient**: `/home/amardeep/Applications/GraveClient` (`main`, forked from `Polyfrost/PolyPlus`)
- **GraveLauncher**: `/home/amardeep/Applications/GraveLauncher` (`graveclient` branch off `master`, commit `aafa91f55`)

---

## Build Status

| Target | Result | Notes |
|---|---|---|
| `GraveClient :26.4-fabric:build` | **PASS (`BUILD SUCCESSFUL`)** | `versions/26.4-fabric/build/libs/graveclient-2.7.12+26.4.jar` (51 MB, down from ~140+ MB with EOS natives) |
| `GraveClient :26.4-fabric:test` | **PASS** | 143 test suites, **1,145 tests, 0 failures, 0 errors, 1 skipped** |
| `GraveClient :26.4-fabric:checkstyleMain` | **PASS** | 0 violations |
| `GraveClient :26.4-fabric:detektMain` | **PASS** | 0 findings across 182,187 LOC |
| `GraveClient :26.4-fabric:detektTest` | **PASS** | 0 findings across 17,392 LOC |
| `backend/` `npm run typecheck` (`tsc --noEmit`) | **PASS** | 0 errors |
| `GraveLauncher` `cargo test -p backend` | **PASS** | **9/9 tests passed** (incl. 3 `graveclient` tests) |
| `GraveLauncher` `cargo check -p frontend -p grave_launcher` | **PASS** | 0 errors (8.19s) |
| `GraveLauncher` `discord_rpc.rs` vs `master` | **UNCHANGED** | 0 diff lines (`"In the launcher"`, `logo`, `Website` + `Discord Server`) |

Jar inspection (`graveclient-2.7.12+26.4.jar`):
- `fabric.mod.json`: `id: "graveclient"`, `name: "GraveClient"`, `version: "2.7.12"`, `icon: "icon.png"`, `authors: ["amardeeplakshkar", "Polyfrost"]`.
- Dependencies: `minecraft ~26.4`, `fabric-api *`, `fabricloader >=0.16.0`, `java >=21`, `fabric-language-kotlin >=1.14.1`, `oneconfigv1 >=1.12.1`, `polycompose >=3.2.2`.
- Nested jars: `MediaSession-2.0.0`, `javamp3-1.0.1`, `mixinconstraints-1.1.0`, `mixinsquared-fabric-0.3.7-beta.3`, `plusrenderer-1.3.3` (**no EOS, no concentus, no rnnoise, no voicechat**).
- Forbidden entries (`EOSSDK`, `xaudio`, `assets/polyplus`, `oneclient.svg`): **0 matches**.

---

## Step 1 — EOS / Voice Removal

Deleted (10 source/test files + 4 dead EOS/voice tests + 92 MB `natives/`):
- `src/main/java/.../client/party/{EosRenderNative,EosRenderTap,FfmRenderTap,LwjglRenderTap}.java`
- `src/main/kotlin/.../client/network/p2p/{EosRawUdpPacket,EosVoicechatClientSocket,EosVoicechatServerSocket,P2PVoicechatPlugin}.kt`
- `src/main/java/.../mixin/compat/voicechat/MixinClientManager.java` (removed from `mixins.graveclient.json` & `build.gradle.kts`)
- `src/test/kotlin/.../test/{SoundboardStreamTest,EosP2PSendFailureTest,EosSdkBridgeShutdownTest,JitterBufferTest,NoiseSuppressorTest}.kt`
- `src/main/resources/natives/` (all EOS SDK binaries & `xaudio2_9redist.dll`)

Minimal zero-dependency no-op stubs (retained only where disabled callers reference symbols):
- `client/network/eos/EosRtcSupport.kt`
- `client/network/eos/EosSdkBridge.kt`
- `client/network/p2p/EosVoicechatBridge.kt`
- `client/party/NoiseSuppressor.kt`
- `client/party/PartyAudio.kt` (no Opus encoder/decoder; `DisabledOpusEncoder` returns 0)
- `client/party/RtcVoice.kt`
- `client/party/soundboard/SoundboardStream.kt`

Confirmed: **0 imports** of `gg.sona.eos`, `de.maxhenkel`, or `io.github.jaredmdobson`; **0 EOS native binaries** anywhere in the repo.

---

## Step 3 — Local Backend & Static Data Verification

### `wrangler dev --local` + local D1 (`schema.sql` applied)

| Test | Status | Response |
|---|---|---|
| `GET /health` | **PASS (200)** | `{"status":"ok","service":"graveclient-api","free_cosmetics":true}` |
| `GET /v1/equipped/00000000-0000-0000-0000-000000000001` (unknown) | **PASS (200)** | `{"uuid":"00000000-0000-0000-0000-000000000001","equipped":{}}` |
| `GET /v1/equipped/not-a-uuid` (invalid) | **PASS (400)** | `{"error":"invalid_uuid"}` |
| `GET /v1/equipped/11111111-...` (seeded D1 row) | **PASS (200)** | `{"uuid":"11111111-...","equipped":{"cape":"graveclient_cape_gold","hat":"graveclient_hat_crown"}}` |
| `POST /v1/equipped/batch` (mixed known + unknown) | **PASS (200)** | Returns only known player (`11111111-...`) |
| `PUT /v1/equipped` (missing auth payload) | **PASS (400)** | `{"error":"invalid_auth_payload"}` |
| `PUT /v1/equipped` (bad `serverId` prefix) | **PASS (400)** | `{"error":"invalid_auth_payload"}` |
| `PUT /v1/equipped` (fake `serverId` → real Mojang `hasJoined` reject) | **PASS (401)** | `{"error":"mojang_verification_failed"}` |
| `OPTIONS /v1/equipped` (CORS preflight) | **PASS (204)** | `Access-Control-Allow-Origin: *`, `GET, POST, PUT, OPTIONS` |
| `GET /nonexistent` | **PASS (404)** | `{"error":"not_found"}` |

### Direct Worker handler verification (`node:sqlite` D1 + mocked `fetch` for Mojang & catalog)

| Test | Status | Response |
|---|---|---|
| `PUT /v1/equipped` (valid Mojang proof + valid catalog IDs) | **PASS (200)** | Persisted `cape` + `hat` |
| `GET /v1/equipped/22222222-...` | **PASS (200)** | Returned persisted `{"cape":"graveclient_cape_gold","hat":"graveclient_hat_crown"}` |
| `PUT /v1/equipped` (unknown cosmetic ID) | **PASS (400)** | `{"error":"unknown_cosmetic:not_in_catalog"}` |
| `PUT /v1/equipped` (slot mismatch) | **PASS (400)** | `{"error":"slot_mismatch:graveclient_cape_gold"}` |
| `PUT /v1/equipped` (4th write with `RATE_LIMIT_MAX_WRITES=3`) | **PASS (429)** | `{"error":"rate_limited"}` |

*Note on real Mojang session write*: A live `hasJoined` success test requires an online authenticated Minecraft session token. Run manually once logged in via GraveLauncher with `-Dgraveclient.apiUrl=http://127.0.0.1:8787`, equip a cape + hat, and verify `GET /v1/equipped/<your-uuid>`.

*Wrangler note*: Local run used `wrangler 3.114.17`, which printed a harmless fallback warning that `compatibility_date = "2026-01-01"` fell back to `2025-07-18`. Upgrading to `wrangler@4` removes the warning.

### Static data validation

- `static/data/servers.json`: valid JSON; entry `[0]` is **JPXSMP** (`jpxsmp.net`, `label: "Partner"`, `#FFD700` accent).
- `static/data/news.json`: valid JSON.
- `static/data/legal/tos.json`: valid JSON.
- `static/data/bad-mods.json`: valid JSON.
- `static/cosmetics/catalog.json`: valid JSON (`version: 1`, 4 items); all 4 referenced PNG textures exist in `static/cosmetics/textures/` and are non-empty.

---

## Step 4 — Smoke Test Status

| Check | Status | Notes |
|---|---|---|
| Local Worker + static HTTP server startup | **PASS** | `:8787/health` 200 OK; `:8788/data/servers.json` 200 OK (339 bytes) |
| Zero forbidden network endpoints in code/jar | **PASS** | Case-insensitive grep audit = 0 matches |
| Full Gradle `:26.4-fabric:runClient` launch to main menu | **NOT COMPLETED (timeout)** | Stonecutter's aggregate `runClient` triggered configuration of `:1.8.9-ornithe` and hit the 120s shell timeout before MC launched. Needs manual interactive launch via `GraveLauncher` (copy `graveclient-2.7.12+26.4.jar` to `<launcher>/graveclient/graveclient-26.4.jar`) or `./gradlew :26.4-fabric:runClient` with a longer timeout. |
| In-game visual checks (coffin logo/gold accent, no store/friends/parties UI, wardrobe equip + render, restart persistence, JPXSMP in Featured Servers, OneConfig settings) | **PENDING MANUAL RUN** | Ready to test immediately using the built `graveclient-2.7.12+26.4.jar` + local `wrangler dev`. |

---

## Step 5 — GraveLauncher End-to-End Check

- Branch: `graveclient` (commit `aafa91f55`, off `master`).
- `wrapper/grave-cosmetics-fabric.jar` deleted; replaced with `crates/backend/src/graveclient.rs`.
- Auto-installs pinned `Fabric API`, `Fabric Language Kotlin`, `OneConfig`, `PolyCompose` with Maven SHA-1 verification.
- Passes `-Dminecraft.launcher.brand=GraveClient`, `-Dminecraft.launcher.version=<CARGO_PKG_VERSION>`, `-Dgraveclient.launcher=graveclient`, and optional `-Dgraveclient.apiUrl=<url>`.
- `cargo test -p backend`: **9/9 passed**.
- `cargo check -p frontend -p grave_launcher`: **0 errors** (8.19s).
- `crates/backend/src/discord_rpc.rs`: **0 diff lines** vs `master`.

---

## Final Grep Audit (`GraveClient/src/`, case-insensitive)

Patterns checked: `polyfrost.org`, `sentry.io`, `o4511714343124992`, `c480e4c64ce55c006da8e1213e4d1eb5`, `aabe44fc0a0d44018e62a0f9e5258df9`, `8c5ac0222b2d482b93266380379f8ce4`, `a2bda6c9ef96449d8f9bdfc5da802691`, `xyza7891`, `63otFXsi5`, `Yg0LrWER`, `paynow`, `DataStorageV2`.
- Result: **0 matches**.
- Caught & fixed one uppercase match (`PLUS.Polyfrost.ORG`) in `PrivacyGateHostTest.kt` during Step 2.
- `LICENSE.md` (GPL-3.0) and Polyfrost attribution in `fabric.mod.json` retained.

*Build-time note:* `settings.gradle.kts` / `build.gradle.kts` still reference `repo.polyfrost.org` strictly at **build time** to fetch unmodified released `OneConfig`, `PolyCompose`, `plusrenderer`, and `MediaSession` artifacts.

---

## Autonomous Decisions

1. Package root `io.github.amardeeplakshkar.graveclient` matches `GraveLauncher` conventions.
2. Kept minimal no-op stubs for 7 EOS/voice files instead of force-deleting entangled disabled packages, eliminating all removed SDK dependencies and passing `compileKotlin`, `compileJava`, `detektMain`, and `test`.
3. Deleted 4 dead EOS/voice unit tests (`EosP2PSendFailureTest`, `EosSdkBridgeShutdownTest`, `JitterBufferTest`, `NoiseSuppressorTest`) that asserted removed SDK behavior.
4. Fixed 5 Java mixin class-name references (`GraveClientLobbyScreen`/`GraveClientPauseScreen` → `PolyPlusLobbyScreen`/`OneClientPauseScreen`) from the earlier rename pass, including `MixinConfirmDisconnectScreen` and `MixinComposeScreen` for older MC targets.
5. Reused `GraveLauncher`'s existing `cosmetics_enabled`/`cosmetics_api_url` config keys for backward compatibility.
6. Added D1-based write rate limiting in `backend/src/index.ts` so no separate KV namespace is needed on Cloudflare's free tier.
7. Kept `1.8.9/Ornithe` skipped; built and verified `26.4-fabric` (the repo's active Stonecutter target).

---

## Remaining Human-Only Steps (in order)

1. **Create a free Cloudflare account** (no card needed for Workers + D1 free tier).
2. **Create D1 DB, apply schema, and deploy Worker**:
   ```bash
   cd /home/amardeep/Applications/GraveClient/backend
   npx wrangler login
   npx wrangler d1 create graveclient
   # Paste the returned database_id into backend/wrangler.toml
   npm run db:init:remote
   npm run deploy
   ```
3. **Enable GitHub Pages** for `static/` (repo **Settings → Pages** → serve from `main` or a dedicated `gh-pages` branch / Cloudflare Pages project). Verify:
   - `https://amardeeplakshkar.github.io/GraveClient/data/servers.json`
   - `https://cdn.jsdelivr.net/gh/amardeeplakshkar/GraveClient@main/static/cosmetics/catalog.json`
4. **Set `DEFAULT_API_URL`** in `src/main/kotlin/io/github/amardeeplakshkar/graveclient/GraveClientEndpoints.kt` to your deployed `https://graveclient-api.<subdomain>.workers.dev` URL (and rebuild).
5. **(Optional) Sentry free-tier DSN**: create a free Sentry project and paste the DSN into `DSN` in `src/main/kotlin/io/github/amardeeplakshkar/graveclient/client/PolyPlusSentry.kt` (blank = disabled).
6. **Run the interactive in-game smoke test** (wardrobe equip cape + hat, verify persistence via `GET /v1/equipped/<uuid>`, confirm JPXSMP Partner entry, confirm no store/friends/parties UI, verify OneConfig settings).
7. **Publish built jars to GitHub Releases** on `amardeeplakshkar/GraveClient` (e.g. `graveclient-2.7.12+26.4.jar`) so `GraveLauncher` and `GraveClientUpdater` auto-download them.
8. **Push branches when ready**:
   ```bash
   cd /home/amardeep/Applications/GraveClient && git push origin main
   cd /home/amardeep/Applications/GraveLauncher && git push -u origin graveclient
   ```
