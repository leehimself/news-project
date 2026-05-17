# Luxury Editorial Redesign — Design Spec

**Date**: 2026-05-17
**Branch**: `codex/RSS`
**Author**: AI-assisted
**Status**: Approved → implement

## 1. Overview

Redesign the entire news-recommend frontend from the current warm-terracotta aesthetic to a Luxury/Editorial aesthetic. The new design emulates luxury magazines (Vogue, Kinfolk) and luxury brand websites (Chanel, Hermès) — monochromatic with gold accents, strict right angles, cinematic slow motion, and asymmetric editorial layouts.

### Motivation
- Current design has "AI-generated template" feel (generic rounded cards, bright accent colors, cookie-cutter layouts)
- Need a sophisticated, polished look appropriate for a job-interview portfolio
- Remove "AI vibes" through deliberate asymmetry, luxury restraint, and editorial typography

## 2. Design Tokens

### 2.1 Colors
| Token | Value | Usage |
|-------|-------|-------|
| `--bg-primary` | `#F9F8F6` | Page background (warm alabaster) |
| `--bg-secondary` | `#EBE5DE` | Subtle elevation, alternate surfaces |
| `--bg-elevated` | `#F9F8F6` | Card/panel backgrounds |
| `--text-primary` | `#1A1A1A` | Primary text (rich charcoal) |
| `--text-secondary` | `#6C6863` | Secondary/metadata text (warm grey) |
| `--text-muted` | `#A8A4A0` | Disabled/caption text |
| `--text-inverse` | `#F9F8F6` | Text on dark backgrounds |
| `--accent-primary` | `#D4AF37` | Gold — **decorative only**: underlines, borders, hover accents. Never primary text (contrast ratio ~2.5:1, below WCAG AA) |
| `--border-light` | `#1A1A1A` at 10% opacity | Subtle dividers |
| `--border-medium` | `#1A1A1A` at 20% opacity | Medium separators |

Category colors preserved from current system: tech `#0ea5e9`, finance `#f59e0b`, sports `#10b981`, entertainment `#ec4899`, world `#6366f1`.

### 2.2 Typography
- **Headings**: Noto Serif SC — 600/700 weight, tight line-height (1.2-1.4)
- **Body**: Inter (Latin) + system sans-serif (CJK) — 400/500 weight, relaxed line-height (1.75) for comfortable Chinese reading
- **Type scale**:
  - Hero: 32px (mobile) → 48px (desktop)
  - Section title: 24px
  - Card title: 16-18px
  - Body: 14-15px
  - Labels/overlines: 11-12px, uppercase, `letter-spacing: 0.2em`

### 2.3 Border Radius
**All elements: 0px** — universal right angles. Override all Element Plus defaults.

### 2.4 Shadows
Extremely subtle — depth from layering, not prominent drops:
- `--shadow-card`: `0 1px 2px rgba(26,26,26,0.04)`
- `--shadow-elevated`: `0 2px 8px rgba(26,26,26,0.06)`
- `--shadow-hover`: `0 4px 16px rgba(26,26,26,0.08)`

### 2.5 Transitions
Cinematic slow timing:
- `--transition-fast`: 300ms
- `--transition-base`: 500ms
- `--transition-image`: 1500ms (grayscale → color)

## 3. Layout Architecture

### 3.1 Homepage (main change)
New magazine-layered layout:
```
┌──────────────────────────────────────┐
│ NavBar                                │
├──────────────────────────────────────┤
│ Full-width hero card (24 columns)     │  ← magazine cover
├────────────────────┬─────────────────┤
│ Irregular 2-col     │ Hot ranking      │
│ grid (18 cols)     │ (6 cols narrow)  │
├────────────────────┴─────────────────┤
│ Recommended: 3-column cards           │
├──────────────────────────────────────┤
│ Latest: 4-column cards                │  ← higher density
├──────────────────────────────────────┤
│ Footer                                │
└──────────────────────────────────────┘
```

