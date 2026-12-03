# ADR-002: Shared 2D/3D Layout JSON Contract (`schemaVersion: 1`)

**Status:** Accepted  
**Date:** 2026-12-03  
**Context:** Customers need to arrange modular furniture in a 2D top-down planner and immediately inspect the exact layout in an interactive 3D room viewer (plus edit finishes in 3D without breaking 2D state).

## Decision
A single versioned JSON document (`schemaVersion: 1`) stored in `designs.layout_json` (`JSONB` in PostgreSQL, string/entity in Room) is the sole source of truth for both views:

```json
{
  "schemaVersion": 1,
  "room": { "w": 360.0, "l": 420.0, "h": 290.0, "unit": "cm", "wallColorHex": "#F5EFE6", "floorMaterial": "warm_oak" },
  "items": [
    { "id": "item_01", "catalogId": "uuid", "x": 90.0, "y": 60.0, "rotation": 0.0, "scale": 1.0, "finishId": "uuid" }
  ]
}
```

- **2D Planner:** Maps `1 cm` to scaled canvas pixels, treats `(0,0)` as top-left inner corner, computes rotated bounding boxes for collision and wall-clearance warnings, and updates `x`, `y`, `rotation`, `scale`, `finishId`.
- **3D Viewer (SceneView 4.60.0):** Converts centimeters to meters (`scale = 0.01f`), centers room around origin (`x_3d = (x - w/2)/100`, `z_3d = (y - l/2)/100`), renders procedural room walls/floor + `.glb` `ModelNode`s, and writes finish swaps back to `finishId` in the same JSON.
- **Validation:** Identical bounds rules (`room.w,l` in `[150, 2000]` cm, `room.h` in `[210, 600]` cm, `scale` in `[0.5, 2.0]`, max 60 items, rotated footprint inside room) run locally before Save and authoritatively via `LayoutValidator` on the FastAPI backend.

## Alternatives Considered
- **Separate 2D and 3D scene graphs:** Rejected due to synchronization bugs and dual persistence complexity.
- **glTF scene export as primary format:** Rejected because full scene meshes are heavy to diff, validate, and edit on a 2D touch grid.

## Consequences
- **Positive:** Guaranteed parity between 2D and 3D, compact payload (`< 10 KB`), trivial Room offline drafts, and easy future AI layout generation (Differentiator 12a emits the same JSON).
- **Negative:** Requires strict schema migration discipline if `schemaVersion: 2` (e.g., L-shaped rooms, doors/windows) is introduced post-MVP.
