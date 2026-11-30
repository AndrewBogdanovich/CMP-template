# Food App Constitution

## Core Principles

### I. Spec-Driven Development
Every feature starts with a written specification. No implementation without an approved
`spec.md` and `plan.md` for that feature. Prefer the minimal SDD path:
brainstorm → specify → plan → tasks → implement → review.

### II. Clean Architecture
Honor layer boundaries strictly:
- `:feature:*` presentation depends on `:core:domain` and `:core:ui` only — never on `:core:data`
- `:core:domain` is pure Kotlin (entities, repository contracts, use cases) — no Compose, Ktor, SQLDelight, DataStore
- `:core:data` implements domain contracts (Ktor, SQLDelight, DataStore, mappers)
- `:composeApp` wires navigation, DI bootstrap, and platform entry points

Dependency rule: **UI → Domain ← Data**. Domain knows nothing about UI or Data.

### III. SOLID
- **S**: one reason to change per class (Store, UseCase, Repository, Screen)
- **O**: extend via new types/modules; avoid editing stable contracts for one-off cases
- **L**: implementations must honor repository/use-case contracts without surprise side effects
- **I**: prefer small focused interfaces over fat ones
- **D**: depend on abstractions (domain interfaces); inject via Koin

### IV. Simplicity — DRY, KISS, YAGNI
- Do not abstract until the second real use (YAGNI)
- Prefer the simplest readable solution that meets the spec (KISS)
- Deduplicate only shared, stable logic — not speculative helpers (DRY with judgment)
- Delete dead code; do not leave "just in case" scaffolding

### V. Human-Readable Code
- Names describe intent; avoid abbreviations except established ones (DTO, DAO, API)
- Prefer explicit code over cleverness; keep functions short and focused
- Comments explain *why*, never restate *what*
- Match existing project style (`com.pp.food.app`, MVIKotlin Store + thin ViewModel)
- `Executor.executeIntent` / `executeAction` MUST only route to named handlers
  (`onQueryChanged`, `onSave`, `initializePin`, …). Do not leave multi-step logic
  inline in `when` branches — that becomes an unreadable dump as intents grow.

## Stack Constraints

| Concern | Choice |
|---|---|
| UI | Compose Multiplatform + Material 3 |
| State | MVIKotlin Store + thin ViewModel |
| DI | Koin |
| Networking | Ktor Client |
| Database | SQLDelight |
| Preferences | DataStore |
| Navigation | AndroidX Navigation Compose (multiplatform) |
| Images | Coil 3 |
| Logging | Kermit |
| Package / applicationId | `com.pp.food.app` |
| Platforms | Android + iOS |

Do not introduce alternate libraries for the same concern without an explicit constitution amendment.

### Presentation (MVIKotlin)

- Store owns presentation logic and mutable state; ViewModel is a thin lifecycle adapter
- Expose `store.stateFlow` / `store.labels` directly — no ViewModel `_state` / `MutableStateFlow` backing copy
- Screen collects state and sends intents only; no repository calls from Composables
- Name intent handlers after the intent (`onPinChanged`, `onSuggestionSelected`, …)

## Development Workflow

1. Capture intent with `/speckit-brainstorm` or prompts in `specs/prompts/`
2. Write/update `spec.md` via `/speckit-specify` (what/why, not stack)
3. Design via `/speckit-plan` (how — modules, APIs, schema)
4. Break down via `/speckit-tasks`
5. Implement via `/speckit-implement`
6. Verify via `/speckit-review` against constitution, spec, and plan

Optional quality gates (`/speckit-clarify`, `/speckit-checklist`, `/speckit-analyze`, `/speckit-converge`)
are available but not required for small features.

Automated Spec Kit workflow harness is disabled — run skills manually in Cursor chat.

## Governance

- This constitution supersedes ad-hoc coding preferences
- Specs and plans for a feature live under `specs/<nnn-short-name>/`
- PRs and reviews must check layer boundaries, SOLID, YAGNI, and Executor routing
- Amendments require updating this file with version bump and date
- Runtime coding guidance: `.cursor/rules/` and `.cursor/skills/cmp-clean-architecture/`

**Version**: 1.1.0 | **Ratified**: 2026-11-30 | **Last Amended**: 2026-12-01
