# Data Model: Fix iOS Simulator Launch

No product/domain entities. Build-time / run-time integration entities only.

## Entities

### iOS Host App
- **Identity**: Xcode target `iosApp`, bundle id `com.pp.food.app`
- **Attributes**: deployment target (≥17), signing style Automatic (simulator), `INFOPLIST_FILE=iosApp/Info.plist` (must include `CADisableMinimumFrameDurationOnPhone=true`)
- **Responsibilities**: `@main` entry, embed Compose UI via `UIViewControllerRepresentable`
- **Relationships**: depends on **Shared Native Binary** at link/run time; links `-lsqlite3`

### Shared Native Binary (`ComposeApp`)
- **Identity**: static framework `ComposeApp.framework` produced by `:composeApp`
- **Attributes**: `baseName=ComposeApp`, `isStatic=true`, targets `iosArm64` + `iosSimulatorArm64`, bundleId `com.pp.food.app.ComposeApp`
- **Outputs**: under `composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)/`
- **Public entry**: `MainViewController()` → Compose `App()` / Home UI
- **Relationships**: consumed by **iOS Host App** via search paths + `-framework ComposeApp` (+ host `-lsqlite3` for sqliter)

### Simulator Run Target
- **Identity**: arm64 iOS Simulator destination selected in Xcode
- **Attributes**: `SDK_NAME` (e.g. `iphonesimulator`), `ARCHS=arm64`, Debug/Release `CONFIGURATION`
- **Relationships**: drives env vars for Gradle embed/sync tasks

### Xcode → Gradle Build Bridge
- **Identity**: Run Script phase “Compile Kotlin Framework”
- **Attributes**: working directory repo root; task `:composeApp:embedAndSignAppleFrameworkForXcode`; requires JDK + Xcode env
- **Validation rules**:
  - Must fail visibly if Gradle/JDK missing (FR-008)
  - Must not require manual framework copy (FR-002, FR-007)
  - Resource sync needs `BUILT_PRODUCTS_DIR` + `UNLOCALIZED_RESOURCES_FOLDER_PATH` when `compose.ios.resources.sync` ≠ false

## State transitions (build)

```text
[Idle]
  → [Xcode Run started]
  → [Script: Gradle embedAndSign…]
      → success → [Link host + framework] → [Install on Simulator] → [Launch] → [Home UI visible]
      → failure → [Xcode build log shows failing task] → [Idle]
```

## Validation rules (from spec)

| Rule | Entity |
|------|--------|
| FR-001 / SC-001 | Simulator Run Target + Host |
| FR-002 / FR-007 / SC-002 | Build Bridge + Shared Binary |
| FR-003 / SC-003 | Host ↔ Shared Binary entry |
| FR-004 / FR-005 | Build Bridge + search/link settings |
| FR-008 / SC-004 | Build Bridge failure surfacing |
