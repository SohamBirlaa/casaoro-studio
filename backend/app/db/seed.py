"""Idempotent database seed script for demo accounts and CasaOro catalog."""

import asyncio
import os
from dataclasses import dataclass

from dotenv import load_dotenv
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.db import AsyncSessionLocal
from app.core.security import hash_password
from app.models.catalog import CatalogItem, Category, ItemFinish
from app.models.user import User, UserRole


@dataclass(frozen=True)
class SeedFinish:
    """Finish definition for a seeded catalog item."""

    name: str
    swatch_hex: str
    material_tag: str
    price_delta_inr: int
    is_default: bool = False


@dataclass(frozen=True)
class SeedCatalogItem:
    """Verified CasaOro modular catalog item definition."""

    category_slug: str
    sku: str
    name: str
    description: str
    style_tags: str
    width_cm: int
    depth_cm: int
    height_cm: int
    material_summary: str
    price_min_inr: int
    price_max_inr: int
    top_view_asset: str
    model_glb_url: str
    finishes: tuple[SeedFinish, ...]


CATEGORIES: tuple[tuple[str, str, str, int], ...] = (
    # Home Furniture
    ("modular-kitchen", "Modular Kitchen", "Home Furniture", 1),
    ("wardrobe", "Wardrobe", "Home Furniture", 2),
    ("tv-units", "TV Units", "Home Furniture", 3),
    ("vanity", "Vanity", "Home Furniture", 4),
    ("sofa", "Sofa", "Home Furniture", 5),
    ("bed", "Bed", "Home Furniture", 6),
    ("tables", "Tables", "Home Furniture", 7),
    ("shelves", "Shelves", "Home Furniture", 8),
    # Office
    ("work-stations", "Work Stations", "Office", 9),
    ("director-table", "Director Table", "Office", 10),
    ("manager-table", "Manager Table", "Office", 11),
    ("conference-table", "Conference Table", "Office", 12),
    ("reception-table", "Reception Table", "Office", 13),
    ("executive-chairs", "Executive Chairs", "Office", 14),
    ("manager-chairs", "Manager Chairs", "Office", 15),
    ("director-chairs", "Director Chairs", "Office", 16),
    # Interior Services
    ("residential-interior-design", "Residential Interior Design", "Interior Services", 17),
    ("commercial-interior-design", "Commercial Interior Design", "Interior Services", 18),
    ("furniture-and-decor-selection", "Furniture and Decor Selection", "Interior Services", 19),
)

