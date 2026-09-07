# CMP Template

A minimal-overhead starting point for small Android + iOS apps built with Kotlin Multiplatform and Compose Multiplatform. One module, no premature abstractions, a small set of well-established libraries. UI polish is not a goal here — cross-platform code reuse is.

## Stack

| Concern | Library | Version |
|---|---|---|
| Language / MPP | Kotlin | 2.4.20 |
| UI | Compose Multiplatform | 1.11.1 |
| UI (Material 3) | org.jetbrains.compose.material3 | 1.9.0 |
| Android build | Android Gradle Plugin | 8.13.2 |
| Navigation | AndroidX Navigation Compose (multiplatform) | 2.9.2 |
| State / lifecycle | AndroidX Lifecycle ViewModel (multiplatform) | 2.10.0 |
| DI | Koin | 4.2.2 |
| Networking | Ktor Client | 3.5.2 |
| Serialization | kotlinx.serialization | 1.11.0 |
| Local database | Room (multiplatform) + bundled SQLite | 2.8.4 / 2.7.0 |
| Key-value storage | AndroidX DataStore (multiplatform) | 1.2.1 |
| Images | Coil 3 | 3.5.0 |
| Logging | Kermit | 2.1.0 |
| Testing | kotlin.test, kotlinx-coroutines-test, Turbine | — |
| Annotation processing | KSP | 2.3.11 |

Gradle 9.5.1 (a Homebrew-installed `gradle` was used once to generate `gradlew`; use `./gradlew` for everything from here on — don't reintroduce a bare `gradle` dependency).

### Why AGP 8.13, not 9.x

AGP 9.0+ no longer allows `com.android.application` and the Kotlin Multiplatform plugin in the same module — it requires a split-module structure (`com.android.kotlin.multiplatform.library`). That's a bigger, newer, less-trodden shape than this template wants. AGP 8.13.2 keeps the classic single-module `composeApp` layout that all current CMP tooling and docs assume. Revisit this if/when the ecosystem settles on the AGP 9 pattern.

Two related pins for the same reason: Compose Multiplatform is held at 1.11.1 (1.12.0's Android artifacts require compileSdk 37 / AGP 9.1+), and Coil at 3.5.0 (3.6.x requires Compose Multiplatform >= 1.12.0). Lifecycle is pinned to 2.10.0 for the same compileSdk-37 issue. Bump all three together when moving to AGP 9.

## Architecture

Single Kotlin Multiplatform module (`composeApp`) targeting `androidTarget()`, `iosArm64()`, `iosSimulatorArm64()`, plus a thin `iosApp` Xcode wrapper. No `core`/`feature-*` Gradle modules — that overhead isn't worth it below dozens of screens. Instead:

- **Package-by-feature**: `feature/<name>/` holds a Repository, a ViewModel, and a Composable screen for that feature. `core/` holds cross-feature infrastructure (network client, database, prefs, logging). `di/` wires it all together with Koin.
- **MVVM + unidirectional data flow**: each screen has one `ViewModel` exposing a single `StateFlow<UiState>`; the Composable only reads state and calls ViewModel methods.
- **Repository pattern**, no forced UseCase/Interactor layer — add one only when a feature's logic actually needs it.
- **`expect`/`actual`** is used only where a platform API is unavoidable (Room's `RoomDatabase.Builder`, DataStore's file path, Ktor's HTTP engine) — everything else lives in `commonMain`.

## The example feature

One neutral feature (`feature/example`), kept deliberately free of any "real" business framing — it exists purely to show the contract/implementation shape to copy:

- **`ExampleRepository`** — the *contract*: a `Flow` of cached items, a `Flow` of the last-refresh timestamp, and one `suspend fun refresh(): Result<ExampleItem>`. This is the interface a new feature should define first.
- **`ExampleRepositoryImpl`** — the *example implementation*: composes all three data technologies behind that one contract — a Ktor GET call, a Room-backed local cache (`ExampleDao`/`ExampleEntity`), and a DataStore-backed timestamp (`TimestampStore`/`AppPreferences`). Swap the endpoint/entity/mapping for a real feature; the shape (network → cache → expose via Flow) is what to keep.
- **`ExampleViewModel`** / **`ExampleScreen`** — the paired MVVM example: one `StateFlow<ExampleUiState>` (`Loading` / `Success` / `Error`), one `refresh()` intent, a Composable that just reads state and renders it.
- **`ExampleViewModelTest`** (`commonTest`) — the testing pattern: a `FakeExampleRepository` implementing the contract, driven with `kotlinx-coroutines-test`, asserted with Turbine (no MockK — it doesn't support Kotlin/Native).

`AppNavHost` has one route (`Routes.EXAMPLE`) pointing at this screen; the `NavHost`/`NavController` wiring itself is kept as reusable scaffolding for when a second real feature/route is added — it's not demonstrating navigation between screens right now.

Coil is on the classpath (for when a feature needs to load a real image) but has no demo call site in this neutral example — wire it up in your first real feature.

## Running it

**Android** — open the project root in Android Studio and run the `composeApp` configuration, or:
```
./gradlew :composeApp:installDebug
```

**iOS** — open `iosApp/iosApp.xcodeproj` in Xcode and run, or from the command line:
```
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 17' build
```
The Xcode project's "Compile Kotlin Framework" script phase runs `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode` automatically — no separate manual Gradle step is needed before opening Xcode.

**Tests**:
```
./gradlew :composeApp:testDebugUnitTest
```

## `specs/`

Reserved for the SDD (spec-driven development) workflow to be layered on top of this template later — empty for now.
