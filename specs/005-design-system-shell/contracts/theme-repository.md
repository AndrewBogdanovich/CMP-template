# Contract: ThemeRepository

## Domain API (`:core:domain`)

```text
enum ThemeMode { System, Light, Dark }

interface ThemeRepository {
  fun observeThemeMode(): Flow<ThemeMode>
  suspend fun setThemeMode(mode: ThemeMode)
}
```

## Behavioral requirements

| Case | Behavior |
|------|----------|
| First launch / empty store | `observeThemeMode` emits `System` |
| Unknown stored string | Emit `System`; optionally rewrite key to `system` |
| `setThemeMode` | Persist; observers emit new value |
| Concurrent readers | All subscribers see same latest mode |

## Implementation (`:core:data`)

- Backed by `AppPreferences` / DataStore string key
- Map domain ↔ storage strings: `system`, `light`, `dark`
- Bound in `dataModule` as `ThemeRepository` → impl

## Consumers

- `:feature:settings` Store — read + write
- App root / theme wrapper — collect `observeThemeMode()` to drive `AppTheme`
