# Product Requirements Document (PRD) — CasaOro Studio

**Product Name:** CasaOro Studio  
**Tagline:** *"Design it. See it. Talk to us."*  
**Client:** The Casaoro & Orion Furniture (New Delhi & Gurugram) — *"Designing your dream spaces"*  
**Document Version:** 1.0 (Phase 1)  
**Target Platform:** Android (Kotlin + Jetpack Compose) & FastAPI Backend (PostgreSQL + Groq AI)

---

## 1. Problem Statement & Product Goals

### 1.1 Business Problem
**The Casaoro & Orion Furniture** brings 21+ years of bespoke interior and modular furniture craftsmanship across residential, office, and hospitality spaces in Delhi NCR (`95%` positive feedback, `4.99` rating from `2,488` reviews). Today, early-stage client discovery relies on manual phone/WhatsApp back-and-forth and manual designer effort just to draft initial room layouts, qualify budgets, and book consultation calls. Prospective customers cannot visualize how modular pieces (e.g., Modular Kitchen, Wardrobe, Sofa, Work Stations) fit their actual room dimensions before engaging a designer.

### 1.2 Product Goals
1. **Self-Serve 2D/3D Space Planning:** Empower customers to define room dimensions, arrange CasaOro modular furniture in a guided 2D grid planner with wall-clearance and collision checks, and inspect the exact same layout in interactive 3D with finish swapping—reducing manual pre-consultation layout work.
2. **Conversational Requirement Capture ("Oro"):** Provide an AI design concierge (*"Oro"*) grounded exclusively in verified CasaOro services and the 4-step process that warms up leads, captures structured requirements one or two questions at a time, and references the customer's saved design.
3. **Frictionless Designer Call Scheduling:** Connect Oro directly to live backend consultation slots with transactional double-booking prevention and instant FCM notifications to designers/admins.
4. **In-App Operations & RBAC:** Give the CasaOro sales and design coordination team a secure, role-gated admin workspace inside the same Android app to review AI-summarized leads, manage call bookings, curate catalog items, and assign user roles.

### 1.3 Alignment with The Casaoro 4-Step Process
Every core workflow in CasaOro Studio maps directly to The Casaoro's verified 4-step process:

