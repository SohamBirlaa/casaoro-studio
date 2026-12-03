"""Authentication v1 router (/api/v1/auth)."""

from typing import Annotated

from fastapi import APIRouter, Depends, status
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import Settings, get_settings
from app.core.db import get_db
from app.core.deps import require_role
from app.core.rate_limit import limit_by_ip
from app.models.user import User, UserRole
from app.schemas.auth import (
    LoginRequest,
    LogoutRequest,
    LogoutResponse,
    RefreshRequest,
    RegisterRequest,
    TokenResponse,
)
from app.services.auth_service import AuthService

router = APIRouter(prefix="/api/v1/auth", tags=["auth"])


@router.post(
    "/register",
    response_model=TokenResponse,
    status_code=status.HTTP_201_CREATED,
    dependencies=[Depends(limit_by_ip("auth_register", max_requests=5))],
)
async def register(
    payload: RegisterRequest,
    db: Annotated[AsyncSession, Depends(get_db)],
    settings: Annotated[Settings, Depends(get_settings)],
) -> TokenResponse:
    """Register a customer account (server always assigns customer role)."""
    return await AuthService(db, settings).register(payload)


@router.post(
    "/login",
    response_model=TokenResponse,
    dependencies=[Depends(limit_by_ip("auth_login", max_requests=10))],
)
async def login(
    payload: LoginRequest,
    db: Annotated[AsyncSession, Depends(get_db)],
    settings: Annotated[Settings, Depends(get_settings)],
) -> TokenResponse:
    """Verify credentials and issue JWT access + rotating refresh tokens."""
    return await AuthService(db, settings).login(payload)


@router.post(
    "/refresh",
    response_model=TokenResponse,
    dependencies=[Depends(limit_by_ip("auth_refresh", max_requests=20))],
)
async def refresh(
    payload: RefreshRequest,
    db: Annotated[AsyncSession, Depends(get_db)],
    settings: Annotated[Settings, Depends(get_settings)],
) -> TokenResponse:
    """Rotate a valid refresh token; revokes family on reuse."""
    return await AuthService(db, settings).refresh(payload)


@router.post("/logout", response_model=LogoutResponse)
async def logout(
    payload: LogoutRequest,
    current_user: Annotated[
        User,
        Depends(require_role(UserRole.CUSTOMER, UserRole.DESIGNER, UserRole.ADMIN)),
    ],
    db: Annotated[AsyncSession, Depends(get_db)],
    settings: Annotated[Settings, Depends(get_settings)],
) -> LogoutResponse:
    """Revoke the authenticated user's refresh token family."""
    return await AuthService(db, settings).logout(current_user, payload)
