# Research: Design System & App Shell

## 1. Theme preference storage

**Decision**: Persist theme as a string key on existing `AppPreferences` (DataStore) via a domain `ThemeRepository` / `ThemeMode` contract; data layer maps DataStore ↔ domain.

**Rationale**: Constitution mandates DataStore for preferences; `AppPreferences` already exists with a placeholder accessor pattern. Domain interface keeps `:feature:settings` free of `:core:data`.

**Alternatives considered**:
- Feature-local DataStore access — violates Clean Architecture
- SQLDelight for one enum — heavier than needed (YAGNI)
- Remember only in memory — fails FR-005 persistence

## 2. System / Light / Dark application

**Decision**: Domain enum `ThemeMode { System, Light, Dark }`. `AppTheme(themeMode, content)` resolves effective dark/light: Light/Dark force scheme; System uses `isSystemInDarkTheme()`. Wire preference `Flow` at `App` / root so changes recompose immediately.

**Rationale**: Matches FR-004/006/007; Compose already provides system dark detection; Material 3 `lightColorScheme` / `darkColorScheme` stay the technical base (constitution) with branded token overrides.

**Alternatives considered**:
- Platform-only theme APIs without Compose resolution — duplicates logic per platform
- Per-Activity recreate on Android — unnecessary for CMP shared UI

## 3. Bottom navigation + nested graphs

**Decision**: Root `Scaffold` + Material 3 `NavigationBar` in `composeApp` (or thin shell composable in `:core:ui`). Three tabs with **nested** `NavHost`s (or one root NavHost with tab state + nested controllers):

| Tab | Start destination | Nested routes (existing) |
|-----|-------------------|--------------------------|
| Home | Catalog home (`CatalogHomeScreen`) | Store catalog; optional recipe detail / legacy recipe feed as nested or root overlay |
| Address | Address list | Address picker |
| Settings | Settings screen | (none in v1) |

Selecting a tab switches visible graph; back within a tab pops that tab’s stack. Do not push Address/Settings onto the Home back stack (replace current cross-feature `navigate` from Home for addresses).

**Rationale**: FR-001–003; preserves address and catalog flows; Address as a tab removes the need for Home→Address as the only entry (Home may drop the redundant “Адреса” CTA later without changing address domain).

**Alternatives considered**:
- Single flat NavHost + manual show/hide — harder back-stack per tab
- Third-party tab libraries — forbidden without constitution change
- Home tab = current `HomeScreen` (recipes) — conflicts with FR-002 (catalog on Home)

## 4. Home tab vs existing `HomeScreen` (recipes)

**Decision**: Home **tab start** = existing catalog experience (`CatalogHomeScreen`). Keep recipe list (`HomeScreen`) and `recipeDetail` routable for continuity with in-progress recipe work, but they are **not** the bottom-nav Home root. 005 does not redesign recipe IA; a later Home vision can merge catalog + recipes.

**Rationale**: Spec FR-002 / user clarification; SC-005 only requires catalog + address happy paths.

**Alternatives considered**:
- Home = `HomeScreen` with catalog button — weaker match to “catalog on Home”
- Delete recipe routes in 005 — out of scope / destructive to parallel work

## 5. Design system layout in `:core:ui`

**Decision**: Expand `:core:ui` beyond single `AppTheme.kt`:

- `theme/` — color tokens (light/dark), typography, shapes, spacing; `AppTheme` applies Material 3 schemes built from tokens
- `components/` — starter pre-styled composables used by shell + Settings (e.g. `FoodScaffold`, section header, primary button wrapper, settings option row, empty/placeholder text). Use standard `Switch` / `Checkbox` / `NavigationBar` from Material 3 without custom control reimplementations

**Rationale**: Constitution places shared Compose primitives in `:core:ui`; YAGNI — only components needed for shell/Settings in v1; FR-013 growth via Cursor rule.

**Alternatives considered**:
- New `:core:design-system` module — extra module without need
- Feature-local duplicates — fails FR-008/013
- Fully custom canvas controls — violates FR-010

## 6. Visual direction (v1, revisable)

**Decision**: Cool **teal–slate** brand accents; cool neutrals; dark theme uses deep slate surfaces (not pure black mandatory). No orange / warm terracotta. Document hex tokens in one place for easy visual revision after review.

**Rationale**: FR-011 + user taste; current green `AppTheme` is a starting point to replace with teal–slate.

**Alternatives considered**:
- Keep current green — acceptable cool, but teal–slate better matches “pick on taste / not orange”
- Purple / glow aesthetics — avoid common AI-default look

## 7. Settings feature module

**Decision**: New `:feature:settings` with MVIKotlin `SettingsStore` / thin ViewModel / `SettingsScreen`. Store reads/writes theme via domain `ThemeRepository`. Register Koin module in `initKoin`.

**Rationale**: Matches feature checklist; Settings will grow later; theme logic belongs in Store not Composable.

**Alternatives considered**:
- Settings UI only in `composeApp` — bypasses feature pattern
- Theme toggle without Store — breaks presentation rules for stateful preference UX

## 8. Contributor rule (FR-013)

**Decision**: Add `.cursor/rules/design-system.mdc` (always or glob on Compose UI): when adding repeated UI, extend `:core:ui` tokens/components first; features consume them; no one-off restyling of the same pattern.

**Rationale**: Spec FR-013 / SC-006; aligns with existing `.cursor/rules` governance.

**Alternatives considered**:
- Only document in constitution — slower to surface for agents
- Only README — easy to miss in implementation chats