### 3.2 Vertical Grid Lines
4 vertical lines spanning full viewport height, implemented as CSS Grid `::before` pseudo-elements on the main content container (not fixed positioning) to avoid z-index conflicts on mobile. Lines aligned with grid column edges at `#1A1A1A` 10% opacity, 1px wide, pointer-events disabled. Hidden on screens <768px.

### 3.3 Asymmetry
- Hero card: full-width (no offset)
- Two-column section: 18/6 split (not 16/8)
- Content indentation varies by section to break predictability

### 3.4 Noise Texture
Global SVG noise overlay at 2% opacity (`position: fixed`, `pointer-events: none`, `z-index: 9999`) to simulate expensive paper grain.

## 4. Component Specifications

### 4.1 NavBar
- **Background**: `#F9F8F6` solid, `border-bottom: 1px solid var(--border-light)`
- **Logo**: Text-only "热点推荐", 14px letter-spacing, gold decorative dot
- **Nav links**: No background. Hover: thin gold bottom-border (1px), 500ms transition
- **Avatar**: Square 36x36px, no border-radius
- **Dropdown panel**: Rectangle (0px radius), 1px border, no shadow, thin separators
- **Buttons**: Square rectangle, 1px black border (ghost) or black bg (primary)

### 4.2 NewsCard
- **Container**: Rectangle, `border-top: 1px solid var(--border-light)`, transparent bg
- **Image**: `filter: grayscale(1)`, hover `grayscale(0)` with 1500ms transition, `scale(1.02)`. Container adds `will-change: filter` for GPU acceleration. Respect `prefers-reduced-motion`: skip grayscale transition, show color immediately.
- **Category badge**: Rectangle outline (1px border), color from category palette
- **Title**: Noto Serif SC 600, 16px, line-height 1.4, clamp 2 lines
- **Summary**: Inter 400, 13px, `#6C6863`, clamp 2 lines, HTML-stripped
- **Hover**: Shadow elevates subtly, image gains color, title turns charcoal

### 4.3 HotRanking
- **Container**: Transparent bg, `border-left: 1px solid var(--border-light)`
- **Header**: Noto Serif SC 18px, gold decorative short line before title
- **Rank badges**: Square 32x32px, charcoal number
- **Rank #1-3**: Subtle gold accent (left border turns gold)
- **Items**: `border-bottom: 1px solid var(--border-light)` between items

### 4.4 Buttons
- **Primary (solid)**: `#1A1A1A` bg, white text, 0px radius, h-12 (48px)
  - Hover: gold `#D4AF37` layer slides in from left (500ms, cubic-bezier)
  - Shadow deepens on hover
- **Secondary (outline)**: Transparent bg, `1px solid #1A1A1A`
  - Hover: fills to `#1A1A1A`, text inverts to white
- **Ghost/Link**: No bg/border, underline on hover, gold color

### 4.5 Inputs
- **Style**: Bottom-border only (`border-bottom: 1px solid #1A1A1A`), transparent bg, h-12
- **Focus**: Border turns gold `#D4AF37`, no ring/glow
- **Placeholder**: Noto Serif SC italic, `#6C6863` color
- **Labels**: Uppercase, 11px, `letter-spacing: 0.2em`, `#6C6863`

### 4.6 Login / Register Pages
- Single centered column (max-w-md), generous vertical space
- Large Noto Serif SC headline "登录" / "注册" (32px)
- Vertical decorative text label (writing-mode: vertical-rl) on right edge: "SIGN·IN"
- Underline-style inputs (Section 4.5)
- Solid primary button with gold slide effect

### 4.7 NewsDetail Page
- **Title**: Noto Serif SC, 28-36px, bold, with gold decorative line above
- **First paragraph**: Drop-cap (first letter, float-left, 3.5rem, Noto Serif SC, tight line-height)
- **Body**: Inter, 15px, line-height 1.8, max-w-prose
- **Comments**: Top-border separated section, square 40px avatars

