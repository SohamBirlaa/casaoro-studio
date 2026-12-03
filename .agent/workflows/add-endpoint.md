# Workflow: Add Backend Endpoint (`/add-endpoint`)

1. Check `docs/API.md` and `docs/ARCHITECTURE.md` for route naming, versioning (`/api/v1/...`), and error envelope format.
2. Pull current FastAPI / SQLAlchemy 2.x / Pydantic v2 docs via Context7 MCP.
3. Define request/response Pydantic v2 schemas in `backend/app/schemas/`.
4. Implement repository queries in `backend/app/repositories/` and business logic in `backend/app/services/`.
5. Wire router in `backend/app/api/v1/` with `require_role(...)` and object-level ownership checks.
6. Add unit + integration tests (including negative auth/RBAC/IDOR cases) in `backend/tests/`.
7. Verify `ruff check`, `mypy`, and `pytest` pass, then update `docs/API.md` and refresh `docs/graph/`.
