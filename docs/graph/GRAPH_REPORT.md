# Graph Report - oron_mvp  (2026-12-04)

## Corpus Check
- Corpus is ~24,600 words - fits in a single context window. You may not need a graph.

## Summary
- 273 nodes · 322 edges · 28 communities (11 shown, 17 thin omitted)
- Extraction: 95% EXTRACTED · 5% INFERRED · 0% AMBIGUOUS · INFERRED: 16 edges (avg confidence: 0.9)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- FastAPI Backend & Migrations
- FastAPI Backend & Migrations
- FastAPI Backend & Migrations
- Android Compose & Tests
- Android Compose & Tests
- Android Compose & Tests
- FastAPI Backend & Migrations
- FastAPI Backend & Migrations
- Infra & CI Pipelines
- Android Compose & Tests
- Android Compose & Tests
- FastAPI Backend & Migrations
- FastAPI Backend & Migrations
- Android Compose & Tests
- Design System & UI Screens
- Architecture, PRD & Governance
- Architecture, PRD & Governance

## God Nodes (most connected - your core abstractions)
1. `create_app()` - 15 edges
2. `get_settings()` - 9 edges
3. `register_exception_handlers()` - 7 edges
4. `postgres` - 7 edges
5. `backend` - 7 edges
6. `backend-quality-and-tests` - 6 edges
7. `check_database_ready()` - 6 edges
8. `lifespan()` - 6 edges
9. `steps` - 5 edges
10. `postgres` - 5 edges

## Surprising Connections (you probably didn't know these)
- `create_app()` --implements--> `REST & SSE API Reference (/api/v1)`  [INFERRED]
  backend/app/main.py → docs/API.md
- `CasaOroApp` --implements--> `ADR-001 Tech Stack & Pinned Versions`  [INFERRED]
  android/app/src/main/java/com/casaoro/studio/CasaOroApp.kt → docs/adr/001-tech-stack-and-pinned-versions.md
- `GitHub Actions Android CI` --conceptually_related_to--> `ADR-001 Tech Stack & Pinned Versions`  [INFERRED]
  .github/workflows/android-ci.yml → docs/adr/001-tech-stack-and-pinned-versions.md
- `AGENTS.md Master Governance` --references--> `Execution Roadmap (Phases 2-14)`  [INFERRED]
  AGENTS.md → docs/ROADMAP.md
- `create_app()` --calls--> `get_settings()`  [EXTRACTED]
  backend/app/main.py → backend/app/core/config.py

## Import Cycles
- None detected.

## Communities (28 total, 17 thin omitted)

### Community 0 - "FastAPI Backend & Migrations"
Cohesion: 0.07
Nodes (8): do_run_migrations(), run_async_migrations(), run_migrations_offline(), run_migrations_online(), get_settings(), Settings, Base, create_engine()

### Community 1 - "FastAPI Backend & Migrations"
Cohesion: 0.09
Nodes (10): check_database_ready(), get_db(), configure_logging(), create_app(), health_ready(), lifespan(), test_health_ok_returns_request_id(), test_health_ready_ok_when_db_responds() (+2 more)

### Community 2 - "FastAPI Backend & Migrations"
Cohesion: 0.08
Nodes (23): defaults, env, runs-on, services, steps, run, DATABASE_URL, GROQ_API_KEY (+15 more)

### Community 4 - "Android Compose & Tests"
Cohesion: 0.10
Nodes (20): defaults, runs-on, steps, run, jobs, android-lint-and-unit-tests, name, on (+12 more)

### Community 5 - "Android Compose & Tests"
Cohesion: 0.10
Nodes (19): build, maxIssues, complexity, LongMethod, TooManyFunctions, active, ignoreAnnotated, active (+11 more)

### Community 6 - "FastAPI Backend & Migrations"
Cohesion: 0.15
Nodes (7): AppError, ErrorBody, ErrorDetail, ErrorEnvelope, register_exception_handlers(), handle_app_error(), handle_validation_error()

### Community 7 - "FastAPI Backend & Migrations"
Cohesion: 0.12
Nodes (16): GitHub Actions Backend CI, build, container_name, depends_on, env_file, environment, ports, context (+8 more)

### Community 8 - "Infra & CI Pipelines"
Cohesion: 0.14
Nodes (14): POSTGRES_DB, POSTGRES_PASSWORD, POSTGRES_USER, interval, retries, test, timeout, container_name (+6 more)

### Community 9 - "Android Compose & Tests"
Cohesion: 0.27
Nodes (6): CasaOroApp, GitHub Actions Android CI, REST & SSE API Reference (/api/v1), System Architecture & ERD, The Casaoro & Orion Furniture, Product Requirements Document (PRD)

### Community 11 - "FastAPI Backend & Migrations"
Cohesion: 0.25
Nodes (8): POSTGRES_DB, POSTGRES_PASSWORD, POSTGRES_USER, env, image, options, ports, postgres

### Community 14 - "Design System & UI Screens"
Cohesion: 0.67
Nodes (3): Design System (Warm Luxury Light/Dark), Motion & Lottie Spec, Clickable Screen Inventory (S01-S15)

## Knowledge Gaps
- **8 isolated node(s):** `casaoro-studio-backend`, `The Casaoro & Orion Furniture`, `Design System (Warm Luxury Light/Dark)`, `Motion & Lottie Spec`, `Execution Roadmap (Phases 2-14)` (+3 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 151 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **17 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `create_app()` connect `FastAPI Backend & Migrations` to `FastAPI Backend & Migrations`, `Android Compose & Tests`, `FastAPI Backend & Migrations`?**
  _High betweenness centrality (0.128) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `create_app()` (e.g. with `lifespan()` and `REST & SSE API Reference (/api/v1)`) actually correct?**
  _`create_app()` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `casaoro-studio-backend`, `The Casaoro & Orion Furniture`, `Design System (Warm Luxury Light/Dark)` to the rest of the system?**
  _8 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `FastAPI Backend & Migrations` be split into smaller, more focused modules?**
  _Cohesion score 0.06685633001422475 - nodes in this community are weakly interconnected._
- **Why does `System Architecture & ERD` connect `Android Compose & Tests` to `FastAPI Backend & Migrations`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Should `FastAPI Backend & Migrations` be split into smaller, more focused modules?**
  _Cohesion score 0.08571428571428572 - nodes in this community are weakly interconnected._
- **Why does `REST & SSE API Reference (/api/v1)` connect `Android Compose & Tests` to `FastAPI Backend & Migrations`?**
  _High betweenness centrality (0.109) - this node is a cross-community bridge._