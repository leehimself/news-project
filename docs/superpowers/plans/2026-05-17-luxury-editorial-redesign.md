# Luxury Editorial Redesign — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Redesign entire frontend from warm-terracotta to Luxury/Editorial (monochrome+gold, 0px radius, magazine layout, cinematic slow motion).

**Architecture:** Replace design tokens, global overrides → restructure homepage → restyle 15+ pages. Three phases, commit per-phase.

**Tech Stack:** Vue 3 + Vite + Element Plus + CSS custom properties + Noto Serif SC + Inter

---

## Phase 1: Design System + Core Navigation

### Task 1: Rewrite design-system.css

**Files:** `news-recommend-web/src/styles/design-system.css`

**Key changes:** New color palette (#F9F8F6/#1A1A1A/#D4AF37), Inter font, 1.75 line-height, 0px radius tokens, cinematic easing, noise texture, Element Plus overrides.

- [ ] Replace entire file with the content at the end of this plan (see Appendix A for full design-system.css)
- [ ] Verify: Run `npm run build` in `news-recommend-web`, expect no errors
- [ ] Commit: `git commit -m "design(phase1): luxury editorial tokens, overrides, noise texture"`

### Task 2: Update App.vue root layout

**Files:** `news-recommend-web/src/App.vue`

- [ ] Add Inter font import in template `<head>` via `index.html`:
  Add to `news-recommend-web/index.html` inside `<head>`:
  ```html
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600&family=Noto+Serif+SC:wght@400;600;700&display=swap" rel="stylesheet">
  ```

- [ ] Update App.vue `<template>` to add grid lines container (desktop only):
  ```html
  <template>
    <div class="grid-lines">
      <div class="grid-line" style="left:5%"></div>
      <div class="grid-line" style="left:33.33%"></div>
      <div class="grid-line" style="left:66.66%"></div>
      <div class="grid-line" style="left:95%"></div>
    </div>
    <router-view />
  </template>
  ```

- [ ] Add grid lines CSS to App.vue `<style>`:
  ```css
  .grid-lines { display: none; }
  @media (min-width: 1024px) {
    .grid-lines { display: block; }
    .grid-line {
      position: fixed;
      top: 0;
      height: 100vh;
      width: 1px;
      background: var(--border-light);
      pointer-events: none;
      z-index: 0;
    }
  }
  ```

- [ ] Commit: `git commit -m "design(phase1): app root with grid lines and Inter font"`

### Task 3: Redesign NavBar.vue

**Files:** `news-recommend-web/src/components/NavBar.vue`

**Key changes:** Solid #F9F8F6 bg, 1px bottom border, 0px radius on all elements, gold underlines on hover, square avatar, rectangular buttons, flat dropdown.

- [ ] Replace `.navbar` style: `background: var(--bg-primary)`, `border-bottom: 1px solid var(--border-light)`, remove `backdrop-filter` and `rgba`
- [ ] Replace `.logo-icon`: remove `border-radius`, remove `gradient`, use `background: var(--text-primary)`, `color: var(--text-inverse)`
- [ ] Replace `.nav-link`: `border-radius: 0`, hover: `border-bottom: 1px solid var(--accent-primary)`, no background color change
- [ ] Replace `.btn-primary`: `border-radius: 0`, `background: var(--text-primary)`, remove `box-shadow`, add gold sliding overlay (see Appendix B for gold-slide button pattern)
- [ ] Replace `.btn-ghost`: `border-radius: 0`, `border: 1px solid var(--text-primary)`, hover: `background: var(--text-primary); color: var(--text-inverse)`
- [ ] Replace `.user-avatar`: `border-radius: 0`
- [ ] Replace `.avatar-placeholder`: `border-radius: 0`, `width: 32px; height: 32px`
- [ ] Replace `.dropdown-header`: `border-radius: 0`, `background: var(--bg-secondary)`
- [ ] Replace `.dropdown-avatar`: `border-radius: 0`
- [ ] Replace `.dropdown-avatar-placeholder`: `border-radius: 0`
- [ ] Replace `.item-icon`: `border-radius: 0`
- [ ] Replace all `:deep(.el-dropdown__popper)`: `border-radius: 0 !important`
- [ ] Replace `.user-area`: `border-radius: 0`
- [ ] Build: `npm run build`
- [ ] Commit: `git commit -m "design(phase1): luxury NavBar with flat edges and gold accents"`

---

## Phase 2: Homepage Restructure

### Task 4: Redesign Home.vue with magazine layout

**Files:** `news-recommend-web/src/views/Home.vue`

**Key changes:** Full-width hero → 18/6 two-col grid → 3-col recommended → 4-col latest.

- [ ] Replace hero section layout: Change `<el-col :span="16">` to `<el-col :span="24">` for full-width hero
- [ ] After hero section, add new two-col section:
  ```html
  <el-row :gutter="32">
    <el-col :span="18" :xs="24">
      <!-- Recommended cards: 2-col irregular grid -->
      <div class="featured-grid">
        <NewsCard v-for="n in itemRecommendList.slice(0,2)" :news="n" @click="goToDetail(n.id)" />
      </div>
    </el-col>
    <el-col :span="6" :xs="24">
      <HotRanking :news-list="hotNews" @click="goToDetail" @refresh="fetchHotNews" />
    </el-col>
  </el-row>
  ```
- [ ] Replace news section: `:span="6"` (4 columns on desktop) for latest news
- [ ] Update `.featured-main`: `border-radius: 0`, `background: transparent`, `border: none`, `box-shadow: none`
- [ ] Update `.featured-content`: `padding: var(--space-xl) 0`, add `border-bottom: 1px solid var(--border-light)`
- [ ] Update `.featured-title`: add `border-bottom: 2px solid var(--accent-primary); display: inline-block; padding-bottom: 4px` as gold accent
- [ ] Update `.featured-summary`: `color: var(--text-secondary)`
- [ ] Update `.tag-category`: `border-radius: 0`, `background: transparent`, `border: 1px solid var(--border-light)`
- [ ] Add `.featured-grid { display: grid; grid-template-columns: 1fr 1fr; gap: var(--space-xl); }`
- [ ] Build and verify
- [ ] Commit: `git commit -m "design(phase2): magazine homepage with full-width hero and asymmetric grid"`

### Task 5: Redesign NewsCard.vue

**Files:** `news-recommend-web/src/components/NewsCard.vue`

- [ ] Replace `.news-card`: `border-radius: 0`, `background: transparent`, `border: none`, `border-top: 1px solid var(--border-light)`, `box-shadow: none`, hover: `background: var(--bg-secondary)`
- [ ] Replace `.card-image-wrapper`: `overflow: hidden`, `aspect-ratio: 16/10`
- [ ] Replace `.cover`: add `filter: grayscale(1); will-change: filter;`, hover: `filter: grayscale(0); transform: scale(1.02); transition: all var(--transition-image)`
- [ ] Replace `.badge-category`: `border-radius: 0`, `padding: 2px 8px`, uppercase 11px, `letter-spacing: 0.1em`
- [ ] Replace `.content`: `padding: var(--space-md) 0`
- [ ] Replace `.title`: add `font-family: var(--font-display)`
- [ ] Replace `.summary`: `color: var(--text-secondary)`
- [ ] Replace `.meta`: `border-top: none`, `padding-top: 0`
- [ ] Add `@media (prefers-reduced-motion) { .cover { filter: none !important; } }` for accessibility
- [ ] Commit: `git commit -m "design(phase2): luxury NewsCard with grayscale and top-border separators"`

### Task 6: Redesign HotRanking.vue

**Files:** `news-recommend-web/src/components/HotRanking.vue`

- [ ] Replace `.hot-ranking`: `background: transparent`, `border: none`, `border-left: 1px solid var(--border-light)`, `box-shadow: none`
- [ ] Replace `.ranking-header`: `background: transparent`, `padding: 0 0 var(--space-md) 0`, add gold decorative line before title
- [ ] Replace `.fire-icon-wrapper`: keep for icon only, `border-radius: 0`, add gold border
- [ ] Replace `.rank-badge`: `border-radius: 0`, `width: 28px; height: 28px`, `font-size: 13px`
- [ ] Replace `.rank-badge.rank-first`: `background: transparent`, `color: var(--text-primary)`, `border: 1px solid var(--accent-primary)`
- [ ] Replace `.rank-badge.rank-second, .rank-badge.rank-third`: `background: transparent`, `border: 1px solid var(--border-medium)`
- [ ] Replace `.ranking-item`: `border-bottom: 1px solid var(--border-light)`, `padding: var(--space-md) var(--space-sm)`
- [ ] Remove `.ranking-item.top-three`: background gradient
- [ ] Replace `.refresh-btn`: `border-radius: 0`
- [ ] Commit: `git commit -m "design(phase2): luxury HotRanking with left-border and flat badges"`

---

## Phase 3: All Remaining Pages

### Task 7-18: Restyle 12 remaining pages (batch per file)

**Pattern for ALL pages:**
1. Replace all `border-radius` values with `0`
2. Replace all `background: var(--bg-elevated)` with `background: transparent` for cards
3. Replace all button styles: `border-radius: 0`, primary = `background: var(--text-primary); border: none`
4. Replace all input styles: `border: none; border-bottom: 1px solid var(--border-medium); border-radius: 0; background: transparent`
5. Replace all `box-shadow` with subtle `var(--shadow-sm)` or remove
6. Replace section headers: add gold decorative short line before titles
7. Replace avatar elements: `border-radius: 0`

**Files to update (one commit per file):**

| Task | File | Special Notes |
|------|------|---------------|
| 7 | `src/views/Login.vue` | Centered single column, vertical decorative text label "SIGN·IN", underline inputs |
| 8 | `src/views/Register.vue` | Same pattern as Login, label "JOIN·US" |
| 9 | `src/views/NewsDetail.vue` | Drop-cap first letter, gold decorative line above title, serif title |
| 10 | `src/views/Profile.vue` | Square avatar 120px, flat buttons |
| 11 | `src/views/Favorites.vue` | Top-border card separators, grayscale cover images |
| 12 | `src/views/Search.vue` | Underline search input, flat result cards |
| 13 | `src/views/Categories.vue` | Right-angle category grid |
| 14 | `src/views/Category.vue` | Flat layout, top-border cards |
| 15 | `src/views/NewsPublish.vue` | Underline form inputs, flat submit button |
| 16 | `src/views/NotFound.vue` | Minimal centered, gold accent on link |
| 17 | `src/components/CommentSection.vue` | Top-border separators, square avatars |
| 18 | `src/views/admin/*.vue` (5 files) | Flat sidebar, right-angle tables, charcoal table headers |

**For Phase 3, use the script in Appendix C to batch-apply the common 0px radius and flat style rules.**

### Task 19: Final build and deploy

- [ ] Run `npm run build` in `news-recommend-web`
- [ ] Copy built files: `Remove-Item -Force -Recurse "news-recommend\src\main\resources\static\*"; Copy-Item -Recurse -Force "news-recommend-web\dist\*" "news-recommend\src\main\resources\static\"`
- [ ] Commit: `git commit -m "design(phase3): final luxury editorial build and deploy"`
- [ ] Push: `git push news-project codex/RSS`

---

## Appendix A: Complete design-system.css

```css
:root {
  --bg-primary: #F9F8F6;
  --bg-secondary: #EBE5DE;
  --bg-elevated: #F9F8F6;
  --text-primary: #1A1A1A;
  --text-secondary: #6C6863;
  --text-muted: #A8A4A0;
  --text-inverse: #F9F8F6;
  --accent-primary: #D4AF37;
  --accent-light: #E8CF6E;
  --accent-soft: #F3E5B0;
  --accent-bg: #FDF8E6;
  --border-light: rgba(26, 26, 26, 0.10);
  --border-medium: rgba(26, 26, 26, 0.20);
  --cat-tech: #0ea5e9;
  --cat-finance: #f59e0b;
  --cat-sports: #10b981;
  --cat-entertainment: #ec4899;
  --cat-world: #6366f1;
  --radius-none: 0px;
  --shadow-sm: 0 1px 2px rgba(26, 26, 26, 0.04);
  --shadow-md: 0 2px 8px rgba(26, 26, 26, 0.06);
  --shadow-lg: 0 4px 16px rgba(26, 26, 26, 0.08);
  --shadow-xl: 0 8px 32px rgba(26, 26, 26, 0.10);
  --font-display: 'Noto Serif SC', 'Songti SC', 'STSong', Georgia, serif;
  --font-body: 'Inter', -apple-system, BlinkMacSystemFont, 'PingFang SC', 'Microsoft YaHei', sans-serif;
  --space-xs: 4px;
  --space-sm: 8px;
  --space-md: 16px;
  --space-lg: 24px;
  --space-xl: 32px;
  --space-2xl: 48px;
  --space-3xl: 64px;
  --transition-fast: 300ms cubic-bezier(0.25, 0.46, 0.45, 0.94);
  --transition-base: 500ms cubic-bezier(0.25, 0.46, 0.45, 0.94);
  --transition-image: 1500ms cubic-bezier(0.25, 0.46, 0.45, 0.94);
  --navbar-height: 64px;
  --content-max-width: 1400px;
  --sidebar-width: 280px;
}

html { scroll-behavior: smooth; }

body {
  font-family: var(--font-body);
  background: var(--bg-primary);
  color: var(--text-primary);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  line-height: 1.75;
  letter-spacing: 0;
}

::-webkit-scrollbar { width: 4px; height: 4px; }
::-webkit-scrollbar-track { background: transparent; }
::-webkit-scrollbar-thumb { background: var(--border-medium); }
::-webkit-scrollbar-thumb:hover { background: var(--text-muted); }

/* Noise texture overlay */
body::after {
  content: '';
  position: fixed; inset: 0;
  opacity: 0.02; z-index: 9999;
  pointer-events: none;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noise)'/%3E%3C/svg%3E");
  background-repeat: repeat;
  background-size: 256px 256px;
}

/* === Element Plus Global Overrides === */
.el-button {
  border-radius: 0 !important;
  font-family: var(--font-body) !important;
  font-weight: 500 !important;
  letter-spacing: 0.05em !important;
}
.el-button--primary {
  --el-button-bg-color: var(--text-primary) !important;
  --el-button-border-color: var(--text-primary) !important;
  --el-button-hover-bg-color: var(--text-primary) !important;
  --el-button-hover-border-color: var(--text-primary) !important;
  background: var(--text-primary) !important;
  border: none !important;
  color: var(--text-inverse) !important;
}
.el-button--primary:hover {
  opacity: 0.9;
}

.el-card {
  border-radius: 0 !important;
  border: 1px solid var(--border-light) !important;
  box-shadow: none !important;
  background: transparent !important;
}

.el-input__wrapper {
  border-radius: 0 !important;
  box-shadow: 0 1px 0 0 var(--border-medium) inset !important;
  background: transparent !important;
}
.el-input__wrapper:hover {
  box-shadow: 0 1px 0 0 var(--text-secondary) inset !important;
}
.el-input__wrapper.is-focus {
  box-shadow: 0 2px 0 0 var(--accent-primary) inset !important;
}

.el-avatar {
  border-radius: 0 !important;
}

.el-dropdown__popper {
  border-radius: 0 !important;
  box-shadow: var(--shadow-lg) !important;
  border: 1px solid var(--border-light) !important;
}
.el-dropdown__popper .el-popper__arrow { display: none; }

.el-menu {
  border-radius: 0 !important;
  border-bottom: 1px solid var(--border-light) !important;
}

.el-table {
  border-radius: 0 !important;
}
.el-table th.el-table__cell {
  background: var(--text-primary) !important;
  color: var(--text-inverse) !important;
  font-weight: 500 !important;
}

.el-dialog {
  border-radius: 0 !important;
}
.el-dialog__header {
  border-bottom: 1px solid var(--border-light);
}

.el-tag {
  border-radius: 0 !important;
}

.el-message {
  border-radius: 0 !important;
  border: 1px solid var(--border-light) !important;
  box-shadow: var(--shadow-md) !important;
}

/* Animations */
@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}
.animate-fade-in-up { animation: fadeInUp 0.5s ease-out forwards; }
.animate-fade-in { animation: fadeIn 0.4s ease-out forwards; }
```

## Appendix B: Gold Sliding Button Pattern

```css
/* Parent: .btn-primary-black */
/* Requires inner <span class="btn-slide-gold"> and <span class="btn-content"> */
.btn-primary-black {
  position: relative;
  overflow: hidden;
  height: 48px;
  padding: 0 32px;
  background: var(--text-primary);
  color: var(--text-inverse);
  border: none;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  transition: box-shadow var(--transition-base);
}
.btn-slide-gold {
  position: absolute;
  inset: 0;
  background: var(--accent-primary);
  transform: translateX(-100%);
  transition: transform 500ms cubic-bezier(0.25, 0.46, 0.45, 0.94);
  z-index: 1;
}
.btn-primary-black:hover .btn-slide-gold {
  transform: translateX(0);
}
.btn-content {
  position: relative;
  z-index: 2;
}
```

## Appendix C: Phase 3 Batch Style Script

Create `news-recommend-web/scripts/luxury-flat.css` with common overrides:

```css
/* Add this to admin pages to batch-apply flat styles */
.el-card, .el-table, .el-button, .el-avatar, .el-tag, .el-dialog, .el-input__wrapper,
.el-dropdown-menu, .el-menu, .el-select .el-input__wrapper, .el-pagination button {
  border-radius: 0 !important;
}
.el-card { background: transparent !important; border: 1px solid var(--border-light) !important; box-shadow: none !important; }
.el-button--primary { background: var(--text-primary) !important; border: none !important; }
```

---
