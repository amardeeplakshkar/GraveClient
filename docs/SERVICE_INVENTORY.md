# Polyfrost Service Inventory — GraveClient Audit

Date: 2026-12-23. Method: GitHub API org listing (150 public repos), shallow clones of
PolyPlus, OneConfig, PolyCompose, OneClient, OneConfigLoader, backend, plus-backend,
plus-website, plus-admin-dashboard, infra, interfrost-workers, ads, ursa-minor,
DataStorageV2, CrashData, Server-API, Legal, Branding. Endpoint claims below come from
grep evidence in that code; anything not verified in code is marked unknown.

**Headline finding: Polyfrost's backend is fully public.** The online-features backend
(plus-backend), the update/artifact backend (backend), the store website, the admin
dashboard, the NixOS infrastructure config, and the static-data repo are all open source.
GraveClient does not need to rebuild these from scratch — it can fork and self-host them,
subject to the licenses in §4. The only services that cannot be forked are third-party
ones: Epic Online Services (EOS), Sentry, PayNow.gg (payments), Microsoft/Mojang auth,
Modrinth, and ad networks.

---

## 1. Repo inventory (relevant subset; full 150-repo table in Appendix)

### Backend / services (all public, all cloneable)

| Repo | Purpose (from README/code) | Lang | License |
|---|---|---|---|
| `plus-backend` | PolyPlus online backend at plus.polyfrost.org: accounts, cosmetics, store, social, parties, websocket, support tickets, admin API | Rust (axum, sea-orm/Postgres, S3 assets) | AGPL-3.0 |
| `backend` | api.polyfrost.org: update-checking/downloading, OneConfig artifact resolution (`/v1/artifacts/...`), proxies a Maven repo | Rust | GPL-3.0 |
| `plus-website` | OneClient store website (Next.js), checkout via paynow.gg | TypeScript | AGPL-3.0 |
| `plus-admin-dashboard` | Admin UI for plus-backend | TypeScript | GPL-3.0 |
| `infra` | Full NixOS VPS config: caddy/nginx, postgres, plus, plus-website, modmail, support-agent; prod + staging hosts | Nix | AGPL-3.0 |
| `DataStorageV2` | Static JSON/text data served at data-v2.polyfrost.org (featured servers, ToS, bad-mods list, mod order, changelogs) | JavaScript | GPL-3.0 |
| `interfrost-workers` | Workers for Minecraft library/metadata installation for OneClient/Launcher (fork of Modrinth daedalus) | Rust | Apache-2.0 (also MIT/OQL files present) |
| `ads` | Launcher ad pages: Aditude wrapper + InMobi consent CMP served at polyfrost.org/ads/* | JavaScript | AGPL-3.0 |
| `ursa-minor` | Hypixel public API proxy (Skyblock mods), needs Redis/Valkey + InfluxDB | Rust | AGPL-3.0 |
| `support-agent` | Answers support tickets for plus-backend (uses Anthropic API per plus-backend code refs) — not cloned | Rust | none visible |
| `modmail` | Discord modmail bot — not cloned | Rust | none visible |
| `website` | polyfrost.org main site (Astro, ~93 MB) — not cloned | Astro | AGPL-3.0 |
| `Legal` | Legal documents (ToS/privacy source) | - | none visible |
| `CrashData` | Data for crash-helper feature | - | none visible |
| `polyfrost-crowdin-relay` | Crowdin webhook → Discord relay (translations) | Rust | none visible |

### Client / launcher

| Repo | Purpose | Lang | License |
|---|---|---|---|
| `PolyPlus` | Online-features mod: cosmetics/marketplace, friends, parties, voice, hosting, chat, emotes, featured servers | Kotlin | GPL-3.0 |
| `OneConfig` | Unified config/HUD library | Kotlin | LGPL-3.0 + Polyfrost Additional Terms (see §4) |
| `PolyCompose` | Compose UI library mod | Kotlin | LGPL-3.0 + Additional Terms (same LICENSE text as OneConfig) |
| `OneClient` | Main-menu branding mod | Java | GPL-3.0 |
| `OneConfigLoader` | Downloads/auto-updates OneConfig via api.polyfrost.org | Java | LGPL-3.0 |
| `OneLauncher` | OneClient launcher (~37 MB) — not cloned; GraveLauncher replaces this role | Rust | GPL-3.0 |
| `Server-API` | Server-side OneClient integration API for server owners | Java | none visible |
| `polyplus-cosmetics-blockbench` | Cosmetics authoring tooling | TypeScript | none visible |
| `Branding` | Polyfrost logos/design | - | **All rights reserved, do not redistribute** |

### Mods / libraries / other
The remaining ~120 repos are individual client mods (Chatting, EvergreenHUD, PolyBlur,
CrashPatch, etc.), libraries (Elementa, UniversalCraft, PolyIO...), forks/mirrors
(sodium, spark, skia, freetype...), and build tooling. Mostly GPL-3.0/LGPL-3.0/MIT.
Full list in Appendix. GraveClient only needs the ones it bundles; each keeps its own
license.

---

## 2. Endpoint / service inventory (what the client talks to)

Evidence paths are relative to the cloned repos in this directory.

| # | Service | Host / URL | Feature | Protocol | Evidence |
|---|---|---|---|---|---|
| 1 | PolyPlus backend (prod) | `https://plus.polyfrost.org` | Everything online: account login/refresh, cosmetics catalog/ownership/equip, store search, bundles, checkout, transactions, friends, groups/DMs, global chat, sessions/parties, events, gift codes, referrals, perf telemetry, assets | REST (JSON) | `PolyPlus/.../BackendUrl.kt`; paths below |
| 2 | PolyPlus backend (staging) | `https://plus-staging.polyfrost.org` | Same, tester builds | REST | `BackendUrl.kt`, `EosConstants.kt` |
| 3 | PolyPlus realtime | `wss://plus.polyfrost.org/websocket` (derived from apiUrl) | Cosmetic sync, emotes, party/host events, friends, groups, global chat, sessions | WebSocket, token auth (401 → refresh) | `PolyPlus/.../network/websocket/PolyConnection.kt:248` |
| 4 | Artifact/update backend | `https://api.polyfrost.org/v1/artifacts/{stage1,relaunch,loader-assets,oneconfig}` | OneConfigLoader downloads/auto-updates OneConfig + loader stages | REST | `OneConfigLoader/stage1/.../Stage1Loader.java` |
| 5 | Static data CDN | `https://data-v2.polyfrost.org/oneclient/servers.json` | Featured servers list | HTTPS static JSON | `PolyPlus/.../featured/FeaturedServers.kt:29` |
| 6 | Static data CDN | `https://data-v2.polyfrost.org/oneclient/tos.json` | ToS/legal document versions gating online features | HTTPS static JSON | `PolyPlus/.../legal/LegalDocuments.kt:40` |
| 7 | Static data CDN | `https://data-v2.polyfrost.org` (+ `/oneclient/mod-order.txt`, bad-mods data) | Bad-mod warnings, default mod order | HTTPS static | `PolyPlus/.../features/BadMods.kt`, `DefaultModOrder.kt` |
| 8 | Static data CDN | `https://data-v2.polyfrost.org/oneconfig/third-party-mod-categories.json` | OneConfig mod categories | HTTPS static JSON | OneConfig source grep |
| 9 | Maven repo | `https://repo.polyfrost.org/releases` + `/snapshots` | Build-time + runtime artifact downloads (backend proxies/advertises it) | Maven HTTP | OneConfig/PolyPlus build files; `backend/README.md` |
| 10 | Translations CDN | `https://translations.r2.polyfrost.org/v1` | OneConfig translations (Cloudflare R2) | HTTPS | OneConfig source grep |
| 11 | Status page | `https://status.polyfrost.org/index.json` | In-client service status banner | HTTPS static JSON | `PolyPlus/.../status/StatusPage.kt` |
| 12 | Sentry | `https://…@o4511714343124992.ingest.us.sentry.io/4511869855399936` (DSN hardcoded) | Crash/error reporting | Sentry SDK | `PolyPlus/.../PolyPlusSentry.kt` |
| 13 | Epic Online Services | EOS SDK (native), product/sandbox/deployment/client IDs + client secret hardcoded in client | Party voice (EOS RTC), P2P world hosting, connect auth, notifications | EOS SDK (P2P/RTC) | `PolyPlus/.../network/eos/EosConstants.kt`, `EosRtcSupport.kt`, `client/host/HostWorldManager.kt` |
| 14 | Microsoft/Mojang | `login.microsoftonline.com`, `user.auth.xboxlive.com`, `xsts.auth.xboxlive.com`, `api.minecraftservices.com`, `sessionserver.mojang.com`, `api.mojang.com`, `textures.minecraft.net` | Account switching/login, skin/cape fetching | OAuth/REST | PolyPlus source grep (`AccountSwitcher.kt`, `MojangSkinService.kt`, etc.) |
| 15 | Modrinth | `api.modrinth.com`, `cdn.modrinth.com` | Mod browsing/downloads in client | REST | PolyPlus/OneClient source grep |
| 16 | PayNow.gg | `api.paynow.gg` (server-side), `paynow.gg` checkout (website) | Store payments, subscriptions, gift codes, promotions | REST + webhooks | `plus-backend/src/paynow/*`, `plus-website` |
| 17 | S3-compatible storage | configured public URL (assets served via `/asset/{id}`) | Cosmetic textures/models, cover images | HTTPS | `plus-backend/src/api/v0/assets.rs`, `PolyPlus/.../CoverImageCache.kt` |
| 18 | Discord | `discord.com` API, `cdn.discordapp.com` (server-side) | Account linking (`/account/links/discord`), support | OAuth/REST | PolyPlus paths; plus-backend grep |
| 19 | FCM | `fcm.googleapis.com` (server-side) | Push notifications (exact use unknown) | HTTPS | plus-backend grep |
| 20 | mclo.gs | `api.mclo.gs` (server-side refs) | Crash-log sharing (exact flow unknown) | REST | plus-backend grep |
| 21 | Anthropic API | `api.anthropic.com` (server-side) | AI support agent for tickets | REST | plus-backend grep; `support-agent` repo |
| 22 | Epic API (server-side) | `api.epicgames.dev` | EOS server-side calls (auth/token) | REST | plus-backend `src/api/eos.rs` |
| 23 | Ads | polyfrost.org/ads/app + /ads/consent (Aditude + InMobi CMP) | Launcher ads | Web | `ads/README.md` |
| 24 | Hypixel API proxy | host unknown (ursa-minor deployment) | Skyblock mod data | REST | `ursa-minor/README.md` |

### PolyPlus backend REST surface (client-used paths, all on plus.polyfrost.org)
Account: `/account/login`, `/account/refresh`, `/account/status`, `/account/links`,
`/account/links/discord`, `/account/link-puid`, `/account/mods`, `/account/perf`,
`/account/perf/profile`, `/account/shared-emote-privacy`.
Cosmetics/store: `/cosmetics`, `/cosmetics/definitions`, `/cosmetics/player` (GET/PUT),
`/cosmetics/search`, `/cosmetics/view/{id}`, `/bundles/search`, `/bundles/view/{id}`,
`/asset/{id}`, `/v1/checkout/create`, `/transactions/player`, `/v1/gift-codes/redeem`,
`/bonuses/discovered`, `/bonuses/preview`, `/v1/events`, `/v1/events/{id}/claim`.
Social: `/social/friends/{player}`, `/social/requests/...`, `/social/blocked/{player}`,
`/v1/social/friends`, `/v1/social/requests/incoming|outgoing`, `/v1/social/blocked`,
`/v1/social/referral`, `/players/resolve`, `/players/by-username/{username}`.
Chat/groups: `/chat/global`, `/groups`, `/groups/dm/{player}`, `/groups/{id}/messages`,
`/groups/{id}/members/{player}`, `/groups/{id}/claim`, `/groups/delegations`,
`/special-chat`.
Parties/sessions: `/sessions`, `/sessions/{id}`, `/sessions/{id}/invites/{player}`,
`/sessions/invites/incoming`, `/sessions/invites/{id}/accept|decline`, `/v1/party`.
Auth infra: `/oidc/authorize`, `/oidc/token` (backend is also an OIDC provider).
Backend additionally exposes admin/support/analytics/moderation APIs (`/v1/admin/...`,
`/v1/agent/support/...`, MCP endpoint `/mcp`) used by plus-admin-dashboard/support-agent.

Backend stack (plus-backend): Rust + axum (incl. WebSocket), Postgres via sea-orm with
migrations in `database/`, S3 for assets, PASETO/JWT tokens, PayNow for billing.
Deployment (infra): single VPS (plus staging VPS), NixOS, nginx/caddy, Postgres —
i.e. the whole stack is designed to run on one modest server.

Notes:
- Backend URL is overridable: system property `polyplus.apiUrl` and a dev-only config
  option (`BackendUrl.kt`, `PolyPlusConfig.kt:817`). Pointing GraveClient at a self-hosted
  plus-backend is a config change, not a code rewrite.
- EOS credentials (incl. client secret) are hardcoded in the shipped client
  (`EosConstants.kt`) — normal for EOS client credentials, but GraveClient must register
  its own EOS product and swap all five IDs; it cannot reuse Polyfrost's.
- No separate telemetry/analytics host found: perf telemetry posts to the plus backend
  (`/account/perf`, `/account/perf/profile`); crash reporting is Sentry. No config-cloud-sync
  endpoint found in OneConfig (unknown whether profiles sync via plus-backend
  `/v1/profiles` — that route exists server-side; client use not verified).
- News/announcements: no dedicated news endpoint found in PolyPlus; main-menu content
  source unknown (possibly DataStorageV2 changelogs or plus-backend client-features).

---

## 3. What GraveClient must build/fork per service

| Service | Replacement | Fork public code? |
|---|---|---|
| plus-backend (accounts, cosmetics, social, parties, websocket, store logic) | Fork `plus-backend`, rebrand, self-host (Postgres + S3/R2 bucket) | **Yes — AGPL-3.0** (must publish source of modified version; network use triggers AGPL) |
| Artifact/update backend (api.polyfrost.org) | Fork `backend`, point OneConfigLoader at own host, host own Maven | **Yes — GPL-3.0** |
| Static data (data-v2) | Fork `DataStorageV2` content structure, serve own JSON (featured servers incl. JPXSMP, ToS, bad-mods, mod order) from own domain/CDN | **Yes — GPL-3.0** (content itself: replace Polyfrost's lists/branding) |
| Store website | Fork `plus-website`, rebrand | **Yes — AGPL-3.0** |
| Admin dashboard | Fork `plus-admin-dashboard` | **Yes — GPL-3.0** |
| Infra/deployment | Fork `infra` NixOS config or write simpler Docker/systemd setup | **Yes — AGPL-3.0** |
| Library/metadata workers | Fork `interfrost-workers` if launcher needs it | **Yes — Apache-2.0** |
| EOS (voice + P2P hosting) | Register own EOS product (free, Epic dev portal), swap IDs in `EosConstants.kt`; server-side `eos.rs` config | No — third-party, own account |
| Sentry | Own Sentry project, swap DSN (or self-host Sentry) | No — config swap |
| Payments | Own PayNow.gg store account (backend already integrates PayNow), or rework billing to Razorpay | No — own account; PayNow is gaming-store oriented |
| Microsoft/Mojang auth, skins | Keep as-is (public APIs, no Polyfrost involvement) | N/A |
| Modrinth | Keep as-is | N/A |
| Discord account linking | Own Discord OAuth app | Config swap |
| Translations CDN | Own R2 bucket or drop translations v1 | Config swap |
| Status page | Own static status JSON/page | Trivial |
| Ads | Drop (recommended) or own ad account | `ads` repo AGPL if reused |
| Support agent / modmail | Optional; Discord tickets already exist for GraveLauncher | Code public, no license visible — treat as rebuild/skip |
| Hypixel proxy (ursa-minor) | Only if bundling Skyblock mods | **Yes — AGPL-3.0** |
| Domain/DNS/TLS | Own domain (gravelauncher.com/.in still unregistered) with subdomains: plus/api/data/repo/status/store | Buy domain |

Unknowns: exact FCM and mclo.gs flows; whether `/v1/profiles` is client config sync;
main-menu news source; whether plus-backend needs Redis (not seen in Cargo.toml —
Postgres + in-memory cache `moka` only); OneLauncher's own endpoints (not cloned,
GraveLauncher replaces it anyway).

---

## 4. Licenses

- **PolyPlus, OneClient, backend, plus-admin-dashboard, DataStorageV2, OneLauncher**:
  GPL-3.0. Fork/rebrand allowed; distributed client must ship source under GPL-3.0.
- **plus-backend, plus-website, infra, ads, ursa-minor, website**: AGPL-3.0. Self-hosting
  a modified version obliges offering its source to users who interact with it over the
  network. Fine if GraveClient backend stays open source.
- **OneConfig, PolyCompose**: LGPL-3.0 **plus Polyfrost Additional Terms v1.1**:
  - No trademark rights to "OneConfig"/"Polyfrost" names or logos.
  - Adaptations must display **"Powered by OneConfig - get OneConfig from the original
    creators at https://polyfrost.org/oneconfig"** visibly on every UI screen using the
    library — **unless** (a) non-commercial use, or (b) the adaptation is conveyed under
    the GPL, or (c) it's the unmodified Standard Version. Since GraveClient (PolyPlus
    fork) is GPL-3.0 anyway, conveying under GPL appears to exempt the attribution
    requirement; get this confirmed before launch if cosmetics are sold.
- **OneConfigLoader**: LGPL-3.0.
- **Branding repo**: all rights reserved, do not redistribute — all logos/art must be
  GraveClient's own (already the plan).
- **interfrost-workers**: Apache-2.0. **support-agent, modmail, Server-API**: no license
  visible in API listing — do not copy code without checking the repo LICENSE file.

---

## 5. Suggested build order

**MVP (launchable GraveClient)**
1. Register domain; set up one VPS (mirror `infra`: nginx/caddy + Postgres) or Docker host.
2. Fork + rebrand `plus-backend`; deploy with own Postgres + S3/R2 bucket; seed cosmetics
   catalog with GraveClient cosmetics (replacing grave-cosmetics-fabric.jar content).
3. Fork `backend` + own Maven (`repo.` subdomain) so OneConfigLoader updates from
   GraveClient infra; or pin deps in GraveLauncher and skip auto-update for v1.
4. Own static data host (`data.` subdomain): featured servers (JPXSMP), ToS/privacy JSON,
   bad-mods list, mod order.
5. Rebrand PolyPlus → graveclient (mod ID, packages, assets); point `BackendUrl` at own
   plus host; swap Sentry DSN; remove/replace status + translations URLs.
6. Own EOS product registration; swap EOS IDs (voice/hosting) — or ship v1 with voice/host
   disabled and enable in v1.1.
7. GraveLauncher `graveclient` branch: auto-install GraveClient + OneConfig + PolyCompose
   + FLK + Fabric API, version-pinned.

**Later**
8. Store: fork `plus-website`, own PayNow.gg account (or Razorpay rework), gift codes,
   subscriptions/premium.
9. Admin dashboard fork; support tooling (skip AI support-agent initially).
10. Translations CDN, status page, referrals/events/bonuses tuning, Hypixel proxy if
    Skyblock mods are bundled, ads (only if wanted).

---

## Appendix — all 150 Polyfrost org repos (GitHub API, 2026-12-23)

| Repo | Language | License | Size KB | Archived | Description |
|---|---|---|---|---|---|
| .github | - | - | 31 |  | - |
| ads | JavaScript | AGPL-3.0 | 21 |  | - |
| architectury-loom | Java | MIT | 7941 | yes | A gradle plugin to setup environment for Fabric & Forge modding. |
| Argentum | Java | - | 4279 |  | Client rendering improvements for Minecraft 1.8.9 |
| arm-macos-lwjgl2 | Java | - | 46264 |  | I don't know what I'm doing (do not ask what I am doing) |
| AutoText | Kotlin | AGPL-3.0 | 1025 |  | Auto Text sends a saved chat message or command when you press a key. |
| backend | Rust | GPL-3.0 | 453 |  | The polyfrost backend (at api.polyfrost.org) |
| BehindYouV3 | Kotlin | GPL-3.0 | 5330 |  | A modern, non-2018 take on the BehindYou mod. |
| betterhurtcam | Java | MIT | 761 |  | nohurtcam but better |
| BetterScreens | Java | GPL-3.0 | 149 |  | - |
| BlockOverlay | Kotlin | GPL-3.0 | 247 | yes | A mod to change the way block overlays appear in Minecraft |
| blossom | Java | LGPL-2.1 | 418 | yes | A Gradle plugin to perform source code token replacements in Java-based projects |
| Blur | Java | MIT | 1514 |  | Spices up the boring vanilla blur effect – featuring animations, colors and lots of customizability! |
| Branding | - | NOASSERTION | 1357 |  | Polyfrost logos, styles, and other design stuff |
| BuildFormat | CSS | CC0-1.0 | 28 | yes | Our Gradle build logic/documentation styling etc. |
| Canelex-KeyStrokes-Revamp | Java | - | 125 | yes | A revamp of the original Keystrokes mod from Canelex; https://www.youtube.com/watch?v=-dMg_NiFdjs |
| Chatting | Java | GPL-3.0 | 13823 |  | Extremely advanced chat-focused utilities and improvements |
| ChatTweaks | Java | NOASSERTION | 4625 |  | - |
| ColoredBedsDataMod | Java | - | 69 | yes | Automatically gets the data of bedwars map's bed colors for the colored beds feature in Hytils Reborn |
| ColoredBedsDataModV1 | Java | Unlicense | 104 |  | Bruh |
| ColorSaturation | Kotlin | GPL-3.0 | 17964 |  | Simple color saturation mod |
| ConfirmDisconnect | Java | NOASSERTION | 134 |  | - |
| CrashData | - | - | 324 |  | data for crash helper feature |
| CrashPatch | Kotlin | GPL-3.0 | 6991 |  | Stop crashes from closing your game! |
| Crashylizer | Kotlin | - | 74 | yes | A Kotlin/JVM and Kotlin/JS library to analyze crash logs |
| CrosshairV2 | Java | LGPL-3.0 | 1225 | yes | A fully customizable Crosshair mod, allowing for a more precise PvP experience. |
| DamageTint | Java | LGPL-3.0 | 419 |  | A mod which changes the color of entities that are hurt. |
| DataStorage | JavaScript | - | 38475 | yes | ARCHIVED - USE DATASTORAGEV2 REPO INSTEAD - Static data storage for Polyfrost projects. |
| DataStorageV2 | JavaScript | GPL-3.0 | 40977 |  | Static data storage for Polyfrost projects |
| defrost | Java | LGPL-3.0 | 114 | yes | A modern take on a minimalist program launcher. |
| Deleter | Java | LGPL-3.0 | 86 | yes | java program which deletes files specified |
| DroppedItemTweaks | Java | LGPL-3.0 | 199 |  | - |
| Dynamic-FPS | - | MIT | 2215 |  | Improve performance when Minecraft is in the background |
| Easeify | Kotlin | LGPL-3.0 | 355 | yes | Ease your client-side Fabric experience! |
| Elementa | Kotlin | LGPL-3.0 | 4004 | yes | A simple, declarative GUI library for Minecraft |
| EvergreenHUD | Kotlin | GPL-3.0 | 64576 |  | Advanced all-in-one HUD mod. |
| ExamplePolyUIMod | Kotlin | Unlicense | 78 | yes | [OUTDATED, CHECK README] example mod showing how to implement PolyUI into modern Minecraft |
| flashback-legacy | Java | GPL-3.0 | 275 |  | Allows you to use Flashback on 1.8 Fabric (Ornithe) |
| ForgeCompat | Java | GPL-3.0 | 1181 |  | Runs selected Forge 1.8.9 mods on Ornithe |
| FOVTweaks | Kotlin | GPL-3.0 | 91 | yes | Use https://codeberg.org/chromatic/FOVChanger instead |
| FPSLimiter | Java | GPL-3.0 | 88 |  | smth smth limits fps |
| freetype | - | NOASSERTION | 29594 |  | Official mirror of https://gitlab.freedesktop.org/freetype/freetype |
| freya | Rust | MIT | 52774 |  | Cross-platform native GUI library for 🦀 Rust |
| GlintColorizer | Java | GPL-3.0 | 748 |  | Changes the color of item and block enchantment glints. |
| Hytils-Reborn | Kotlin | GPL-3.0 | 16868 | yes | Hypixel-focused Quality of Life mod |
| infra | Nix | AGPL-3.0 | 433 |  | - |
| interfrost-workers | Rust | Apache-2.0 | 846 |  | A collection of core workers managing Minecraft library installation for OneClient/Launcher |
| interlaced | Java | - | 130 | yes | cursed hacks for your favorite loader, now for free-ninety-nine! |
| isolated-lwjgl3-loader | Java | ISC | 250 |  | - |
| java-25-mojave | - | - | 18 |  | - |
| JTokens | Java | LGPL-2.1 | 158 |  | Simple parser for JSON design tokens. |
| keventbus-forge | Kotlin | MIT | 108 | yes | Performance oriented eventbus. Edited to support Forge safely and optimize performance. Used in PolyPatcher. |
| Keystrokes-Reborn | Kotlin | GPL-3.0 | 203 | yes | Mod to display a keystrokes HUD on your Minecraft screen. |
| Knowledgebase | - | NOASSERTION | 4421 |  | Knowledgebase for Polyfrost and SkyClient support team |
| Legacy-Crafty-Crashes | Java | - | 74 |  | 1.8.9 port of Crafty-Crashes |
| Legacy-Starlight | Java | GPL-3.0 | 107 |  | Starlight lighting engine for MC 1.8.9 Fabric (Ornithe) |
| LegacySkinLayers | Kotlin | GPL-3.0 | 221 |  | Reimpl of 3DSkinLayers for 1.8 Fabric (Ornithe) |
| LegacyTweaks | Java | GPL-3.0 | 92 |  | QOL Mod for Legacy Minecraft |
| LegacyWaveyCapes | Kotlin | GPL-3.0 | 217 |  | Reimpl of 3DSkinLayers for 1.8 Fabric (Ornithe) |
| Legal | - | - | 244 |  | Legal Documents for Polyfrost |
| lwjgl3-repacked | - | - | 123 |  | A repacked build of LWJGL3 for embedded uses. |
| MediaSession | Kotlin | Apache-2.0 | 243 |  | Reads the system's currently playing media and fetches synced lyrics |
| ModDevGradle | Java | LGPL-2.1 | 1106 |  | A Gradle plugin for developing Minecraft mods using NeoForge |
| modmail | Rust | - | 115 |  | Discord modmail bot for Polyfrost support |
| MountOpacity | Java | LGPL-3.0 | 197 |  | - |
| NickHider | Java | GPL-3.0 | 94 |  | - |
| NumericalEnchantments | Java | GPL-3.0 | 181 |  | - |
| OmniCore | Kotlin | LGPL-3.0 | 1958 | yes | - |
| OneClient | Java | GPL-3.0 | 439 |  | OneClient main menu branding mod |
| OneConfig | Kotlin | NOASSERTION | 36296 |  | Next-generation configuration library for Minecraft |
| OneConfig-Bootstrap | - | - | 144 | yes | it's ModCore Container all over again |
| OneConfig-Documentation | - | NOASSERTION | 9339 |  | Documentation for OneConfig |
| OneConfigExampleMod | Java | Unlicense | 352 |  | Example mod implementing OneConfig |
| OneConfigLoader | Java | LGPL-3.0 | 1046 |  | The loading stages for OneConfig. Contains the code for downloading & (auto-)updating OneConfig, as well as the embedded loader mod. |
| OneConfigMigrator | Python | GPL-3.0 | 20 | yes | A (extremely) simple Python script that attempts to migrate Essential code to OneConfig's API. |
| OneConfigWrapper | Java | LGPL-3.0 | 92 | yes | - |
| OneLauncher | Rust | GPL-3.0 | 36699 |  | The repository for the OneClient launcher |
| OverflowAnimations | Java | LGPL-3.0 | 116 | yes | - |
| OverflowAnimationsV2 | Java | GPL-3.0 | 26500 |  | Extremely precise and advanced old animations mod for 1.8.9.  |
| OverflowParticles | Java | GPL-3.0 | 9036 |  | Extremely precise and advanced particle mod for 1.8.9. |
| OverlayTweaks | Java | NOASSERTION | 417 |  | - |
| packed_packs | Java | MIT | 2943 |  | Minecraft mod to easily organize data and resource packs into profiles |
| PackManager | - | GPL-3.0 | 14 |  | Resource pack manager mod |
| packwiz | Go | MIT | 472 |  | A command line tool for editing and distributing Minecraft modpacks, using a git-friendly TOML format. Supports CurseForge and Modrinth mods with automated updates! |
| partner-plugin | - | GPL-3.0 | 14 |  | - |
| plus-admin-dashboard | TypeScript | GPL-3.0 | 3793 |  | - |
| plus-backend | Rust | AGPL-3.0 | 4616 |  | - |
| plus-website | TypeScript | AGPL-3.0 | 2549 |  | OneClient Store Website |
| plusrenderer | Rust | GPL-3.0 | 1202 |  | - |
| PolyBlur | Kotlin | GPL-3.0 | 560 |  | The most advanced motion blur mod ever for Minecraft |
| PolyBot | Kotlin | - | 64 | yes | Analyzes crash logs |
| PolyCompose | Kotlin | NOASSERTION | 1874 |  | Library mod for building Minecraft screens and overlays with Compose. |
| PolyCrosshair | Kotlin | GPL-3.0 | 3660 |  | Mod for editing crosshairs in Minecraft |
| PolyDebug | Java | GPL-3.0 | 177 |  | Finds the mod that is costing you frames. |
| Polydium | Java | NOASSERTION | 6037 |  | Miscellaneous performance mod for modern Minecraft (1.20.1, 1.21.x, 26.x) |
| Polydium-Legacy | Java | NOASSERTION | 1883 |  | Miscellaneous client-side optimizations for Minecraft 1.8.9 |
| polyfrost-crowdin-relay | Rust | - | 16 |  | Relays Crowdin webhooks to Discord as Components V2 messages |
| polyfrost-design-system | Kotlin | NOASSERTION | 3468 |  | Design tokens, themes and shared UI rules for Polyfrost apps, mods and websites |
| polyfrost-gradle | Kotlin | - | 881 |  | Shared Gradle build for Polyfrost's Stonecutter mods |
| polyfrost-gradle-toolkit | Kotlin | GPL-3.0 | 375 | yes | A Gradle plugin providing various utility methods and common code required to set up multi-version Minecraft mods. |
| PolyFullBright | Java | GPL-3.0 | 154 |  | - |
| PolyHelper | TypeScript | NOASSERTION | 5825 |  | - |
| PolyHelperV2 | TypeScript | - | 6455 |  | - |
| PolyHitbox | Kotlin | GPL-3.0 | 5628 |  | A mod to change the way hitboxes appear |
| PolyIO | Java | LGPL-3.0 | 166 |  | - |
| PolyMixin | Java | MIT | 7649 | yes | Mixin is a trait/mixin and bytecode weaving framework for Java using ASM |
| PolyNametag | Java | GPL-3.0 | 62197 |  | A nametag modification mod |
| PolyPack | Kotlin | Unlicense | 63 | yes | Next-generation resource pack manager and cross-version compatibility  |
| PolyPatcher | Java | NOASSERTION | 29456 |  | A Forge mod full of Vanilla bug fixes, Quality of Life improvements, and performance enhancements. |
| PolyPlus | Kotlin | GPL-3.0 | 78042 |  | - |
| polyplus-cosmetics-blockbench | TypeScript | - | 924 |  | - |
| PolyReflex | Java | GPL-3.0 | 158 |  | Faithful NVIDIA Reflex / AMD Anti-Lag 2 implementation on MC 26.2+ Vulkan |
| PolySigner | Kotlin | - | 123 | yes | A cli and gradle plugin to sign oneconfig releases |
| PolySnapper | - | - | 0 |  | Expansion mod for Snapper adding opinionized defaults and a PolyUI-based GUI |
| PolySprint | Kotlin | AGPL-3.0 | 18261 |  | Toggle Sprint mod for Minecraft 1.8.9 and 1.12.2 |
| PolyTime | Kotlin | GPL-3.0 | 2970 |  | Simple 1.8.9 timechanger mod |
| PolyWaypoints | - | - | 0 |  | - |
| PolyWeather | Java | GPL-3.0 | 408 |  | Change your weather in-game to way, way too many options. |
| PolyZoom | Java | GPL-3.0 | 197 |  | Zoooooooom |
| PolyZoomOld | Kotlin | GPL-3.0 | 93 | yes | Mod for zooming into far away objects |
| pylon | Java | LGPL-3.0 | 332 |  | LWJGL3 compatibility layer for Minecraft |
| quick-pack | Java | GPL-3.0 | 198 |  | Improve datapack / resourcepack zip file loading times |
| REDACTION | Kotlin | GPL-3.0 | 7534 |  | THE CLEANEST MINECRAFT EXPERIENCE EVER (no hacks included). |
| RenderTweaks | Java | LGPL-3.0 | 200 |  | - |
| Sarcio | Java | LGPL-3.0 | 641 |  | Targeted memory optimizations and bugfixes for Minecraft 1.8.9 |
| ScrollTweaks | Java | LGPL-3.0 | 210 |  | - |
| Server-API | Java | - | 109 |  | OneClient Server API allows you to add specialized OneClient integration on your server. |
| ShakeTweaks | Java | GPL-3.0 | 228 |  | - |
| skia | C++ | BSD-3-Clause | 917722 |  | Skia is a complete 2D graphic library for drawing Text, Geometries, and Images. |
| skiko | Kotlin | Apache-2.0 | 20570 |  | Kotlin Multiplatform bindings to Skia |
| skinview3d | TypeScript | MIT | 13364 |  | Three.js powered Minecraft skin viewer. |
| SkyblockAPI | Kotlin | MIT | 2381 |  | A library that contains APIs for various things on Hypixel SkyBlock |
| SkyOcean | - | NOASSERTION | 3501 |  | All around Hypixel SkyBlock mod. |
| SmartSearch | Kotlin | GPL-3.0 | 486 |  | - |
| Snapper | Java | MPL-2.0 | 503 |  | 📷 Screenshots, made simple. - WIP multiversion fork to be merged into upstream |
| sodium | - | NOASSERTION | 10577 |  | A high-performance rendering engine replacement for Minecraft, which greatly improves frame rates and reduces micro-stutter |
| SoundTweaks | Kotlin | GPL-3.0 | 268 |  | - |
| spark | Java | GPL-3.0 | 8948 |  | A performance profiler for Minecraft clients, servers, and proxies. |
| Spice | Kotlin | GPL-3.0 | 280 |  | 🚀 optimization & qol mod for minecraft 1.8 🚀 |
| support-agent | Rust | - | 268 |  | Answers Polyfrost support tickets for plus-backend |
| Tabulous | Java | - | 145 | yes | A fully customizable, lightweight tab mod, which doesn't overwrite the rendering system of Minecraft. SUPERSEDED BY VANILLAHUD! |
| TeamColors | Java | GPL-3.0 | 3797 |  | Colorize hitboxes and nametags with team colors! |
| Tooltip-Scroll-Fabric | - | MIT | 385 |  | Simple client-side Minecraft mod that allows tooltips to be moved with the scrollwheel or keybinds. |
| UniversalCraft | Kotlin | LGPL-3.0 | 1221 |  | A Minecraft modding library designed to seamlessly support a single code base branching different Minecraft versions and LWJGL versions |
| ursa-minor | Rust | AGPL-3.0 | 184 |  | A fork of NEU's ursa-minor with some modifications for polyfrost's use |
| VanillaHUD | Kotlin | GPL-3.0 | 5685 |  | A mod that modifies various vanilla HUD elements, such as the bossbar, action bar, and sidebar. |
| View-Model | Java | MIT | 25605 |  | A mod that let you change the hands positions 👐 |
| VintageFix | Java | NOASSERTION | 824 | yes | FerriteCore and ModernFix venturing into the stone age of 1.12 |
| website | Astro | AGPL-3.0 | 93558 |  | Website for Polyfrost and all of its projects |
| WindowedFullscreen | Java | NOASSERTION | 75 |  | - |