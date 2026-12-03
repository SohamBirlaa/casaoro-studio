# Workflow: Release Readiness Check (`/release-check`)

1. **Backend Quality:** Run `ruff check`, `ruff format --check`, `mypy`, and `pytest` (confirm `>= 80%` coverage on `services/` and `agents/`, plus 20+ agent evals passing).
2. **Database:** Verify Alembic `upgrade head` and `downgrade -1` cleanly on PostgreSQL.
3. **Android Quality:** Run `ktlintCheck`, `detekt`, unit tests, Compose UI tests, and `./gradlew assembleRelease` (R8 enabled).
4. **Security Audit:** Confirm `.env` is untracked, `.env.example` is current, no secrets or tokens in logs/git history, CORS locked, and rate limits active on `/auth` and `/chat`.
5. **Performance & Accessibility:** Verify cold start `< 2.5s`, 3D scene `>= 30 fps`, chat first token `< 2s`, and TalkBack / contrast checks.
6. **Docs & Graph:** Refresh `docs/graph/` with Graphify and confirm `README.md` + CI workflows are green.
