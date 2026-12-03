"""Unit tests for Argon2id password hashing, JWT validation, rate limiting, and RBAC."""

import uuid
from datetime import UTC, datetime, timedelta
from typing import Annotated

import jwt
import pytest
from fastapi import Depends, FastAPI
from httpx import ASGITransport, AsyncClient

from app.core.config import Settings
from app.core.deps import get_current_user, require_role
from app.core.errors import AppError, register_exception_handlers
from app.core.rate_limit import InMemoryRateLimiter
from app.core.security import (
    create_access_token,
    create_refresh_token,
    decode_token,
    hash_password,
    hash_token,
    verify_password,
)
from app.models.user import User, UserRole


def _settings() -> Settings:
    return Settings(jwt_secret="unit-test-jwt-secret-key-at-least-32-chars")


def test_argon2id_hash_and_verify() -> None:
    hashed = hash_password("CasaOro#2026")
    assert hashed != "CasaOro#2026"
    assert verify_password("CasaOro#2026", hashed) is True
    assert verify_password("wrong-pass", hashed) is False


def test_access_and_refresh_jwt_roundtrip() -> None:
    settings = _settings()
    uid = uuid.uuid4()
    fid = uuid.uuid4()

    access, _ = create_access_token(uid, UserRole.DESIGNER, settings)
    claims = decode_token(access, settings, expected_type="access")
    assert claims.sub == uid
    assert claims.role == UserRole.DESIGNER

    refresh, _ = create_refresh_token(uid, fid, settings)
    rclaims = decode_token(refresh, settings, expected_type="refresh")
    assert rclaims.sub == uid
    assert rclaims.family_id == fid
    assert len(hash_token(refresh)) == 64

    with pytest.raises(AppError) as exc:
        decode_token(access, settings, expected_type="refresh")
    assert exc.value.status_code == 401


def test_expired_jwt_rejected() -> None:
    settings = _settings()
    expired = jwt.encode(
        {
            "sub": str(uuid.uuid4()),
            "role": "customer",
            "type": "access",
            "jti": str(uuid.uuid4()),
            "exp": datetime.now(UTC) - timedelta(minutes=1),
        },
        settings.jwt_secret,
        algorithm="HS256",
    )
    with pytest.raises(AppError) as exc:
        decode_token(expired, settings, expected_type="access")
    assert exc.value.code == "TOKEN_EXPIRED"
    assert exc.value.status_code == 401


def test_rate_limiter_blocks_over_threshold() -> None:
    limiter = InMemoryRateLimiter()
    limiter.check("login:1.2.3.4", max_requests=2, window_seconds=60)
    limiter.check("login:1.2.3.4", max_requests=2, window_seconds=60)
    with pytest.raises(AppError) as exc:
        limiter.check("login:1.2.3.4", max_requests=2, window_seconds=60)
    assert exc.value.status_code == 429


@pytest.mark.asyncio
async def test_require_role_enforces_rbac() -> None:
    app = FastAPI()
    register_exception_handlers(app)

    @app.get("/admin-only")
    async def admin_only(
        user: Annotated[User, Depends(require_role(UserRole.ADMIN))],
    ) -> dict[str, str]:
        return {"role": user.role}

    @app.get("/staff-only")
    async def staff_only(
        user: Annotated[User, Depends(require_role(UserRole.DESIGNER, UserRole.ADMIN))],
    ) -> dict[str, str]:
        return {"role": user.role}

    current_role = {"role": UserRole.CUSTOMER.value}

    async def fake_user() -> User:
        return User(
            id=uuid.uuid4(),
            email="test@casaoro.demo",
            password_hash="x",
            full_name="Test",
            role=current_role["role"],
            is_active=True,
        )

    app.dependency_overrides[get_current_user] = fake_user

    async with AsyncClient(transport=ASGITransport(app=app), base_url="http://test") as client:
        assert (await client.get("/admin-only")).status_code == 403
        assert (await client.get("/staff-only")).status_code == 403

        current_role["role"] = UserRole.DESIGNER.value
        assert (await client.get("/admin-only")).status_code == 403
        assert (await client.get("/staff-only")).status_code == 200

        current_role["role"] = UserRole.ADMIN.value
        assert (await client.get("/admin-only")).status_code == 200
