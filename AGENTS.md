# AGENTS.md — CasaOro Studio

**One-liner:** CasaOro Studio is a production-grade Android + FastAPI MVP for **The Casaoro & Orion Furniture** (Delhi–Gurugram), enabling customers to design modular interiors in 2D/3D, chat with "Oro" (an AI requirement concierge), and book real designer consultation calls managed through an in-app admin panel.

---

## 1. Client Context Summary (Verified from `docs/CLIENT_CONTEXT.md`)
- **Brand:** The Casaoro, together with **Orion Furniture** — *"Designing your dream spaces"*.
- **Credibility:** 21+ years of experience, 95% positive feedback, 4.99 rating across 2,488 reviews.
- **Categories (use exact names):**
  - *Home Furniture:* Modular Kitchen, Wardrobe, TV Units, Vanity, Sofa, Bed, Tables, Shelves.
  - *Office:* Work Stations, Director Table, Manager Table, Conference Table, Reception Table, Office Chairs (Executive Chairs, Manager Chairs, Director Chairs).
  - *Interior Services:* Residential Interior Design, Commercial Interior Design, Furniture and Decor Selection.
- **4-Step Process (App Backbone):** `01. Initial Consultation` → `02. Design Planning (3D renderings)` → `03. Project Execution` → `04. Final Review`.
- **Presence & Contact:** `+91-9990984545` (WhatsApp enabled), `Siddharth@theorionfurniture.com`. Showroom/Office: `69/6A, First Floor, Rama Road Industrial Area, New Delhi - 110015 (Near Kirti Nagar Metro Station)`. Factory: `Plot No - 52, Bajghera, Sector-112, Gurugram - 122017`.
- **Brand Voice:** Warm, premium, client-centered, craftsmanship-driven. Never salesy, never overly techy.
- **Repository Agent Folders:**
  - `.agent/` — Always-on workspace rules (`rules/`), slash-command workflows (`workflows/`), and skill index (`skills/README.md`).
  - `.agents/` — Installed Antigravity skills directory (`.agents/skills/ui-ux-pro-max/` and companion design skills installed via `uipro init --ai antigravity`).
- **Brand Copy Rule:** Never use the founder's personal name or unverified website template names in app-facing copy, UI strings, demo accounts, or AI persona prompts. Use **The Casaoro & Orion Furniture** and verified location/phone channels (`+91-9990984545`, Delhi showroom, Gurugram factory).

---

## 2. Tech Stack
- **Android (`android/`):** Kotlin, Jetpack Compose, Material 3, MVVM + unidirectional data flow, Hilt, Retrofit / Kotlinx Serialization (or Ktor), Room (offline design drafts), Encrypted DataStore (tokens), Navigation Compose, SceneView (3D `.glb` / ARCore), Lottie-Compose, Firebase Cloud Messaging (FCM).
- **Backend (`backend/`):** Python 3.11 (conda env `casaoro`), FastAPI, SQLAlchemy 2.x (async), Alembic, PostgreSQL, Pydantic v2, Argon2/bcrypt + JWT (15 min access / 7 day refresh with rotation & revocation), Groq Python SDK (`GROQ_API_KEY`, `GROQ_MODEL`, tool calling + SSE streaming), Docker Compose.
- **Shared Contract:** Layout JSON `{ "schemaVersion": 1, "room": { "w": ..., "l": ..., "h": ..., "unit": "cm" }, "items": [{ "id": ..., "catalogId": ..., "x": ..., "y": ..., "rotation": ..., "scale": ..., "finishId": ... }] }` is the single source of truth for both 2D Planner and 3D Viewer.
- **Host Environment:** Windows, **CMD**, Anaconda (`conda activate casaoro`). All user-facing shell commands and `scripts/*.bat` helpers MUST work in Windows CMD (no bash-only syntax).

---