CATALOG_ITEMS: tuple[SeedCatalogItem, ...] = (
    SeedCatalogItem(
        category_slug="modular-kitchen",
        sku="CO-MK-L240",
        name="CasaOro L-Shape Modular Kitchen Island Set",
        description=(
            "Crafted in our Gurugram facility with BWR marine ply, soft-close channels, "
            "and a quartz prep counter tailored for Delhi NCR apartments."
        ),
        style_tags="modern,warm-minimal,luxury",
        width_cm=240,
        depth_cm=180,
        height_cm=215,
        material_summary="BWR Marine Ply, Acrylic/PU Fronts, Quartz Countertop",
        price_min_inr=165000,
        price_max_inr=285000,
        top_view_asset="top_modular_kitchen_l",
        model_glb_url="models/modular_kitchen_l.glb",
        finishes=(
            SeedFinish("Warm Alabaster Matte", "#EAE2D6", "matte_pu", 0, True),
            SeedFinish("Smoked Walnut Veneer", "#5C4033", "walnut_veneer", 22000),
            SeedFinish("Sage Olive Acrylic", "#7A8471", "acrylic", 15000),
        ),
    ),
    SeedCatalogItem(
        category_slug="wardrobe",
        sku="CO-WD-SL210",
        name="Orion Sliding Glass & Walnut Wardrobe",
        description=(
            "Full-height modular sliding wardrobe with internal sensor lighting, "
            "velvet accessory drawers, and champagne aluminum profiles."
        ),
        style_tags="modern,luxury,warm",
        width_cm=210,
        depth_cm=60,
        height_cm=240,
        material_summary="HDHMR Core, Fluted Tinted Glass, Champagne Anodized Frame",
        price_min_inr=95000,
        price_max_inr=160000,
        top_view_asset="top_wardrobe_sliding",
        model_glb_url="models/wardrobe_sliding.glb",
        finishes=(
            SeedFinish("Natural Teak & Bronze Glass", "#7C5840", "teak_glass", 0, True),
            SeedFinish("Cashmere Linen Matte", "#D6CEC2", "linen_laminate", 8000),
            SeedFinish("Espresso Ash", "#362B25", "ash_veneer", 14000),
        ),
    ),
    SeedCatalogItem(
        category_slug="tv-units",
        sku="CO-TV-FL180",
        name="Kirti Floating Fluted TV Console",
        description=(
            "Low-slung floating media unit with concealed cable routing, slatted timber "
            "acoustic doors, and brushed brass shadow reveals."
        ),
        style_tags="minimal,contemporary,warm",
        width_cm=180,
        depth_cm=42,
        height_cm=48,
        material_summary="Fluted Oak Veneer, Brass Inlay, Soft-Close Drawers",
        price_min_inr=38000,
        price_max_inr=62000,
        top_view_asset="top_tv_unit",
        model_glb_url="models/tv_unit.glb",
        finishes=(
            SeedFinish("Honey Oak Fluted", "#B68D65", "oak_fluted", 0, True),
            SeedFinish("Dark Walnut & Brass", "#4E3629", "walnut_brass", 6500),
        ),
    ),
    SeedCatalogItem(
        category_slug="vanity",
        sku="CO-VN-110",
        name="CasaOro Floating Stone Vanity Unit",
        description=(
            "Moisture-resistant bathroom vanity with fluted drawer fronts and "
            "integrated countertop basin ledge."
        ),
        style_tags="modern,spa,luxury",
        width_cm=110,
        depth_cm=50,
        height_cm=65,
        material_summary="BWP Plywood, PU Moisture-Seal Finish, Stone Top",
        price_min_inr=32000,
        price_max_inr=54000,
        top_view_asset="top_vanity",
        model_glb_url="models/vanity.glb",
        finishes=(
            SeedFinish("Sandstone Travertine", "#D9CFC1", "stone_pu", 0, True),
            SeedFinish("Deep Walnut Seal", "#523A2E", "walnut_bwp", 4500),
        ),
    ),
    SeedCatalogItem(
        category_slug="sofa",
        sku="CO-SF-L260",
        name="CasaOro Atelier L-Shape Luxury Sofa",
        description=(
            "Deep-seated modular 5-seater lounge sofa built on kiln-dried hardwood "
            "framing with performance bouclé or aniline-finish upholstery."
        ),
        style_tags="luxury,warm,contemporary",
        width_cm=260,
        depth_cm=165,
        height_cm=82,
        material_summary="Kiln-Dried Teak Frame, High-Resilience Foam, Performance Fabric",
        price_min_inr=78000,
        price_max_inr=135000,
        top_view_asset="top_sofa_l",
        model_glb_url="models/sofa_l.glb",
        finishes=(
            SeedFinish("Oatmeal Bouclé", "#E5DDD3", "boucle", 0, True),
            SeedFinish("Cognac Leatherette", "#9A5B32", "leatherette", 12000),
            SeedFinish("Warm Charcoal Linen", "#44403C", "linen", 5000),
        ),
    ),
    SeedCatalogItem(
        category_slug="bed",
        sku="CO-BD-KG195",
        name="Orion Upholstered King Hydraulic Bed",
        description=(
            "King-size bedroom centerpiece featuring a cushioned channel headboard "
            "and soft-lift hydraulic under-bed storage."
        ),
        style_tags="warm,luxury,cozy",
        width_cm=195,
        depth_cm=215,
        height_cm=112,
        material_summary="Engineered Hardwood, Suede/Linen Headboard, Hydraulic Lift",
        price_min_inr=58000,
        price_max_inr=96000,
        top_view_asset="top_bed_king",
        model_glb_url="models/bed_king.glb",
        finishes=(
            SeedFinish("Warm Taupe Velvet", "#A89B8C", "velvet", 0, True),
            SeedFinish("Walnut & Ivory Suede", "#6B4E3D", "walnut_suede", 8500),
        ),
    ),
    SeedCatalogItem(
        category_slug="tables",
        sku="CO-TB-DN180",
        name="Orion 6-Seater Marble & Teak Dining Table",
        description=(
            "Crafted dining table balancing sculptural solid-wood legs with a "
            "stain-sealed stone or veneer tabletop."
        ),
        style_tags="luxury,classic,warm",
        width_cm=180,
        depth_cm=95,
        height_cm=76,
        material_summary="Seasoned Teak Base, Composite Marble / Veneer Top",
        price_min_inr=46000,
        price_max_inr=88000,
        top_view_asset="top_dining_table",
        model_glb_url="models/dining_table.glb",
        finishes=(
            SeedFinish("Statuario Vein & Teak", "#EDEAE4", "marble_teak", 0, True),
            SeedFinish("All-Walnut Natural", "#5C4033", "walnut_solid", 6000),
        ),
    ),
    SeedCatalogItem(
        category_slug="shelves",
        sku="CO-SH-BK120",
        name="CasaOro Brass & Timber Display Shelving",
        description=(
            "Open architectural bookshelf and display unit with asymmetric compartments "
            "and matte gold metal uprights."
        ),
        style_tags="modern,editorial,minimal",
        width_cm=120,
        depth_cm=38,
        height_cm=200,
        material_summary="Powder-Coated Steel Frame, Oak Veneer Shelves",
        price_min_inr=26000,
        price_max_inr=44000,
        top_view_asset="top_shelf",
        model_glb_url="models/bookshelf.glb",
        finishes=(
            SeedFinish("Brushed Oro & Walnut", "#8B684C", "oro_walnut", 0, True),
            SeedFinish("Matte Charcoal & Ash", "#3C3836", "charcoal_ash", 2500),
        ),
    ),
    # Office Furniture
    SeedCatalogItem(
        category_slug="work-stations",
        sku="CO-OF-WS240",
        name="Orion 4-Seat Modular Office Work Station",
        description=(
            "Acoustic desking cluster with concealed power raceways, modesty panels, "
            "and mobile under-desk pedestals."
        ),
        style_tags="commercial,ergonomic,modern",
        width_cm=240,
        depth_cm=125,
        height_cm=115,
        material_summary="CRCA Steel Understructure, Pre-Laminated E1 Particle Board",
        price_min_inr=52000,
        price_max_inr=84000,
        top_view_asset="top_workstation_4",
        model_glb_url="models/workstation.glb",
        finishes=(
            SeedFinish("Light Maple & Warm Grey", "#D8C3A5", "laminate", 0, True),
            SeedFinish("Frost White & Charcoal", "#E7E5E4", "laminate", 3000),
        ),
    ),
    SeedCatalogItem(
        category_slug="director-table",
        sku="CO-OF-DT220",
        name="CasaOro Prestige Director Table",
        description=(
            "Commanding executive director desk with integrated side credenza, "
            "leatherette writing inlay, and concealed power box."
        ),
        style_tags="executive,luxury,commercial",
        width_cm=220,
        depth_cm=180,
        height_cm=76,
        material_summary="Natural Veneer, Leatherette Inlay, Concealed Wire Tray",
        price_min_inr=68000,
        price_max_inr=125000,
        top_view_asset="top_director_table",
        model_glb_url="models/director_table.glb",
        finishes=(
            SeedFinish("Imperial Walnut", "#4A3228", "walnut_veneer", 0, True),
            SeedFinish("Smoked Ebony & Brass", "#262220", "ebony_brass", 14000),
        ),
    ),
    SeedCatalogItem(
        category_slug="manager-table",
        sku="CO-OF-MT160",
        name="Orion Manager Cabin Desk",
        description=(
            "Functional managerial desk with L-return storage pedestal and clean cable "
            "management grommets."
        ),
        style_tags="commercial,functional,modern",
        width_cm=160,
        depth_cm=140,
        height_cm=75,
        material_summary="PLPB / Veneer Top, Powder-Coated Metal Frame",
        price_min_inr=32000,
        price_max_inr=55000,
        top_view_asset="top_manager_table",
        model_glb_url="models/manager_table.glb",
        finishes=(
            SeedFinish("Warm Teak Laminate", "#8A6242", "teak_laminate", 0, True),
            SeedFinish("Slate & Oak", "#6E675F", "oak_laminate", 3500),
        ),
    ),
    SeedCatalogItem(
        category_slug="conference-table",
        sku="CO-OF-CT320",
        name="Orion 10-Seater Boardroom Conference Table",
        description=(
            "Acoustic-ready boardroom table featuring dual flip-top AV/power hatches "
            "and chamfered veneer edges."
        ),
        style_tags="commercial,executive,modern",
        width_cm=320,
        depth_cm=130,
        height_cm=76,
        material_summary="MDF Veneer Top, Integrated AV Raceway, Steel Legs",
        price_min_inr=85000,
        price_max_inr=148000,
        top_view_asset="top_conference_table",
        model_glb_url="models/conference_table.glb",
        finishes=(
            SeedFinish("American Walnut", "#5A3D31", "walnut_veneer", 0, True),
            SeedFinish("Warm Ash Matte", "#B8A690", "ash_veneer", 7500),
        ),
    ),
    SeedCatalogItem(
        category_slug="reception-table",
        sku="CO-OF-RT200",
        name="CasaOro Architectural Reception Desk",
        description=(
            "Two-tier front-office reception counter with fluted timber cladding and "
            "warm concealed LED cove lighting."
        ),
        style_tags="commercial,luxury,warm",
        width_cm=200,
        depth_cm=75,
        height_cm=108,
        material_summary="Fluted MDF/Veneer Front, Quartz Transaction Top",
        price_min_inr=58000,
        price_max_inr=98000,
        top_view_asset="top_reception_table",
        model_glb_url="models/reception_table.glb",
        finishes=(
            SeedFinish("Alabaster & Walnut Fluted", "#EFE8DE", "fluted_stone", 0, True),
            SeedFinish("Charcoal & Brass Trim", "#2E2A27", "charcoal_brass", 9000),
        ),
    ),
    SeedCatalogItem(
        category_slug="executive-chairs",
        sku="CO-OC-EX01",
        name="Orion ErgoMesh Executive Chair",
        description=(
            "High-back ergonomic task chair with synchronized tilt lock, adjustable "
            "lumbar, and 3D armrests."
        ),
        style_tags="ergonomic,commercial,modern",
        width_cm=66,
        depth_cm=64,
        height_cm=122,
        material_summary="Breathable Korean Mesh, Cast Aluminum Base, Class-4 Gas Lift",
        price_min_inr=14500,
        price_max_inr=24000,
        top_view_asset="top_office_chair",
        model_glb_url="models/office_chair.glb",
        finishes=(
            SeedFinish("Graphite Mesh", "#3F3F46", "mesh", 0, True),
            SeedFinish("Warm Grey Mesh", "#78716C", "mesh", 1500),
        ),
    ),
    SeedCatalogItem(
        category_slug="manager-chairs",
        sku="CO-OC-MG01",
        name="Orion Mid-Back Manager Chair",
        description=(
            "All-day cushioned managerial chair engineered for posture support and "
            "smooth caster mobility."
        ),
        style_tags="ergonomic,commercial,functional",
        width_cm=62,
        depth_cm=60,
        height_cm=106,
        material_summary="Molded PU Foam, Breathable Fabric/Mesh, Chrome Base",
        price_min_inr=9500,
        price_max_inr=16500,
        top_view_asset="top_office_chair",
        model_glb_url="models/office_chair.glb",
        finishes=(
            SeedFinish("Espresso Fabric", "#443A34", "fabric", 0, True),
            SeedFinish("Charcoal Black", "#27272A", "fabric", 0),
        ),
    ),
    SeedCatalogItem(
        category_slug="director-chairs",
        sku="CO-OC-DR01",
        name="CasaOro Signature Leatherette Director Chair",
        description=(
            "Plush high-back director seating upholstered in supple top-grain "
            "leatherette with knee-tilt synchro mechanism."
        ),
        style_tags="executive,luxury,commercial",
        width_cm=70,
        depth_cm=68,
        height_cm=128,
        material_summary="Top-Grade Leatherette, Die-Cast Aluminum Frame",
        price_min_inr=22000,
        price_max_inr=38000,
        top_view_asset="top_office_chair",
        model_glb_url="models/office_chair.glb",
        finishes=(
            SeedFinish("Saddle Tan", "#8B5A2B", "leatherette", 0, True),
            SeedFinish("Obsidian Black", "#1C1917", "leatherette", 2000),
        ),
    ),
    # Interior Services
    SeedCatalogItem(
        category_slug="residential-interior-design",
        sku="CO-SV-RES01",
        name="Complete Residential Interior Design Package",
        description=(
            "End-to-end 4-step interior consultation, 3D renderings, custom modular "
            "manufacturing, and turnkey installation for apartments and villas."
        ),
        style_tags="luxury,warm,turnkey",
        width_cm=100,
        depth_cm=100,
        height_cm=100,
        material_summary="Design Planning + 3D Renderings + Turnkey Execution",
        price_min_inr=350000,
        price_max_inr=1800000,
        top_view_asset="top_service_package",
        model_glb_url="models/service_pin.glb",
        finishes=(
            SeedFinish("Warm Contemporary", "#C98A2C", "design_tier", 0, True),
            SeedFinish("Classic Bespoke", "#5C4033", "design_tier", 150000),
        ),
    ),
    SeedCatalogItem(
        category_slug="commercial-interior-design",
        sku="CO-SV-COM01",
        name="Commercial & Hospitality Turnkey Interiors",
        description=(
            "Space planning, acoustic cabins, custom workstations, and bespoke "
            "hospitality furniture crafted in our Gurugram factory."
        ),
        style_tags="commercial,executive,turnkey",
        width_cm=100,
        depth_cm=100,
        height_cm=100,
        material_summary="Acoustic Planning + Custom Millwork + On-Site Installation",
        price_min_inr=450000,
        price_max_inr=2500000,
        top_view_asset="top_service_package",
        model_glb_url="models/service_pin.glb",
        finishes=(
            SeedFinish("Corporate Modern", "#57534E", "design_tier", 0, True),
            SeedFinish("Boutique Hospitality", "#9A5B06", "design_tier", 200000),
        ),
    ),
    SeedCatalogItem(
        category_slug="furniture-and-decor-selection",
        sku="CO-SV-DEC01",
        name="Curated Furniture & Decor Styling",
        description=(
            "Personalized guidance selecting bespoke sofas, dining sets, lighting, "
            "and accent decor matched to your existing interiors."
        ),
        style_tags="editorial,warm,curated",
        width_cm=100,
        depth_cm=100,
        height_cm=100,
        material_summary="Showroom Curation (Kirti Nagar) + Custom Finish Matching",
        price_min_inr=120000,
        price_max_inr=550000,
        top_view_asset="top_service_package",
        model_glb_url="models/service_pin.glb",
        finishes=(SeedFinish("Curated Signature", "#D6C4B4", "design_tier", 0, True),),
    ),
)


