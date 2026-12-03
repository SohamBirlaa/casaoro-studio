"""User profile and FCM device token service."""

from sqlalchemy.ext.asyncio import AsyncSession

from app.models.user import User
from app.repositories.user_repo import UserRepository
from app.schemas.user import (
    DeviceTokenRequest,
    DeviceTokenResponse,
    UpdateMeRequest,
    UserProfile,
)


class UserService:
    """Service layer for self-service user profile and device token updates."""

    def __init__(self, session: AsyncSession) -> None:
        self.session = session
        self.repo = UserRepository(session)

    async def update_profile(self, user: User, payload: UpdateMeRequest) -> UserProfile:
        """Update permitted self-profile fields (full_name, phone)."""
        if payload.full_name is not None:
            user.full_name = payload.full_name.strip()
        if payload.phone is not None:
            user.phone = payload.phone.strip() or None
        await self.session.commit()
        await self.session.refresh(user)
        return UserProfile.model_validate(user)

    async def register_device_token(
        self, user: User, payload: DeviceTokenRequest
    ) -> DeviceTokenResponse:
        """Upsert the user's Android FCM token."""
        await self.repo.upsert_device_token(
            user_id=user.id,
            fcm_token=payload.fcm_token,
            platform=payload.platform,
        )
        await self.session.commit()
        return DeviceTokenResponse(registered=True, platform=payload.platform)

    async def unregister_device_token(
        self, user: User, payload: DeviceTokenRequest
    ) -> DeviceTokenResponse:
        """Delete the user's Android FCM token on sign-out."""
        await self.repo.delete_device_token(user_id=user.id, fcm_token=payload.fcm_token)
        await self.session.commit()
        return DeviceTokenResponse(registered=False, platform=payload.platform)
