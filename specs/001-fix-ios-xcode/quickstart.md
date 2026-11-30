# Quickstart: Validate iOS Simulator Launch

Use after `/speckit-implement` for `001-fix-ios-xcode`.

## Prerequisites

- Apple Silicon Mac
- Xcode installed (`xcodebuild -version`); CLT path via `xcode-select -p`
- JDK 17+ available to `/usr/libexec/java_home` (project uses 21 locally)
- Repo at workspace root containing `gradlew` and `iosApp/`

## Path A — Xcode (acceptance path)

1. Open `iosApp/iosApp.xcodeproj`
2. Select an **iPhone arm64 Simulator** destination
3. Product → Clean Build Folder (first verification after fixes)
4. Product → Run
5. **Expect**:
   - Build phase “Compile Kotlin Framework” succeeds
   - App launches on simulator
   - Shared Home UI visible (“Food App” / skeleton home — not blank host-only screen)
6. Product → Run again without manual framework copy
7. **Expect**: second launch succeeds (SC-002)

### If build fails

- Open Report navigator → find “Compile Kotlin Framework” or link step
- Confirm log shows Gradle/script error text (SC-004 / FR-008)
- Check `ENABLE_USER_SCRIPT_SANDBOXING` is `NO`
- Confirm Run Script exports `JAVA_HOME` via `/usr/libexec/java_home`
- Host must link `-lsqlite3` (SQLDelight static framework) and ship `CADisableMinimumFrameDurationOnPhone=YES` via `iosApp/iosApp/Info.plist`

## Path B — CLI smoke (optional, engineering)

Reproduce embed with **full** Xcode-like env (both vars required for Compose resource sync):

```bash
export JAVA_HOME="$(/usr/libexec/java_home)"
export CONFIGURATION=Debug
export SDK_NAME=iphonesimulator
export PLATFORM_NAME=iphonesimulator
export ARCHS=arm64
export BUILT_PRODUCTS_DIR="/tmp/foodapp-ios-smoke/Debug-iphonesimulator"
export TARGET_BUILD_DIR="$BUILT_PRODUCTS_DIR"
export FRAMEWORKS_FOLDER_PATH="iosApp.app/Frameworks"
export UNLOCALIZED_RESOURCES_FOLDER_PATH="iosApp.app"
export CONTENTS_FOLDER_PATH="iosApp.app"
mkdir -p "$BUILT_PRODUCTS_DIR/$UNLOCALIZED_RESOURCES_FOLDER_PATH/Frameworks"
./gradlew :composeApp:embedAndSignAppleFrameworkForXcode
```

**Expect**: `BUILD SUCCESSFUL`. Framework available under  
`composeApp/build/xcode-frameworks/Debug/$SDK_NAME/ComposeApp.framework`  
(or symlinked into `BUILT_PRODUCTS_DIR` per embed behavior).

> Missing `UNLOCALIZED_RESOURCES_FOLDER_PATH` reproduces the known  
> `syncComposeResourcesForIos` / `outputDir` configuration failure.

## Mapping to success criteria

| Criterion | How to verify |
|-----------|----------------|
| SC-001 | Path A steps 1–5, single attempt after prerequisites |
| SC-002 | Path A steps 6–7 |
| SC-003 | Home / Compose UI visible on first screen |
| SC-004 | Induce failure (e.g. bad `JAVA_HOME`) → error in Xcode log |

## Contract reference

See [contracts/ios-host-composeapp.md](./contracts/ios-host-composeapp.md).
