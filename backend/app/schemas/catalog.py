"""Pydantic v2 schemas for CasaOro product & interior service catalog."""

import uuid

from pydantic import BaseModel, ConfigDict


class CategoryOut(BaseModel):
    """Catalog category response."""

    model_config = ConfigDict(from_attributes=True)

    id: uuid.UUID
    slug: str
    name: str
    parent_group: str
    sort_order: int


class ItemFinishOut(BaseModel):
    """Selectable material/color finish response."""

    model_config = ConfigDict(from_attributes=True)

    id: uuid.UUID
    name: str
    swatch_hex: str
    material_tag: str
    price_delta_inr: int
    is_default: bool


class CatalogItemOut(BaseModel):
    """Catalog item response with category summary and available finishes."""

    model_config = ConfigDict(from_attributes=True)

    id: uuid.UUID
    category_id: uuid.UUID
    category_slug: str
    category_name: str
    parent_group: str
    sku: str
    name: str
    description: str
    style_tags: list[str]
    width_cm: int
    depth_cm: int
    height_cm: int
    material_summary: str
    price_min_inr: int
    price_max_inr: int
    top_view_asset: str
    model_glb_url: str
    is_active: bool
    finishes: list[ItemFinishOut]


class CatalogItemListResponse(BaseModel):
    """Paginated catalog items envelope."""

    items: list[CatalogItemOut]
    total: int
    limit: int
    offset: int
