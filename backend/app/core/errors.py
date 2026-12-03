"""Structured error envelope and FastAPI exception handlers."""

from typing import Any

from fastapi import FastAPI, Request, status
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from pydantic import BaseModel


class ErrorDetail(BaseModel):
    """Field-level validation or domain error item."""

    field: str | None = None
    issue: str


class ErrorBody(BaseModel):
    """Inner error payload matching docs/API.md."""

    code: str
    message: str
    details: list[ErrorDetail] = []
    request_id: str | None = None


class ErrorEnvelope(BaseModel):
    """Standard API error envelope."""

    error: ErrorBody


class AppError(Exception):
    """Base domain exception serialized into ErrorEnvelope."""

    def __init__(
        self,
        code: str,
        message: str,
        status_code: int = status.HTTP_400_BAD_REQUEST,
        details: list[ErrorDetail] | None = None,
    ) -> None:
        super().__init__(message)
        self.code = code
        self.message = message
        self.status_code = status_code
        self.details = details or []


def register_exception_handlers(app: FastAPI) -> None:
    """Attach standardized JSON error handlers to FastAPI app."""

    @app.exception_handler(AppError)
    async def handle_app_error(request: Request, exc: AppError) -> JSONResponse:
        request_id: str | None = getattr(request.state, "request_id", None)
        payload = ErrorEnvelope(
            error=ErrorBody(
                code=exc.code,
                message=exc.message,
                details=exc.details,
                request_id=request_id,
            )
        )
        return JSONResponse(status_code=exc.status_code, content=payload.model_dump())

    @app.exception_handler(RequestValidationError)
    async def handle_validation_error(
        request: Request, exc: RequestValidationError
    ) -> JSONResponse:
        request_id: str | None = getattr(request.state, "request_id", None)
        details: list[ErrorDetail] = []
        for err in exc.errors():
            loc: tuple[Any, ...] = err.get("loc", ())
            field = ".".join(str(part) for part in loc if part != "body") or None
            details.append(ErrorDetail(field=field, issue=str(err.get("msg", "Invalid value"))))
        payload = ErrorEnvelope(
            error=ErrorBody(
                code="VALIDATION_ERROR",
                message="Request validation failed",
                details=details,
                request_id=request_id,
            )
        )
        return JSONResponse(
            status_code=status.HTTP_422_UNPROCESSABLE_CONTENT,
            content=payload.model_dump(),
        )
