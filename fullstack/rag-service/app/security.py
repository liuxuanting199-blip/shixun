import secrets

from fastapi import Header, HTTPException, status

from .config import get_settings


def require_service_token(x_service_token: str | None = Header(default=None)) -> None:
    expected = get_settings().service_token
    if not expected:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail="RAG_SERVICE_TOKEN is not configured",
        )
    if x_service_token is None or not secrets.compare_digest(x_service_token, expected):
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="invalid service token")

