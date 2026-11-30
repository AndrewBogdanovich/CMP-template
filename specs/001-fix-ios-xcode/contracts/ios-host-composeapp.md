# Contract: iOS Host ↔ ComposeApp framework

## Purpose

Stable integration surface between the Xcode host (`iosApp`) and the KMP/CMP framework (`ComposeApp`) so Simulator Run shows the shared UI.

## Framework identity

| Field | Value |
|-------|-------|
| Framework module name | `ComposeApp` |
| Binary kind | Static framework |
| Producer Gradle module | `:composeApp` |
| Embed task | `:composeApp:embedAndSignAppleFrameworkForXcode` |
| Search path pattern | `composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)` |
| Link flags | `-framework ComposeApp` and `-lsqlite3` (SQLDelight / sqliter) |
| Host Info.plist | `iosApp/iosApp/Info.plist` must include `CADisableMinimumFrameDurationOnPhone=true` |

## Swift → Kotlin API

| Swift call site | Kotlin export | Semantics |
|-----------------|---------------|-----------|
| `import ComposeApp` | framework module | Required |
| `MainViewControllerKt.MainViewController()` | `fun MainViewController()` in `com.pp.food.app` | Returns `UIViewController` hosting Compose `App()` |

**Invariants**:
- Host must not reimplement app UI in Swift beyond the representable wrapper
- Koin init remains inside Kotlin entry (lazy) before `App()` composition
- Bundle id of host: `com.pp.food.app`; framework bundleId option may differ (`com.pp.food.app.ComposeApp`) and must not break Simulator Run

## Xcode script phase contract

**Phase name**: `Compile Kotlin Framework`  
**When**: Before compile sources / as configured in `pbxproj`  
**Command (logical)**:
1. `cd` to repository root (`$SRCROOT/..`)
2. Ensure JDK visible (`JAVA_HOME`)
3. Invoke `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`
4. Non-zero Gradle exit ⇒ fail the Xcode build (visible log)

**Required Xcode-provided environment** (non-exhaustive):
- `CONFIGURATION`, `SDK_NAME`, `ARCHS`, `PLATFORM_NAME`
- `BUILT_PRODUCTS_DIR`, `TARGET_BUILD_DIR`, `FRAMEWORKS_FOLDER_PATH`
- `UNLOCALIZED_RESOURCES_FOLDER_PATH` — required for Compose iOS resource sync `outputDir`

**Required project settings**:
- `ENABLE_USER_SCRIPT_SANDBOXING = NO`

## Error contract (FR-008)

| Condition | Observable result |
|-----------|-------------------|
| Gradle/JDK missing or task fails | Xcode build fails; script/Gradle stderr in build log |
| Framework missing from search path | Link error referencing `ComposeApp` |
| Entry symbol missing | Swift compile/link error on `MainViewControllerKt` |

## Out of scope

CocoaPods podspec, SPM package for ComposeApp, physical device provisioning.
