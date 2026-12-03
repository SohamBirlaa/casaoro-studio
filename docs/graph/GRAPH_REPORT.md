# Graph Report - oron_mvp  (2026-12-03)

## Corpus Check
- Corpus is ~11,338 words - fits in a single context window. You may not need a graph.

## Summary
- 22 nodes · 25 edges · 4 communities
- Extraction: 84% EXTRACTED · 16% INFERRED · 0% AMBIGUOUS · INFERRED: 4 edges (avg confidence: 0.88)
- Token cost: 0 input · 0 output

## Community Hubs (Navigation)
- Client Brand & Process
- Engineering Workflows & UI Rules
- Studio Architecture & Governance
- Studio Architecture & Governance

## God Nodes (most connected - your core abstractions)
1. `The Casaoro & Orion Furniture` - 7 edges
2. `AGENTS.md Master Governance` - 5 edges
3. `Oro AI Design Concierge` - 4 edges
4. `Security & AI Guardrails Rule` - 3 edges
5. `4-Step Design Process` - 2 edges
6. `CasaOro Studio MVP Scope` - 2 edges
7. `Shared 2D/3D Layout JSON Contract` - 2 edges
8. `JWT Auth & RBAC Spec` - 2 edges
9. `Phase Gate Protocol` - 2 edges
10. `Context7-Before-Coding Rule` - 2 edges

## Surprising Connections (you probably didn't know these)
- `Repository README & CMD Quickstart` --references--> `The Casaoro & Orion Furniture`  [EXTRACTED]
  README.md → docs/CLIENT_CONTEXT.md
- `AGENTS.md Master Governance` --references--> `Shared 2D/3D Layout JSON Contract`  [EXTRACTED]
  AGENTS.md → docs/MASTER_PROMPT.md
- `AGENTS.md Master Governance` --references--> `The Casaoro & Orion Furniture`  [EXTRACTED]
  AGENTS.md → docs/CLIENT_CONTEXT.md
- `Security & AI Guardrails Rule` --references--> `Oro AI Design Concierge`  [EXTRACTED]
  .agent/rules/security.md → docs/MASTER_PROMPT.md
- `Security & AI Guardrails Rule` --references--> `JWT Auth & RBAC Spec`  [EXTRACTED]
  .agent/rules/security.md → docs/MASTER_PROMPT.md

## Communities (4 total, 0 thin omitted)

### Community 0 - "Client Brand & Process"
Cohesion: 0.29
Nodes (7): The Casaoro & Orion Furniture, Delhi Showroom & Gurugram Factory, 4-Step Design Process, Home Furniture Categories, Interior Design Services, Office Furniture Categories, CasaOro Studio MVP Scope

### Community 1 - "Engineering Workflows & UI Rules"
Cohesion: 0.33
Nodes (6): Code Style & CMD Compatibility Rule, Design System & Motion Rule, Add Endpoint Workflow, Add Screen Workflow, New Feature Workflow, Release Check Workflow

### Community 2 - "Studio Architecture & Governance"
Cohesion: 0.50
Nodes (3): Git & Phase Discipline Rule, AGENTS.md Master Governance, Repository README & CMD Quickstart

### Community 3 - "Studio Architecture & Governance"
Cohesion: 0.67
Nodes (3): Security & AI Guardrails Rule, JWT Auth & RBAC Spec, Oro AI Design Concierge

## Knowledge Gaps
- **5 isolated node(s):** `Home Furniture Categories`, `Office Furniture Categories`, `Interior Design Services`, `Delhi Showroom & Gurugram Factory`, `Design System & Motion Rule`
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 5 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `Oro AI Design Concierge` connect `Studio Architecture & Governance` to `Client Brand & Process`?**
  _High betweenness centrality (0.512) - this node is a cross-community bridge._
- **What connects `Home Furniture Categories`, `Office Furniture Categories`, `Interior Design Services` to the rest of the system?**
  _5 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Why does `AGENTS.md Master Governance` connect `Studio Architecture & Governance` to `Client Brand & Process`, `Studio Architecture & Governance`?**
  _High betweenness centrality (0.440) - this node is a cross-community bridge._
- **Why does `Security & AI Guardrails Rule` connect `Studio Architecture & Governance` to `Engineering Workflows & UI Rules`?**
  _High betweenness centrality (0.429) - this node is a cross-community bridge._