"""Unit tests for health endpoints and standard error/request-ID handling."""

from collections.abc import AsyncIterator
from unittest.mock import AsyncMock

import pytest
from httpx import ASGITransport, AsyncClient
from sqlalchemy.exc import SQLAlchemyError
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.db import get_db
from app.main import create_app


@pytest.mark.asyncio
async def test_health_ok_returns_request_id() -> None:
    app = create_app()
    async with AsyncClient(transport=ASGITransport(app=app), base_url="http://test") as client:
        resp = await client.get("/health")
    assert resp.status_code == 200
    assert resp.json() == {"status": "ok"}
    assert resp.headers["X-Request-ID"].startswith("req_")


@pytest.mark.asyncio
async def test_health_ready_ok_when_db_responds() -> None:
    app = create_app()
    mock_session = AsyncMock(spec=AsyncSession)
    mock_result = AsyncMock()
    mock_result.scalar_one = lambda: 1
    mock_session.execute.return_value = mock_result

    async def override_get_db() -> AsyncIterator[AsyncSession]:
        yield mock_session

    app.dependency_overrides[get_db] = override_get_db
    async with AsyncClient(transport=ASGITransport(app=app), base_url="http://test") as client:
        resp = await client.get("/health/ready")
    assert resp.status_code == 200
    assert resp.json() == {"status": "ready"}


@pytest.mark.asyncio
async def test_health_ready_returns_503_when_db_fails() -> None:
    app = create_app()
    mock_session = AsyncMock(spec=AsyncSession)
    mock_session.execute.side_effect = SQLAlchemyError("connection refused")

    async def override_get_db() -> AsyncIterator[AsyncSession]:
        yield mock_session

    app.dependency_overrides[get_db] = override_get_db
    async with AsyncClient(transport=ASGITransport(app=app), base_url="http://test") as client:
        resp = await client.get("/health/ready")
    assert resp.status_code == 503
    assert resp.json() == {"status": "unavailable", "database": "error"}
