---
name: cmp-clean-architecture
description: >-
  Implements features in this Food App Compose Multiplatform project using Clean
  Architecture, MVIKotlin, Koin, Ktor, SQLDelight, and DataStore. Use when adding
  feature modules, screens, stores, repositories, use cases, network/DB code, or
  when asked about CMP / KMP architecture in this repo.
---

# Food App — CMP Clean Architecture

Follow `.specify/memory/constitution.md` and existing modules. Prefer matching
`:feature:home` patterns over inventing new ones.

## Module map

```
:composeApp          → App entry, NavHost, initKoin, iOS framework
:core:domain         → entities, repository interfaces, use cases
:core:data           → Ktor, SQLDelight, DataStore, repository impls, mappers
:core:ui             → AppTheme / shared Compose primitives
:feature:<name>      → Store + thin ViewModel + Screen + feature Koin module
```

## New feature checklist

1. Create `:feature:<name>` (android + iosArm64 + iosSimulatorArm64) like `:feature:home`
2. `include` in `settings.gradle.kts`
3. Domain contracts in `:core:domain` if shared; keep feature-local UI state in feature
4. Data impls + mappers in `:core:data`; bind in `dataModule`
5. Presentation: `XxxStore` / `XxxStoreFactory` → `XxxViewModel` → `XxxScreen`
6. `xxxModule` + register in `initKoin`
7. Add route in `AppNavHost`

## Layer rules

| Layer | Put here | Never here |
|---|---|---|
| Domain | `data class` models, repo interfaces, use cases | Compose, Ktor, SQLDelight, Android Context |
| Data | HttpClient calls, `.sq` schema, DataStore, `*RepositoryImpl`, mappers | Composables |
| Feature UI | Store intents/state/labels, Screen, navigation args handling | Direct DB/network |

Feature modules **must not** depend on `:core:data`.

## MVIKotlin pattern (project standard)

```kotlin
interface FooStore : Store<FooStore.Intent, FooStore.State, FooStore.Label> { ... }

class FooViewModel(storeFactory: FooStoreFactory) : ViewModel() {
    private val store = storeFactory.create()
    val stateFlow = store.stateFlow // no MutableStateFlow backing copy in ViewModel
    fun accept(intent: FooStore.Intent) = store.accept(intent)
}

// Executor: route only — one named handler per intent/action
override fun executeIntent(intent: FooStore.Intent) {
    when (intent) {
        is FooStore.Intent.QueryChanged -> onQueryChanged(intent.query)
        FooStore.Intent.Save -> onSave()
    }
}
```

- Store = business/presentation logic
- ViewModel = lifecycle + Flow bridge for Compose (thin; no `_state`)
- `executeIntent` / `executeAction` MUST only dispatch to named handlers — no logic dumps in `when`
- Screen collects state; sends intents only

## Use cases

Add a use case only when logic is shared by ≥2 stores or is complex enough to isolate.
Otherwise call the repository from the Store executor.

## Data patterns

- Ktor: extend existing `HttpClientFactory` / client from DI — don't spawn ad-hoc clients
- SQLDelight: real tables when needed; drop unused placeholders
- DataStore: typed accessors on `AppPreferences` as settings appear
- Always map DTO/entity → domain before crossing into feature/UI

## expect / actual

Only for platform drivers/engines/paths (already present). Prefer interfaces + Koin
over new expect/actual when both platforms can share an abstraction.

## Anti-patterns

- Importing `data.*` from a feature module
- Business logic in `@Composable`
- DTOs as UI models
- New DI/network/DB library without constitution change
- Speculative base classes / “utils for later”

## Related

- Rules: `.cursor/rules/clean-architecture.mdc`, `kotlin-cmp.mdc`
- Example: `feature/home/.../presentation/HomeStore.kt`
- SDD: `/speckit-specify` → `/speckit-plan` → `/speckit-implement` → `/speckit-review`
