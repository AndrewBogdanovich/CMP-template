# Research: Fix iOS Simulator Launch

## R1 — Why Xcode Run fails today

**Decision**: Treat failure as **build integration**, not missing product UI. Kotlin framework link already works; the Gradle task graph for Xcode embed fails (or is fragile) without complete Xcode env / JDK.

**Evidence (local, 2026-12-01)**:
- `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode` with partial env links `ComposeApp.framework` for `iosSimulatorArm64`, then fails on `:composeApp:syncComposeResourcesForIos`:
  - `SyncComposeResourcesForIosTask.property 'outputDir' doesn't have a configured value`
- Compose Gradle plugin (1.11.1) sets `outputDir` from `BUILT_PRODUCTS_DIR` **and** `UNLOCALIZED_RESOURCES_FOLDER_PATH` (`NativeBinary.getFinalResourcesDir()`). Missing the second variable → empty provider → configuration failure.
- With `-Pcompose.ios.resources.sync=false`, embed task graph completes (resources sync disabled).
- Current Xcode script is minimal: `cd "$SRCROOT/.." && ./gradlew :composeApp:embedAndSignAppleFrameworkForXcode` — no `JAVA_HOME`, no `set -e` messaging beyond Gradle.
- Sibling project `KMP-sample` sets `ENABLE_USER_SCRIPT_SANDBOXING = NO` (required for Compose iOS resource sync since Xcode 15). Food App pbxproj does **not** set it explicitly.
- Swift host already imports `ComposeApp` and calls `MainViewControllerKt.MainViewController()`; Kotlin `MainViewController` initializes Koin + `App()`. Package rename wiring looks intact pending a green build.

**Rationale**: Spec success = Simulator Run shows shared Home UI. Unblock embed/sync + harden Xcode settings first; only touch Swift/Kotlin entry if build succeeds but UI does not.

**Alternatives considered**:
- Rewrite iOS integration via CocoaPods — rejected (YAGNI; project already uses embedAndSign).
- Disable compose iOS resource sync permanently without checking — acceptable fallback if no `composeResources` yet; prefer keeping sync **on** when Xcode env is complete so future resources work.

## R2 — Required Xcode ↔ Gradle contract

**Decision**: Keep official JetBrains path: Run Script phase invokes `:composeApp:embedAndSignAppleFrameworkForXcode` **from Xcode** so env vars are injected.

**Must-have env (set by Xcode on Run)**:
- `CONFIGURATION`, `SDK_NAME`, `ARCHS`, `PLATFORM_NAME`
- `BUILT_PRODUCTS_DIR`, `TARGET_BUILD_DIR`, `FRAMEWORKS_FOLDER_PATH`
- `UNLOCALIZED_RESOURCES_FOLDER_PATH` (required for Compose resource sync outputDir)
- `ENABLE_USER_SCRIPT_SANDBOXING=NO` (project build setting)

**Script hardening**:
- `set -e`
- Export `JAVA_HOME` via `/usr/libexec/java_home` (Xcode’s PATH often lacks JDK)
- Optional: skip when `OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED=YES` (Fleet/IDE parity)
- Prefer `basedOnDependencyAnalysis = NO` / always run phase so stale skips don’t hide Kotlin changes (Xcode 15+ script sandbox/dependency analysis pitfalls)

**Rationale**: Matches CMP docs and working KMP-sample patterns; minimal change.

**Alternatives considered**: Manual `linkDebugFrameworkIosSimulatorArm64` + drag framework — rejected (violates FR-002 / SC-002).

## R3 — Framework search / link flags

**Decision**: Keep static framework (`isStatic = true`, `baseName = ComposeApp`) with:
- `FRAMEWORK_SEARCH_PATHS` → `$(SRCROOT)/../composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)`
- `OTHER_LDFLAGS` → `-framework ComposeApp` **and** `-lsqlite3`

**Rationale**: Search path + ComposeApp flag match static embedding. `-lsqlite3` is required because SQLDelight’s sqliter driver leaves undefined `sqlite3_*` symbols in the static framework that the **host** must resolve at link time (see R6).

**Alternatives considered**: Dynamic framework — unnecessary churn; would change embed/sign behavior.

## R4 — Compose iOS resources sync strategy

**Decision**:
1. **Primary**: Fix Xcode so `UNLOCALIZED_RESOURCES_FOLDER_PATH` + sandbox settings allow sync to configure `outputDir`.
2. **Fallback** (only if sync still breaks with full Xcode env and no app `composeResources` in use): set `compose.ios.resources.sync=false` in `gradle.properties`, document re-enable when resources are added.

**Rationale**: Repo currently has no source `composeResources/` trees; sync still registers because Compose plugin is applied. Empty sync is fine once outputDir resolves; disabling is YAGNI-safe fallback.

## R5 — Validation approach

**Decision**: Manual quickstart via Xcode Simulator arm64 + optional CLI reproduce with **full** env including `UNLOCALIZED_RESOURCES_FOLDER_PATH` (e.g. `iosApp.app`).

**Rationale**: Spec SC-* are developer-workflow outcomes; no XCTest suite required for v1 (constitution: tests later).

**Implemented validation (2026-12-01)**:
- CLI embed with full env → `BUILD SUCCESSFUL` (no `compose.ios.resources.sync=false`)
- `xcodebuild` Debug → iPhone 17 Simulator → `BUILD SUCCEEDED` (repeatable)
- Launch shows Home UI (“Food App” / “Clean Architecture skeleton” / “Refresh”)
- Empty `JAVA_HOME` in Run Script logic → visible `error:` (FR-008); optional: re-confirm once from Xcode Report navigator UI

## R6 — Host must link system SQLite (`-lsqlite3`)

**Decision**: Add `-lsqlite3` to target `OTHER_LDFLAGS` (Debug + Release) in `iosApp/iosApp.xcodeproj/project.pbxproj`.

**Evidence**: After Kotlin embed succeeded, `Ld` failed with many undefined `_sqlite3_*` symbols from `libco.touchlab:sqliter-driver-cinterop-sqlite3` inside static `ComposeApp`.

**Rationale**: Static K/N frameworks do not pull Apple’s SQLite into the app automatically; the iOS host supplies it. Required for SQLDelight stack (constitution).

**Alternatives considered**: Switching off SQLDelight / using bundled sqlite — rejected (out of scope, stack change).

## R7 — Compose plist sanity: `CADisableMinimumFrameDurationOnPhone`

**Decision**: Ship `iosApp/iosApp/Info.plist` with `CADisableMinimumFrameDurationOnPhone=true`, referenced via `INFOPLIST_FILE = iosApp/Info.plist` (merged with `GENERATE_INFOPLIST_FILE = YES`).

**Evidence**: App linked and installed but crashed at runtime with Compose UIKit `PlistSanityCheck` unless that key is present and true. `INFOPLIST_KEY_CADisableMinimumFrameDurationOnPhone` alone did not appear in the built Info.plist on this Xcode version — explicit plist file fixed it.

**Rationale**: Official Compose guidance; keeps high-refresh-rate check satisfied without disabling `enforceStrictPlistSanityCheck`.

**Alternatives considered**: `ComposeUIViewController(configure = { enforceStrictPlistSanityCheck = false })` — rejected as weaker default; prefer correct plist.
