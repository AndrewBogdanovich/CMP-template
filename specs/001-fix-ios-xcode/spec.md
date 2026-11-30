# Feature Specification: Fix iOS Simulator Launch

**Feature Branch**: `001-fix-ios-xcode`

**Created**: 2026-12-01

**Status**: Implemented

**Input**: User description: "Fix the Food App iOS Xcode project so developers can Build and Run on an iOS Simulator. Success: opening iosApp/iosApp.xcodeproj, selecting an arm64 simulator, pressing Run builds the ComposeApp framework via the existing Gradle embedAndSignAppleFrameworkForXcode phase, launches the app, and shows the shared Compose UI from MainViewController. In scope: Xcode project settings, shell build phase, framework search/link flags, Gradle iOS framework config, and minimal Swift/Kotlin entry wiring if broken after the multi-module/package rename. Out of scope for v1: new product features, Android, App Store/TestFlight/CI, and non-essential refactors. Acceptance: clean successful Run on simulator with Home/Compose UI visible; repeatable without manual framework copy."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Run the app on iOS Simulator (Priority: P1)

A developer opens the iOS app project on their Mac, picks an Apple Silicon simulator, and starts a run. The project builds, the app installs on the simulator, and the familiar shared app home screen appears without extra manual steps.

**Why this priority**: Without a working iOS run path, the multiplatform app cannot be validated on iOS at all.

**Independent Test**: Open the iOS project, select an arm64 simulator, press Run once, and confirm the shared home UI is visible.

**Acceptance Scenarios**:

1. **Given** a clean checkout of the repo on an Apple Silicon Mac with standard iOS development tools installed, **When** the developer opens the iOS app project and runs it on an arm64 simulator, **Then** the build completes successfully and the app launches.
2. **Given** a successful launch, **When** the developer looks at the first screen, **Then** they see the shared Food App home / Compose UI (not a blank or native stub-only screen).
3. **Given** a successful first run, **When** the developer presses Run again without manually copying binaries, **Then** the app builds and launches successfully again.

---

### User Story 2 - Failures are diagnosable (Priority: P2)

If the iOS build cannot complete, the developer sees a clear failure in the normal build log for the failing step, rather than a silent or empty outcome that requires hunting for missing artifacts by hand.

**Why this priority**: Speeds up recovery when the environment is incomplete; secondary to actually being able to run.

**Independent Test**: Induce or observe a build failure (e.g. missing toolchain) and confirm the Xcode build log surfaces the failing phase with a non-empty error.

**Acceptance Scenarios**:

1. **Given** the iOS project cannot produce a runnable app, **When** the developer starts a Run, **Then** the build stops with a visible error in the Xcode build log for the step that failed.

---

### Edge Cases

- Non-arm64 simulator destinations (e.g. x86_64): **Won’t fix in v1** — target is Apple Silicon / arm64 only (see Assumptions).
- After a failed half-build, a subsequent Run should recover via the always-run Gradle script phase without manual framework copy (validated for happy path + scripted JDK failure).
- Missing JDK / misconfigured Xcode CLT: Run Script must fail with a visible `error:` / Gradle message in the Xcode build log (FR-008 / SC-004).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Developers MUST be able to open the project's iOS application project file and start a Run targeting an iOS Simulator on Apple Silicon.
- **FR-002**: A successful Run MUST install and launch the app on the selected simulator without requiring the developer to manually copy or sign shared native binaries.
- **FR-003**: After launch, the app MUST present the shared cross-platform UI entry (home experience), wired through the existing iOS host entry point.
- **FR-004**: The automated build step that prepares the shared native binary for Xcode MUST run as part of the normal Xcode build/run flow.
- **FR-005**: Search/link configuration for the shared native binary MUST resolve correctly for Debug simulator builds so the host app can import and call the shared entry.
- **FR-006**: If package/module rename left the iOS host or shared entry disconnected, the project MUST restore minimal host ↔ shared entry wiring so the UI appears.
- **FR-007**: A second consecutive Run on the same simulator MUST succeed without additional manual artifact steps.
- **FR-008**: Build failures in the shared-binary preparation step MUST surface in the Xcode build log (non-zero failure, visible message).

### Key Entities

- **iOS host app**: Native shell the developer opens and runs from Xcode; hosts the shared UI.
- **Shared native binary**: Cross-platform UI/runtime artifact consumed by the iOS host during build/run.
- **Simulator run target**: arm64 iOS Simulator used for local verification.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A developer on an Apple Silicon Mac completes first successful simulator launch (project open → Run → home UI visible) in a single uninterrupted attempt after environment prerequisites are met.
- **SC-002**: 100% of consecutive Run attempts on the same arm64 simulator succeed without any manual binary copy/sign steps (sample: at least 2 back-to-back runs).
- **SC-003**: On a successful run, the shared home UI is visible within normal local-dev expectations (no blank white screen / placeholder-only host).
- **SC-004**: When prerequisites are missing, the developer can identify the failing stage from the Xcode build log alone without inspecting undocumented folders.

## Assumptions

- Target machine is Apple Silicon (arm64); primary verification target is iOS Simulator arm64.
- Xcode and command-line tools are installed; JDK suitable for the project's Gradle wrapper is available to build scripts invoked from Xcode.
- Physical device, App Store, TestFlight, and CI pipelines are out of scope for v1.
- No new product features or UI redesign — only restore/fix the existing iOS run path after the multi-module/package rename.
- Android run path is unchanged and out of scope.
- "Home / Compose UI visible" means the current skeleton home screen from the shared app, not a new screen.
