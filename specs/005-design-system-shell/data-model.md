# Data Model: Design System & App Shell

## ThemeMode

User-selected appearance mode.

| Field | Type | Rules |
|-------|------|--------|
| value | enum: `System` \| `Light` \| `Dark` | Exactly one; default `System` |

**Persistence**: Single preference key (string), e.g. `theme_mode`, values `system` / `light` / `dark`. Missing or unknown → treat as `System` (no crash).

**Transitions**:

```text
(any) --user selects--> System | Light | Dark
System --OS appearance changes--> effective light/dark (preference unchanged)
```

## EffectiveAppearance

Derived (not stored): `Light` or `Dark` after resolving `ThemeMode` against device appearance.

| ThemeMode | Device | EffectiveAppearance |
|-----------|--------|---------------------|
| Light | any | Light |
| Dark | any | Dark |
| System | light | Light |
| System | dark | Dark |

## PrimaryDestination (navigation, not persisted)

| Id | Label (UX) | Start experience |
|----|------------|------------------|
| `home` | Home | Catalog home |
| `address` | Address | Address list |
| `settings` | Settings | Settings (theme) |

Tab selection is ephemeral UI state (may optionally remember last tab later — **out of scope** for v1; default Home on cold start).

## Design tokens (not domain entities)

Logical token groups owned by `:core:ui` (implementation detail of the design language):

- **Color**: primary/secondary accents, background, surface, on-*, error, outline — each for light and dark
- **Typography**: display/title/body/label roles mapped into Material typography
- **Spacing**: xs–xl scale
- **Shape**: small/medium/large corner radii

No SQLDelight schema changes for this feature.
