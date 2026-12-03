# Design System — CasaOro Studio

**Generated & Verified With:** `.agents/skills/ui-ux-pro-max` (`--design-system`, `--domain typography`, `--stack jetpack-compose`) + programmatic WCAG AA contrast verification  
**Visual Direction:** *Warm Luxury, Calm Craftsmanship* — natural teak/walnut wood tones, warm alabaster & linen surfaces, restrained brushed-gold (*"oro"*) accents, generous breathing room, and editorial serif/sans typography. Zero generic purple/blue AI gradients.

---

## 1. Color System (Light & Dark Themes)

All tokens map directly to Material 3 `ColorScheme` (`com.casaoro.studio.ui.theme`) and avoid hardcoded per-screen hex literals.

### 1.1 Light Mode — *Warm Alabaster & Walnut*

| Semantic Token | Hex | Role / Usage | Verified Contrast |
|---|---|---|---|
| `background` | `#FAF5F2` | Main screen canvas (Warm Alabaster) | Base |
| `surface` | `#FFFFFF` | Elevated cards, sheets, dialogs | Base |
| `surfaceVariant` | `#F3ECE6` | Muted panels, input fills, 2D grid backdrop | Base |
| `onBackground` | `#1C1917` | Primary headings & body copy (Espresso Charcoal) | **16.16:1** on `#FAF5F2` (AAA) |
| `onSurface` | `#1C1917` | Card titles & primary labels | **16.16:1** on `#FFFFFF` |
| `onSurfaceVariant` | `#57534E` | Secondary metadata, dimensions, captions | **7.05:1** on `#FAF5F2` (AAA) |
| `primary` | `#5C4033` | Brand primary actions, active nav, selected borders (Craft Walnut) | **9.39:1** (`#FFFFFF` on Primary) |
| `onPrimary` | `#FFFFFF` | Text/icons on Primary buttons | **9.39:1** |
| `primaryContainer` | `#EDE0D4` | Active chips, subtle walnut tint containers | — |
| `onPrimaryContainer` | `#2C1B12` | Text inside `primaryContainer` | **11.9:1** |
| `secondary` | `#78716C` | Supporting actions, secondary chips (Warm Stone) | — |
| `onSecondary` | `#FFFFFF` | Text/icons on `secondary` | **4.81:1** (AA) |
| `tertiary` (Oro Accent) | `#C98A2C` | Hero CTAs, "Oro" concierge badge, gold highlights | **5.96:1** (`#1C1917` on `#C98A2C`) |
| `onTertiary` | `#1C1917` | Ink on Oro Gold CTA buttons | **5.96:1** |
| `accentText` | `#9A5B06` | Gold text links / badges on white/alabaster | **5.42:1** on `#FFFFFF` (AA) |
| `outline` | `#D6CEC6` | Dividers, card hairlines, 2D planner grid lines | — |
| `outlineVariant` | `#E8E1DA` | Subtle list separators | — |
| `error` | `#B91C1C` | Collision warnings, form validation errors | **6.47:1** on `#FFFFFF` (AA) |
| `onError` | `#FFFFFF` | Text/icons on `error` surfaces | **6.47:1** |
| `success` | `#166534` | Slot confirmed, layout synced badges | **7.13:1** on `#FFFFFF` (AAA) |
| `warning` | `#B45309` | Wall-clearance caution on 2D planner | **5.02:1** on `#FFFFFF` (AA) |

### 1.2 Dark Mode — *Deep Espresso & Brushed Oro*