## 3. Repository Map
- `AGENTS.md` — Master instructions (read first every session)
- `README.md` — Setup, CMD commands, demo guide
- `.agent/` — Always-on rules (`rules/`), workflows (`workflows/`), skill notes (`skills/`)
- `.agents/skills/` — Installed skills (`ui-ux-pro-max` et al.)
- `docs/` — `CLIENT_CONTEXT.md`, `PRD.md`, `ARCHITECTURE.md`, `API.md`, `DESIGN_SYSTEM.md`, `MOTION.md`, `ROADMAP.md`, `adr/`, `graph/`
- `backend/` — FastAPI app (`app/`), `alembic/`, `tests/` (`unit/`, `integration/`, `agent_evals/`)
- `android/` — Android Studio Compose app (`com.casaoro.studio`)
- `assets/` — Seed images, Lottie JSON (<150 KB each), 3D `.glb` credits
- `infra/` — `docker-compose.yml`, FCM setup notes
- `scripts/` — Windows CMD `.bat` helpers (`setup.bat`, `run.bat`, `test.bat`, `seed.bat`)
- `.github/workflows/` — `backend-ci.yml`, `android-ci.yml`

---

## 4. Coding Standards & Quality Gates
- **Python (`backend/`):** Format & lint with `ruff`; strict static typing with `mypy`; tests with `pytest` (`>= 80%` coverage on `services/` and `agents/`). Pydantic v2 schemas for all API I/O and LLM tool args.
- **Kotlin (`android/`):** Lint with `ktlint` and `detekt`; unit tests for ViewModels and use cases; Compose UI tests for auth, planner, chat, and booking; R8 release build verified before completion.
- **Commits:** Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `test:`), one logical change per commit.

---

## 5. Mandatory Operating Rules

### Phase Gate Rule
Work strictly in phases (0–14). At the end of every phase:
1. Run relevant tests/checks.
2. Refresh the Graphify knowledge graph into `docs/graph/`.
3. Update documentation.
4. Commit with Conventional Commits (once git repo is initialized).
5. Print a concise **Phase Report** (built, tested, next, open questions) and **STOP for user approval** before starting the next phase.

### Context7-Before-Coding Rule
Before writing code with any core library (`Jetpack Compose`, `Compose Navigation`, `Material 3`, `Hilt`, `Retrofit`/`Ktor`, `Room`, `DataStore`, `SceneView`, `Lottie-Compose`, `FCM`, `FastAPI`, `SQLAlchemy 2.x`, `Alembic`, `Pydantic v2`, `groq` SDK), **always resolve the library ID and fetch current docs via Context7 MCP first**. If Context7 is unavailable or lacks a library, state that explicitly and consult official documentation.

### Graphify Refresh Rule
Re-run Graphify on the repository and `docs/` at the end of every phase and output/refresh `docs/graph/`. Query `docs/graph/` first when answering structural questions about modules, architecture, or doc-to-code relationships.

### Security & Auth Rules
- Secrets live in `.env` only; commit `.env.example` with safe placeholders. Never log tokens, passwords, or full chat PII at INFO level.
- Enforce RBAC (`customer`, `designer`, `admin`) via a single reusable backend dependency (`require_role(...)`) and enforce object-level ownership on every user-owned resource (`designs`, `leads`, `bookings`, `chats`).
- Validate all LLM tool arguments with Pydantic; user identity (`user_id`) ALWAYS comes from the verified JWT, never from LLM arguments.
- Protect `book_call` with a DB transaction, idempotency, row locking, and unique constraint to prevent double-booking.

### Definition of Done (Per Task/Phase)
- Requirements met with loading, empty, error, and offline states (UI) or full schema validation & error envelopes (API).
- Automated tests written and passing; linters (`ruff`/`mypy`, `ktlint`/`detekt`) clean.
- Docs and Graphify graph updated.

---

## 6. NEVER DO List
- **NEVER** commit secrets, API keys, keystores, or real `.env` files.
- **NEVER** leave `TODO` / `FIXME` placeholders or stubbed business logic in completed phase deliverables.
- **NEVER** ship mock/hardcoded data in production app paths (use seeded backend data only).
- **NEVER** write unvalidated LLM output directly to the database or trust user/catalog text as system instructions.
- **NEVER** invent generic brand copy, "Lorem ipsum", or placeholder categories—always derive from `docs/CLIENT_CONTEXT.md`.
- **NEVER** start coding before Phase 1 PRD & Architecture are approved.
