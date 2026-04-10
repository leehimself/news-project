# Frontend Design Skill Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create and validate a global `frontend-design` Codex skill at `C:\Users\李仕运\.codex\skills\frontend-design` so future sessions can build distinctive, production-grade frontend interfaces with a clear visual point of view.

**Architecture:** Initialize a minimal global skill scaffold with `skill-creator`, then replace the generated placeholders with one lean `SKILL.md`, one UI metadata file in `agents/openai.yaml`, and two focused reference docs. Keep the actual skill outside the repo, while storing the spec and this implementation plan inside `E:\code\news-project`.

**Tech Stack:** Markdown, YAML, Python helper scripts (`init_skill.py`, `quick_validate.py`), Git for repo documentation only.

---

## File Structure

- Create: `C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md`
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\agents\openai.yaml`
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\references\design-directions.md`
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\references\implementation-checklist.md`
- Create: `E:\code\news-project\docs\superpowers\plans\2026-04-10-frontend-design-skill.md`
- Reference: `E:\code\news-project\docs\superpowers\specs\2026-04-10-frontend-design-skill-design.md`

### Task 1: Initialize The Global Skill Scaffold

**Files:**
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\`
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md`
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\agents\openai.yaml`
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\references\`

- [ ] **Step 1: Confirm the target skill path does not already exist**

Run:

```powershell
Test-Path 'C:\Users\李仕运\.codex\skills\frontend-design'
```

Expected: `False`

If the command returns `True`, stop and inspect the existing directory before overwriting anything.

- [ ] **Step 2: Initialize the skill with the system scaffold**

Run:

```powershell
python 'C:\Users\李仕运\.codex\skills\.system\skill-creator\scripts\init_skill.py' frontend-design --path 'C:\Users\李仕运\.codex\skills' --resources references --interface "display_name=Frontend Design" --interface "short_description=Build distinctive, production-grade frontend interfaces." --interface "default_prompt=Use $frontend-design to build a distinctive, production-grade landing page for my product."
```

Expected output includes:

- `[OK] Created skill directory: C:\Users\李仕运\.codex\skills\frontend-design`
- `[OK] Created SKILL.md`
- `[OK] Created references/`

- [ ] **Step 3: Verify the scaffolded tree**

Run:

```powershell
Get-ChildItem 'C:\Users\李仕运\.codex\skills\frontend-design' -Recurse | Select-Object FullName
```

Expected paths:

- `C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md`
- `C:\Users\李仕运\.codex\skills\frontend-design\agents\openai.yaml`
- `C:\Users\李仕运\.codex\skills\frontend-design\references`

- [ ] **Step 4: Do not create extra resource folders**

Keep the scaffold lean. Do not add `scripts/`, `assets/`, `README.md`, example files, or any other support docs.

### Task 2: Replace The Generated `SKILL.md` With The Final Workflow

**Files:**
- Modify: `C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md`

- [ ] **Step 1: Replace the scaffolded `SKILL.md` with the exact content below**

```markdown
---
name: frontend-design
description: Create distinctive, production-grade frontend interfaces with high design quality. Use when Codex needs to build or redesign web components, pages, landing pages, dashboards, or full frontend applications and the result should feel intentionally designed, visually memorable, and free of generic AI aesthetics.
---

# Frontend Design

Build working frontend code with a clear point of view. Start by understanding the product context, then pick a bold aesthetic direction, explain the memorable differentiator, and implement the interface instead of only describing it.

## Workflow

1. Read the local project before choosing a direction. Follow the existing design system when one already exists; only go off-grid when building net-new surfaces or when the user explicitly wants a redesign.
2. Choose one clear aesthetic direction before coding. State it in one sentence so the user can see the thesis.
3. Identify the one memorable device that will make the work recognizable, such as an editorial layout, kinetic hero, geometric framing, tactile controls, or atmospheric texture.
4. Build real working code. Match the implementation to the stack already in the repo. Favor production-ready HTML, CSS, JavaScript, or framework-native components over mockup-only output.
5. Refine the details before stopping. Check spacing, typography hierarchy, hover and focus states, responsiveness, loading states, and empty states.

## Design Constraints

- Commit to a direction. Do not mix incompatible aesthetics unless the product intentionally calls for that tension.
- Use strong typography. Avoid Arial, Inter, Roboto, and default system stacks unless the existing product already depends on them.
- Use CSS variables or theme tokens so the visual system stays coherent.
- Build atmosphere. Prefer gradients, shapes, textures, shadows, borders, or layered surfaces over flat filler backgrounds.
- Use motion deliberately. A few high-impact transitions are better than constant low-value animation.
- Avoid purple-on-white default gradients, generic glass cards, cookie-cutter SaaS dashboards, and interchangeable component grids.
- Preserve accessibility and responsiveness. Desktop and mobile must both feel intentional.
- For React work, follow the repo's conventions. Prefer modern patterns already used by the codebase instead of adding memoization boilerplate by reflex.

