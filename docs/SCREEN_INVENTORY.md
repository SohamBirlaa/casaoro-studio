# Clickable Screen Inventory & Navigation Map — CasaOro Studio

All routes use type-safe Kotlin Serialization destinations (`Navigation Compose 2.10.2`), role-aware bottom navigation, and explicit **Loading / Empty / Error / Offline** states.

---

## 1. Clickable Navigation Flow (Mermaid)

```mermaid
flowchart TD
    Splash["S01: Splash\n(Token Check + Lottie)"] -->|Unauthenticated| Auth["S02: Login / Register"]
    Splash -->|Authenticated| MainShell["Main Tab Shell"]
    Auth -->|Success| MainShell

    subgraph MainShell["Bottom Navigation (Role-Aware)"]
        Home["S03: Studio Home\n(4-Step Process + Recent Designs)"]
        Catalog["S04: Catalog Browse\n(Home / Office / Interior)"]
        Planner["S06: 2D Room Planner\n(Canvas + Undo/Redo + Sync)"]
        Chat["S08: Oro AI Concierge\n(SSE Stream + Slot Cards)"]
        AdminTab["S11: Admin Console\n(Admin & Designer Only)"]
        Profile["S15: Profile & Settings\n(Theme, Contact, Sign Out)"]
    end

    Home -->|"Tap Explore Catalog"| Catalog
    Home -->|"Tap New / Recent Design"| Planner
    Home -->|"Tap Ask Oro"| Chat
    Home -->|"Tap Book a Call"| Bookings["S09: Consultation Bookings"]

    Catalog -->|"Tap Card (Shared Element)"| ItemDetail["S05: Catalog Item Detail"]
    ItemDetail -->|"Add to 2D Plan"| Planner

    Planner -->|"Tap View in 3D (Camera Lift)"| Viewer3D["S07: 3D Room Viewer (SceneView)"]
    Viewer3D -->|"Back to 2D (Finish Synced)"| Planner
    Planner -->|"Ask Oro About This Room"| Chat

    Chat -->|"Tap Slot Card / Confirm"| Bookings
    Bookings -->|"Tap Confirm Success"| BookingConfirm["S10: Booking Confirmed Sheet"]

    AdminTab --> Leads["S12: Leads & AI Briefs"]
    AdminTab --> AdminBookings["S13: Bookings Calendar & Slots"]
    AdminTab --> AdminCatalog["S14a: Catalog CRUD (Admin)"]
    AdminTab --> AdminUsers["S14b: Users & Roles (Admin)"]
    Leads -->|"Inspect Linked Layout"| Viewer3D
```

---

## 2. Complete Screen Inventory & State Matrix

