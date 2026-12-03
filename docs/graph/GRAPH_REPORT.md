# Graph Report - oron_mvp  (2026-12-03)

## Corpus Check
- Corpus is ~18,468 words - fits in a single context window. You may not need a graph.

## Summary
- 34 nodes · 39 edges · 6 communities (4 shown, 2 thin omitted)
- Extraction: 79% EXTRACTED · 21% INFERRED · 0% AMBIGUOUS · INFERRED: 8 edges (avg confidence: 0.91)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- System Architecture, API & ADRs
- Engineering Workflows & UI Rules
- Product Scope & Client Brand
- Product Scope & Client Brand
- Product Scope & Client Brand
- Security, Oro Agent & Governance

## God Nodes (most connected - your core abstractions)
1. `Product Requirements Document (PRD)` - 8 edges
2. `System Architecture & ERD` - 5 edges
3. `The Casaoro & Orion Furniture` - 4 edges
4. `Core Sequence Flows (Auth, Chat, 2D->3D)` - 4 edges
5. `REST & SSE API Reference (/api/v1)` - 4 edges
6. `AGENTS.md Master Governance` - 4 edges
7. `Shared 2D/3D Layout JSON Contract` - 3 edges
8. `JWT Auth & RBAC Spec` - 3 edges
9. `Phase Gate Protocol` - 3 edges
10. `Security & AI Guardrails Rule` - 3 edges

## Surprising Connections (you probably didn't know these)
- `ADR-001 Tech Stack & Pinned Versions` --references--> `Context7-Before-Coding Rule`  [EXTRACTED]
  docs/adr/001-tech-stack-and-pinned-versions.md → AGENTS.md
- `Security & AI Guardrails Rule` --conceptually_related_to--> `ADR-003 Groq Tool Calling & Free-Tier Resilience`  [INFERRED]
  .agent/rules/security.md → docs/adr/003-groq-llm-tool-calling-and-rate-limits.md
- `Security & AI Guardrails Rule` --conceptually_related_to--> `ADR-004 Auth, Refresh Rotation & RBAC`  [INFERRED]
  .agent/rules/security.md → docs/adr/004-auth-jwt-rotation-and-rbac.md
- `AGENTS.md Master Governance` --references--> `The Casaoro & Orion Furniture`  [EXTRACTED]
  AGENTS.md → docs/CLIENT_CONTEXT.md
- `System Architecture & ERD` --implements--> `Product Requirements Document (PRD)`  [INFERRED]
  docs/ARCHITECTURE.md → docs/PRD.md

## Communities (6 total, 2 thin omitted)

### Community 0 - "System Architecture, API & ADRs"
Cohesion: 0.36
Nodes (4): REST & SSE API Reference (/api/v1), Core Sequence Flows (Auth, Chat, 2D->3D), System Architecture & ERD, JWT Auth & RBAC Spec

### Community 1 - "Engineering Workflows & UI Rules"
Cohesion: 0.33
Nodes (6): Code Style & CMD Compatibility Rule, Design System & Motion Rule, Add Endpoint Workflow, Add Screen Workflow, New Feature Workflow, Release Check Workflow

### Community 2 - "Product Scope & Client Brand"
Cohesion: 0.33
Nodes (5): AGENTS.md Master Governance, The Casaoro & Orion Furniture, Delhi Showroom & Gurugram Factory, CasaOro Studio MVP Scope, Repository README & CMD Quickstart

### Community 3 - "Product Scope & Client Brand"
Cohesion: 0.33
Nodes (6): 4-Step Design Process, Home Furniture Categories, Interior Design Services, Office Furniture Categories, Personas: Customer, Admin, Designer, Product Requirements Document (PRD)

## Knowledge Gaps
- **10 isolated node(s):** `4-Step Design Process`, `Home Furniture Categories`, `Office Furniture Categories`, `Interior Design Services`, `Delhi Showroom & Gurugram Factory` (+5 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 11 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **2 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `System Architecture & ERD` connect `System Architecture, API & ADRs` to `Product Scope & Client Brand`?**
  _High betweenness centrality (0.552) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `System Architecture & ERD` (e.g. with `REST & SSE API Reference (/api/v1)` and `Product Requirements Document (PRD)`) actually correct?**
  _`System Architecture & ERD` has 2 INFERRED edges - model-reasoned connections that need verification._
- **What connects `4-Step Design Process`, `Home Furniture Categories`, `Office Furniture Categories` to the rest of the system?**
  _10 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Why does `Product Requirements Document (PRD)` connect `Product Scope & Client Brand` to `System Architecture, API & ADRs`, `Product Scope & Client Brand`, `Product Scope & Client Brand`?**
  _High betweenness centrality (0.538) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `REST & SSE API Reference (/api/v1)` (e.g. with `ADR-005 Booking Concurrency & Idempotency` and `System Architecture & ERD`) actually correct?**
  _`REST & SSE API Reference (/api/v1)` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Why does `Security & AI Guardrails Rule` connect `Security, Oro Agent & Governance` to `Engineering Workflows & UI Rules`?**
  _High betweenness centrality (0.311) - this node is a cross-community bridge._