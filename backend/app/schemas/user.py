"""Pydantic v2 schemas for user profile and FCM device token registration."""

import uuid
from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field

from app.models.user import UserRole


class UserProfile(BaseModel):
    """Authenticated user profile representation."""

    model_config = ConfigDict(from_attributes=True)

    id: uuid.UUID
    email: str
    full_name: str
    phone: str | None
    role: UserRole
    is_active: bool
    created_at: datetime


class UpdateMeRequest(BaseModel):
    """Editable profile fields (role cannot be changed by user)."""

    model_config = ConfigDict(extra="forbid")

    full_name: str | None = Field(default=None, min_length=2, max_length=120)
    phone: str | None = Field(default=None, max_length=32)


class DeviceTokenRequest(BaseModel):
    """Register or remove an Android FCM device token."""

    fcm_token: str = Field(min_length=16, max_length=512)
    platform: str = Field(default="android", pattern="^android$")


class DeviceTokenResponse(BaseModel):
    """Confirmation of FCM token registration state."""

    registered: bool
    platform: str = "android"