## Reference Routing

- Read `references/design-directions.md` when choosing or sharpening the visual direction.
- Read `references/implementation-checklist.md` before finalizing the UI and before declaring the task complete.

## Done Criteria

- The interface is implemented, not merely described.
- The design has a clear visual thesis and one memorable element.
- The result matches project constraints and existing patterns when applicable.
- The UI works on desktop and mobile widths.
- The final pass includes accessibility, state handling, and anti-pattern checks from `references/implementation-checklist.md`.
```

- [ ] **Step 2: Inspect the rewritten file**

Run:

```powershell
Get-Content 'C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md'
```

Expected checks:

- The frontmatter only contains `name` and `description`
- The body contains `Workflow`, `Design Constraints`, `Reference Routing`, and `Done Criteria`
- No scaffold placeholders or template guidance remain

### Task 3: Replace `agents/openai.yaml` With Minimal UI Metadata

**Files:**
- Modify: `C:\Users\李仕运\.codex\skills\frontend-design\agents\openai.yaml`

- [ ] **Step 1: Replace the generated YAML with the exact content below**

```yaml
interface:
  display_name: "Frontend Design"
  short_description: "Build distinctive, production-grade frontend interfaces."
  default_prompt: "Use $frontend-design to build a distinctive, production-grade landing page for my product."
```

- [ ] **Step 2: Verify that the prompt explicitly references the skill**

Run:

```powershell
Select-String -Path 'C:\Users\李仕运\.codex\skills\frontend-design\agents\openai.yaml' -Pattern '\$frontend-design'
```

Expected: one match inside `default_prompt`

### Task 4: Add The Visual Direction Reference

**Files:**
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\references\design-directions.md`

- [ ] **Step 1: Create `references/design-directions.md` with the exact content below**

```markdown
# Design Directions

Use this reference when deciding what the interface should feel like and why a user would remember it.

## Decision Frame

Choose the direction by answering four questions before coding:

1. Purpose: What job does the interface need to do?
2. Tone: Which emotional register should the interface live in?
3. Constraints: Which framework, performance, accessibility, brand, or product-system rules must stay intact?
4. Differentiation: What is the one thing a user will remember five minutes later?

Write the answers in one tight paragraph or four short bullets before implementation.

## Direction Menu

Pick one primary direction, then execute it with discipline:

- Brutally minimal: large quiet spacing, severe typography, almost no decoration, every pixel justified
- Maximalist chaos: dense composition, loud contrast, layered stickers, motion bursts, controlled overload
- Retro-futuristic: chrome, grids, scanlines, synthetic glows, arcade rhythm, sharp nostalgia
- Organic or natural: warm materials, tactile gradients, imperfect curves, botanical or geological cues
- Luxury or refined: elegant proportions, restrained motion, premium contrast, editorial pacing, careful surfaces
- Playful or toy-like: oversized controls, saturated accents, round geometry, bouncy motion, obvious affordances
- Editorial or magazine: strong type hierarchy, asymmetry, image-led storytelling, pull-quote energy
- Brutalist or raw: hard edges, unapologetic borders, exposed structure, direct labels, anti-polish confidence
- Art deco or geometric: symmetry, fan motifs, metallic accents, stepped forms, dramatic framing
- Soft or pastel: calm depth, powder tones, blurred edges, gentle hierarchy, low-friction motion
- Industrial or utilitarian: measured grids, rugged details, labels over decoration, practical contrast

## Visual System Heuristics

### Typography

- Pair a distinctive display face with a calmer body face.
- Use type scale, weight, spacing, and case intentionally.
- Let typography carry personality instead of relying on decorative clutter.

### Color

- Choose one dominant family and one sharp accent.
- Favor palettes that create a point of view instead of evenly distributing attention.
- If the existing product already has a mature palette, push composition and type before replacing brand colors.

### Motion

- Spend animation budget on one or two moments users will actually notice.
- Page-load staggers, hero reveals, section transitions, and hover transformations are usually higher value than constant micro-movement.
- Motion should reinforce the concept. A luxury page should not move like an arcade cabinet.

### Composition

- Break the grid on purpose. Use overlap, diagonal flow, cropped imagery, or anchored side notes when the concept supports it.
- If the concept is minimal, earn it through spacing discipline and precise alignment.
- Use empty space as structure, not as an afterthought.

### Background And Surface

- Build depth with gradients, grain, patterns, shadows, borders, or translucent layers.
- Avoid default flat backgrounds unless the concept depends on their severity.
- Decorative treatments should strengthen the main direction instead of becoming random garnish.

## Existing System Rule

If the project already has a design system, preserve its component vocabulary and interaction patterns. Push the work through layout, rhythm, hierarchy, illustration treatment, and composition before inventing a conflicting visual language.
```

