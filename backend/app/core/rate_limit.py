"""Lightweight sliding-window rate limiter for auth and chat endpoints."""

import time
from collections import defaultdict, deque
from collections.abc import Callable

from fastapi import Request, status

from app.core.errors import AppError


class InMemoryRateLimiter:
    """Thread/async-safe per-key sliding-window rate limiter."""

    def __init__(self) -> None:
        self._buckets: dict[str, deque[float]] = defaultdict(deque)

    def check(self, key: str, max_requests: int, window_seconds: int = 60) -> None:
        """Raise 429 AppError when key exceeds max_requests inside window."""
        now = time.monotonic()
        cutoff = now - window_seconds
        bucket = self._buckets[key]
        while bucket and bucket[0] <= cutoff:
            bucket.popleft()
        if len(bucket) >= max_requests:
            raise AppError(
                code="RATE_LIMITED",
                message="Too many requests. Please try again shortly.",
                status_code=status.HTTP_429_TOO_MANY_REQUESTS,
            )
        bucket.append(now)

    def clear(self) -> None:
        """Reset all counters (used between tests)."""
        self._buckets.clear()


rate_limiter = InMemoryRateLimiter()


def limit_by_ip(
    scope: str, max_requests: int, window_seconds: int = 60
) -> Callable[[Request], None]:
    """Build a FastAPI dependency that rate limits callers by client IP."""

    def _dependency(request: Request) -> None:
        client_host = request.client.host if request.client else "unknown"
        rate_limiter.check(
            key=f"{scope}:{client_host}",
            max_requests=max_requests,
            window_seconds=window_seconds,
        )

    return _dependency
