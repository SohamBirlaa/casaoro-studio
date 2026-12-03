"""Catalog v1 router (/api/v1/catalog)."""

import uuid
from typing import Annotated

from fastapi import APIRouter, Depends, Query
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.db import get_db
from app.schemas.catalog import CatalogItemListResponse, CatalogItemOut, CategoryOut
from app.services.catalog_service import CatalogService

router = APIRouter(prefix="/api/v1/catalog", tags=["catalog"])


@router.get("/categories", response_model=list[CategoryOut])
async def list_categories(
    db: Annotated[AsyncSession, Depends(get_db)],
) -> list[CategoryOut]:
    """List verified CasaOro Home Furniture, Office, and Interior Services categories."""
    return await CatalogService(db).list_categories()


@router.get("/items", response_model=CatalogItemListResponse)
async def list_items(
    db: Annotated[AsyncSession, Depends(get_db)],
    category: Annotated[str | None, Query(max_length=80)] = None,
    group: Annotated[str | None, Query(max_length=64)] = None,
    q: Annotated[str | None, Query(max_length=120)] = None,
    style: Annotated[str | None, Query(max_length=64)] = None,
    limit: Annotated[int, Query(ge=1, le=100)] = 20,
    offset: Annotated[int, Query(ge=0)] = 0,
) -> CatalogItemListResponse:
    """List paginated active modular furniture & interior service catalog items."""
    return await CatalogService(db).list_items(
        category=category,
        group=group,
        q=q,
        style=style,
        limit=limit,
        offset=offset,
    )


@router.get("/items/{item_id}", response_model=CatalogItemOut)
async def get_item(
    item_id: uuid.UUID,
    db: Annotated[AsyncSession, Depends(get_db)],
) -> CatalogItemOut:
    """Fetch complete specifications and finishes for a single catalog item."""
    return await CatalogService(db).get_item(item_id)
