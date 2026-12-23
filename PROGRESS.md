# GraveClient — Progress & Handoff

Date: 2026-12-23
Repositories:
- **GraveClient** (`/home/amardeep/Applications/GraveClient`, forked from `Polyfrost/PolyPlus` to `amardeeplakshkar/GraveClient`)
- **GraveLauncher** (`/home/amardeep/Applications/GraveLauncher`, branch `graveclient` off `master`)

---

## Summary by Phase

### Phase 1 — Fork, Rebrand & Strip Client

Done:
- Forked `Polyfrost/PolyPlus` to `amardeeplakshkar/GraveClient` and cloned locally.
- **Full rebrand**:
  - Mod ID: `polyplus` → `graveclient`
  - Mod Name: `PolyPlus` → `GraveClient`
  - Group / Package root: `org.polyfrost.polyplus` → `io.github.amardeeplakshkar.graveclient`
  - Relocated libraries: `io.github.amardeeplakshkar.graveclient.libs.*`
  - Assets namespace & directory: `assets/polyplus` → `assets/graveclient`
  - Mixins config: `mixins.polyplus.json` → `mixins.graveclient.json`
  - Language file, config filenames, window title (`GraveClient`), client brand (`graveclient (<loader>)`), mod description, and UI strings updated.
  - Kept `LICENSE.md` (GPL-3.0) and Polyfrost attribution in `fabric.mod.json` authors (`["amardeeplakshkar", "Polyfrost"]`).
- **Branding assets replaced** (white line-art coffin on black + gold `#FFD700` accent):
  - `src/main/resources/icon.png` (1024×1024 with `#FFD700` rounded border)
  - `src/main/resources/assets/graveclient/brand/graveclient.svg` (white `GRAVE` + `#FFD700` `CLIENT`)
  - `src/main/resources/assets/graveclient/mainmenu/logo.svg`, `footer-logo.svg`, `modicons/graveclient.svg` (extracted vector coffin emblem from `GraveLauncher/logo.svg`)
  - `src/main/resources/assets/graveclient/startup/mark_{64,128,256}.png`, `word_{54,108,216}.png`
  - `src/main/resources/assets/graveclient/textures/badge.png`, `badge_font.png`, `badge_head.png`, `nameplate/badge.png`, `nameplate/badge_outline.png`
- **Removed Polyfrost runtime services & secrets**:
  - Added centralized `GraveClientEndpoints.kt` (Cloudflare Worker API overridable via `-Dgraveclient.apiUrl`, static data overridable via `-Dgraveclient.dataUrl`, cosmetics assets overridable via `-Dgraveclient.assetsUrl`, GitHub Releases update check).
  - Replaced Polyfrost Sentry DSN in `PolyPlusSentry.kt` with empty placeholder (`private const val DSN = ""`) and guarded `initialize()` so blank DSN skips Sentry cleanly.
  - Stripped all EOS SDK native binaries (`src/main/resources/natives/`, ~92 MB).
  - Stripped all EOS product/sandbox/deployment/client IDs and secrets from `EosConstants.kt`.
  - Removed `gg.sona:eos`, `concentus`, `rnnoise4j`, `voicechat-api`, `MaxHenkel` Maven repo, `downloadModOrder` HTTP fetch (`data-v2.polyfrost.org`), and `publishing` Maven repo (`repo.polyfrost.org`) from `build.gradle.kts`.
  - Removed `voicechat` entrypoint from `fabric.mod.json`.
  - Added bundled local `src/main/resources/assets/graveclient/mod-order`.
  - Replaced all `polyfrost.org`, `DataStorageV2`, `status.polyfrost.org`, `PayNow` references across `src/`.
