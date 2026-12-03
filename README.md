# CNC Toolbox

[Русский](README.ru.md)

**Offline-first Android toolkit for CNC machinists, programmers, and engineers.** Cutting parameters, G-code reference, ISO tolerances, thread tables, shop-floor geometry — all right in your pocket, with zero internet required.

## Features

- **Cutting Speeds & Feeds (`cutting-speeds`)** — RPM, feed rate, chip load, and MRR calculators for milling and turning across steel, stainless, aluminum, titanium, and cast iron.
- **G-Code & M-Code Reference (`gcode`)** — searchable database of commands and cycles for Fanuc, Siemens Sinumerik, Haas, and Heidenhain controllers.
- **Threads (`threads`)** — metric (M), fine, UNC/UNF, and pipe (G/BSPP) thread pitch, tap drill sizes, and tolerances.
- **Tolerances & Fits (`tolerances`)** — ISO 286 / GOST hole and shaft limits (`H7/g6`, `H7/k6`, etc.) with exact upper/lower deviations.
- **Shop Geometry (`geometry`)** — right-triangle solver, bolt circle (PCD) coordinates, chamfers, tapers, and arc calculations.
- **Themes** — AMOLED Black, Dark, and Light modes with Material 3 Dynamic Color support.

## Optional AI & RAG Backend (BYO)

The app includes an optional **AI Assistant** module (`ai_assistant`, disabled by default). No private RAG server or API keys are bundled with this repository.

If you want to connect your own RAG & documentation backend, configure its URL in **Settings → AI Assistant** and implement the following HTTP endpoints:

- `GET /api/v1/health` — returns `200 OK`
- `POST /api/v1/chat` — accepts `{ "query": string, "history"?: [...], "controller"?: string, "model"?: string }` and returns `{ "answer": string, "provider": string, "model": string, "citations": [...] }`
- `GET /api/v1/docs` — optional documentation catalog endpoint

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** Multi-module Gradle project (`app`, `core`, `feature/*`)

## Build

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug
```

## License

[PolyForm Noncommercial License 1.0.0](LICENSE) — free for personal, educational, and noncommercial use.