### 4.8 Admin Pages
- **Sidebar**: Flat, no rounded corners, 1px right border
- **Table**: Straight corners, charcoal headers, alternating rows
- **Form cards**: Rectangle, border-top accent line for active sections

## 5. Signature Features ("Bold Factors")

1. **Vertical Grid Lines** — 4 fixed lines spanning viewport, visible at desktop
2. **Gold Sliding Button** — Primary button gold-overlay slides from left
3. **Grayscale Image Transition** — All images bw → color on hover (1500ms)
4. **Decorative Lines** — Short horizontal lines (`h-px w-12`) before labels
5. **Drop Caps** — On NewsDetail first paragraph
6. **Noise Texture Overlay** — 2% SVG noise across page
7. **Extreme Type Scale** — Hero headlines 36-48px vs tiny 11px uppercase labels
8. **Layered Shadows** — Subtle shadow elevation on cards/buttons

## 6. Anti-Patterns (Enforced)

- NO rounded corners anywhere (0px radius)
- NO pure black (#000000) or pure white (#FFFFFF)
- NO fast animations (< 300ms)
- NO vibrant colors except category tags
- NO centered-symmetric layouts (asymmetry preferred)
- NO decorative icons (minimal use of Element Plus icons)
- NO gold domination (accent only, never large areas)

## 7. Implementation Plan

### Phase 1: Design System + Core
Files: `design-system.css` (rewrite), `App.vue`, `NavBar.vue`
- Replace all CSS custom properties with luxury palette
- Add Element Plus global overrides for 0px radius, font, shadows
- Add noise texture, grid lines
- Redesign NavBar: flat, square, gold-accented

### Phase 2: Homepage
Files: `Home.vue`, `NewsCard.vue`, `HotRanking.vue`
- New magazine-layered grid layout
- Grayscale image transitions
- Gold decorative elements
- Right-angle cards with top-border separators

### Phase 3: All Remaining Pages (15 files)
Files: `Login.vue`, `Register.vue`, `NewsDetail.vue`, `Profile.vue`,
  `Favorites.vue`, `Search.vue`, `Categories.vue`, `Category.vue`,
  `NewsPublish.vue`, `NewsUpload.vue`, `Admin.vue`, `NewsManagement.vue`,
  `UserManagement.vue`, `OperationLogs.vue`, `CommentSection.vue`, `NotFound.vue`

- Underline-input forms
- Flat rectangular buttons
- Square avatars
- Drop-cap on NewsDetail
- Vertical text labels on Login/Register
- Gold accents throughout

## 8. Risks & Mitigations

| Risk | Mitigation |
|------|------------|
| Element Plus deep overrides break | Test each component, use `!important` sparingly, prefer custom wrappers |
| 0px radius feels too harsh for Chinese audience | Add micro-interactions: subtle border color transitions on hover (e.g. `#1A1A1A` → `#D4AF37`), 1-2px internal padding shifts on focus, warm alabaster background to soften perception |
| Grayscale images may look broken | Add subtle inner border, keep loading state clear. Add `will-change: filter` for GPU acceleration. Respect `prefers-reduced-motion` |
| Gold `#D4AF37` on `#F9F8F6` has low contrast (~2.5:1) | Gold used **exclusively** for decorative elements: borders, underlines, slide overlays. Never as primary text color |
| 21 files is a large change set | Commit per-phase, build after each phase to catch errors |
| Grayscale filter performance on low-end devices | `will-change: filter` on image containers; disable grayscale entirely when `prefers-reduced-motion` is active |

## 9. Success Criteria

- All pages render without visual bugs
- No rounded corners visible
- Gold accent appears only on hover/focus/decorative elements
- Images show grayscale → color transition on hover
- Vertical grid lines visible on desktop (hidden on mobile)
- Noise texture present but subtle
- Zero console errors, zero build warnings
- Works on Chrome, Edge, Firefox
