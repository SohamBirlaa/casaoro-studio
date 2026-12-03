"""Password hashing (Argon2id) and JWT token helpers."""

import hashlib
import uuid
from dataclasses import dataclass
from datetime import UTC, datetime, timedelta

import jwt
from fastapi import status
from pwdlib import PasswordHash

from app.core.config import Settings
from app.core.errors import AppError
from app.models.user import UserRole

_password_hash = PasswordHash.recommended()


@dataclass(frozen=True)
class TokenPayload:
    """Verified JWT claims extracted from access or refresh token."""

    sub: uuid.UUID
    token_type: str
    jti: uuid.UUID
    role: UserRole | None = None
    family_id: uuid.UUID | None = None
    expires_at: datetime | None = None


def hash_password(plain_password: str) -> str:
    """Hash a plaintext password with Argon2id."""
    return _password_hash.hash(plain_password)


def verify_password(plain_password: str, hashed_password: str) -> bool:
    """Verify a plaintext password against a stored Argon2id hash."""
    return _password_hash.verify(plain_password, hashed_password)


def hash_token(raw_token: str) -> str:
    """Return SHA-256 hex digest of a refresh token for database storage."""
    return hashlib.sha256(raw_token.encode("utf-8")).hexdigest()


def _require_jwt_secret(settings: Settings) -> str:
    if len(settings.jwt_secret) < 32:
        raise AppError(
            code="AUTH_CONFIG_ERROR",
            message="Server JWT configuration is invalid",
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
        )
    return settings.jwt_secret


def create_access_token(
    user_id: uuid.UUID, role: UserRole, settings: Settings
) -> tuple[str, datetime]:
    """Sign a short-lived JWT access token."""
    secret = _require_jwt_secret(settings)
    now = datetime.now(UTC)
    exp = now + timedelta(minutes=settings.access_token_expire_minutes)
    payload = {
        "sub": str(user_id),
        "role": role.value,
        "type": "access",
        "jti": str(uuid.uuid4()),
        "iat": now,
        "exp": exp,
    }
    token = jwt.encode(payload, secret, algorithm=settings.jwt_algorithm)
    return token, exp


def create_refresh_token(
    user_id: uuid.UUID, family_id: uuid.UUID, settings: Settings
) -> tuple[str, datetime]:
    """Sign a 7-day rotating JWT refresh token bound to a token family."""
    secret = _require_jwt_secret(settings)
    now = datetime.now(UTC)
    exp = now + timedelta(days=settings.refresh_token_expire_days)
    payload = {
        "sub": str(user_id),
        "fid": str(family_id),
        "type": "refresh",
        "jti": str(uuid.uuid4()),
        "iat": now,
        "exp": exp,
    }
    token = jwt.encode(payload, secret, algorithm=settings.jwt_algorithm)
    return token, exp


def decode_token(token: str, settings: Settings, expected_type: str) -> TokenPayload:
    """Decode and validate a JWT access or refresh token."""
    secret = _require_jwt_secret(settings)
    try:
        raw = jwt.decode(token, secret, algorithms=[settings.jwt_algorithm])
    except jwt.ExpiredSignatureError as exc:
        raise AppError(
            code="TOKEN_EXPIRED",
            message="Token has expired",
            status_code=status.HTTP_401_UNAUTHORIZED,
        ) from exc
    except jwt.InvalidTokenError as exc:
        raise AppError(
            code="INVALID_TOKEN",
            message="Could not validate credentials",
            status_code=status.HTTP_401_UNAUTHORIZED,
        ) from exc

    token_type = raw.get("type")
    if token_type != expected_type:
        raise AppError(
            code="INVALID_TOKEN",
            message="Unexpected token type",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )

    try:
        sub = uuid.UUID(str(raw["sub"]))
        jti = uuid.UUID(str(raw["jti"]))
        role = UserRole(raw["role"]) if "role" in raw else None
        family_id = uuid.UUID(str(raw["fid"])) if "fid" in raw else None
        exp_ts = raw.get("exp")
        expires_at = datetime.fromtimestamp(float(exp_ts), tz=UTC) if exp_ts is not None else None
    except (KeyError, ValueError, TypeError) as exc:
        raise AppError(
            code="INVALID_TOKEN",
            message="Malformed token claims",
            status_code=status.HTTP_401_UNAUTHORIZED,
        ) from exc

    return TokenPayload(
        sub=sub,
        token_type=token_type,
        jti=jti,
        role=role,
        family_id=family_id,
        expires_at=expires_at,
    )
