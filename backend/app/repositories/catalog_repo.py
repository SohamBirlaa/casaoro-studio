"""Async repository for CasaOro catalog categories, items, and finishes."""

import uuid

from sqlalchemy import func, or_, select
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy.orm import selectinload

from app.models.catalog import CatalogItem, Category


class CatalogRepository:
    """Data-access layer for categories and modular catalog items."""

    def __init__(self, session: AsyncSession) -> None:
        self.session = session

    async def list_categories(self) -> list[Category]:
        """Return all verified CasaOro categories sorted for display."""
        result = await self.session.execute(select(Category).order_by(Category.sort_order.asc()))
        return list(result.scalars().all())

    async def list_items(
        self,
        *,
        category_slug: str | None = None,
        parent_group: str | None = None,
        query: str | None = None,
        style: str | None = None,
        limit: int = 20,
        offset: int = 0,
    ) -> tuple[list[CatalogItem], int]:
        """Return paginated active catalog items and total count matching filters."""
        stmt = (
            select(CatalogItem)
            .join(CatalogItem.category)
            .options(selectinload(CatalogItem.category), selectinload(CatalogItem.finishes))
            .where(CatalogItem.is_active.is_(True))
        )
        count_stmt = (
            select(func.count(CatalogItem.id))
            .join(CatalogItem.category)
            .where(CatalogItem.is_active.is_(True))
        )

        if category_slug:
            stmt = stmt.where(Category.slug == category_slug.strip().lower())
            count_stmt = count_stmt.where(Category.slug == category_slug.strip().lower())

        if parent_group:
            stmt = stmt.where(func.lower(Category.parent_group) == parent_group.strip().lower())
            count_stmt = count_stmt.where(
                func.lower(Category.parent_group) == parent_group.strip().lower()
            )

        if query:
            pattern = f"%{query.strip()}%"
            filter_expr = or_(
                CatalogItem.name.ilike(pattern),
                CatalogItem.description.ilike(pattern),
                CatalogItem.material_summary.ilike(pattern),
                Category.name.ilike(pattern),
            )
            stmt = stmt.where(filter_expr)
            count_stmt = count_stmt.where(filter_expr)

        if style:
            style_pattern = f"%{style.strip()}%"
            stmt = stmt.where(CatalogItem.style_tags.ilike(style_pattern))
            count_stmt = count_stmt.where(CatalogItem.style_tags.ilike(style_pattern))

        total = int((await self.session.execute(count_stmt)).scalar_one())
        items_result = await self.session.execute(
            stmt.order_by(Category.sort_order.asc(), CatalogItem.name.asc())
            .limit(limit)
            .offset(offset)
        )
        return list(items_result.scalars().unique().all()), total

    async def get_item_by_id(self, item_id: uuid.UUID) -> CatalogItem | None:
        """Fetch a single active catalog item with category and finishes."""
        result = await self.session.execute(
            select(CatalogItem)
            .options(selectinload(CatalogItem.category), selectinload(CatalogItem.finishes))
            .where(CatalogItem.id == item_id, CatalogItem.is_active.is_(True))
        )
        return result.scalar_one_or_none()
