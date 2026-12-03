"""Async SQLAlchemy 2.x engine, session factory, and declarative base."""

from collections.abc import AsyncIterator
from datetime import datetime

from sqlalchemy import TIMESTAMP, text
from sqlalchemy.ext.asyncio import (
    AsyncEngine,
    AsyncSession,
    async_sessionmaker,
    create_async_engine,
)
from sqlalchemy.orm import DeclarativeBase

from app.core.config import get_settings


class Base(DeclarativeBase):
    """Declarative base for all CasaOro SQLAlchemy ORM models."""

    type_annotation_map = {
        datetime: TIMESTAMP(timezone=True),
    }


def create_engine() -> AsyncEngine:
    """Create configured SQLAlchemy AsyncEngine."""
    settings = get_settings()
    return create_async_engine(
        settings.database_url,
        pool_pre_ping=True,
        echo=settings.debug,
    )


engine: AsyncEngine = create_engine()
AsyncSessionLocal: async_sessionmaker[AsyncSession] = async_sessionmaker(
    bind=engine,
    expire_on_commit=False,
    autoflush=False,
)


async def get_db() -> AsyncIterator[AsyncSession]:
    """Yield an async database session per request."""
    async with AsyncSessionLocal() as session:
        yield session


async def check_database_ready(session: AsyncSession) -> bool:
    """Verify PostgreSQL connectivity via a lightweight SELECT 1 query."""
    result = await session.execute(text("SELECT 1"))
    return result.scalar_one() == 1
