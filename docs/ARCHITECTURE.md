# System Architecture — CasaOro Studio

**Version:** 1.0 (Phase 1)  
**Shared Contract:** Layout JSON `schemaVersion = 1`  
**Stack:** Kotlin + Jetpack Compose (`BOM 2026.09.00`), SceneView `4.60.0`, FastAPI (`0.165.1`), SQLAlchemy `2.x`, Alembic `1.20.1`, PostgreSQL `16`, Groq Python SDK `1.7.0`, Firebase Cloud Messaging (`firebase-bom:35.2.0`)

---

## 1. System Context Diagram

```mermaid
flowchart LR
    Customer["Customer (Android App)"]
    Admin["Admin / Designer (Android App)"]
    App["CasaOro Studio Mobile Client\n(Kotlin + Jetpack Compose + SceneView)"]
    API["CasaOro Studio Backend API\n(FastAPI + SQLAlchemy Async)"]
    DB[("PostgreSQL 16\nPrimary Store")]
    Groq["Groq Cloud API\n(OpenAI-Compatible LLM + Tool Calling)"]
    FCM["Firebase Cloud Messaging\n(Push Notifications)"]

    Customer -->|"2D/3D design, Oro chat, book call"| App
    Admin -->|"Manage leads, slots, catalog, roles"| App
    App <-->|"HTTPS JSON + SSE Stream (JWT Auth)"| API
    API <-->|"Async SQL + Row Locks"| DB
    API <-->|"Chat Completions + Tool Calls (HTTPS)"| Groq
    API -->|"Push Payloads (HTTP v1)"| FCM
    FCM -->|"Booking & Status Alerts"| App
```

---

## 2. Container Architecture

```mermaid
flowchart TB
    subgraph Android["Android Client (com.casaoro.studio)"]
        UI["Compose UI + Material 3\n(Auth, Catalog, 2D Planner, 3D Viewer, Oro Chat, Bookings, Admin)"]
        VM["MVVM ViewModels + UseCases\n(Unidirectional StateFlow)"]
        NET["Retrofit 3.0 + OkHttp\n(JWT Authenticator + SSE Client)"]
        LOCAL["Room 2.8.5 (Offline Drafts & Catalog)\nEncrypted DataStore 1.3.0 (JWT Tokens)"]
        RENDER["2D Canvas Engine + SceneView 4.60.0\n(Filament 1.72.1 PBR .glb Renderer)"]
        PUSH["FirebaseMessagingService"]
    end

    subgraph Backend["FastAPI Backend (backend/app/)"]
        ROUTERS["API v1 Routers\n(auth, users, catalog, designs, chat, bookings, admin)"]
        DEPS["Core Security & RBAC\n(Argon2id, JWT, require_role, Rate Limiter)"]
        SERVICES["Domain Services\n(LayoutValidator, BookingService, NotificationService, Estimator)"]
        AGENT["Oro Agent Runtime\n(Groq AsyncGroq Client, Pydantic Tool Guardrails, SSE Emitter)"]
        REPOS["Async Repositories\n(SQLAlchemy 2.x AsyncSession)"]
    end

    subgraph Infra["Infrastructure"]
        PG[("PostgreSQL 16\n+ Alembic Migrations")]
        GROQ["Groq API\n(GROQ_MODEL / Fallback)"]
        FCMSRV["FCM Service"]
    end

    UI --> VM
    UI --> RENDER
    VM --> NET
    VM --> LOCAL
    NET <-->|"REST + SSE"| ROUTERS
    ROUTERS --> DEPS --> SERVICES --> REPOS --> PG
    ROUTERS --> AGENT
    AGENT <-->|"Chat + Tools"| GROQ
    AGENT --> SERVICES
    SERVICES --> FCMSRV --> PUSH
```

---

