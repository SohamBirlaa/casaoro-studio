"""Async repository for User, RefreshToken, and DeviceToken persistence."""

import uuid
from datetime import datetime

from sqlalchemy import delete, select, update
from sqlalchemy.ext.asyncio import AsyncSession

from app.models.user import DeviceToken, RefreshToken, User, UserRole, utc_now


class UserRepository:
    """Data-access layer for user accounts, refresh tokens, and FCM device tokens."""

    def __init__(self, session: AsyncSession) -> None:
        self.session = session

    async def get_by_id(self, user_id: uuid.UUID) -> User | None:
        """Fetch user by UUID."""
        result = await self.session.execute(select(User).where(User.id == user_id))
        return result.scalar_one_or_none()

    async def get_by_email(self, email: str) -> User | None:
        """Fetch user by normalized email."""
        result = await self.session.execute(select(User).where(User.email == email.lower()))
        return result.scalar_one_or_none()

    async def create_user(
        self,
        *,
        email: str,
        password_hash: str,
        full_name: str,
        phone: str | None,
        role: UserRole = UserRole.CUSTOMER,
    ) -> User:
        """Insert a new user record and flush."""
        user = User(
            email=email.lower(),
            password_hash=password_hash,
            full_name=full_name,
            phone=phone,
            role=role.value,
        )
        self.session.add(user)
        await self.session.flush()
        return user

    async def create_refresh_token(
        self,
        *,
        user_id: uuid.UUID,
        token_hash: str,
        family_id: uuid.UUID,
        expires_at: datetime,
    ) -> RefreshToken:
        """Persist a hashed refresh token bound to a rotation family."""
        record = RefreshToken(
            user_id=user_id,
            token_hash=token_hash,
            family_id=family_id,
            expires_at=expires_at,
        )
        self.session.add(record)
        await self.session.flush()
        return record

    async def get_refresh_token_by_hash(self, token_hash: str) -> RefreshToken | None:
        """Look up a refresh token by SHA-256 digest."""
        result = await self.session.execute(
            select(RefreshToken).where(RefreshToken.token_hash == token_hash)
        )
        return result.scalar_one_or_none()

    async def revoke_token(self, token: RefreshToken) -> None:
        """Mark a single refresh token revoked."""
        token.revoked = True
        await self.session.flush()

    async def revoke_family(self, family_id: uuid.UUID) -> None:
        """Revoke all refresh tokens in a token family (reuse defense or logout)."""
        await self.session.execute(
            update(RefreshToken).where(RefreshToken.family_id == family_id).values(revoked=True)
        )
        await self.session.flush()

    async def upsert_device_token(
        self, *, user_id: uuid.UUID, fcm_token: str, platform: str = "android"
    ) -> DeviceToken:
        """Register or reassign an FCM token to the authenticated user."""
        result = await self.session.execute(
            select(DeviceToken).where(DeviceToken.fcm_token == fcm_token)
        )
        existing = result.scalar_one_or_none()
        if existing is not None:
            existing.user_id = user_id
            existing.platform = platform
            existing.updated_at = utc_now()
            await self.session.flush()
            return existing

        device_token = DeviceToken(user_id=user_id, fcm_token=fcm_token, platform=platform)
        self.session.add(device_token)
        await self.session.flush()
        return device_token

    async def delete_device_token(self, *, user_id: uuid.UUID, fcm_token: str) -> bool:
        """Delete an FCM token owned by user_id; returns True if deleted."""
        result = await self.session.execute(
            delete(DeviceToken)
            .where(DeviceToken.user_id == user_id, DeviceToken.fcm_token == fcm_token)
            .returning(DeviceToken.id)
        )
        return result.scalar_one_or_none() is not None
