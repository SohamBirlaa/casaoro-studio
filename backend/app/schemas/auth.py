"""Pydantic v2 schemas for authentication and token rotation."""

import uuid

from pydantic import BaseModel, ConfigDict, Field, field_validator

from app.schemas.user import UserProfile


class RegisterRequest(BaseModel):
    """Customer self-registration payload (role is always assigned server-side)."""

    model_config = ConfigDict(extra="ignore")

    email: str = Field(min_length=5, max_length=255)
    password: str = Field(min_length=8, max_length=128)
    full_name: str = Field(min_length=2, max_length=120)
    phone: str | None = Field(default=None, max_length=32)

    @field_validator("email")
    @classmethod
    def normalize_email(cls, value: str) -> str:
        """Trim and lowercase email; enforce basic email structure."""
        cleaned = value.strip().lower()
        if "@" not in cleaned or "." not in cleaned.split("@")[-1]:
            raise ValueError("Invalid email address")
        return cleaned


class LoginRequest(BaseModel):
    """Email + password login payload."""

    email: str = Field(min_length=5, max_length=255)
    password: str = Field(min_length=1, max_length=128)

    @field_validator("email")
    @classmethod
    def normalize_email(cls, value: str) -> str:
        """Trim and lowercase email."""
        return value.strip().lower()


class RefreshRequest(BaseModel):
    """Refresh token rotation payload."""

    refresh_token: str = Field(min_length=16, max_length=2048)


class LogoutRequest(BaseModel):
    """Logout payload revoking the refresh token family."""

    refresh_token: str = Field(min_length=16, max_length=2048)


class TokenResponse(BaseModel):
    """Issued JWT pair and authenticated user profile."""

    access_token: str
    refresh_token: str
    token_type: str = "bearer"  # noqa: S105
    expires_in_seconds: int
    user: UserProfile


class LogoutResponse(BaseModel):
    """Logout confirmation."""

    revoked_family_id: uuid.UUID
    message: str = "Signed out successfully"