## 3. Data Model — Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : owns
    USERS ||--o{ DEVICE_TOKENS : registers
    USERS ||--o{ DESIGNS : creates
    USERS ||--o{ CHAT_SESSIONS : starts
    USERS ||--o{ LEADS : submits
    USERS ||--o{ BOOKINGS : books
    USERS ||--o{ AVAILABILITY_SLOTS : hosts

    CATEGORIES ||--o{ CATALOG_ITEMS : groups
    CATALOG_ITEMS ||--o{ ITEM_FINISHES : offers

    DESIGNS ||--o{ LEADS : informs
    CHAT_SESSIONS ||--o{ CHAT_MESSAGES : contains
    CHAT_SESSIONS ||--o| LEADS : captures
    LEADS ||--o{ BOOKINGS : schedules
    AVAILABILITY_SLOTS ||--o| BOOKINGS : reserves

    USERS {
        uuid id PK
        string email UK
        string password_hash
        string full_name
        string phone
        string role "customer|designer|admin"
        bool is_active
        datetime created_at
    }

    REFRESH_TOKENS {
        uuid id PK
        uuid user_id FK
        string token_hash UK
        uuid family_id
        bool revoked
        datetime expires_at
    }

    DEVICE_TOKENS {
        uuid id PK
        uuid user_id FK
        string fcm_token UK
        string platform "android"
        datetime updated_at
    }

    CATEGORIES {
        uuid id PK
        string slug UK
        string name
        string parent_group "Home Furniture|Office|Interior Services"
        int sort_order
    }

    CATALOG_ITEMS {
        uuid id PK
        uuid category_id FK
        string sku UK
        string name
        text description
        int width_cm
        int depth_cm
        int height_cm
        string material_summary
        int price_min_inr
        int price_max_inr
        string top_view_asset
        string model_glb_url
        bool is_active
    }

    ITEM_FINISHES {
        uuid id PK
        uuid catalog_item_id FK
        string name
        string swatch_hex
        string material_tag
        int price_delta_inr
        bool is_default
    }

    DESIGNS {
        uuid id PK
        uuid user_id FK
        string title
        int schema_version
        jsonb layout_json
        string thumbnail_url
        datetime updated_at
    }

    CHAT_SESSIONS {
        uuid id PK
        uuid user_id FK
        uuid active_design_id FK
        string status "active|completed|escalated"
        datetime created_at
    }

    CHAT_MESSAGES {
        uuid id PK
        uuid session_id FK
        string role "user|assistant|tool"
        text content
        jsonb tool_payload
        datetime created_at
    }

    LEADS {
        uuid id PK
        uuid user_id FK
        uuid chat_session_id FK
        uuid design_id FK
        string space_type
        jsonb rooms_categories
        string approx_size
        string style_preference
        string budget_band
        string timeline
        string locality
        text must_haves
        string contact_preference
        text ai_summary
        string status "new|qualified|booked|escalated|closed"
        datetime updated_at
    }

    AVAILABILITY_SLOTS {
        uuid id PK
        uuid designer_id FK
        datetime starts_at
        datetime ends_at
        string status "open|booked|blocked"
    }

    BOOKINGS {
        uuid id PK
        uuid slot_id FK
        uuid lead_id FK
        uuid customer_id FK
        uuid designer_id FK
        string idempotency_key UK
        string status "confirmed|rescheduled|cancelled|completed"
        text notes
        datetime created_at
    }
```

---

## 4. Core Sequence Diagrams

### 4.1 Login & Transparent Token Refresh Rotation

```mermaid
sequenceDiagram
    actor User
    participant App as Android App (OkHttp + DataStore)
    participant AuthAPI as FastAPI /api/v1/auth
    participant DB as PostgreSQL

    User->>App: Enter email + password
    App->>AuthAPI: POST /api/v1/auth/login
    AuthAPI->>DB: Lookup user & verify Argon2id hash
    DB-->>AuthAPI: User(id, role)
    AuthAPI->>DB: Store hashed refresh token (family_id)
    AuthAPI-->>App: 200 {access_jwt(15m), refresh_jwt(7d), user}
    App->>App: Save tokens in Encrypted DataStore

    Note over App,AuthAPI: Later, access_jwt expires
    App->>AuthAPI: GET /api/v1/designs (expired access_jwt)
    AuthAPI-->>App: 401 Unauthorized
    App->>AuthAPI: POST /api/v1/auth/refresh {refresh_jwt}
    AuthAPI->>DB: Check token_hash not revoked & not expired
    alt Valid refresh token
        AuthAPI->>DB: Mark old refresh_token revoked, insert rotated token
        AuthAPI-->>App: 200 {new_access_jwt, new_refresh_jwt}
        App->>AuthAPI: Retry GET /api/v1/designs
        AuthAPI-->>App: 200 Designs
    else Revoked / reused token (theft signal)
        AuthAPI->>DB: Revoke entire token family_id
        AuthAPI-->>App: 401 Invalid Refresh Token
        App->>App: Clear DataStore & redirect to Login
    end
```

### 4.2 Oro Chat → Requirement Capture → Slot Booking → Notification

```mermaid
sequenceDiagram
    actor Customer
    participant ChatUI as Android Chat UI
    participant ChatAPI as FastAPI /api/v1/chat/stream
    participant Groq as Groq API (GROQ_MODEL)
    participant Tools as Tool Handlers + Pydantic Guardrails
    participant DB as PostgreSQL
    participant FCM as FCM Push Service

    Customer->>ChatUI: "Looking for modular kitchen in Gurugram, 10x12 ft"
    ChatUI->>ChatAPI: POST /api/v1/chat/sessions/{id}/messages (SSE)
    ChatAPI->>DB: Load session history (trimmed) + active design summary
    ChatAPI->>Groq: AsyncGroq chat.completions.create(tools=6, stream=True)
    Groq-->>ChatAPI: tool_call: save_requirements(args)
    ChatAPI->>Tools: Validate args with Pydantic v2 + inject JWT user_id
    Tools->>DB: Upsert Lead row
    DB-->>Tools: Lead saved
    Tools-->>ChatAPI: Tool result JSON
    ChatAPI->>Groq: Continue completion with tool result (stream=True)
    Groq-->>ChatAPI: Streamed warm reply + available slots prompt
    ChatAPI-->>ChatUI: SSE events (token, tool_status, done)

    Customer->>ChatUI: Confirms slot "Sat 11:00 AM"
    ChatUI->>ChatAPI: POST /api/v1/chat/sessions/{id}/messages
    ChatAPI->>Groq: Calls book_call(slot_id, lead_id)
    ChatAPI->>DB: BEGIN -> SELECT slot FOR UPDATE -> insert Booking (unique slot_id) -> COMMIT
    DB-->>ChatAPI: Booking confirmed
    ChatAPI->>FCM: Push notification to Designer & Admin devices
    ChatAPI-->>ChatUI: SSE booking_confirmed card + celebration trigger
```

### 4.3 2D Design Save → One-Tap 3D Render (Shared Layout Contract)

```mermaid
sequenceDiagram
    actor Customer
    participant Planner as 2D Planner Screen
    participant RoomDB as Room Local Drafts
    participant DesignAPI as FastAPI /api/v1/designs
    participant Viewer3D as 3D Viewer (SceneView)

    Customer->>Planner: Place Modular Kitchen L-unit & rotate 90°
    Planner->>Planner: Check collision + wall clearance (cm)
    Planner->>RoomDB: Save draft Layout JSON (schemaVersion: 1, PENDING)
    Planner->>DesignAPI: PUT /api/v1/designs/{id} {layout_json}
    DesignAPI->>DesignAPI: LayoutValidator (bounds, scale, catalogId, finishId)
    DesignAPI-->>Planner: 200 Saved Design
    Planner->>RoomDB: Mark syncStatus = SYNCED

    Customer->>Planner: Tap "View in 3D"
    Planner->>Viewer3D: Navigate with designId (camera-lift transition)
    Viewer3D->>RoomDB: Read identical Layout JSON (schemaVersion: 1)
    Viewer3D->>Viewer3D: Build room shell (w, l, h) + load .glb ModelNodes
    Customer->>Viewer3D: Tap unit & swap finishId -> "Walnut Matte"
    Viewer3D->>RoomDB: Update item finishId in shared Layout JSON
    Viewer3D->>DesignAPI: PATCH /api/v1/designs/{id} {updated layout_json}
```

---

## 5. Shared 2D/3D Layout JSON Contract (`schemaVersion: 1`)

This JSON object is the **single source of truth** stored in PostgreSQL (`designs.layout_json` JSONB), cached in Android Room, validated identically on client and server, and consumed by both the 2D Canvas Planner and the 3D SceneView Renderer.

```json
{
  "schemaVersion": 1,
  "room": {
    "w": 360.0,
    "l": 420.0,
    "h": 290.0,
    "unit": "cm",
    "wallColorHex": "#F5EFE6",
    "floorMaterial": "warm_oak"
  },
  "items": [
    {
      "id": "item_01J9X2A8",
      "catalogId": "4f8b9a10-2c3d-4e5f-8a1b-9c0d1e2f3a4b",
      "x": 90.0,
      "y": 60.0,
      "rotation": 0.0,
      "scale": 1.0,
      "finishId": "7d6e5f4a-1b2c-3d4e-9f0a-1b2c3d4e5f6a"
    }
  ]
}
```

### Coordinate & Validation Rules
- **Coordinate System:** Origin `(0, 0)` is the top-left inner corner of the room floor in 2D (`+x` right along room width `w`, `+y` down along room length `l`). In 3D SceneView (meters, Y-up), `x_3d = (x - w/2) / 100f`, `z_3d = (y - l/2) / 100f`, `y_3d = 0f` (floor plane), with Y-axis rotation `-rotation` degrees.
- **Bounds:** `room.w` and `room.l` in `[150, 2000]` cm; `room.h` in `[210, 600]` cm; `unit` fixed to `"cm"` in v1 (UI converts `ft/in` at display edges).
- **Items:** Max `60` items per design; `scale` in `[0.5, 2.0]`; rotated item bounding box must remain inside `[0, room.w] × [0, room.l]` on server save (`422 Unprocessable Entity` with item-level error details if out of bounds).
- **Unknown `schemaVersion`:** Server rejects unsupported `schemaVersion != 1` with `422` and a clear upgrade prompt.
