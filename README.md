<p align="center">
  <h1 align="center">🎬 SubVault</h1>
  <p align="center">
    Discover movies & TV shows with multi-language subtitles —<br/>
    built for language learners who want to learn through content.
  </p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/java-17-blue?logo=openjdk" />
  <img src="https://img.shields.io/badge/spring_boot-3.2.5-green?logo=springboot" />
  <img src="https://img.shields.io/badge/react-18-61DAFB?logo=react" />
  <img src="https://img.shields.io/badge/typescript-5.6-3178C6?logo=typescript" />
  <img src="https://img.shields.io/badge/tailwind-3.4-06B6D4?logo=tailwindcss" />
  <img src="https://img.shields.io/badge/license-MIT-blue.svg" />
</p>

---

## What is SubVault?

SubVault lets you search for movies and TV shows by subtitle language (French, Chinese, English), so you can find content that has subtitles in the language you're learning. One-click download for subtitles via OpenSubtitles.

- 🔍 Search by keyword or browse by language
- 🎯 Filter by type (movie / TV) and subtitle language (FR / ZH / EN)
- 📥 Download subtitle files directly
- 🌐 TMDB-powered metadata with full poster and backdrop images

---

## Architecture

```
subtitle-finder/           React frontend (Vite + TypeScript + Tailwind)
subtitle-finder-backend/   Spring Boot 3.2 backend (Java 17)
                           └─ Single JAR serves both API + static frontend
```

| Layer | Stack |
|-------|-------|
| Frontend | React 18, TypeScript, Vite 6, Tailwind CSS 3 |
| Backend | Spring Boot 3.2, Java 17, Maven |
| APIs | TMDB v3 (metadata), OpenSubtitles v1 (subtitles) |

---

## Quick Start

### Prerequisites

- **Node.js** 18+
- **JDK** 17+

### 1. Backend

```bash
cd subtitle-finder-backend

# macOS / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Starts on `http://localhost:8080`.

### 2. Frontend (dev mode)

```bash
cd subtitle-finder
npm install
npm run dev
```

Opens `http://localhost:5173` — Vite proxies `/api` to `localhost:8080`.

---

## Production Build

Builds the frontend, copies it into the backend, and packages everything into a single runnable JAR:

```bash
# macOS / Linux
bash subtitle-finder-backend/build.sh

# Windows
build.bat
```

Then run:

```bash
java -jar subtitle-finder-backend/target/subtitle-finder-backend-1.0.0.jar
```

Open `http://localhost:8080`. Frontend + API served from one process, no separate web server needed.

---

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/movies` | Search / discover movies |
| `GET` | `/api/movies/{id}` | Movie / TV detail |
| `GET` | `/api/movies/{id}/subtitles` | Available subtitle files |
| `GET` | `/api/subtitles/download/{fileId}` | Download subtitle `.srt` file |

### Parameters

`GET /api/movies`

| Param | Default | Description |
|-------|---------|-------------|
| `query` | — | Keyword search (empty = discover) |
| `languages` | `""` | Comma-separated: `fr,zh,en` |
| `types` | `""` | Comma-separated: `movie,tv` |
| `page` | `1` | Page number |

---

## Configuration

Edit `subtitle-finder-backend/src/main/resources/application.yml`:

```yaml
tmdb:
  api-key: your-tmdb-api-key        # Get from https://www.themoviedb.org/settings/api
  proxy:                            # Remove this block if you don't need a proxy
    host: 127.0.0.1
    port: 7890

opensubtitles:
  api-key: your-os-api-key          # Get from https://www.opensubtitles.com/consumers
```

Or override via environment:

```bash
export TMDB_API_KEY=xxx
export OS_API_KEY=xxx
```

---

## Proxy

Set `tmdb.proxy.host` and `tmdb.proxy.port` if you need an HTTP proxy to reach TMDB or OpenSubtitles (e.g. from mainland China).

Leave `host` empty to disable:

```yaml
proxy:
  host: ""
  port: 0
```

---

## Deploy to Production

See **[GUIDE.md](GUIDE.md)** for a complete walkthrough including:

- One-click build
- Server setup (apt, systemd, Nginx)
- Hong Kong VPS deployment (no proxy needed)

---

## License

MIT — see [LICENSE](LICENSE) for details.
