# GraveClient Minimal Backend (`graveclient-api`)

Zero-cost equipped-cosmetics API built for **Cloudflare Workers + D1** (free tier).

- **No user accounts**, **no passwords**, **no email**, **no payments**, **no analytics**.
- **Everyone owns every cosmetic** in the catalog.
- Writes authenticate via the standard Mojang session-server `hasJoined` proof flow.
- Reads are public so other GraveClient players render each other's equipped cosmetics.

## Endpoints

| Method | Path | Auth | Description |
|---|---|---|---|
| `GET` | `/health` | Public | Health check |
| `GET` | `/v1/equipped/:uuid` | Public | Fetch equipped cosmetics for one player UUID |
| `POST` | `/v1/equipped/batch` | Public | Fetch equipped cosmetics for up to 128 UUIDs (`{ "uuids": [...] }`) |
| `PUT` | `/v1/equipped` | Mojang `hasJoined` | Save `{ username, serverId, equipped }` (rate-limited, validated against `catalog.json`) |

## Fresh Free-Tier Deployment Steps

> No credit card or custom domain is required (`workers.dev` and `github.io` work out of the box).

### 1. Create a free Cloudflare account & log in

```bash
cd backend
npm install
npx wrangler login
```

### 2. Create the D1 database (free tier: 5M reads/day, 100k writes/day)

```bash
npx wrangler d1 create graveclient
```

Copy the returned `database_id` into `backend/wrangler.toml`, replacing `REPLACE_WITH_D1_DATABASE_ID`.

### 3. Apply the schema

Local (for dev/smoke tests):
```bash
npm run db:init:local
```

Remote (production D1):
```bash
npm run db:init:remote
```

### 4. Host static data & cosmetics catalog (free)

1. Enable **GitHub Pages** on `amardeeplakshkar/GraveClient` (or copy `static/` to a dedicated Cloudflare Pages project).
   - Featured servers: `static/data/servers.json` (first entry: **JPXSMP**, `jpxsmp.net`, labelled `Partner`)
   - News feed: `static/data/news.json`
   - Legal / ToS: `static/data/legal/tos.json`
   - Bad mods: `static/data/bad-mods.json`
   - Default mod order: `static/data/mod-order.txt`
2. Cosmetics catalog & PNG/model textures:
   - Served free from GitHub via jsDelivr:
     `https://cdn.jsdelivr.net/gh/amardeeplakshkar/GraveClient@main/static/cosmetics/catalog.json`
   - Or upload `static/cosmetics/` to a **Cloudflare R2** free-tier bucket (10 GB storage, zero egress) and update `CATALOG_URL` in `backend/wrangler.toml`.

### 5. Deploy the Worker

```bash
npm run typecheck
npm run deploy
```

Wrangler will print your live URL, e.g. `https://graveclient-api.<subdomain>.workers.dev`.

### 6. Point the client & launcher at your URL

- Update `DEFAULT_API_URL` in `src/main/kotlin/io/github/amardeeplakshkar/graveclient/GraveClientEndpoints.kt` (or pass `-Dgraveclient.apiUrl=https://graveclient-api.<subdomain>.workers.dev` from GraveLauncher settings).
- Optional: create a free-tier Sentry project and paste your own DSN into `PolyPlusSentry.kt` (`DSN`). Leaving it blank disables crash reporting completely.

## Local Development

```bash
cd backend
npm run db:init:local
npm run dev
```

Then launch GraveClient with:
```
-Dgraveclient.apiUrl=http://127.0.0.1:8787
```

Verify health:
```bash
curl http://127.0.0.1:8787/health
curl http://127.0.0.1:8787/v1/equipped/00000000-0000-0000-0000-000000000000
```

## Releases / Mod Updates

Publish built jars (`graveclient-<version>+<mc>.jar`) on **GitHub Releases** of `amardeeplakshkar/GraveClient`. Both GraveClient's update checker and GraveLauncher read:
`https://api.github.com/repos/amardeeplakshkar/GraveClient/releases/latest`
