# Graph Report - oron_mvp  (2026-12-04)

## Corpus Check
- Corpus is ~40,963 words - fits in a single context window. You may not need a graph.

## Summary
- 1030 nodes · 2358 edges · 93 communities (34 shown, 59 thin omitted)
- Extraction: 94% EXTRACTED · 6% INFERRED · 0% AMBIGUOUS · INFERRED: 149 edges (avg confidence: 0.9)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Android Feature Screens & ViewModels
- Android Network, Room & Token Storage
- Android Feature Screens & ViewModels
- Android Feature Screens & ViewModels
- Android Network, Room & Token Storage
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- Android Feature Screens & ViewModels
- Architecture, Specs & Tests
- Android Feature Screens & ViewModels
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- Android Feature Screens & ViewModels
- Android Network, Room & Token Storage
- Android Feature Screens & ViewModels
- FastAPI Backend Services & Auth
- Architecture, Specs & Tests
- Architecture, Specs & Tests
- Android Feature Screens & ViewModels
- Android Feature Screens & ViewModels
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- Android Network, Room & Token Storage
- FastAPI Backend Services & Auth
- Architecture, Specs & Tests
- Android Feature Screens & ViewModels
- FastAPI Backend Services & Auth
- Architecture, Specs & Tests
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- Android Theme, Motion & Components
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- Architecture, Specs & Tests
- Android Theme, Motion & Components
- Architecture, Specs & Tests
- Architecture, Specs & Tests
- FastAPI Backend Services & Auth
- FastAPI Backend Services & Auth
- Architecture, Specs & Tests
- Architecture, Specs & Tests
- Android Feature Screens & ViewModels
- Architecture, Specs & Tests
- Architecture, Specs & Tests
- Architecture, Specs & Tests
- Architecture, Specs & Tests
- Architecture, Specs & Tests

## God Nodes (most connected - your core abstractions)
1. `UserProfile` - 34 edges
2. `User` - 33 edges
3. `AppResult` - 30 edges
4. `AppError` - 27 edges
5. `UserRole` - 26 edges
6. `AuthService` - 26 edges
7. `Settings` - 24 edges
8. `UserRepository` - 24 edges
9. `AppThemeMode` - 21 edges
10. `AuthRepository` - 21 edges

## Surprising Connections (you probably didn't know these)
- `AuthService` --implements--> `ADR-004 Auth, Refresh Rotation & RBAC`  [INFERRED]
  backend/app/services/auth_service.py → docs/adr/004-auth-jwt-rotation-and-rbac.md
- `TokenRefreshAuthenticator` --implements--> `ADR-004 Auth, Refresh Rotation & RBAC`  [INFERRED]
  android/app/src/main/java/com/casaoro/studio/core/network/AuthInterceptors.kt → docs/adr/004-auth-jwt-rotation-and-rbac.md
- `CasaOroNavHost()` --implements--> `Clickable Screen Inventory (S01-S15)`  [INFERRED]
  android/app/src/main/java/com/casaoro/studio/ui/navigation/CasaOroNav.kt → docs/SCREEN_INVENTORY.md
- `CasaOroTheme()` --implements--> `Design System (Warm Luxury Light/Dark)`  [INFERRED]
  android/app/src/main/java/com/casaoro/studio/ui/theme/Theme.kt → docs/DESIGN_SYSTEM.md
- `CasaOroEmptyState()` --calls--> `CasaOroButton()`  [INFERRED]
  android/app/src/main/java/com/casaoro/studio/ui/components/StateViews.kt → android/app/src/main/java/com/casaoro/studio/ui/components/CasaOroComponents.kt

## Import Cycles
- None detected.

## Communities (93 total, 59 thin omitted)

### Community 0 - "Android Feature Screens & ViewModels"
Cohesion: 0.08
Nodes (4): ProcessStep, CasaOroDarkPalette, CasaOroLightPalette, CasaOroSpacing

### Community 1 - "Android Network, Room & Token Storage"
Cohesion: 0.11
Nodes (19): CatalogItemDto, CatalogItemListResponseDto, CategoryDto, ErrorBodyDto, ErrorDetailDto, ErrorEnvelopeDto, ItemFinishDto, LoginRequestDto (+11 more)

### Community 2 - "Android Feature Screens & ViewModels"
Cohesion: 0.07
Nodes (13): SplashScreen(), AdminPreviewGate(), CasaOroNavHost(), Route, Admin, Auth, Catalog, Home (+5 more)

