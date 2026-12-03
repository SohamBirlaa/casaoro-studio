# Rule: Git & Phase Discipline

1. **Conventional Commits:** Use `feat:`, `fix:`, `docs:`, `chore:`, `test:`, `refactor:`, `ci:` with concise imperative subjects (one logical change per commit).
2. **Docs Before Code:** Do not write application code (`backend/app/`, `android/app/`) until Phase 1 (`PRD.md`, `ARCHITECTURE.md`, `API.md`, `ROADMAP.md`, `adr/`) is approved.
3. **Phase Gate:** At the end of each phase, run tests + linters, refresh Graphify (`docs/graph/`), update docs, commit, output the Phase Report, and stop for explicit approval.
4. **Context7 First:** Always look up current library APIs via Context7 MCP before implementing code with Jetpack Compose, Material 3, Hilt, Retrofit/Ktor, Room, DataStore, SceneView, Lottie-Compose, FCM, FastAPI, SQLAlchemy 2.x, Alembic, Pydantic v2, or `groq`.
