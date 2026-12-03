"""Shared pytest fixtures for unit and PostgreSQL integration tests."""

import os
from collections.abc import AsyncIterator

import pytest
from httpx import ASGITransport, AsyncClient
from sqlalchemy.ext.asyncio import AsyncSession, async_sessionmaker, create_async_engine

from app.core.config import Settings, get_settings
from app.core.db import get_db
from app.core.rate_limit import rate_limiter
from app.main import create_app


def get_test_settings() -> Settings:
    """Return deterministic test settings with a >=32-char JWT secret."""
    db_url = os.environ.get(
        "DATABASE_URL",
        "postgresql+asyncpg://casaoro:casaoro_dev_password_change_me@localhost:5432/casaoro_studio",
    )
    return Settings(
        app_env="test",
        database_url=db_url,
        jwt_secret="test-only-jwt-secret-key-at-least-32-chars",
        access_token_expire_minutes=15,
        refresh_token_expire_days=7,
    )


@pytest.fixture(autouse=True)
def reset_rate_limiter() -> None:
    """Clear in-memory rate limiter buckets before each test."""
    rate_limiter.clear()


@pytest.fixture
async def db_session() -> AsyncIterator[AsyncSession]:
    """Provide an async PostgreSQL session wrapped in a rolled-back savepoint/transaction."""
    settings = get_test_settings()
    engine = create_async_engine(settings.database_url)
    session_factory = async_sessionmaker(bind=engine, expire_on_commit=False, autoflush=False)
    async with engine.connect() as conn:
        trans = await conn.begin()
        async with session_factory(bind=conn, join_transaction_mode="create_savepoint") as session:
            yield session
        await trans.rollback()
    await engine.dispose()


@pytest.fixture
async def client(db_session: AsyncSession) -> AsyncIterator[AsyncClient]:
    """Async HTTP client bound to FastAPI app with test DB session and settings."""
    app = create_app()
    test_settings = get_test_settings()

    async def override_get_db() -> AsyncIterator[AsyncSession]:
        yield db_session

    app.dependency_overrides[get_db] = override_get_db
    app.dependency_overrides[get_settings] = lambda: test_settings

    async with AsyncClient(transport=ASGITransport(app=app), base_url="http://test") as ac:
        yield ac