### Community 3 - "Android Feature Screens & ViewModels"
Cohesion: 0.09
Nodes (4): CatalogViewModel, BaselineUnitTest, CatalogViewModelTest, MainDispatcherRule

### Community 4 - "Android Network, Room & Token Storage"
Cohesion: 0.14
Nodes (6): CatalogDao, CatalogDatabase, CatalogItemEntity, CatalogItemWithFinishes, CategoryEntity, ItemFinishEntity

### Community 5 - "FastAPI Backend Services & Auth"
Cohesion: 0.13
Nodes (7): LoginRequest, LogoutRequest, LogoutResponse, RefreshRequest, RegisterRequest, TokenResponse, AuthService

### Community 6 - "FastAPI Backend Services & Auth"
Cohesion: 0.13
Nodes (14): create_access_token(), create_refresh_token(), decode_token(), hash_password(), hash_token(), _require_jwt_secret(), TokenPayload, verify_password() (+6 more)

### Community 7 - "Android Feature Screens & ViewModels"
Cohesion: 0.12
Nodes (10): CatalogBrowseScreen(), CatalogItemCard(), CatalogItemDetailScreen(), formatInrRange(), CatalogUiState, FinishSwatchDot(), CasaOroEmptyState(), CasaOroErrorState() (+2 more)

### Community 8 - "Architecture, Specs & Tests"
Cohesion: 0.07
Nodes (29): build, container_name, depends_on, env_file, environment, ports, context, dockerfile (+21 more)

### Community 9 - "Android Feature Screens & ViewModels"
Cohesion: 0.12
Nodes (8): ProfileScreen(), StudioHomeScreen(), CasaOroButton(), CasaOroCard(), CasaOroOutlinedButton(), CasaOroSectionHeader(), TrustBadgeRow(), TrustPill()

### Community 10 - "FastAPI Backend Services & Auth"
Cohesion: 0.13
Nodes (7): login(), logout(), refresh(), register(), get_settings(), Settings, get_db()

### Community 11 - "FastAPI Backend Services & Auth"
Cohesion: 0.09
Nodes (4): create_engine(), InMemoryRateLimiter, limit_by_ip(), _dependency()

### Community 12 - "Android Feature Screens & ViewModels"
Cohesion: 0.14
Nodes (6): BaselineUiTest, AuthScreen(), AuthUiState, CasaOroTheme(), ComposeScreensRobolectricTest, Design System (Warm Luxury Light/Dark)

### Community 13 - "Android Network, Room & Token Storage"
Cohesion: 0.18
Nodes (9): AppResult, Error, Success, CatalogItem, CatalogLoadResult, Category, ItemFinish, CatalogRepository (+1 more)

### Community 14 - "Android Feature Screens & ViewModels"
Cohesion: 0.18
Nodes (10): TokenStorage, AuthRepositoryImpl, CatalogRepositoryImpl, toAppError(), UserRepositoryImpl, AppThemeMode, DARK, LIGHT (+2 more)

### Community 17 - "Architecture, Specs & Tests"
Cohesion: 0.09
Nodes (21): build, maxIssues, complexity, LongMethod, TooManyFunctions, active, ignoreAnnotated, active (+13 more)

### Community 18 - "Android Feature Screens & ViewModels"
Cohesion: 0.18
Nodes (4): UserProfile, AuthRepository, FakeAuthRepository, sampleCustomer()

### Community 19 - "Android Feature Screens & ViewModels"
Cohesion: 0.15
Nodes (3): ProfileUiState, ProfileViewModel, StatusFlags

### Community 20 - "FastAPI Backend Services & Auth"
Cohesion: 0.20
Nodes (5): DeviceTokenRequest, DeviceTokenResponse, UpdateMeRequest, UserProfile, UserService

### Community 21 - "FastAPI Backend Services & Auth"
Cohesion: 0.13
Nodes (8): check_database_ready(), create_app(), health_ready(), lifespan(), test_health_ok_returns_request_id(), test_health_ready_ok_when_db_responds(), override_get_db(), test_health_ready_returns_503_when_db_fails()

### Community 23 - "FastAPI Backend Services & Auth"
Cohesion: 0.18
Nodes (6): CatalogItemListResponse, CatalogItemOut, CategoryOut, ItemFinishOut, CatalogService, _to_item_out()

