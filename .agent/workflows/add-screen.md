# Workflow: Add Android Screen (`/add-screen`)

1. Check `docs/DESIGN_SYSTEM.md` and `docs/MOTION.md` (plus `.agents/skills/ui-ux-pro-max` guidance) before designing the layout.
2. Pull current Jetpack Compose / Material 3 / Navigation Compose docs via Context7 MCP.
3. Define immutable UI state (`Loading`, `Success`, `Empty`, `Error`, `Offline`) and user intents in the feature's `ViewModel`.
4. Build stateless Compose components using CasaOro theme tokens, 48dp minimum touch targets, WCAG AA contrast, and TalkBack `contentDescription` labels.
5. Add navigation route and motion transitions (respecting system reduced-motion settings).
6. Write ViewModel unit tests and Compose UI tests, then run `ktlint`, `detekt`, and `./gradlew testDebugUnitTest`.