| Semantic Token | Hex | Role / Usage | Verified Contrast |
|---|---|---|---|
| `background` | `#181411` | Main screen canvas (Deep Espresso) | Base |
| `surface` | `#221D19` | Cards, bottom sheets, top bars (Dark Walnut) | Base |
| `surfaceVariant` | `#2E2722` | Input fields, recessed containers, 2D dark grid | Base |
| `onBackground` | `#F5EFEA` | Primary headings & body copy (Warm Ivory) | **16.06:1** on `#181411` (AAA) |
| `onSurface` | `#F5EFEA` | Card titles & primary labels | **14.3:1** on `#221D19` |
| `onSurfaceVariant` | `#C7BEB6` | Secondary metadata, dimensions, captions | **9.12:1** on `#221D19` (AAA) |
| `primary` | `#D6C4B4` | Primary interactive text/icons in dark mode (Sandstone) | **10.82:1** on `#181411` (AAA) |
| `onPrimary` | `#231914` | Text/icons on `primary` buttons | **10.8:1** |
| `primaryContainer` | `#463329` | Active chips, selected category pill | — |
| `onPrimaryContainer` | `#F5EFEA` | Text inside `primaryContainer` | **10.5:1** |
| `tertiary` (Oro Accent) | `#E5B25D` | Brushed Oro Gold accent & primary highlights | **8.63:1** on `#221D19` (AAA) |
| `onTertiary` | `#1C1917` | Ink on Oro Gold buttons | **8.9:1** |
| `outline` | `#463D36` | Visible card borders & dividers in dark mode | — |
| `outlineVariant` | `#352E29` | Subtle hairlines | — |
| `error` | `#FCA5A5` | Collision warnings & validation error text | **8.80:1** on `#221D19` (AAA) |
| `onError` | `#450A0A` | Text on error containers | — |
| `success` | `#86EFAC` | Booking confirmed & sync healthy | **11.9:1** on `#221D19` |
| `warning` | `#FCD34D` | Wall-clearance caution on 2D dark canvas | **11.5:1** on `#221D19` |

---

## 2. Typography Scale

**Font Pairing (UI UX Pro Max — Classic Editorial):**
- **Display / Editorial Headings:** `Playfair Display` (Regular `400`, Medium `500`, SemiBold `600`, Bold `700`) — used for hero welcome headers, brand wordmark subheads, and section titles.
- **UI / Body / Forms:** `Inter` (Regular `400`, Medium `500`, SemiBold `600`) — high mobile legibility, supports `sp` font scaling cleanly.
- **Dimensions / Numeric Readouts:** `JetBrains Mono` (or `Inter` with `fontFeatureSettings = "tnum"`) — used for room dimensions (`360 × 420 cm`), 4-step indices (`01`–`04`), and indicative INR price ranges.

| Material 3 Role | Font Family | Size (`sp`) | Line Height (`sp`) | Weight | Tracking | Usage |
|---|---|---|---|---|---|---|
| `displaySmall` | Playfair Display | `32` | `40` | `600` | `-0.25` | Hero greetings, Splash wordmark |
| `headlineMedium` | Playfair Display | `24` | `32` | `600` | `0` | Screen headers (*"Designing your dream spaces"*) |
| `headlineSmall` | Playfair Display | `20` | `28` | `600` | `0` | Section headings, Project stage titles |
| `titleLarge` | Inter | `18` | `26` | `600` | `0` | TopAppBar titles, Sheet headers |
| `titleMedium` | Inter | `16` | `24` | `600` | `0.15` | Catalog card titles, Slot cards |
| `bodyLarge` | Inter | `16` | `24` | `400` | `0.25` | Oro chat messages, descriptions |
| `bodyMedium` | Inter | `14` | `20` | `400` | `0.25` | Form helpers, lead brief paragraphs |
| `labelLarge` | Inter | `14` | `20` | `600` | `0.1` | Buttons, primary tabs |
| `labelMedium` | Inter | `12` | `16` | `500` | `0.4` | Category filter chips, status badges |
| `labelSmall` | JetBrains Mono | `11` | `16` | `500` | `0.5` | Dimensions (`180×90×75 cm`), Step `01..04` |

---

## 3. Spacing, Layout & Shape Tokens

Based on a strict **4/8dp spacing rhythm** (`ui-ux-pro-max` Jetpack Compose guidelines):

| Token | Value | Usage |
|---|---|---|
| `spaceXs` | `4.dp` | Tight icon-to-label gap, swatch spacing |
| `spaceSm` | `8.dp` | Compact card inner gaps, chip rows |
| `spaceMd` | `16.dp` | Standard screen horizontal gutter (`phone`), card padding |
| `spaceLg` | `24.dp` | Section vertical separation, tablet horizontal gutter |
| `spaceXl` | `32.dp` | Hero vertical breathing room |
| `touchTargetMin` | `48.dp` | Minimum clickable bounds for ALL buttons, chips, icons, and 2D handles |
| `radiusSm` | `8.dp` | Filter chips, dimension pills, text inputs |
| `radiusMd` | `14.dp` | Catalog cards, chat bubbles, slot cards |
| `radiusLg` | `24.dp` | Bottom sheets, modal dialogs, hero promo cards |
| `borderHairline` | `1.dp` | Card outlines (`outlineVariant`) in both light and dark modes |