### Community 24 - "FastAPI Backend Services & Auth"
Cohesion: 0.12
Nodes (6): get_current_user(), require_role(), _role_guard(), AppError, test_require_role_enforces_rbac(), fake_user()

### Community 25 - "Android Network, Room & Token Storage"
Cohesion: 0.19
Nodes (3): AuthHeaderInterceptor, SessionEventBus, TokenRefreshAuthenticator

### Community 26 - "FastAPI Backend Services & Auth"
Cohesion: 0.16
Nodes (4): Base, ItemFinish, DeviceToken, utc_now()

### Community 29 - "FastAPI Backend Services & Auth"
Cohesion: 0.18
Nodes (4): delete_device_token(), get_me(), register_device_token(), update_me()

### Community 30 - "Architecture, Specs & Tests"
Cohesion: 0.18
Nodes (4): do_run_migrations(), run_async_migrations(), run_migrations_offline(), run_migrations_online()

### Community 31 - "FastAPI Backend Services & Auth"
Cohesion: 0.19
Nodes (3): get_item(), list_categories(), list_items()

### Community 32 - "FastAPI Backend Services & Auth"
Cohesion: 0.15
Nodes (4): main(), seed_database(), SeedCatalogItem, SeedFinish

### Community 34 - "FastAPI Backend Services & Auth"
Cohesion: 0.21
Nodes (3): downgrade(), upgrade(), Category

### Community 37 - "Android Theme, Motion & Components"
Cohesion: 0.17
Nodes (3): MotionDuration, MotionEasing, MotionSpring

### Community 38 - "Architecture, Specs & Tests"
Cohesion: 0.20
Nodes (4): client(), db_session(), get_test_settings(), reset_rate_limiter()

### Community 40 - "FastAPI Backend Services & Auth"
Cohesion: 0.27
Nodes (5): ErrorBody, ErrorDetail, ErrorEnvelope, handle_app_error(), handle_validation_error()

### Community 43 - "Architecture, Specs & Tests"
Cohesion: 0.39
Nodes (4): test_login_logout_profile_and_device_tokens(), test_logout_rejects_foreign_refresh_token_and_unknown_refresh(), test_register_ignores_client_role_and_rotates_tokens(), test_seed_idempotency_and_catalog_filtering()

### Community 50 - "Architecture, Specs & Tests"
Cohesion: 0.50
Nodes (4): REST & SSE API Reference (/api/v1), System Architecture & ERD, The Casaoro & Orion Furniture, Product Requirements Document (PRD)

## Knowledge Gaps
- **14 isolated node(s):** `CUSTOMER`, `DESIGNER`, `ADMIN`, `SYSTEM`, `LIGHT` (+9 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 407 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **59 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `AuthService` connect `FastAPI Backend Services & Auth` to `FastAPI Backend Services & Auth`, `FastAPI Backend Services & Auth`, `FastAPI Backend Services & Auth`, `FastAPI Backend Services & Auth`, `FastAPI Backend Services & Auth`, `FastAPI Backend Services & Auth`, `Android Network, Room & Token Storage`?**
  _High betweenness centrality (0.404) - this node is a cross-community bridge._
- **Are the 10 inferred relationships involving `User` (e.g. with `logout()` and `delete_device_token()`) actually correct?**
  _`User` has 10 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CUSTOMER`, `DESIGNER`, `ADMIN` to the rest of the system?**
  _14 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Android Feature Screens & ViewModels` be split into smaller, more focused modules?**
  _Cohesion score 0.0783673469387755 - nodes in this community are weakly interconnected._
- **Why does `TokenRefreshAuthenticator` connect `Android Network, Room & Token Storage` to `Android Network, Room & Token Storage`, `Architecture, Specs & Tests`, `Android Feature Screens & ViewModels`, `Architecture, Specs & Tests`?**
  _High betweenness centrality (0.400) - this node is a cross-community bridge._
- **Are the 6 inferred relationships involving `AppError` (e.g. with `InMemoryRateLimiter` and `AuthService`) actually correct?**
  _`AppError` has 6 INFERRED edges - model-reasoned connections that need verification._
- **Should `Android Network, Room & Token Storage` be split into smaller, more focused modules?**
  _Cohesion score 0.10801393728222997 - nodes in this community are weakly interconnected._