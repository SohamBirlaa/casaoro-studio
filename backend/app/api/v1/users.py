"""User self-service v1 router (/api/v1/users)."""

from typing import Annotated

from fastapi import APIRouter, Depends
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.db import get_db
from app.core.deps import require_role
from app.models.user import User, UserRole
from app.schemas.user import (
    DeviceTokenRequest,
    DeviceTokenResponse,
    UpdateMeRequest,
    UserProfile,
)
from app.services.user_service import UserService

router = APIRouter(prefix="/api/v1/users", tags=["users"])

_ANY_ROLE = require_role(UserRole.CUSTOMER, UserRole.DESIGNER, UserRole.ADMIN)


@router.get("/me", response_model=UserProfile)
async def get_me(current_user: Annotated[User, Depends(_ANY_ROLE)]) -> UserProfile:
    """Return the authenticated user's profile and role."""
    return UserProfile.model_validate(current_user)


@router.patch("/me", response_model=UserProfile)
async def update_me(
    payload: UpdateMeRequest,
    current_user: Annotated[User, Depends(_ANY_ROLE)],
    db: Annotated[AsyncSession, Depends(get_db)],
) -> UserProfile:
    """Update full_name or phone for the authenticated user."""
    return await UserService(db).update_profile(current_user, payload)


@router.post("/me/device-token", response_model=DeviceTokenResponse)
async def register_device_token(
    payload: DeviceTokenRequest,
    current_user: Annotated[User, Depends(_ANY_ROLE)],
    db: Annotated[AsyncSession, Depends(get_db)],
) -> DeviceTokenResponse:
    """Register or refresh an Android FCM push token for the authenticated user."""
    return await UserService(db).register_device_token(current_user, payload)


@router.delete("/me/device-token", response_model=DeviceTokenResponse)
async def delete_device_token(
    payload: DeviceTokenRequest,
    current_user: Annotated[User, Depends(_ANY_ROLE)],
    db: Annotated[AsyncSession, Depends(get_db)],
) -> DeviceTokenResponse:
    """Unregister an FCM push token on sign-out."""
    return await UserService(db).unregister_device_token(current_user, payload)