async def seed_database(session: AsyncSession) -> None:
    """Idempotently seed demo accounts and verified CasaOro catalog."""
    demo_accounts = [
        (
            "admin@casaoro.demo",
            os.environ.get("DEMO_ADMIN_PASSWORD", "ChangeMeAdmin123!"),
            "CasaOro Coordinator",
            "+91-9990984545",
            UserRole.ADMIN,
        ),
        (
            "designer@casaoro.demo",
            os.environ.get("DEMO_DESIGNER_PASSWORD", "ChangeMeDesigner123!"),
            "CasaOro Lead Designer",
            "+91-9990984545",
            UserRole.DESIGNER,
        ),
        (
            "customer@casaoro.demo",
            os.environ.get("DEMO_CUSTOMER_PASSWORD", "ChangeMeCustomer123!"),
            "Neha Sharma",
            "+91-9811001122",
            UserRole.CUSTOMER,
        ),
    ]

    for email, password, full_name, phone, role in demo_accounts:
        existing = (
            await session.execute(select(User).where(User.email == email))
        ).scalar_one_or_none()
        if existing is None:
            session.add(
                User(
                    email=email,
                    password_hash=hash_password(password),
                    full_name=full_name,
                    phone=phone,
                    role=role.value,
                )
            )

    category_map: dict[str, Category] = {}
    for slug, name, parent_group, sort_order in CATEGORIES:
        cat = (
            await session.execute(select(Category).where(Category.slug == slug))
        ).scalar_one_or_none()
        if cat is None:
            cat = Category(slug=slug, name=name, parent_group=parent_group, sort_order=sort_order)
            session.add(cat)
            await session.flush()
        else:
            cat.name = name
            cat.parent_group = parent_group
            cat.sort_order = sort_order
        category_map[slug] = cat

    for item_def in CATALOG_ITEMS:
        existing_item = (
            await session.execute(select(CatalogItem).where(CatalogItem.sku == item_def.sku))
        ).scalar_one_or_none()
        if existing_item is None:
            cat_id = category_map[item_def.category_slug].id
            db_item = CatalogItem(
                category_id=cat_id,
                sku=item_def.sku,
                name=item_def.name,
                description=item_def.description,
                style_tags=item_def.style_tags,
                width_cm=item_def.width_cm,
                depth_cm=item_def.depth_cm,
                height_cm=item_def.height_cm,
                material_summary=item_def.material_summary,
                price_min_inr=item_def.price_min_inr,
                price_max_inr=item_def.price_max_inr,
                top_view_asset=item_def.top_view_asset,
                model_glb_url=item_def.model_glb_url,
            )
            session.add(db_item)
            await session.flush()
            for fin in item_def.finishes:
                session.add(
                    ItemFinish(
                        catalog_item_id=db_item.id,
                        name=fin.name,
                        swatch_hex=fin.swatch_hex,
                        material_tag=fin.material_tag,
                        price_delta_inr=fin.price_delta_inr,
                        is_default=fin.is_default,
                    )
                )

    await session.commit()


async def main() -> None:
    """CLI entrypoint for seeding PostgreSQL."""
    load_dotenv()
    async with AsyncSessionLocal() as session:
        await seed_database(session)
    print("Seeded CasaOro Studio demo accounts, categories, and catalog items.")


if __name__ == "__main__":
    asyncio.run(main())