- [ ] **Step 2: Read the file back to confirm the section names**

Run:

```powershell
Get-Content 'C:\Users\李仕运\.codex\skills\frontend-design\references\design-directions.md'
```

Expected sections:

- `Decision Frame`
- `Direction Menu`
- `Visual System Heuristics`
- `Existing System Rule`

### Task 5: Add The Implementation Checklist Reference

**Files:**
- Create: `C:\Users\李仕运\.codex\skills\frontend-design\references\implementation-checklist.md`

- [ ] **Step 1: Create `references/implementation-checklist.md` with the exact content below**

```markdown
# Implementation Checklist

Use this reference before declaring frontend work complete.

## Production Quality

- Ship working code, not static mockups unless the user explicitly asked for mockups only.
- Keep the visual concept consistent across all major sections of the UI.
- Remove dead styles, unused wrappers, and decorative elements that do not serve the concept.

## Layout And Responsiveness

- Check desktop and mobile layouts separately.
- Make sure spacing, type scale, and image cropping still feel intentional on narrow screens.
- Avoid hiding the interesting parts of the design on mobile and leaving only a generic stacked column.

## Interaction States

- Define hover, focus, active, disabled, loading, empty, and error states where they matter.
- Keyboard focus must stay visible.
- Interactions should feel designed, not like browser defaults accidentally left behind.

## Accessibility

- Keep text contrast readable.
- Preserve semantic structure and accessible names.
- Respect reduced-motion needs when animation is substantial.
- Do not encode meaning with color alone.

## Frontend Anti-Patterns

Avoid these defaults unless the existing system already uses them deliberately:

- Inter, Roboto, Arial, or generic system typography as the automatic first choice
- Purple gradients on white backgrounds
- Generic glassmorphism cards with no concept behind them
- Safe marketing layouts that could belong to any startup
- Gratuitous animation that adds noise without hierarchy
- Copy-pasted dashboard shells with evenly weighted widgets

## Final Pass

Before finishing, verify all of the following:

- The design can be described in one sentence without sounding generic.
- One memorable visual move stands out immediately.
- The UI feels intentional at both desktop and mobile widths.
- Interaction states are present and visually coherent.
- The finished work still respects the codebase's existing conventions where required.
```

- [ ] **Step 2: Verify the anti-pattern list exists**

Run:

```powershell
Select-String -Path 'C:\Users\李仕运\.codex\skills\frontend-design\references\implementation-checklist.md' -Pattern 'Anti-Patterns|Inter|Purple gradients|dashboard'
```

Expected: multiple matches from the anti-pattern section

### Task 6: Validate The Skill And Run A Smoke Review

**Files:**
- Test: `C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md`
- Test: `C:\Users\李仕运\.codex\skills\frontend-design\agents\openai.yaml`
- Test: `C:\Users\李仕运\.codex\skills\frontend-design\references\design-directions.md`
- Test: `C:\Users\李仕运\.codex\skills\frontend-design\references\implementation-checklist.md`

- [ ] **Step 1: Run the structure validator**

Run:

```powershell
python 'C:\Users\李仕运\.codex\skills\.system\skill-creator\scripts\quick_validate.py' 'C:\Users\李仕运\.codex\skills\frontend-design'
```

Expected: `Skill is valid!`

- [ ] **Step 2: Confirm the reference links resolve from `SKILL.md`**

Run:

```powershell
Select-String -Path 'C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md' -Pattern 'references/design-directions.md|references/implementation-checklist.md'
```

Expected: both reference paths are present

- [ ] **Step 3: Confirm there are no leftover scaffold placeholders anywhere in the skill folder**

Run:

```powershell
Get-ChildItem 'C:\Users\李仕运\.codex\skills\frontend-design' -Recurse -File | Select-String -Pattern 'TODO|Structuring This Skill|placeholder'
```

Expected: no matches

- [ ] **Step 4: Report the created file tree back to the user**

Run:

```powershell
Get-ChildItem 'C:\Users\李仕运\.codex\skills\frontend-design' -Recurse | Select-Object FullName
```

Expected output includes exactly these leaf files:

- `C:\Users\李仕运\.codex\skills\frontend-design\SKILL.md`
- `C:\Users\李仕运\.codex\skills\frontend-design\agents\openai.yaml`
- `C:\Users\李仕运\.codex\skills\frontend-design\references\design-directions.md`
- `C:\Users\李仕运\.codex\skills\frontend-design\references\implementation-checklist.md`

## Notes

- Do not commit the global skill files from `C:\Users\李仕运\.codex\skills\frontend-design` because that directory is outside the current repository and may not be version-controlled.
- If the user later wants to distribute this skill through the current repo, move or mirror the finalized skill folder into a repo-managed path in a separate change.
