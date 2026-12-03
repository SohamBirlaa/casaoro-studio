# Motion & Animation Specification — CasaOro Studio

**Verified Against:** Context7 Jetpack Compose Animation (`SharedTransitionLayout`, `AnimatedContent`, `spring`) and Lottie-Compose `6.7.1` (`rememberLottieComposition`, `LottieAnimation`).  
**Design Principle:** *Calm, architectural, tactile* — motion communicates physical space (lifting from a 2D floorplan into 3D) and craftsmanship, never flashy arcade bounce.

---

## 1. Motion Tokens (`com.casaoro.studio.ui.motion`)

### 1.1 Duration Tokens

| Token | Value (`ms`) | Usage |
|---|---|---|
| `MotionDuration.Micro` | `100` | Press ripples, swatch selection ring, toggle thumb snap |
| `MotionDuration.Short` | `200` | Chip filter transitions, snackbar/banner enter-exit, list item fade |
| `MotionDuration.Medium` | `350` | Screen transitions, bottom sheet expand, shared-element catalog → detail |
| `MotionDuration.Long` | `500` | 2D → 3D camera lift, booking confirmation hero reveal |

### 1.2 Easing & Spring Specs

| Token | Compose Spec | Usage |
|---|---|---|
| `MotionEasing.Standard` | `CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)` | Material 3 emphasized standard transitions (sheet slides, layout shifts) |
| `MotionEasing.Decelerate` | `CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)` | Entering elements (slot cards, modal reveal) |
| `MotionEasing.Accelerate` | `CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)` | Exiting elements (always faster than enter: `Short` exit vs `Medium` enter) |
| `MotionSpring.Snappy` | `spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)` | 2D grid snap feedback, button elevation settle |
| `MotionSpring.Gentle` | `spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow)` | Slot cards springing into chat, shared-element bounds transform |

*(Rule from `ui-ux-pro-max` Jetpack Compose stack: keep all animation orchestration strictly inside `@Composable` UI layer — **never** put animation state/timers inside `ViewModel`s.)*

---

## 2. Core Choreography Specs

### 2.1 Shared-Element Transitions (`SharedTransitionLayout`)
Using Compose `SharedTransitionLayout` + `AnimatedContent` / Navigation Compose `AnimatedVisibilityScope`:
1. **Catalog Card → Item Detail:**
   - Shared keys: `"catalog_image_{itemId}"` and `"catalog_title_{itemId}"`.
   - `boundsTransform` uses `MotionDuration.Medium` (`350 ms`) with `MotionEasing.Standard`.
   - Non-shared metadata (dimensions table, finishes, *"Add to 2D Plan"* CTA) fades in over `200 ms` after `100 ms` delay.
2. **2D Item → 3D Item Highlight:**
   - When a user selects an item in 2D and taps **View in 3D**, the 3D camera smoothly focuses toward that item's `(x_3d, z_3d)` coordinate and pulses a warm Oro Gold selection ring (`#E5B25D`) once over `350 ms`.

### 2.2 2D → 3D "Camera Lift" Transition (No Hard Cut)
- **Trigger:** Tapping **View in 3D** from the 2D Planner.
- **Sequence (`500 ms` total):**
  1. `0–150 ms`: 2D planner toolbar fades out (`MotionEasing.Accelerate`); 2D floorplan card scales subtly (`1.0f → 0.94f`) with perspective tilt hint.
  2. `150–500 ms`: Cross-fade into SceneView `4.60.0` whose camera starts top-down overhead (`pitch = -88°`, matching the 2D plan orientation) and smoothly interpolates via `Animatable` to an architectural 3/4 isometric orbit (`pitch = -38°`, `yaw = 35°`, `MotionEasing.Decelerate`).
  3. Reverse (**Back to 2D**): Camera returns toward overhead (`350 ms`) and cross-fades cleanly back to the 2D canvas.

### 2.3 Oro AI Chat Motion
- **Typing Indicator:** Three warm stone/gold dots pulsing sequentially (`900 ms` loop, amplitude `4.dp`) inside an Oro bubble while waiting for the first SSE token.
- **Streaming Text:** Incoming SSE tokens append smoothly without layout jump (`animateContentSize(MotionSpring.Snappy)` on the bubble container).
- **Message Stagger:** Initial history load staggers visible messages by `35 ms` per item (capped at `6` items so long histories never lag).
- **Slot Cards Spring-In:** When Oro emits `slot_cards` SSE event, the horizontal slot picker enters with vertical slide (`24.dp → 0.dp`) + `MotionSpring.Gentle`.

---

## 3. Lottie Assets (`assets/lottie/` → `android/app/src/main/res/raw/`)

Every Lottie JSON asset MUST be **vector-only, self-contained, and `< 150 KB`**, loaded asynchronously via `rememberLottieComposition(LottieCompositionSpec.RawRes(...))` and rendered with `LottieAnimation(...)`:

| Asset Name | File | Max Size | Loop | Purpose |
|---|---|---|---|---|
| **Splash Brand Mark** | `lottie_casaoro_splash.json` | `< 80 KB` | `1` (plays once) | Subtle architectural line-draw of the CasaOro crest into warm gold fill (`<= 1.2s`) |
| **Empty Designs / Catalog** | `lottie_empty_blueprint.json` | `< 100 KB` | `IterateForever` | Gentle drafting-compass & floorplan outline animation for Empty states |
| **Booking Confirmed** | `lottie_booking_confirmed.json` | `< 120 KB` | `1` (plays once) | Architectural seal + warm gold check celebration after atomic `book_call` success |

---

## 4. Reduced Motion & Accessibility Compliance

We provide a `CompositionLocal` (`LocalReducedMotion`) derived from Android's `Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1.0f) == 0f` (and `AccessibilityManager` preferences):

When `LocalReducedMotion.current == true`:
1. **Durations collapse to `0 ms`** (or `100 ms` subtle opacity cross-fade only — zero spatial translation, zero scale bounce, zero parallax).
2. **2D → 3D Camera Lift:** Opens directly at the target 3/4 isometric camera angle with an instant `100 ms` cross-fade.
3. **Lottie Animations:** Render at static `progress = 1f` (final frame, `isPlaying = false`) for Splash and Booking Confirmed, and static `progress = 0.5f` for Empty states.
4. **Chat & Slot Cards:** Render immediately without stagger or spring offset.
