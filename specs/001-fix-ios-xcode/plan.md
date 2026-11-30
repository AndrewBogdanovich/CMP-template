# Implementation Plan: Fix iOS Simulator Launch

**Branch**: `001-fix-ios-xcode` | **Date**: 2026-12-01 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-fix-ios-xcode/spec.md`

## Summary

Restore a one-click Xcode **Run** on arm64 iOS Simulator for Food App after the multi-module / `com.pp.food.app` rename. Keep the existing CMP integration (`:composeApp` → static `ComposeApp.framework` via `embedAndSignAppleFrameworkForXcode`), harden the Xcode shell phase and project settings so Gradle receives the required Xcode environment (notably resource sync paths + JDK), link host with `-lsqlite3` for SQLDelight/sqliter, ship `CADisableMinimumFrameDurationOnPhone` via `iosApp/iosApp/Info.plist`, and verify Swift host ↔ `MainViewController` wiring launches the shared Home UI.

**Implementation status (2026-12-01)**: Done — Simulator build/run validated; see `research.md` R6–R7 and `tasks.md`.

## Technical Context

**Language/Version**: Kotlin 2.4.x (CMP), Swift 5, Gradle 9.5.1  

**Primary Dependencies**: Compose Multiplatform 1.11.x, Kotlin Multiplatform, Xcode 27.x / iOS 17+ deployment target, Koin (runtime only)  

**Storage**: N/A (no product data changes)  

**Testing**: Manual Xcode Run on arm64 Simulator; optional CLI `embedAndSignAppleFrameworkForXcode` with full Xcode env for regression  

**Target Platform**: iOS Simulator arm64 (Apple Silicon Mac); iOS deployment target 17.0  

**Project Type**: Compose Multiplatform mobile app (Android + iOS host)  

**Performance Goals**: First successful Run after prerequisites; back-to-back Runs without manual framework copy  

**Constraints**: No new features; no Android/CI/device/App Store work; YAGNI — minimal Xcode/Gradle/Swift fixes only; constitution stack unchanged  

**Scale/Scope**: Touch `iosApp/` Xcode project, `:composeApp` iOS framework config, possibly `gradle.properties`, Swift/Kotlin entry files only if broken  

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| SDD artifacts exist (spec → plan) | PASS | This plan |
| Clean Architecture boundaries | PASS | No feature/data layer changes; host + framework wiring only |
| Stack constraints (CMP, Koin, etc.) | PASS | Keep `ComposeApp` framework + existing libs |
| YAGNI / KISS | PASS | Fix run path only; no new modules or harness |
| Human-readable / minimal diff | PASS | Prefer settings/script fixes over refactors |

**Post-design re-check**: PASS — design stays in `iosApp` + `:composeApp` build surface; no domain/data/UI architecture churn.

## Project Structure

### Documentation (this feature)

```text
specs/001-fix-ios-xcode/
├── plan.md              # This file
├── research.md          # Phase 0
├── data-model.md        # Phase 1
├── quickstart.md        # Phase 1
├── contracts/           # Phase 1 — host ↔ framework contract
└── tasks.md             # Phase 2 (/speckit-tasks — not created here)
```

### Source Code (repository root)

```text
iosApp/
├── iosApp.xcodeproj/project.pbxproj   # script phase, sandbox, -framework ComposeApp, -lsqlite3
└── iosApp/
    ├── Info.plist                     # CADisableMinimumFrameDurationOnPhone + launch/orientations
    ├── iOSApp.swift                   # @main host
    └── ContentView.swift              # UIViewControllerRepresentable → MainViewController

composeApp/
├── build.gradle.kts                   # iosArm64 / iosSimulatorArm64 ComposeApp framework
└── src/iosMain/kotlin/.../MainViewController.kt

gradle.properties                      # optional compose.ios.resources.sync if needed (unused; sync works with full Xcode env)
```

**Structure Decision**: Existing CMP layout — Xcode thin host + `:composeApp` framework. No new modules.

### Host link / plist requirements (post-implement)

| Setting | Value | Why |
|---------|--------|-----|
| `OTHER_LDFLAGS` | `-framework ComposeApp` + `-lsqlite3` | Static framework + SQLDelight sqliter symbols |
| `ENABLE_USER_SCRIPT_SANDBOXING` | `NO` | Compose iOS resource sync |
| `INFOPLIST_FILE` | `iosApp/Info.plist` | Includes `CADisableMinimumFrameDurationOnPhone=true` (Compose UIKit sanity check) |

## Complexity Tracking

> No constitution violations requiring justification.
