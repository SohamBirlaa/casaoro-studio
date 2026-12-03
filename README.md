# CasaOro Studio — AI Design Studio (Android + Backend MVP)

**Tagline:** *"Design it. See it. Talk to us."*  
Built for **The Casaoro & Orion Furniture** (New Delhi & Gurugram) — *"Designing your dream spaces"*.

## Status
- **Current Phase:** Phase 3 — Repository Skeleton, Docker Compose, Alembic Baseline & CI Workflows.
- **Docs:** [PRD](docs/PRD.md) · [Architecture](docs/ARCHITECTURE.md) · [API](docs/API.md) · [Design System](docs/DESIGN_SYSTEM.md) · [Motion](docs/MOTION.md) · [Screen Inventory](docs/SCREEN_INVENTORY.md) · [Roadmap](docs/ROADMAP.md)
- **Master Agent Rules:** [`AGENTS.md`](AGENTS.md)

## Windows CMD Quickstart (Anaconda `casaoro` env + Docker Desktop)

1. Ensure the `casaoro` Python 3.11 conda env exists and Docker Desktop is running:
   ```cmd
   conda create -n casaoro python=3.11 -y
   ```
2. Bootstrap dependencies, PostgreSQL, and Alembic baseline:
   ```cmd
   scripts\setup.bat
   ```
3. Start PostgreSQL + FastAPI backend containers:
   ```cmd
   scripts\run.bat
   ```
4. Run backend quality gates (`ruff`, `mypy`, `pytest`):
   ```cmd
   scripts\test.bat
   ```

## Android Studio Setup
Open `android/` in Android Studio (JDK 17, Android SDK `compileSdk = 36`, `minSdk = 24`).
For FCM push notifications, follow [`infra/fcm_setup.md`](infra/fcm_setup.md).
