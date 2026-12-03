"""Reusable authentication and RBAC FastAPI dependencies."""

from collections.abc import Awaitable, Callable
from typing import Annotated

from fastapi import Depends, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import Settings, get_settings
from app.core.db import get_db
from app.core.errors import AppError
from app.core.security import decode_token
from app.models.user import User, UserRole
from app.repositories.user_repo import UserRepository

bearer_scheme = HTTPBearer(auto_error=False)


async def get_current_user(
    credentials: Annotated[HTTPAuthorizationCredentials | None, Depends(bearer_scheme)],
    db: Annotated[AsyncSession, Depends(get_db)],
    settings: Annotated[Settings, Depends(get_settings)],
) -> User:
    """Extract and verify the current active user from the Bearer JWT."""
    if credentials is None or credentials.scheme.lower() != "bearer":
        raise AppError(
            code="UNAUTHORIZED",
            message="Missing or invalid Authorization header",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )

    payload = decode_token(credentials.credentials, settings=settings, expected_type="access")
    repo = UserRepository(db)
    user = await repo.get_by_id(payload.sub)
    if user is None or not user.is_active:
        raise AppError(
            code="UNAUTHORIZED",
            message="Account unavailable or inactive",
            status_code=status.HTTP_401_UNAUTHORIZED,
        )
    return user


def require_role(*allowed_roles: UserRole) -> Callable[[User], Awaitable[User]]:
    """Return a single reusable RBAC dependency enforcing user roles."""
    allowed_values = {role.value for role in allowed_roles}

    async def _role_guard(
        current_user: Annotated[User, Depends(get_current_user)],
    ) -> User:
        if current_user.role not in allowed_values:
            raise AppError(
                code="FORBIDDEN",
                message="You do not have permission to access this resource",
                status_code=status.HTTP_403_FORBIDDEN,
            )
        return current_user

    return _role_guard
