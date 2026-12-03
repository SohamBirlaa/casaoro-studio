"""Catalog browsing and filtering service."""

import uuid

from fastapi import status
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.errors import AppError
from app.models.catalog import CatalogItem
from app.repositories.catalog_repo import CatalogRepository
from app.schemas.catalog import (
    CatalogItemListResponse,
    CatalogItemOut,
    CategoryOut,
    ItemFinishOut,
)


def _to_item_out(item: CatalogItem) -> CatalogItemOut:
    return CatalogItemOut(
        id=item.id,
        category_id=item.category_id,
        category_slug=item.category.slug,
        category_name=item.category.name,
        parent_group=item.category.parent_group,
        sku=item.sku,
        name=item.name,
        description=item.description,
        style_tags=[t.strip() for t in item.style_tags.split(",") if t.strip()],
        width_cm=item.width_cm,
        depth_cm=item.depth_cm,
        height_cm=item.height_cm,
        material_summary=item.material_summary,
        price_min_inr=item.price_min_inr,
        price_max_inr=item.price_max_inr,
        top_view_asset=item.top_view_asset,
        model_glb_url=item.model_glb_url,
        is_active=item.is_active,
        finishes=[ItemFinishOut.model_validate(f) for f in item.finishes],
    )


class CatalogService:
    """Business logic for CasaOro categories and modular catalog browsing."""

    def __init__(self, session: AsyncSession) -> None:
        self.repo = CatalogRepository(session)

    async def list_categories(self) -> list[CategoryOut]:
        """Return all verified categories ordered by sort_order."""
        categories = await self.repo.list_categories()
        return [CategoryOut.model_validate(c) for c in categories]

    async def list_items(
        self,
        *,
        category: str | None = None,
        group: str | None = None,
        q: str | None = None,
        style: str | None = None,
        limit: int = 20,
        offset: int = 0,
    ) -> CatalogItemListResponse:
        """Return paginated catalog items matching optional filters."""
        items, total = await self.repo.list_items(
            category_slug=category,
            parent_group=group,
            query=q,
            style=style,
            limit=limit,
            offset=offset,
        )
        return CatalogItemListResponse(
            items=[_to_item_out(item) for item in items],
            total=total,
            limit=limit,
            offset=offset,
        )

    async def get_item(self, item_id: uuid.UUID) -> CatalogItemOut:
        """Fetch a single catalog item or raise 404."""
        item = await self.repo.get_item_by_id(item_id)
        if item is None:
            raise AppError(
                code="CATALOG_ITEM_NOT_FOUND",
                message="Catalog item not found",
                status_code=status.HTTP_404_NOT_FOUND,
            )
        return _to_item_out(item)