- **Disabled / stripped removed features**:
  - `PolyConnection.kt`: WebSocket realtime disabled (`start()` is a no-op).
  - `PolyPlusClient.kt`: disabled initialization of WebSocket, Friends, Groups, Sessions, P2P/EOS hosting, Parties, Voice, PerfTelemetry, AfkProfiler, StatusPage, CrashLogUploader, ModpackDiff, BadMods remote check; wired up `GraveClientCosmeticsApi.initialize()` and `GraveClientUpdater.checkAsync()`.
  - `BillingService.kt` & `Transaction.kt`: stripped checkout/transactions/PayNow/Stripe/gift-code logic.
  - `CosmeticCatalog.kt`: unlocked **all** cosmetics and emotes for everyone (no ownership/entitlement gates).
  - `LobbyChrome.kt`: removed `Marketplace` and `Social` tabs; disabled social chat drawer; routed removed lobby pages cleanly back to `Wardrobe`/`Home`.
  - `PolyPlusOneConfigIntegration.kt`: removed `Party` config sidebar page.
  - `GraveClientUpdater.kt`: lightweight GitHub Releases update check (zero telemetry).
  - `GraveClientCosmeticsApi.kt`: minimal client talking to `PUT /v1/equipped`, `GET /v1/equipped/:uuid`, `POST /v1/equipped/batch`, plus cached static `catalog.json`.

### Phase 2 — Minimal Free Backend & Static Data

Done (deploy-ready, nothing deployed):
- `backend/wrangler.toml`: Cloudflare Workers free-tier config with D1 binding (`DB`).
- `backend/schema.sql`: `equipped` and `rate_limits` tables (zero accounts, zero passwords, zero emails, zero analytics).
- `backend/src/index.ts`:
  - `GET /health`
  - `GET /v1/equipped/:uuid` (public read)
  - `POST /v1/equipped/batch` (public batch read, up to 128 UUIDs)
  - `PUT /v1/equipped` (authenticated via Mojang session-server `hasJoined`, per-UUID D1 rate-limiting, validates cosmetic IDs & slots against cached static `catalog.json`)
- `backend/package.json`, `backend/tsconfig.json`
- `backend/README.md`: exact step-by-step deploy guide for a fresh free Cloudflare + GitHub account.
- `static/data/servers.json`: data-driven featured servers list with **JPXSMP** (`jpxsmp.net`) first and labelled `"Partner"` (`#FFD700` accent).
- `static/data/news.json`, `static/data/legal/tos.json`, `static/data/bad-mods.json`, `static/data/mod-order.txt`.
- `static/cosmetics/catalog.json` (versioned, `"version": 1`) + 4 starter PNG textures (`graveclient_cape_obsidian.png`, `graveclient_cape_gold.png`, `graveclient_hat_crown.png`, `graveclient_wings_void.png`).

### Phase 3 — GraveLauncher Integration (`graveclient` branch)

Done & verified:
- Created branch `graveclient` off `master` in `/home/amardeep/Applications/GraveLauncher`.
- Removed `wrapper/grave-cosmetics-fabric.jar` and old `gravelauncher.cosmetics.*` injection.
- Added `crates/backend/src/graveclient.rs`:
  - Supports Fabric MC targets `1.21.1`, `1.21.11`, `26.1` (`26.1.1`/`26.1.2`), `26.2`, `26.3`, `26.4` (`26.4.1`).
  - Auto-installs & version-pins required dependencies if missing from the instance: `Fabric API`, `Fabric Language Kotlin`, `OneConfig`, `PolyCompose`.
  - Verifies Maven `.sha1` checksums when published.
  - Resolves GraveClient jar from `<launcher>/graveclient/`, local `wrapper/`, or latest GitHub Release of `amardeeplakshkar/GraveClient`.
- Passes `-Dminecraft.launcher.brand=GraveClient`, `-Dminecraft.launcher.version=<CARGO_PKG_VERSION>`, `-Dgraveclient.launcher=graveclient`, and optional `-Dgraveclient.apiUrl=<url>` at launch.
- Verified `crates/backend/src/discord_rpc.rs` is **unchanged**: state `"In the launcher"`, large image key `"logo"`, `"Website"` + `"Discord Server"` buttons.
- Updated `crates/t/locales.toml` settings labels/descriptions/placeholder (zero `polyfrost.org` refs).
- Verified `cargo test -p backend` (9/9 tests passed) and `cargo check -p frontend -p grave_launcher` (0 errors) prior to the final SHA-1/locale polish.

### Phase 4 — Verification Audit

Grep audit of `GraveClient/src/`:
- `polyfrost.org`: **0 matches**
- Polyfrost Sentry DSN / `sentry.io`: **0 matches**
- EOS product/sandbox/deployment/client IDs & secrets: **0 matches**
- `paynow` / `PayNow`: **0 matches**
- `DataStorageV2`: **0 matches**
- `src/main/resources/natives/`: **removed**