- **Safe Areas & Window Insets:** Every screen respects `WindowInsets.safeDrawing` (`statusBarsPadding()`, `navigationBarsPadding()`, `imePadding()` on Auth and Oro Chat).
- **Readable Text Measure:** On tablets/foldables (`>= 600.dp`), forms and Oro chat threads cap max content width at `640.dp` centered; Catalog and Admin grids adapt from `2` columns (`phone`) to `3–4` columns (`tablet`).

---

## 4. Core Component Specifications

1. **Buttons:**
   - *Primary CTA (`CasaOroButton`):* Height `52.dp` (`>= 48.dp`), `radiusMd`, `primary` fill (or `tertiary` Oro Gold for high-priority *"View in 3D"* / *"Book Designer Call"* actions).
   - *Secondary (`CasaOroOutlinedButton`):* `1.dp` `outline` border, transparent fill, `onBackground` label.
2. **Catalog Item Card (`CatalogCard`):**
   - `surface` background + `1.dp` `outlineVariant` border (avoid heavy drop shadows; clean Swiss-editorial elevation).
   - Shows top-down/product image (`16:10`), exact category chip, title, `W×D×H cm` mono badge, finish dots (max 4 + `+n`), and indicative INR band (`"Indicative: ₹..."`).
   - Supports `Modifier.sharedElement` for image + title transition to Item Detail.
3. **2D Planner Canvas Toolbar & Inspector:**
   - Top bar: Room size pill (`360 × 420 cm`), Undo (`>= 48.dp`), Redo (`>= 48.dp`), Save draft status pill (`Saved` / `Syncing` / `Offline Draft`), and prominent **View in 3D** Oro Gold pill button.
   - Bottom contextual inspector (when an item selected): Rotate `-15°` / `+15°` / `90°`, Scale slider (`0.5x–2.0x`), Finish swatch picker, Duplicate, Delete, and explicit accessibility buttons so drag-only gestures always have tap alternatives.
   - Collision/Wall warning banner: Non-color-only indicator (Warning icon + clear text *"Overlaps Wardrobe — move 12 cm right"* + TalkBack live announcement).
4. **Oro AI Chat Components:**
   - *Oro Bubble:* `surfaceVariant` fill, `radiusMd` with subtle Oro Gold left accent bar (`3.dp`), never generic purple AI gradients.
   - *User Bubble:* `primaryContainer` fill, right-aligned.
   - *Inline Slot Card:* Spring-animated horizontal cards showing Designer name/role, date, time window, and 1-tap **Confirm Slot** CTA.
   - *Trust Disclaimer Chip:* Persistent subtle footer *"Indicative guidance · Confirm final specs with a CasaOro designer"*.
5. **Standard State Views (Mandatory on Every Screen):**
   - `CasaOroLoadingState`: Warm skeleton shimmer matching exact card geometry (never blank spinner-only screens).
   - `CasaOroEmptyState`: Lottie vector illustration (`< 150 KB`) + editorial title + 1 clear CTA.
   - `CasaOroErrorState`: Concise message + Retry button + fallback WhatsApp/Call link (`+91-9990984545`) for critical booking/chat paths.
   - `CasaOroOfflineBanner`: Non-blocking top amber banner indicating offline mode with cached Room data status.

---

## 5. Accessibility & Anti-Patterns

- **Iconography:** Vector-only icons (`Icons.Rounded` / Phosphor-style custom SVGs). **Never** use emojis (`🛋️`, `🎨`, `🚀`) as structural UI icons.
- **TalkBack Semantics:** Every icon button, swatch dot, 2D canvas furniture item (announcing `"Modular Kitchen L-Unit at X 90 cm, Y 60 cm, rotation 0 degrees, warning: near wall"`), and 3D selected node exposes explicit `contentDescription` and state (`selected`, `disabled`).
- **Color Independence:** Collision, wall-clearance, and booking statuses always combine icon + text + color.
- **Anti-Patterns Explicitly Forbidden:**
  - Generic purple/neon AI gradients on chat or onboarding screens.
  - Unreadable low-contrast grey text (`#9CA3AF` on white).
  - Drag-only canvas controls with no button-based rotation/nudge fallback.
  - Defaulting empty/error/offline states to blank white screens or hardcoded mock items.
