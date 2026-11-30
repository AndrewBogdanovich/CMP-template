# Food App

Compose Multiplatform (Android + iOS) app skeleton with Clean Architecture.

## Modules

| Module | Role |
|---|---|
| `:composeApp` | App entry, navigation, DI bootstrap, iOS framework |
| `:core:domain` | Entities, repository contracts, use cases |
| `:core:data` | Ktor, SQLDelight, DataStore, repository implementations |
| `:core:ui` | Shared Compose theme / UI primitives |
| `:feature:home` | Example feature (MVIKotlin Store + thin ViewModel + screen) |

## Stack

| Concern | Choice |
|---|---|
| UI | Compose Multiplatform + Material 3 |
| Architecture | Clean Architecture, feature modules, MVIKotlin |
| DI | Koin |
| Networking | Ktor Client |
| Database | SQLDelight |
| Preferences | DataStore |
| Navigation | AndroidX Navigation Compose (multiplatform) |
| Images | Coil 3 |
| Logging | Kermit |

Package / applicationId: `com.pp.food.app`

## SDD (Spec Kit)

Features are built via Spec-Driven Development (manual skills, **no** workflow harness).

Minimal path: `/speckit-brainstorm` → `/speckit-specify` → `/speckit-plan` → `/speckit-tasks` → `/speckit-implement` → `/speckit-review`

See [`specs/README.md`](specs/README.md), constitution in `.specify/memory/constitution.md`, and prompts in `specs/prompts/`.

## Run

**Android**
```
./gradlew :composeApp:installDebug
```

**iOS**
1. Open `iosApp/iosApp.xcodeproj` in Xcode
2. Select an **arm64 iOS Simulator** (e.g. iPhone 17)
3. Product → Run

Requires JDK on `PATH` / `/usr/libexec/java_home` (Xcode Run Script builds `:composeApp` via Gradle). See `specs/001-fix-ios-xcode/quickstart.md`.