| ID | Screen Name | Route | Roles Allowed | Key Interactive Actions | Required States (Loading / Empty / Error / Offline) |
|---|---|---|---|---|---|
| **S01** | **Splash** | `Route.Splash` | All | Plays `<80 KB` splash Lottie; validates stored encrypted JWT / refreshes if needed | **Loading:** Splash animation; **Error/Offline:** Proceeds to Login (if no token) or Main Shell with Offline banner (if cached session exists) |
| **S02** | **Auth (Login / Register)** | `Route.Auth` | Public | Tab switch Login ↔ Sign Up, inline field validation, password visibility toggle, password-manager autofill | **Loading:** Button progress indicator; **Empty:** N/A (form); **Error:** Inline field error + top summary; **Offline:** Clear "No internet connection" banner before submit |
| **S03** | **Studio Home** | `Route.Home` | `customer`, `designer`, `admin` | CasaOro 4-step process cards (`01`–`04`), trust strip (`21+ yrs · 4.99★ · 2,488 reviews`), recent designs carousel, quick *"Plan in 2D"* & *"Talk to Oro"* CTAs | **Loading:** Hero + card shimmer; **Empty:** Prompt to start first room plan; **Error:** Retry banner; **Offline:** Shows cached Room designs + offline badge |
| **S04** | **Catalog Browse** | `Route.Catalog` | `customer`, `designer`, `admin` | Group switcher (*Home Furniture*, *Office*, *Interior Services*), exact category chips, search bar, card tap (shared element) | **Loading:** 2-col card skeleton; **Empty:** Lottie blueprint + *"Clear filters"* CTA; **Error:** Retry button; **Offline:** Reads Room cached catalog or shows Offline retry state |
| **S05** | **Catalog Item Detail** | `Route.ItemDetail(itemId)` | `customer`, `designer`, `admin` | Shared-element image/title, `W×D×H cm` specs, material summary, finish swatch preview, indicative INR range, *"Add to 2D Plan"* | **Loading:** Detail skeleton; **Empty:** N/A; **Error:** Back + Retry; **Offline:** Shows Room cached item details |
| **S06** | **2D Room Planner** | `Route.Planner(designId?)` | `customer`, `designer`, `admin` | Room dimensions modal (`cm`/`ft`), catalog drawer, drag/snap/rotate/scale, collision & clearance warnings, Undo/Redo, Save draft, *"View in 3D"* | **Loading:** Canvas skeleton; **Empty:** Empty room grid + *"Add Furniture"* CTA; **Error:** Validation snackbar + highlight offending item; **Offline:** Saves to Room `PENDING` queue with status pill |
| **S07** | **3D Room Viewer** | `Route.Viewer3D(designId)` | `customer`, `designer`, `admin` | Camera-lift entry, SceneView orbit/zoom, tap-to-select item, swap finish swatch (writes back to Layout JSON), *"Back to 2D"* | **Loading:** Progress overlay while `.glb` loads; **Empty:** Empty room shell + *"Add items in 2D"*; **Error:** Fallback card if `.glb` fails; **Offline:** Uses bundled/cached `.glb` assets |
| **S08** | **Oro AI Concierge** | `Route.Chat(sessionId?)` | `customer`, `designer`, `admin` | Attach active design pill, SSE streaming chat, Hinglish support, quick reply chips, spring-in designer slot cards, 1-tap slot booking, escalate to human | **Loading:** Initial greeting skeleton / typing dots; **Empty:** Welcome brief + starter prompts; **Error:** Graceful fallback with direct *"Book Call"* & `+91-9990984545`; **Offline:** Composer disabled + queued notice |
| **S09** | **Consultation Bookings** | `Route.Bookings` | `customer`, `designer`, `admin` | Browse open designer slots by date, pick slot + confirm with idempotency key, view upcoming/past calls, cancel booking | **Loading:** Slot skeleton; **Empty:** Lottie empty + *"Ask Oro or call showroom"*; **Error:** `409 Conflict` slot-taken prompt + auto-refresh slots; **Offline:** Cached upcoming bookings read-only |
| **S10** | **Booking Confirmed Sheet** | Modal on `S08`/`S09` | `customer`, `designer`, `admin` | Plays `<120 KB` Lottie seal celebration, displays date/time/designer & Delhi/Gurugram contact info, *"Done"* / *"View Bookings"* | **Loading/Empty/Error:** Handled prior to sheet presentation; **Offline:** Disabled until confirmed by server |
| **S11** | **Admin Console Hub** | `Route.Admin` | `designer`, `admin` | Role-gated tab (hidden for `customer`); quick metrics (New Leads, Today's Calls) + segmented navigation to S12–S14 | **Loading:** KPI shimmer; **Empty:** Zero-state summary; **Error:** Retry + `403` guard; **Offline:** Cached read-only summary + offline banner |
| **S12** | **Admin Leads & AI Briefs** | `Route.AdminLeads` | `designer`, `admin` | Filter by status/locality, expand Oro AI summary & 9 captured fields, inspect linked 3D design, update lead status | **Loading:** List shimmer; **Empty:** Lottie empty + *"No leads match filter"*; **Error:** Retry; **Offline:** Offline warning banner |
| **S13** | **Admin Bookings & Slots** | `Route.AdminBookings` | `designer`, `admin` | Publish new open slots, confirm/reschedule/cancel bookings (triggers customer FCM push) | **Loading:** Calendar shimmer; **Empty:** *"Publish availability slots"* CTA; **Error:** Conflict alert + refresh; **Offline:** Disabled mutation buttons + offline banner |
| **S14a** | **Admin Catalog CRUD** | `Route.AdminCatalog` | `admin` only | Create/edit catalog items, manage finishes, soft-archive items | **Loading:** Table/list shimmer; **Empty:** *"Add Catalog Item"* CTA; **Error:** Inline field validation; **Offline:** Mutations disabled offline |
| **S14b** | **Admin Users & Roles** | `Route.AdminUsers` | `admin` only | Search users, promote/demote role (`customer` / `designer` / `admin`) | **Loading:** User rows shimmer; **Empty:** *"No matching users"*; **Error:** Permission/validation alert; **Offline:** Read-only/disabled offline |
| **S15** | **Profile & Settings** | `Route.Profile` | `customer`, `designer`, `admin` | View role & account info, toggle Light/Dark/System theme, view verified Delhi Showroom & Gurugram Factory info + WhatsApp `+91-9990984545`, Sign Out (revokes refresh + FCM token) | **Loading:** Profile shimmer; **Empty:** N/A; **Error:** Retry; **Offline:** Shows cached profile & showroom info |

*(Note: Phase 12 Differentiator screens — `Project Tracker (4-Step)`, `Budget Estimator Sheet`, `PDF Export Preview`, and `AR Place-in-Room` — extend S03, S06, and S07 sequentially in Phase 12 after MVP approval.)*
