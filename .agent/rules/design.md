# Rule: Design System & Motion

1. **Visual Direction:** Warm luxury, calm craftsmanship (natural wood, warm alabaster neutrals, restrained gold/"oro" accent, generous whitespace, editorial typography). Support both light and dark modes. Zero generic purple/blue AI gradients.
2. **UI UX Pro Max:** Generate `docs/DESIGN_SYSTEM.md` using `.agents/skills/ui-ux-pro-max` in Phase 2, and audit every screen against it.
3. **Accessibility:** WCAG AA contrast minimum, 48dp minimum touch targets, TalkBack `contentDescription` on every interactive control (including 2D planner furniture items and canvas handles), and scalable typography (`sp`).
4. **Screen States:** Every screen must explicitly implement Loading, Empty, Error, and Offline states.
5. **Motion (`docs/MOTION.md`):**
   - Standard duration tokens: 100ms, 200ms, 350ms, 500ms.
   - Shared-element transitions: catalog card → detail; 2D item → 3D highlight.
   - 2D → 3D transition uses a smooth camera lift, never a hard cut.
   - Lottie animations (`< 150 KB` each) for splash, empty states, and booking confirmation.
   - Respect Android `ANIMATOR_DURATION_SCALE` / reduced-motion preferences.
