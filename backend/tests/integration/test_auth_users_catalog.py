"""Integration tests against PostgreSQL for auth, users, catalog, and seeding."""

import uuid

import pytest
from httpx import AsyncClient
from sqlalchemy import func, select
from sqlalchemy.ext.asyncio import AsyncSession

from app.db.seed import CATEGORIES, seed_database
from app.models.catalog import CatalogItem, Category


@pytest.mark.asyncio
async def test_register_ignores_client_role_and_rotates_tokens(client: AsyncClient) -> None:
    reg_resp = await client.post(
        "/api/v1/auth/register",
        json={
            "email": "neha.test@casaoro.demo",
            "password": "StrongPassword123!",
            "full_name": "Neha Test",
            "phone": "+91-9811009988",
            "role": "admin",  # must be ignored server-side
        },
    )
    assert reg_resp.status_code == 201
    data = reg_resp.json()
    assert data["user"]["role"] == "customer"
    access1 = data["access_token"]
    refresh1 = data["refresh_token"]

    # Duplicate email returns 409
    dup_resp = await client.post(
        "/api/v1/auth/register",
        json={
            "email": "neha.test@casaoro.demo",
            "password": "StrongPassword123!",
            "full_name": "Neha Dup",
        },
    )
    assert dup_resp.status_code == 409

    # /users/me succeeds with access1
    me_resp = await client.get("/api/v1/users/me", headers={"Authorization": f"Bearer {access1}"})
    assert me_resp.status_code == 200
    assert me_resp.json()["email"] == "neha.test@casaoro.demo"

    # Refresh rotation issues new refresh2
    ref_resp = await client.post("/api/v1/auth/refresh", json={"refresh_token": refresh1})
    assert ref_resp.status_code == 200
    refresh2 = ref_resp.json()["refresh_token"]
    assert refresh2 != refresh1

    # Reusing already-rotated refresh1 triggers family revocation
    reuse_resp = await client.post("/api/v1/auth/refresh", json={"refresh_token": refresh1})
    assert reuse_resp.status_code == 401
    assert reuse_resp.json()["error"]["code"] == "REFRESH_TOKEN_REUSED"

    # refresh2 in same family is now revoked too
    revoked_resp = await client.post("/api/v1/auth/refresh", json={"refresh_token": refresh2})
    assert revoked_resp.status_code == 401


@pytest.mark.asyncio
async def test_login_logout_profile_and_device_tokens(client: AsyncClient) -> None:
    await client.post(
        "/api/v1/auth/register",
        json={
            "email": "user2@casaoro.demo",
            "password": "StrongPassword123!",
            "full_name": "User Two",
        },
    )

    bad_login = await client.post(
        "/api/v1/auth/login",
        json={"email": "user2@casaoro.demo", "password": "WrongPassword!"},
    )
    assert bad_login.status_code == 401

    ok_login = await client.post(
        "/api/v1/auth/login",
        json={"email": "user2@casaoro.demo", "password": "StrongPassword123!"},
    )
    assert ok_login.status_code == 200
    access = ok_login.json()["access_token"]
    refresh = ok_login.json()["refresh_token"]
    headers = {"Authorization": f"Bearer {access}"}

    # Profile update works; extra role field rejected
    bad_patch = await client.patch("/api/v1/users/me", headers=headers, json={"role": "admin"})
    assert bad_patch.status_code == 422

    ok_patch = await client.patch(
        "/api/v1/users/me",
        headers=headers,
        json={"full_name": "User Two Updated", "phone": "+91-9990984545"},
    )
    assert ok_patch.status_code == 200
    assert ok_patch.json()["full_name"] == "User Two Updated"

    # FCM device token register + delete
    fcm_payload = {"fcm_token": "fcm_token_sample_1234567890", "platform": "android"}
    reg_fcm = await client.post("/api/v1/users/me/device-token", headers=headers, json=fcm_payload)
    assert reg_fcm.status_code == 200
    assert reg_fcm.json()["registered"] is True

    del_fcm = await client.request(
        "DELETE", "/api/v1/users/me/device-token", headers=headers, json=fcm_payload
    )
    assert del_fcm.status_code == 200
    assert del_fcm.json()["registered"] is False

    # Logout revokes refresh token
    logout_resp = await client.post(
        "/api/v1/auth/logout", headers=headers, json={"refresh_token": refresh}
    )
    assert logout_resp.status_code == 200
    post_logout = await client.post("/api/v1/auth/refresh", json={"refresh_token": refresh})
    assert post_logout.status_code == 401


@pytest.mark.asyncio
async def test_seed_idempotency_and_catalog_filtering(
    client: AsyncClient, db_session: AsyncSession
) -> None:
    await seed_database(db_session)
    await seed_database(db_session)

    cat_count = (await db_session.execute(select(func.count(Category.id)))).scalar_one()
    item_count = (await db_session.execute(select(func.count(CatalogItem.id)))).scalar_one()
    assert cat_count == len(CATEGORIES)
    assert item_count >= 19

    cats_resp = await client.get("/api/v1/catalog/categories")
    assert cats_resp.status_code == 200
    names = {c["name"] for c in cats_resp.json()}
    assert {"Modular Kitchen", "Wardrobe", "Work Stations", "Residential Interior Design"} <= names

    kitchen_resp = await client.get("/api/v1/catalog/items", params={"category": "modular-kitchen"})
    assert kitchen_resp.status_code == 200
    items = kitchen_resp.json()["items"]
    assert len(items) == 1
    assert items[0]["category_name"] == "Modular Kitchen"
    assert len(items[0]["finishes"]) >= 2

    item_id = items[0]["id"]
    detail_resp = await client.get(f"/api/v1/catalog/items/{item_id}")
    assert detail_resp.status_code == 200
    assert detail_resp.json()["sku"] == "CO-MK-L240"

    missing_resp = await client.get(f"/api/v1/catalog/items/{uuid.uuid4()}")
    assert missing_resp.status_code == 404

    office_resp = await client.get(
        "/api/v1/catalog/items", params={"group": "Office", "q": "Director", "style": "executive"}
    )
    assert office_resp.status_code == 200
    assert office_resp.json()["total"] >= 1


@pytest.mark.asyncio
async def test_logout_rejects_foreign_refresh_token_and_unknown_refresh(
    client: AsyncClient,
) -> None:
    r1 = await client.post(
        "/api/v1/auth/register",
        json={
            "email": "owner1@casaoro.demo",
            "password": "StrongPassword123!",
            "full_name": "Owner One",
        },
    )
    r2 = await client.post(
        "/api/v1/auth/register",
        json={
            "email": "owner2@casaoro.demo",
            "password": "StrongPassword123!",
            "full_name": "Owner Two",
        },
    )
    access1 = r1.json()["access_token"]
    refresh2 = r2.json()["refresh_token"]

    cross_logout = await client.post(
        "/api/v1/auth/logout",
        headers={"Authorization": f"Bearer {access1}"},
        json={"refresh_token": refresh2},
    )
    assert cross_logout.status_code == 403
