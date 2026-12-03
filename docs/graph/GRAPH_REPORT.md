# Graph Report - oron_mvp  (2026-12-04)

## Corpus Check
- Corpus is ~30,990 words - fits in a single context window. You may not need a graph.

## Summary
- 515 nodes · 1092 edges · 32 communities (14 shown, 18 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 113 edges (avg confidence: 0.93)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Auth, RBAC & User Services
- Auth, RBAC & User Services
- Architecture & API Specs
- Catalog Models, Repo & Seed
- Auth, RBAC & User Services
- Auth, RBAC & User Services
- Android Compose Baseline
- Auth, RBAC & User Services
- Auth, RBAC & User Services
- Auth, RBAC & User Services
- Android Compose Baseline
- Auth, RBAC & User Services
- Backend Core & Migrations
- Auth, RBAC & User Services
- Catalog Models, Repo & Seed
- Android Compose Baseline
- Auth, RBAC & User Services
- Android Compose Baseline
- Backend Core & Migrations
- Architecture & API Specs
- Backend Core & Migrations

## God Nodes (most connected - your core abstractions)
1. `User` - 33 edges
2. `AppError` - 27 edges
3. `UserRole` - 26 edges
4. `AuthService` - 26 edges
5. `Settings` - 24 edges
6. `UserRepository` - 24 edges
7. `get_db()` - 21 edges
8. `logout()` - 17 edges
9. `get_settings()` - 17 edges
10. `create_app()` - 17 edges

## Surprising Connections (you probably didn't know these)
- `AuthService` --implements--> `ADR-004 Auth, Refresh Rotation & RBAC`  [INFERRED]
  backend/app/services/auth_service.py → docs/adr/004-auth-jwt-rotation-and-rbac.md
- `require_role()` --implements--> `ADR-004 Auth, Refresh Rotation & RBAC`  [INFERRED]
  backend/app/core/deps.py → docs/adr/004-auth-jwt-rotation-and-rbac.md
- `seed_database()` --implements--> `The Casaoro & Orion Furniture`  [INFERRED]
  backend/app/db/seed.py → docs/CLIENT_CONTEXT.md
- `create_app()` --implements--> `REST & SSE API Reference (/api/v1)`  [INFERRED]
  backend/app/main.py → docs/API.md
- `CatalogService` --references--> `The Casaoro & Orion Furniture`  [INFERRED]
  backend/app/services/catalog_service.py → docs/CLIENT_CONTEXT.md

## Import Cycles
- None detected.

## Communities (32 total, 18 thin omitted)

### Community 0 - "Auth, RBAC & User Services"
Cohesion: 0.06
Nodes (19): Settings, get_current_user(), require_role(), _role_guard(), AppError, InMemoryRateLimiter, limit_by_ip(), _dependency() (+11 more)

### Community 1 - "Auth, RBAC & User Services"
Cohesion: 0.06
Nodes (16): login(), logout(), refresh(), register(), get_settings(), hash_password(), verify_password(), LoginRequest (+8 more)

### Community 2 - "Architecture & API Specs"
Cohesion: 0.05
Nodes (19): downgrade(), upgrade(), check_database_ready(), configure_logging(), create_app(), health_ready(), lifespan(), client() (+11 more)

### Community 3 - "Catalog Models, Repo & Seed"
Cohesion: 0.09
Nodes (10): get_item(), list_categories(), list_items(), get_db(), CatalogItemListResponse, CatalogItemOut, CategoryOut, ItemFinishOut (+2 more)

### Community 4 - "Auth, RBAC & User Services"
Cohesion: 0.10
Nodes (8): delete_device_token(), get_me(), register_device_token(), update_me(), DeviceTokenRequest, DeviceTokenResponse, UpdateMeRequest, UserService

### Community 5 - "Auth, RBAC & User Services"
Cohesion: 0.07
Nodes (29): build, container_name, depends_on, env_file, environment, ports, context, dockerfile (+21 more)

### Community 6 - "Android Compose Baseline"
Cohesion: 0.09
Nodes (3): BaselineUiTest, MainActivity, StudioBootstrapScreen()

### Community 7 - "Auth, RBAC & User Services"
Cohesion: 0.13
Nodes (3): DeviceToken, User, UserRepository

### Community 8 - "Auth, RBAC & User Services"
Cohesion: 0.15
Nodes (3): SeedCatalogItem, SeedFinish, utc_now()

### Community 9 - "Auth, RBAC & User Services"
Cohesion: 0.13
Nodes (8): ErrorBody, ErrorDetail, ErrorEnvelope, register_exception_handlers(), handle_app_error(), handle_validation_error(), test_require_role_enforces_rbac(), fake_user()

### Community 10 - "Android Compose Baseline"
Cohesion: 0.10
Nodes (19): build, maxIssues, complexity, LongMethod, TooManyFunctions, active, ignoreAnnotated, active (+11 more)

### Community 11 - "Auth, RBAC & User Services"
Cohesion: 0.19
Nodes (7): main(), seed_database(), Category, test_login_logout_profile_and_device_tokens(), test_logout_rejects_foreign_refresh_token_and_unknown_refresh(), test_register_ignores_client_role_and_rotates_tokens(), test_seed_idempotency_and_catalog_filtering()

### Community 12 - "Backend Core & Migrations"
Cohesion: 0.18
Nodes (4): do_run_migrations(), run_async_migrations(), run_migrations_offline(), run_migrations_online()

### Community 13 - "Auth, RBAC & User Services"
Cohesion: 0.17
Nodes (3): Base, ItemFinish, RefreshToken

## Knowledge Gaps
- **2 isolated node(s):** `casaoro-studio-backend`, `Design System (Warm Luxury Light/Dark)`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 252 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **18 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `User` connect `Auth, RBAC & User Services` to `Auth, RBAC & User Services`, `Auth, RBAC & User Services`, `Auth, RBAC & User Services`, `Auth, RBAC & User Services`, `Auth, RBAC & User Services`, `Auth, RBAC & User Services`, `Auth, RBAC & User Services`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Are the 10 inferred relationships involving `User` (e.g. with `logout()` and `delete_device_token()`) actually correct?**
  _`User` has 10 INFERRED edges - model-reasoned connections that need verification._
- **What connects `casaoro-studio-backend`, `Design System (Warm Luxury Light/Dark)` to the rest of the system?**
  _2 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Auth, RBAC & User Services` be split into smaller, more focused modules?**
  _Cohesion score 0.055534987041836355 - nodes in this community are weakly interconnected._
- **Why does `AppError` connect `Auth, RBAC & User Services` to `Auth, RBAC & User Services`, `Catalog Models, Repo & Seed`, `Auth, RBAC & User Services`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Are the 6 inferred relationships involving `AppError` (e.g. with `InMemoryRateLimiter` and `AuthService`) actually correct?**
  _`AppError` has 6 INFERRED edges - model-reasoned connections that need verification._
- **Should `Auth, RBAC & User Services` be split into smaller, more focused modules?**
  _Cohesion score 0.06277436347673397 - nodes in this community are weakly interconnected._