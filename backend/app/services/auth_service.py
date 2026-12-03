"""Authentication service handling registration, login, rotation, and logout."""

import uuid
from datetime import UTC, datetime

from fastapi import status
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import Settings
from app.core.errors import AppError
from app.core.security import (
    create_access_token,
    create_refresh_token,
    decode_token,
    hash_password,
    hash_token,
    verify_password,
)
from app.models.user import User, UserRole
from app.repositories.user_repo import UserRepository
from app.schemas.auth import (
    LoginRequest,
    LogoutRequest,
    LogoutResponse,
    RefreshRequest,
    RegisterRequest,
    TokenResponse,
)
from app.schemas.user import UserProfile


class AuthService:
    """Business logic for JWT authentication and refresh token rotation."""

    def __init__(self, session: AsyncSession, settings: Settings) -> None:
        self.session = session
        self.settings = settings
        self.repo = UserRepository(session)

    async def _issue_token_pair(self, user: User, family_id: uuid.UUID) -> TokenResponse:
        role = UserRole(user.role)
        access_token, _ = create_access_token(user.id, role, self.settings)
        refresh_token, refresh_exp = create_refresh_token(user.id, family_id, self.settings)
        await self.repo.create_refresh_token(
            user_id=user.id,
            token_hash=hash_token(refresh_token),
            family_id=family_id,
            expires_at=refresh_exp,
        )
        return TokenResponse(
            access_token=access_token,
            refresh_token=refresh_token,
            expires_in_seconds=self.settings.access_token_expire_minutes * 60,
            user=UserProfile.model_validate(user),
        )

    async def register(self, payload: RegisterRequest) -> TokenResponse:
        """Register a new customer account and issue initial token pair."""
        existing = await self.repo.get_by_email(payload.email)
        if existing is not None:
            raise AppError(
                code="EMAIL_ALREADY_REGISTERED",
                message="An account with this email already exists",
                status_code=status.HTTP_409_CONFLICT,
            )

        user = await self.repo.create_user(
            email=payload.email,
            password_hash=hash_password(payload.password),
            full_name=payload.full_name.strip(),
            phone=payload.phone.strip() if payload.phone else None,
            role=UserRole.CUSTOMER,
        )
        tokens = await self._issue_token_pair(user, uuid.uuid4())
        await self.session.commit()
        return tokens

    async def login(self, payload: LoginRequest) -> TokenResponse:
        """Authenticate email + password and issue a fresh token family."""
        user = await self.repo.get_by_email(payload.email)
        if user is None or not verify_password(payload.password, user.password_hash):
            raise AppError(
                code="INVALID_CREDENTIALS",
                message="Invalid email or password",
                status_code=status.HTTP_401_UNAUTHORIZED,
            )
        if not user.is_active:
            raise AppError(
                code="ACCOUNT_DISABLED",
                message="This account has been deactivated",
                status_code=status.HTTP_403_FORBIDDEN,
            )

        tokens = await self._issue_token_pair(user, uuid.uuid4())
        await self.session.commit()
        return tokens

    async def refresh(self, payload: RefreshRequest) -> TokenResponse:
        """Rotate refresh token; revoke entire token family if reuse is detected."""
        claims = decode_token(
            payload.refresh_token, settings=self.settings, expected_type="refresh"
        )
        if claims.family_id is None:
            raise AppError(
                code="INVALID_TOKEN",
                message="Missing token family claim",
                status_code=status.HTTP_401_UNAUTHORIZED,
            )

        token_hash = hash_token(payload.refresh_token)
        stored = await self.repo.get_refresh_token_by_hash(token_hash)
        if stored is None:
            raise AppError(
                code="INVALID_REFRESH_TOKEN",
                message="Refresh token not recognized",
                status_code=status.HTTP_401_UNAUTHORIZED,
            )

        if stored.revoked:
            await self.repo.revoke_family(stored.family_id)
            await self.session.commit()
            raise AppError(
                code="REFRESH_TOKEN_REUSED",
                message="Refresh token already used; please sign in again",
                status_code=status.HTTP_401_UNAUTHORIZED,
            )

        now = datetime.now(UTC)
        exp = (
            stored.expires_at
            if stored.expires_at.tzinfo is not None
            else stored.expires_at.replace(tzinfo=UTC)
        )
        if exp <= now:
            await self.repo.revoke_token(stored)
            await self.session.commit()
            raise AppError(
                code="TOKEN_EXPIRED",
                message="Refresh token has expired",
                status_code=status.HTTP_401_UNAUTHORIZED,
            )

        user = await self.repo.get_by_id(stored.user_id)
        if user is None or not user.is_active:
            raise AppError(
                code="UNAUTHORIZED",
                message="Account unavailable or inactive",
                status_code=status.HTTP_401_UNAUTHORIZED,
            )

        await self.repo.revoke_token(stored)
        tokens = await self._issue_token_pair(user, stored.family_id)
        await self.session.commit()
        return tokens

    async def logout(self, user: User, payload: LogoutRequest) -> LogoutResponse:
        """Revoke the user's refresh token family."""
        claims = decode_token(
            payload.refresh_token, settings=self.settings, expected_type="refresh"
        )
        if claims.sub != user.id or claims.family_id is None:
            raise AppError(
                code="FORBIDDEN",
                message="Refresh token does not belong to authenticated user",
                status_code=status.HTTP_403_FORBIDDEN,
            )
        await self.repo.revoke_family(claims.family_id)
        await self.session.commit()
        return LogoutResponse(revoked_family_id=claims.family_id)
