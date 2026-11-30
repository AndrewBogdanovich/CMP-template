# Tasks: Fix iOS Simulator Launch

**Input**: Design documents from `/specs/001-fix-ios-xcode/`

**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/, quickstart.md

**Tests**: Not requested in spec — validation is manual via `quickstart.md` (Xcode Run + optional CLI smoke). No automated XCTest/unit tasks.

**Organization**: Tasks grouped by user story (P1 Simulator Run, P2 Diagnosable failures).

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: US1 / US2 from spec.md
- Exact file paths included

## Path Conventions

- Xcode host: `iosApp/`
- Shared framework module: `composeApp/`
- Feature docs: `specs/001-fix-ios-xcode/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Confirm environment and baseline artifacts before changing build wiring

- [x] T001 Verify local prerequisites (Xcode via `xcode-select -p`, JDK via `/usr/libexec/java_home`, `./gradlew` at repo root) and note versions in the implement session notes
- [x] T002 [P] Re-read `specs/001-fix-ios-xcode/plan.md`, `research.md`, and `contracts/ios-host-composeapp.md` and list the concrete files that will change (`iosApp/iosApp.xcodeproj/project.pbxproj`, optional `gradle.properties`, Swift/Kotlin entry only if needed)
- [x] T003 [P] Capture baseline failure: run CLI smoke **without** `UNLOCALIZED_RESOURCES_FOLDER_PATH` (see research R1) and confirm `:composeApp:syncComposeResourcesForIos` / `outputDir` error still reproduces

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Harden Xcode ↔ Gradle bridge so any Simulator Run can invoke embed/sign correctly

**⚠️ CRITICAL**: No user story validation can succeed until this phase is complete

- [x] T004 Set `ENABLE_USER_SCRIPT_SANDBOXING = NO` on project-level Debug/Release configs in `iosApp/iosApp.xcodeproj/project.pbxproj` (research R2; required for Compose iOS resource sync)
- [x] T005 Harden Run Script phase “Compile Kotlin Framework” in `iosApp/iosApp.xcodeproj/project.pbxproj`: `set -e`, export `JAVA_HOME` from `/usr/libexec/java_home`, `cd "$SRCROOT/.."`, invoke `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`, optional `OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED` skip; keep phase always-running / disable dependency-analysis skip if present
- [x] T006 [P] Verify **Shared Native Binary** settings in `composeApp/build.gradle.kts` match contract: `baseName = "ComposeApp"`, `isStatic = true`, `iosArm64` + `iosSimulatorArm64`, `binaryOption("bundleId", "com.pp.food.app.ComposeApp")` per `data-model.md` → Shared Native Binary attributes
- [x] T007 [P] Verify host link settings in `iosApp/iosApp.xcodeproj/project.pbxproj` for Debug/Release: `FRAMEWORK_SEARCH_PATHS` includes `$(SRCROOT)/../composeApp/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)` and `OTHER_LDFLAGS` includes `-framework ComposeApp`; `PRODUCT_BUNDLE_IDENTIFIER = com.pp.food.app` per `data-model.md` → iOS Host App
- [x] T008 Prove Gradle bridge with **full** Xcode-like env including `BUILT_PRODUCTS_DIR` and `UNLOCALIZED_RESOURCES_FOLDER_PATH` (CLI snippet in `specs/001-fix-ios-xcode/quickstart.md` Path B); expect `BUILD SUCCESSFUL`. Only if sync still fails under full env **and** no app `composeResources` are required, add `compose.ios.resources.sync=false` to `gradle.properties` as documented fallback (research R4)

**Checkpoint**: Foundation ready — embed/sign works from scripted env; Xcode project settings match contract

---

## Phase 3: User Story 1 - Run the app on iOS Simulator (Priority: P1) 🎯 MVP

**Goal**: Developer opens `iosApp/iosApp.xcodeproj`, Runs on arm64 Simulator, sees shared Home / Compose UI without manual framework copy

**Independent Test**: Clean Build + Run once on arm64 Simulator → Home UI visible; Run again succeeds (spec US1 / SC-001…SC-003)

### Implementation for User Story 1

- [x] T009 [US1] Confirm Swift host wiring in `iosApp/iosApp/ContentView.swift` and `iosApp/iosApp/iOSApp.swift` matches `contracts/ios-host-composeapp.md` (`import ComposeApp`, `MainViewControllerKt.MainViewController()`)
- [x] T010 [P] [US1] Confirm Kotlin entry in `composeApp/src/iosMain/kotlin/com/pp/food/app/MainViewController.kt` still exposes `MainViewController()`, initializes Koin, and hosts `App()` (shared Home UI)
- [x] T011 [US1] Fix any broken host ↔ entry wiring discovered in T009/T010 (package rename leftovers only — no new features) in the same Swift/Kotlin entry files
- [x] T012 [US1] Execute Path A from `specs/001-fix-ios-xcode/quickstart.md`: Xcode Run on arm64 Simulator; resolve remaining build/link issues in `iosApp/iosApp.xcodeproj/project.pbxproj` or `:composeApp` until Home UI is visible (FR-001…FR-007, SC-001, SC-003)
- [x] T013 [US1] Perform second consecutive Xcode Run without manual framework copy and confirm success (FR-007, SC-002; `data-model.md` → Xcode → Gradle Build Bridge validation rules)

**Checkpoint**: User Story 1 fully demonstrable — MVP iOS Simulator launch works

---

## Phase 4: User Story 2 - Failures are diagnosable (Priority: P2)

**Goal**: When shared-binary preparation fails, Xcode build log shows a clear failing step (FR-008, SC-004)

**Independent Test**: Break JDK/`JAVA_HOME` or force Gradle failure → Run fails with visible script/Gradle error in Xcode log; restore and confirm green again

### Implementation for User Story 2

- [x] T014 [US2] Ensure Run Script in `iosApp/iosApp.xcodeproj/project.pbxproj` propagates non-zero Gradle exit and does not swallow stderr (align with `contracts/ios-host-composeapp.md` Error contract)
- [x] T015 [US2] Add a short failure-hint comment or `echo` preamble in the same Run Script phase (e.g. remind that sandbox must be NO / JDK required) without changing happy-path behavior
- [x] T016 [US2] Validate Path A failure mode from `specs/001-fix-ios-xcode/quickstart.md` (“If build fails”): induce a controlled failure, confirm log identifies the failing stage, then restore working config from Phase 3

**Checkpoint**: User Stories 1 and 2 both satisfied — green Run + diagnosable red Run

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: Document the fixed path and keep scope tight

- [x] T017 [P] Update root `README.md` iOS run notes if they are stale (point to opening `iosApp/iosApp.xcodeproj` + Simulator Run)
- [x] T018 [P] Confirm `specs/001-fix-ios-xcode/quickstart.md` still matches the final script/env (adjust only if implementation diverged)
- [x] T019 Run final acceptance pass against SC-001…SC-004 using `specs/001-fix-ios-xcode/quickstart.md` and mark checklist outcomes in the implement session / ready for `/speckit-review`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies
- **Foundational (Phase 2)**: Depends on Setup — **BLOCKS** US1/US2
- **User Story 1 (Phase 3)**: Depends on Foundational
- **User Story 2 (Phase 4)**: Depends on Foundational; best after US1 green so failure test can restore a known-good config
- **Polish (Phase 5)**: After desired stories complete (MVP can polish after US1 only)

### User Story Dependencies

- **US1 (P1)**: After Phase 2 only — MVP
- **US2 (P2)**: After Phase 2; practically after T012 so diagnosability is verified against a working baseline

### Parallel Opportunities

- T002 ∥ T003 (Setup)
- T006 ∥ T007 (Foundational, different files)
- T009 ∥ T010 (US1 verification, different files)
- T017 ∥ T018 (Polish docs)

---

## Parallel Example: User Story 1

```bash
# After Phase 2 completes, verify entry points in parallel:
Task: "T009 Confirm Swift host wiring in iosApp/iosApp/ContentView.swift"
Task: "T010 Confirm Kotlin entry in composeApp/src/iosMain/kotlin/com/pp/food/app/MainViewController.kt"
# Then sequentially: T011 (fixes) → T012 (Xcode Run) → T013 (second Run)
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1 Setup  
2. Phase 2 Foundational (CRITICAL)  
3. Phase 3 US1 → **STOP and VALIDATE** on Simulator  
4. Optionally Phase 4 US2 + Phase 5 polish  

### Incremental Delivery

1. Setup + Foundational → embed/sign proven  
2. US1 → Home UI on Simulator (MVP!)  
3. US2 → failure visibility  
4. Polish docs / final SC pass → `/speckit-review`

---

## Notes

- [P] = different files, no incomplete dependencies
- No automated test tasks (not requested)
- Prefer minimal diffs in `project.pbxproj` / script / settings over refactors
- Fallback `compose.ios.resources.sync=false` only per T008 criteria (YAGNI)
- Next command after tasks: `/speckit-implement` (or `/speckit-analyze` optional)
