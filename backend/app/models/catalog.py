"""Category, CatalogItem, and ItemFinish ORM models."""

import uuid
from datetime import datetime

from sqlalchemy import Boolean, ForeignKey, Integer, String, Text, Uuid
from sqlalchemy.orm import Mapped, mapped_column, relationship

from app.core.db import Base
from app.models.user import utc_now


class Category(Base):
    """Verified CasaOro furniture & interior service category."""

    __tablename__ = "categories"

    id: Mapped[uuid.UUID] = mapped_column(Uuid, primary_key=True, default=uuid.uuid4)
    slug: Mapped[str] = mapped_column(String(80), unique=True, index=True, nullable=False)
    name: Mapped[str] = mapped_column(String(120), nullable=False)
    parent_group: Mapped[str] = mapped_column(String(64), index=True, nullable=False)
    sort_order: Mapped[int] = mapped_column(Integer, default=0, nullable=False)

    items: Mapped[list["CatalogItem"]] = relationship(
        back_populates="category", cascade="all, delete-orphan"
    )


class CatalogItem(Base):
    """Modular furniture unit or interior service package."""

    __tablename__ = "catalog_items"

    id: Mapped[uuid.UUID] = mapped_column(Uuid, primary_key=True, default=uuid.uuid4)
    category_id: Mapped[uuid.UUID] = mapped_column(
        Uuid, ForeignKey("categories.id", ondelete="RESTRICT"), index=True, nullable=False
    )
    sku: Mapped[str] = mapped_column(String(64), unique=True, index=True, nullable=False)
    name: Mapped[str] = mapped_column(String(160), nullable=False)
    description: Mapped[str] = mapped_column(Text, nullable=False)
    style_tags: Mapped[str] = mapped_column(String(255), default="modern,warm", nullable=False)
    width_cm: Mapped[int] = mapped_column(Integer, nullable=False)
    depth_cm: Mapped[int] = mapped_column(Integer, nullable=False)
    height_cm: Mapped[int] = mapped_column(Integer, nullable=False)
    material_summary: Mapped[str] = mapped_column(String(255), nullable=False)
    price_min_inr: Mapped[int] = mapped_column(Integer, nullable=False)
    price_max_inr: Mapped[int] = mapped_column(Integer, nullable=False)
    top_view_asset: Mapped[str] = mapped_column(String(255), nullable=False)
    model_glb_url: Mapped[str] = mapped_column(String(255), nullable=False)
    is_active: Mapped[bool] = mapped_column(Boolean, default=True, nullable=False)
    created_at: Mapped[datetime] = mapped_column(default=utc_now, nullable=False)
    updated_at: Mapped[datetime] = mapped_column(default=utc_now, onupdate=utc_now, nullable=False)

    category: Mapped["Category"] = relationship(back_populates="items")
    finishes: Mapped[list["ItemFinish"]] = relationship(
        back_populates="catalog_item", cascade="all, delete-orphan"
    )


class ItemFinish(Base):
    """Selectable wood, laminate, fabric, or stone finish option for an item."""

    __tablename__ = "item_finishes"

    id: Mapped[uuid.UUID] = mapped_column(Uuid, primary_key=True, default=uuid.uuid4)
    catalog_item_id: Mapped[uuid.UUID] = mapped_column(
        Uuid, ForeignKey("catalog_items.id", ondelete="CASCADE"), index=True, nullable=False
    )
    name: Mapped[str] = mapped_column(String(80), nullable=False)
    swatch_hex: Mapped[str] = mapped_column(String(16), nullable=False)
    material_tag: Mapped[str] = mapped_column(String(80), nullable=False)
    price_delta_inr: Mapped[int] = mapped_column(Integer, default=0, nullable=False)
    is_default: Mapped[bool] = mapped_column(Boolean, default=False, nullable=False)

    catalog_item: Mapped["CatalogItem"] = relationship(back_populates="finishes")