| CasaOro Step | Website Description | CasaOro Studio Mapping |
|---|---|---|
| **01. Initial Consultation** | One-on-one meeting to understand vision, preferences, and requirements | **Oro AI Concierge** conversational intake + **Call Booking** with live designer slots |
| **02. Design Planning** | Selecting materials, layouts, furnishings, and creating 3D renderings | **Catalog Browse**, **2D Room Planner**, **One-Tap 3D Viewer** & finish swaps |
| **03. Project Execution** | Managing and coordinating all aspects of manufacturing & installation | **Project Tracker** (Post-MVP Differentiator #3, stage-updated by Admin/Designer) |
| **04. Final Review** | Thorough walkthrough with client to review the completed space | **Project Tracker** final walkthrough & sign-off checklist (Post-MVP Differentiator #3) |

---

## 2. Target Personas

### Persona 1 — Neha (Customer)
- **Profile:** Homeowner renovating a 3BHK apartment in Gurugram (or setting up a home office in Delhi NCR). Tech-comfortable on Android, shops on WhatsApp/mobile, values warmth and craftsmanship over technical CAD jargon.
- **Pain Points:** Does not know if a Modular Kitchen island or L-shaped Sofa fits her actual room dimensions; hesitant to book a call without an indicative idea of options and process.
- **Goals:** Measure her room, drag-and-drop real CasaOro furniture in 2D, see it in 3D with wood/fabric finishes, chat with Oro in simple English or Hinglish, and book a confirmed slot with a designer.

### Persona 2 — Sales & Design Coordinator (Admin)
- **Profile:** Operations lead coordinating incoming residential & commercial inquiries between the New Delhi showroom (Rama Road / Kirti Nagar) and Gurugram manufacturing unit (Sector-112).
- **Pain Points:** Unstructured WhatsApp inquiries lacking room sizes, budgets, or timelines; manual calendar coordination; scattered product spec updates.
- **Goals:** Open the app, view prioritized leads with structured AI briefs and linked 2D/3D designs, confirm/reschedule/cancel consultation calls, maintain catalog items/finishes, and manage `customer`/`designer`/`admin` roles.

### Persona 3 — Interior Designer (Designer)
- **Profile:** CasaOro interior specialist handling residential, commercial, and furniture/decor consultations.
- **Pain Points:** Entering initial consultation calls blind without knowing style preferences, locality, or room constraints.
- **Goals:** Receive push notifications for newly assigned calls, inspect the customer's Oro brief and saved 2D/3D layout before dialing, and update consultation status/notes.

---

## 3. User Stories & Acceptance Criteria (MVP Core)

### 3.1 Authentication & RBAC
- **US-AUTH-01 (Sign Up & Login):** As a Customer, I want to register and sign in with email and password so my designs, chats, and bookings stay private across sessions.
  - **Given** an unregistered valid email and strong password (`>= 8` chars)  
    **When** I submit registration  
    **Then** the backend hashes the password with Argon2id, assigns role `customer` (ignoring any client-supplied role), issues a 15-minute access JWT + 7-day refresh token, and the app stores tokens in encrypted DataStore.
  - **Given** valid credentials  
    **When** my access token expires during an API call  
    **Then** the OkHttp `Authenticator` transparently rotates the refresh token once; if refresh fails or is revoked, the app clears local tokens and navigates to Login.
- **US-AUTH-02 (RBAC & Ownership Enforcement):** As the System, I must prevent privilege escalation and IDOR access.
  - **Given** a logged-in `customer` JWT  
    **When** the client requests `/api/v1/admin/*` or another user's `/api/v1/designs/{other_id}`  
    **Then** the backend returns `403 Forbidden` (or `404` where hiding existence) and logs an authorization failure event without leaking tokens or PII.

### 3.2 Product & Service Catalog
- **US-CAT-01 (Category & Item Browsing):** As a Customer, I want to browse CasaOro's exact Home Furniture, Office Furniture, and Interior Services categories so I can discover modular pieces for my space.
  - **Given** I open the Catalog screen  
    **When** the catalog loads from the backend (or offline Room cache)  
    **Then** items are grouped strictly under verified categories (*Home Furniture:* `Modular Kitchen`, `Wardrobe`, `TV Units`, `Vanity`, `Sofa`, `Bed`, `Tables`, `Shelves`; *Office:* `Work Stations`, `Director Table`, `Manager Table`, `Conference Table`, `Reception Table`, `Office Chairs` → `Executive Chairs`, `Manager Chairs`, `Director Chairs`; *Interior Services:* `Residential Interior Design`, `Commercial Interior Design`, `Furniture and Decor Selection`), each showing dimensions (cm), materials, finish swatches, indicative price band (INR), and 2D/3D readiness.
  - **Given** a network outage on a cold cache  
    **When** catalog fetch fails  
    **Then** the app shows an Offline state banner with a Retry action (never dummy data).

### 3.3 2D Room Planner
- **US-PLAN-01 (Room Setup & Placement):** As a Customer, I want to set my room dimensions and arrange modular items on a 2D grid so I can check spatial fit before speaking with a designer.
  - **Given** I create a new design and enter width, length, and ceiling height in `cm` (or `ft` converted to `cm`)  
    **When** I add an item from the catalog, drag it on the snap grid, rotate in 15°/90° increments, or resize within catalog bounds  
    **Then** the canvas updates live, supports Undo/Redo stack (`>= 20` steps), and displays visual + TalkBack warnings whenever two items overlap or an item breaches minimum wall/clearance rules.
- **US-PLAN-02 (Offline Draft & Cloud Sync):** As a Customer, I want my 2D layout saved reliably even if my connection drops.
  - **Given** I tap Save while offline or online  
    **When** offline, Room persists the versioned Layout JSON (`schemaVersion: 1`) locally with `syncStatus = PENDING`; when online, `PUT/POST /api/v1/designs` validates bounds and item references on the backend and returns the persisted design ID.

### 3.4 3D Viewer
- **US-3D-01 (One-Tap 2D → 3D Conversion):** As a Customer, I want to switch my 2D room plan into an interactive 3D view with one tap so I can judge proportions and finishes realistically.
  - **Given** a valid saved or active Layout JSON (`schemaVersion: 1`)  
    **When** I tap **View in 3D**  
    **Then** a smooth camera-lift transition opens the SceneView 3D scene rendering the exact room shell and `.glb` furniture items at their `(x, y, rotation, scale, finishId)` coordinates at `>= 30 fps`, allowing orbit/zoom, tap-to-select, and live finish/material swapping that syncs back to the shared Layout JSON.

### 3.5 Oro AI Design Concierge (Chat)
- **US-CHAT-01 (Warm Briefing & Conversational Intake):** As a Customer, I want to chat with Oro to clarify my interior requirements naturally instead of filling out a long form.
  - **Given** I open the Oro Chat tab  
    **When** a new session starts  
    **Then** Oro greets me in warm CasaOro brand voice, gives a concise 3-sentence brief of CasaOro's craftsmanship and 4-step process, automatically reads `current_design_id` if I have an active design, and asks at most 1–2 natural questions per turn across the 9 required fields (`space_type`, `rooms_categories`, `approx_size`, `style_preference`, `budget_band`, `timeline`, `locality`, `must_haves`, `contact_preference`), mirroring Hinglish if I write in Hinglish.
- **US-CHAT-02 (Summary, Confirmation & Tool Safety):** As a Customer, I want Oro to summarize my brief and suggest relevant catalog items without guessing prices or failing silently.
  - **Given** required fields are captured  
    **When** Oro invokes `save_requirements` or `get_catalog_suggestions`  
    **Then** the backend validates all tool arguments with Pydantic v2, binds `user_id` strictly from the verified JWT, labels any price ranges *"indicative"*, streams tokens over SSE (`first token < 2s` target), and shows a graceful fallback with direct booking/WhatsApp contact (`+91-9990984545`) if Groq rate limits or outages occur.

### 3.6 Consultation Call Booking & Push Notifications
- **US-BOOK-01 (Slot Discovery & Atomic Booking):** As a Customer, I want Oro (or the Booking screen) to check real designer availability and lock my call slot without double-booking.
  - **Given** I confirm a summary and choose a slot from `list_available_slots`  
    **When** `book_call(slot_id, lead_id)` executes  
    **Then** PostgreSQL runs a serializable/locked transaction (`SELECT ... FOR UPDATE` + unique partial index on active `slot_id`), marks the slot booked, creates the booking idempotently via `idempotency_key`, triggers an animated confirmation celebration, and dispatches an FCM push notification to the assigned designer/admin.
  - **Given** two users attempt to book the same slot concurrently  
    **When** the second request reaches the DB  
    **Then** the backend rejects it cleanly with `409 Conflict` and presents fresh available slots.

### 3.7 In-App Admin Panel
- **US-ADMIN-01 (Leads & Bookings Management):** As an Admin, I want to review AI-captured lead briefs alongside linked designs and manage booking states.
  - **Given** I am signed in with role `admin` (or `designer` for assigned bookings)  
    **When** I open the Admin tab  
    **Then** I can view leads with AI summaries, confirm/reschedule/cancel bookings (sending FCM push to the customer), create/update/archive catalog items (`admin` only), and update user roles (`admin` only).

---

## 4. Functional & Non-Functional Requirements

### 4.1 Functional Requirements (FR)
- **FR-01:** Email/password registration, login, token refresh rotation, logout revocation; roles `customer`, `designer`, `admin`.
- **FR-02:** Catalog CRUD (admin write, authenticated/public read) covering all verified CasaOro categories, dimensions, materials, finishes, 2D top-view assets, and `.glb` URLs/asset keys.
- **FR-03:** Shared Layout JSON (`schemaVersion: 1`) validation on both Android client and FastAPI backend (room bounds, item coordinates within room, non-negative scale, valid catalog & finish IDs).
- **FR-04:** 2D Planner supporting room setup, snap-to-grid placement, rotation, bounded scaling, collision & wall-clearance detection, undo/redo, and Room offline drafts.
- **FR-05:** 3D SceneView renderer reading the identical Layout JSON with orbit/zoom, item selection, and finish swapping.
- **FR-06:** Oro AI agent powered by Groq OpenAI-compatible chat completions + tool calling + SSE streaming, supporting 6 server-validated tools (`save_requirements`, `get_catalog_suggestions`, `get_design_summary`, `list_available_slots`, `book_call`, `escalate_to_human`).
- **FR-07:** Real-time FCM notifications on booking creation, confirmation, reschedule, and cancellation.
- **FR-08:** In-app Admin Console for leads, bookings calendar/list, catalog CRUD, and user role assignment.

### 4.2 Non-Functional Requirements (NFR)
- **Performance:** Cold app start `< 2.5 s` on mid-range Android device; 3D viewer `>= 30 fps` for rooms up to 20 modular items; Oro SSE first token `< 2.0 s` on broadband/4G; standard REST API p95 `< 300 ms`.
- **Security:** Argon2id password hashing; 15m access / 7d rotating refresh JWT; strict RBAC (`require_role`) and object-level ownership checks; Pydantic validation on all API and LLM tool inputs; prompt-injection separation; rate limiting on `/auth/*` and `/chat/*`; zero secrets/PII/tokens in logs.
- **Accessibility & UX:** WCAG AA contrast (`>= 4.5:1` body, `>= 3:1` large/UI), `>= 48dp` touch targets, TalkBack labels on every interactive node (including 2D canvas items), system reduced-motion compliance, and explicit Loading / Empty / Error / Offline states on every screen.
- **Maintainability & Quality:** Python `ruff` + `mypy` clean, `>= 80%` pytest coverage on `services/` and `agents/`, `>= 20` scripted Oro agent evals passing; Kotlin `ktlint` + `detekt` clean, ViewModel unit + Compose UI tests passing, R8 release build verified.

---

## 5. Success Metrics (MVP Acceptance)
1. **End-to-End Demo Completion:** A new customer can register → create a Modular Kitchen 2D plan → launch 3D view & swap a finish → complete an Oro brief → book a real slot → appear in Admin Leads & trigger FCM push within **3 minutes**.
2. **Zero Double-Bookings:** Concurrent booking stress test (`>= 10` parallel requests for 1 slot) produces exactly `1` success and `9` clean `409 Conflict` rejections.
3. **Agent Reliability:** `>= 90%` pass rate across the 20+ Oro agent eval scenarios (happy path, Hinglish, prompt injection, price pressure, double-booking, missing fields).
4. **Quality Gates:** Both GitHub Actions CI workflows (`backend-ci.yml`, `android-ci.yml`) green with all coverage and lint checks passing.

---

## 6. Risks & Mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| **Groq Free-Tier Rate Limits** (e.g., 30 RPM, 8K–15K TPM on some models, 100K–500K TPD) | Chat stalls or fails under multi-turn testing | Compact system prompt + sliding 12-turn window + DB-cached lead summary; retry with `retry-after` jitter; fallback to `llama-3.1-8b-instant` (500K TPD) or graceful escalation message with `+91-9990984545` |
| **3D `.glb` Asset Size & Mid-Range GPU Budget** | APK bloat or `< 30 fps` frame drops | Compress `.glb` meshes with Draco/quantization (`< 1.5 MB`/asset), lazy-load textures, share materials across instances, cap active lights |
| **LLM Hallucinating Prices, Timelines, or User IDs** | Brand/trust damage or IDOR vulnerability | Inject `user_id` exclusively from verified JWT; enforce Pydantic schemas on tool args; prompt guardrails + eval assertions forbidding binding quotes |
| **Offline-to-Online 2D Design Drift** | Lost edits or invalid server layouts | Versioned `schemaVersion: 1` JSON validated identically client-side and server-side; Room `PENDING` queue with explicit conflict/retry state |

---

## 7. MVP Cut Line

### In Scope (MVP — Phases 3–11)
- Email/password JWT Auth + `customer` / `designer` / `admin` RBAC
- Seeded CasaOro Catalog (all verified categories + `.glb` + 2D top-view symbols)
- 2D Room Planner (drag, rotate, resize, grid snap, collision/clearance warnings, undo/redo, offline draft + cloud save)
- One-tap 3D Viewer (orbit, zoom, tap-to-select, finish swap from same Layout JSON)
- Oro AI Concierge (Groq tool calling + SSE streaming + 6 server tools + guardrails + 20+ evals)
- Transactional Call Booking + FCM push notifications
- In-app Admin Console (leads + AI brief, bookings management, catalog CRUD, user roles)

### Post-Core Differentiators (Phase 12, strictly ordered after MVP stability)
1. **12a:** AI Design Suggestions ("Suggest a layout" validated JSON placements)
2. **12b:** Live Budget Estimator (indicative item + finish breakdown)
3. **12c:** 4-Step Project Tracker (visible to Customer, updated by Admin/Designer)
4. **12d:** Design Export (PDF plan + 3D snapshot + item list, WhatsApp share intent)
5. **12e:** AR "Place in Your Room" via `arsceneview` (single item)
6. **12f:** Room-Photo Style Detection (vision pre-fill)

### Explicitly Out of Scope
- Online payments / checkout / GST invoicing
- Live factory ERP / raw material inventory tracking
- Multi-language localization beyond Oro's English/Hinglish mirroring
- iOS client and standalone web admin portal
