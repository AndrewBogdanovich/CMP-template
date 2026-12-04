# Contract: Design System (`:core:ui`)

## Theme API

```text
AppTheme(themeMode: ThemeMode, content: @Composable () -> Unit)
```

- Builds Material 3 `ColorScheme` / `Typography` / `Shapes` from **Food** tokens (teal–slate, light + dark)
- `ThemeMode.System` → follow `isSystemInDarkTheme()`
- Standard Material `Switch` / `Checkbox` remain the controls for boolean settings (no custom toggle kit)

## Token surface (v1)

Must expose (names illustrative):

- Color roles for light and dark (primary, onPrimary, secondary, background, surface, onSurface, error, outline, …)
- Typography roles used by shell/Settings
- Spacing constants (e.g. 4/8/12/16/24)
- Shape radii (small/medium/large)

Accent palette **must not** use orange / warm terracotta hues.

## Starter components (minimum)

| Component | Purpose |
|-----------|---------|
| `FoodTopAppBar` (Material3 `TopAppBar`) | Screen AppBar — styled colors/title/subtitle/icons; prefer over custom hero banners |
| Shell scaffold + bottom bar | Root chrome insets |
| Settings section / option row | Theme choices (selectable row or radio-style list using DS text/colors; selection control may be standard RadioButton / segmented pattern) |
| Primary button style usage | Via theme tokens (Material Button OK if themed) |
| Screen section header | Inline titles below AppBar only |

Grow this set when features need new repeated patterns (see `.cursor/rules/design-system.mdc`).

## Non-goals

- Custom animation framework
- Custom Switch/Checkbox implementations
- Exhaustive UI kit in v1