---

## Autonomous Decisions & Notes

1. **Package name**: Used `io.github.amardeeplakshkar.graveclient` to match the existing `GraveLauncher` convention (`io.github.amardeeplakshkar.gravecosmetics` / `shortcut.rs`).
2. **Build-time Maven dependencies**: `settings.gradle.kts` and `build.gradle.kts` still reference `https://repo.polyfrost.org/releases` and `/snapshots` at **build time only** to fetch unmodified released versions of `OneConfig`, `PolyCompose`, `plusrenderer`, and `MediaSession` (per Phase 1.1: do not fork them unless required). No Polyfrost runtime endpoint is contacted by the mod.
3. **OneConfig ecosystem compatibility**: Renaming `mod.id` to `graveclient` and moving packages to `io.github.amardeeplakshkar.graveclient` will break any external mod targeting `polyplus` mod ID or `org.polyfrost.polyplus.*` classes directly, as expected.
4. **Rate limiting**: Implemented in Cloudflare D1 (`rate_limits` table) to avoid requiring a separate KV namespace on the free tier.
5. **Launcher dependency caching**: `GraveLauncher` caches downloaded Fabric deps in `<launcher>/graveclient/deps/<mc_target>/` and injects them into the immutable launch `mods/` dir, keeping the user's `mods/` folder clean.
6. **Backward-compatible launcher config**: Existing `cosmetics_enabled` and `cosmetics_api_url` JSON config keys in `GraveLauncher` are reused for the GraveClient toggle and API URL override so existing configs migrate cleanly without breakage.
7. **Skipped 1.8.9/Ornithe**: Focused on modern Fabric targets per Phase 1.6.
8. **Kept `PolyPlus*` internal Kotlin class names in several files**: To avoid breaking internal mixins/reflection while completing the full mod ID, package, asset, config, and user-facing rebrand.

---

## Remaining Work (Needs Completion / Human Credentials)

1. **Finish removing/stubbing remaining 14 files importing removed EOS/voicechat/audio SDKs** so `:26.4-fabric:build` and `:1.21.11-fabric:build` compile cleanly without `gg.sona:eos`, `voicechat-api`, `rnnoise4j`, or `concentus`:
   - `client/party/EosRenderNative.java`, `EosRenderTap.java`, `FfmRenderTap.java`, `LwjglRenderTap.java`
   - `client/network/eos/EosRtcSupport.kt`, `EosSdkBridge.kt`
   - `client/network/p2p/EosRawUdpPacket.kt`, `EosVoicechatClientSocket.kt`, `EosVoicechatServerSocket.kt`, `P2PVoicechatPlugin.kt`
   - `client/party/NoiseSuppressor.kt`, `PartyAudio.kt`, `RtcVoice.kt`, `soundboard/SoundboardStream.kt`
   - (Also `src/test/kotlin/.../SoundboardStreamTest.kt`.)
2. **Gradle build & Minecraft smoke test**:
   - The earlier Gradle test build timed out fetching transitive `androidx` POMs from `maven.fabricmc.net` and was cancelled when switching to the stripping phase.
   - Once item 1 is stubbed/removed, run `./gradlew :26.4-fabric:build` (and/or `:1.21.1-fabric:build`, `:1.21.11-fabric:build`) and run the in-game smoke test (wardrobe equip cape + hat against local `wrangler dev`, verify featured servers shows JPXSMP, verify no store/friends/parties UI).
3. **Human-only account & deployment steps**:
   - Create/log in to a free Cloudflare account, create D1 database (`npx wrangler d1 create graveclient`), set `database_id` in `backend/wrangler.toml`, apply `schema.sql`, and run `npm run deploy`.
   - Update `DEFAULT_API_URL` in `GraveClientEndpoints.kt` with the deployed `workers.dev` URL.
   - Enable GitHub Pages on `amardeeplakshkar/GraveClient` (serving `static/`).
   - (Optional) Create a free-tier Sentry project and set `DSN` in `PolyPlusSentry.kt`.
   - Publish built `graveclient-<version>+<mc>.jar` assets to GitHub Releases so `GraveLauncher` and `GraveClientUpdater` can download them automatically.
   - Push `GraveClient` (`main`) and `GraveLauncher` (`graveclient`) branches when ready (no pushes were made).
