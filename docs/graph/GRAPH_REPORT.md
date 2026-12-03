# Graph Report - oron_mvp  (2026-12-03)

## Corpus Check
- Corpus is ~22,012 words - fits in a single context window. You may not need a graph.

## Summary
- 37 nodes · 48 edges · 6 communities (5 shown, 1 thin omitted)
- Extraction: 73% EXTRACTED · 27% INFERRED · 0% AMBIGUOUS · INFERRED: 13 edges (avg confidence: 0.92)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- System Architecture, API & ADRs
- Security, Oro Agent & Governance
- Product Scope & Client Brand
- Product Scope & Client Brand
- Design System, Motion & UI Screens
- Product Scope & Client Brand

## God Nodes (most connected - your core abstractions)
1. `Product Requirements Document (PRD)` - 9 edges
2. `The Casaoro & Orion Furniture` - 5 edges
3. `System Architecture & ERD` - 5 edges
4. `Core Sequence Flows (Auth, Chat, 2D->3D)` - 5 edges
5. `Design System (Warm Luxury Light/Dark)` - 5 edges
6. `JWT Auth & RBAC Spec` - 4 edges
7. `REST & SSE API Reference (/api/v1)` - 4 edges
8. `Clickable Screen Inventory (S01-S15)` - 4 edges
9. `AGENTS.md Master Governance` - 4 edges
10. `Shared 2D/3D Layout JSON Contract` - 3 edges

## Surprising Connections (you probably didn't know these)
- `Security & AI Guardrails Rule` --conceptually_related_to--> `ADR-004 Auth, Refresh Rotation & RBAC`  [INFERRED]
  .agent/rules/security.md → docs/adr/004-auth-jwt-rotation-and-rbac.md
- `Design System (Warm Luxury Light/Dark)` --implements--> `Design System & Motion Rule`  [EXTRACTED]
  docs/DESIGN_SYSTEM.md → .agent/rules/design.md
- `ADR-001 Tech Stack & Pinned Versions` --references--> `Context7-Before-Coding Rule`  [EXTRACTED]
  docs/adr/001-tech-stack-and-pinned-versions.md → AGENTS.md
- `Security & AI Guardrails Rule` --conceptually_related_to--> `ADR-003 Groq Tool Calling & Free-Tier Resilience`  [INFERRED]
  .agent/rules/security.md → docs/adr/003-groq-llm-tool-calling-and-rate-limits.md
- `AGENTS.md Master Governance` --references--> `The Casaoro & Orion Furniture`  [EXTRACTED]
  AGENTS.md → docs/CLIENT_CONTEXT.md

## Communities (6 total, 1 thin omitted)

### Community 0 - "System Architecture, API & ADRs"
Cohesion: 0.27
Nodes (5): REST & SSE API Reference (/api/v1), Core Sequence Flows (Auth, Chat, 2D->3D), System Architecture & ERD, JWT Auth & RBAC Spec, Oro AI Design Concierge

### Community 1 - "Security, Oro Agent & Governance"
Cohesion: 0.33
Nodes (5): Code Style & CMD Compatibility Rule, Security & AI Guardrails Rule, Add Endpoint Workflow, New Feature Workflow, Release Check Workflow

### Community 2 - "Product Scope & Client Brand"
Cohesion: 0.33
Nodes (5): AGENTS.md Master Governance, The Casaoro & Orion Furniture, Delhi Showroom & Gurugram Factory, CasaOro Studio MVP Scope, Repository README & CMD Quickstart

### Community 3 - "Product Scope & Client Brand"
Cohesion: 0.33
Nodes (6): 4-Step Design Process, Home Furniture Categories, Interior Design Services, Office Furniture Categories, Personas: Customer, Admin, Designer, Product Requirements Document (PRD)

### Community 4 - "Design System, Motion & UI Screens"
Cohesion: 0.60
Nodes (5): Design System & Motion Rule, Add Screen Workflow, Design System (Warm Luxury Light/Dark), Motion & Lottie Spec, Clickable Screen Inventory (S01-S15)

## Knowledge Gaps
- **9 isolated node(s):** `4-Step Design Process`, `Home Furniture Categories`, `Office Furniture Categories`, `Interior Design Services`, `Delhi Showroom & Gurugram Factory` (+4 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 10 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **1 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Product Requirements Document (PRD)` connect `Product Scope & Client Brand` to `System Architecture, API & ADRs`, `Product Scope & Client Brand`, `Design System, Motion & UI Screens`, `Product Scope & Client Brand`?**
  _High betweenness centrality (0.443) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Product Requirements Document (PRD)` (e.g. with `System Architecture & ERD` and `Clickable Screen Inventory (S01-S15)`) actually correct?**
  _`Product Requirements Document (PRD)` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `4-Step Design Process`, `Home Furniture Categories`, `Office Furniture Categories` to the rest of the system?**
  _9 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Why does `The Casaoro & Orion Furniture` connect `Product Scope & Client Brand` to `Product Scope & Client Brand`, `Design System, Motion & UI Screens`?**
  _High betweenness centrality (0.300) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `System Architecture & ERD` (e.g. with `REST & SSE API Reference (/api/v1)` and `Product Requirements Document (PRD)`) actually correct?**
  _`System Architecture & ERD` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Why does `Design System (Warm Luxury Light/Dark)` connect `Design System, Motion & UI Screens` to `Product Scope & Client Brand`?**
  _High betweenness centrality (0.256) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `Design System (Warm Luxury Light/Dark)` (e.g. with `Motion & Lottie Spec` and `Clickable Screen Inventory (S01-S15)`) actually correct?**
  _`Design System (Warm Luxury Light/Dark)` has 2 INFERRED edges - model-reasoned connections that need verification._