# API Reference — CasaOro Studio (`/api/v1`)

**Base URL:** `http://localhost:8000/api/v1` (local Docker/CMD)  
**Auth Scheme:** `Authorization: Bearer <access_jwt>` (15-min TTL) + rotating 7-day refresh token  
**Standard Error Envelope:**
```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Human-readable explanation",
    "details": [{ "field": "layout_json.items[0].x", "issue": "Exceeds room width" }],
    "request_id": "req_01J9X..."
  }
}
```

---

## 1. Auth (`/api/v1/auth`)

| Method | Path | Role | Rate Limit | Summary |
|---|---|---|---|---|
| `POST` | `/auth/register` | Public | 5/min/IP | Register new `customer` account; returns `access_token`, `refresh_token`, `user` |
| `POST` | `/auth/login` | Public | 10/min/IP | Verify Argon2id password; returns token pair + user profile |
| `POST` | `/auth/refresh` | Public (Refresh JWT) | 20/min/IP | Rotate refresh token; revokes old token and detects reuse attacks |
| `POST` | `/auth/logout` | Authenticated | — | Revoke current refresh token family |

---

## 2. Users (`/api/v1/users`)

| Method | Path | Role | Ownership | Summary |
|---|---|---|---|---|
| `GET` | `/users/me` | `customer`, `designer`, `admin` | Self (`JWT sub`) | Get current user profile & role |
| `PATCH` | `/users/me` | `customer`, `designer`, `admin` | Self (`JWT sub`) | Update `full_name`, `phone` (never `role`) |
| `POST` | `/users/me/device-token` | `customer`, `designer`, `admin` | Self (`JWT sub`) | Register/refresh Android FCM token |
| `DELETE` | `/users/me/device-token` | `customer`, `designer`, `admin` | Self (`JWT sub`) | Unregister FCM token on sign-out |

---

## 3. Catalog (`/api/v1/catalog`)

| Method | Path | Role | Summary |
|---|---|---|---|
| `GET` | `/catalog/categories` | Public / Auth | List verified Home Furniture, Office, and Interior Services categories |
| `GET` | `/catalog/items` | Public / Auth | Paginated catalog items (`?category=`, `?group=`, `?q=`, `?style=`) |
| `GET` | `/catalog/items/{item_id}` | Public / Auth | Full item detail, dimensions (cm), finishes, indicative price range, `.glb` URL |

---

## 4. Designs (`/api/v1/designs`)

| Method | Path | Role | Ownership | Summary |
|---|---|---|---|---|
| `GET` | `/designs` | `customer`, `designer`, `admin` | `user_id == JWT sub` (Admin/Designer if linked to lead) | List saved designs |
| `POST` | `/designs` | `customer`, `designer`, `admin` | Created with `user_id = JWT sub` | Create design with validated `schemaVersion: 1` Layout JSON |
| `GET` | `/designs/{design_id}` | `customer`, `designer`, `admin` | Owner or assigned Designer / Admin | Fetch full Layout JSON + metadata |
| `PUT` | `/designs/{design_id}` | `customer`, `designer`, `admin` | Owner only | Full update of title & Layout JSON (validated against room bounds & catalog) |
| `PATCH` | `/designs/{design_id}` | `customer`, `designer`, `admin` | Owner only | Partial update (e.g., finish swap from 3D viewer) |
| `DELETE` | `/designs/{design_id}` | `customer`, `designer`, `admin` | Owner only | Delete saved design |

---

## 5. Oro AI Chat (`/api/v1/chat`)

| Method | Path | Role | Ownership / Rate Limit | Summary |
|---|---|---|---|---|
| `POST` | `/chat/sessions` | `customer`, `designer`, `admin` | Owner (`JWT sub`) | Start chat session (optionally bound to `active_design_id`) and receive Oro greeting |
| `GET` | `/chat/sessions` | `customer`, `designer`, `admin` | Owner (`JWT sub`) | List user's chat sessions |
| `GET` | `/chat/sessions/{session_id}/messages` | `customer`, `designer`, `admin` | Owner (`JWT sub`) | Fetch message history & current captured lead summary |
| `POST` | `/chat/sessions/{session_id}/messages` | `customer`, `designer`, `admin` | Owner (`JWT sub`), `20/min/user` | Stream Oro response via `EventSourceResponse` (SSE `token`, `tool_status`, `slot_cards`, `booking_confirmed`, `done`) |

---

## 6. Bookings & Slots (`/api/v1/bookings`)

| Method | Path | Role | Ownership | Summary |
|---|---|---|---|---|
| `GET` | `/bookings/slots` | `customer`, `designer`, `admin` | Any authenticated user | List open designer consultation slots (`?from=`, `?to=`) |
| `POST` | `/bookings` | `customer`, `designer`, `admin` | Created for `customer_id = JWT sub` | Book a slot atomically (`Idempotency-Key` header/body; `SELECT FOR UPDATE` + unique slot lock) |
| `GET` | `/bookings` | `customer`, `designer`, `admin` | Customer: own bookings; Designer: assigned; Admin: all | List bookings |
| `GET` | `/bookings/{booking_id}` | `customer`, `designer`, `admin` | Customer owner, assigned Designer, or Admin | Booking details + linked lead brief |
| `POST` | `/bookings/{booking_id}/cancel` | `customer`, `designer`, `admin` | Customer owner, assigned Designer, or Admin | Cancel booking & reopen slot; triggers FCM notification |

---

## 7. Admin & Designer Operations (`/api/v1/admin`)

_Protected by `require_role("admin")` or `require_role("designer", "admin")` dependency._

| Method | Path | Role | Summary |
|---|---|---|---|
| `GET` | `/admin/leads` | `designer`, `admin` | Filterable leads list (`?status=`, `?locality=`) with Oro AI summary & design link |
| `PATCH` | `/admin/leads/{lead_id}` | `designer`, `admin` | Update lead status (`new`, `qualified`, `booked`, `escalated`, `closed`) |
| `GET` | `/admin/bookings` | `designer`, `admin` | Consultation calendar/schedule across designers |
| `PATCH` | `/admin/bookings/{booking_id}` | `designer`, `admin` | Confirm, reschedule (with target `slot_id`), or cancel booking + send FCM push |
| `POST` | `/admin/slots` | `designer`, `admin` | Publish open consultation slots (`designer_id` self or admin-chosen) |
| `POST` | `/admin/catalog/items` | `admin` | Create new catalog item + finishes |
| `PATCH` | `/admin/catalog/items/{item_id}` | `admin` | Update catalog item dimensions, pricing band, finishes, or active flag |
| `DELETE` | `/admin/catalog/items/{item_id}` | `admin` | Soft-archive catalog item (`is_active = false`) |
| `GET` | `/admin/users` | `admin` | List users with role and active status |
| `PATCH` | `/admin/users/{user_id}/role` | `admin` | Change user role (`customer`, `designer`, `admin`) |

---

## 8. Health & Readiness (`/health`)

| Method | Path | Role | Summary |
|---|---|---|---|
| `GET` | `/health` | Public | Liveness probe (`200 OK`) |
| `GET` | `/health/ready` | Public | Readiness probe verifying PostgreSQL connectivity |
