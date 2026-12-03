# Workflow: New Feature (`/new-feature`)

1. Verify the feature is in scope in `docs/PRD.md` and matches `docs/CLIENT_CONTEXT.md`.
2. Query `docs/graph/` for affected backend services, repositories, Android screens, and schemas.
3. Pull current library docs via Context7 MCP before writing new framework/SDK code.
4. Implement backend changes first (Alembic migration if needed → model → schema → repository → service → API router + tests).
5. Implement Android changes (domain model/use case → repository → ViewModel → Compose UI with Loading/Empty/Error/Offline states + tests).
6. Run `scripts\test.bat` (or `ruff`, `mypy`, `pytest`, `ktlint`, `detekt`, `./gradlew test`).
7. Refresh Graphify into `docs/graph/` and update `docs/API.md` / `docs/ARCHITECTURE.md` if contracts changed.
