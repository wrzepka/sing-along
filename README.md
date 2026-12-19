# SingAlong

Self-hosted party karaoke web application with a QR-based mobile queue, real-time WebSocket synchronization, and automated dual-stem audio separation (`instrumental` + `vocals`).

Designed to run locally on a host laptop in a LAN (or exposed via Cloudflare Tunnel / ngrok) without relying on commercial karaoke platforms.

> **Status:** Early development (MVP)

## Key Features

- **QR Code Mobile Queue:** Guests scan a QR code on the TV screen and add songs directly from their phones.
- **Multi-Room Ready:** Queue and WebSocket architecture scoped by `roomId` (`POST /api/rooms/{roomId}/queue`).
- **Automated Audio Pipeline:** Downloads audio, converts formats, and separates tracks into `instrumental.mp3` and `vocals.mp3` in the background.
- **Dual-Stem Synchronized Playback:** Independent volume control for the vocal track ("Vocal Assist" slider) kept in sync with the instrumental track.
- **Synchronized Lyrics:** Fetches time-synced `.lrc` lyrics from [LRCLIB](https://lrclib.net/) and highlights lines in real time.
- **Local Caching:** Processed tracks are cached on disk by YouTube `videoId` to avoid redundant processing.

## Tech Stack

- **Backend:** Java (REST API + WebSockets)
- **Concurrency:** `ExecutorService` (single-threaded FIFO queue to avoid GPU/VRAM overload) & `ProcessBuilder` (stream draining, timeouts, graceful shutdown)
- **Audio Pipeline (CLI):** `yt-dlp`, `ffmpeg`, `audio-separator` (Demucs / RoFormer)
- **Lyrics:** LRCLIB API
- **Frontend:** HTML5, CSS, Vanilla JavaScript (dual `<audio>` player, `.lrc` parser)
- **Storage:** Filesystem cache (MVP) behind a `TrackRepository` abstraction for future SQLite support

## Architecture Overview

```text
tracks/
└── {videoId}/
    ├── instrumental.mp3
    ├── vocals.mp3
    ├── lyrics.lrc
    └── meta.json
  ```

## Roadmap

### Stage 0: Setup & Foundations
- [x] Project concept and name (`SingAlong`)
- [x] Architecture design (multi-room, dual-stem playback, filesystem cache)
- [x] Initialize Maven project (`pom.xml`), package structure (`pl.singalong`), and `LICENSE` (MIT)
- [x] Verify CLI tools in terminal (`yt-dlp`, `ffmpeg`, `audio-separator`)

### Stage 1: CLI Audio Pipeline Verification
- [x] Test downloading a sample track with `yt-dlp` by YouTube URL / `videoId`
- [x] Test converting/normalizing audio via `ffmpeg`
- [x] Test vocal/instrumental separation with `audio-separator` (Demucs / RoFormer)
- [x] Benchmark processing time and GPU/VRAM usage on host machine

### Stage 2: Java Backend MVP
- [x] Define `TrackRepository` interface and implement `FileSystemTrackRepository` (`tracks/{videoId}/`)
- [ ] Build `AudioPipelineService` using single-threaded `ExecutorService` (FIFO) and `ProcessBuilder`
- [ ] Implement full `stdout`/`stderr` stream draining and process timeouts
- [ ] Integrate LRCLIB API client (`https://lrclib.net/api/get`) for `.lrc` lyrics retrieval
- [ ] Expose REST endpoints (`POST /api/rooms/{roomId}/queue`, room state, track status)
- [ ] Configure static file serving for `instrumental.mp3`, `vocals.mp3`, and `lyrics.lrc`

### Stage 3: Frontend, Real-Time Sync & QR
- [ ] Implement WebSocket hub scoped by `roomId` for live queue and playback updates
- [ ] Build TV screen view with synchronized dual `<audio>` players (`instrumental` + `vocals`)
- [ ] Write `.lrc` parser synced to audio `timeupdate` event
- [ ] Build mobile guest view for submitting YouTube links and viewing the queue
- [ ] Generate dynamic QR code on the TV screen pointing to the room's mobile URL

### Stage 4: Database & Party Features
- [ ] Implement `SqliteTrackRepository` (single `.db` file) for local library search and play history
- [ ] Add **Vocal Assist** slider (real-time volume control for `vocals.mp3`)
- [ ] Add **Blind Test** mode (mute lyrics/vocals during chorus)
- [ ] Add pitch shift / key change via Web Audio API
- [ ] Add democratic queue voting (upvotes / reordering)

### Stage 5: Resilience, Testing & Packaging
- [ ] Implement graceful shutdown (terminate lingering child CLI processes on exit)
- [ ] Add manual `.lrc` sync offset control on the TV view
- [ ] Add per-nickname queue limits to prevent spam
- [ ] Add local `.mp3` upload fallback when YouTube download fails
- [ ] Write unit tests with **JUnit 5** (repository, `.lrc` parser, queue logic, pipeline edge cases)
- [ ] Add containerization (`Dockerfile` / `docker-compose.yml`) and architecture documentation

## License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
