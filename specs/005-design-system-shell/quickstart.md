# Quickstart: Design System & App Shell

## Prerequisites

- JDK / Android SDK as per repo README
- iOS: Xcode + existing CMP iOS host
- Feature artifacts: [spec.md](./spec.md), [plan.md](./plan.md), [contracts/](./contracts/)

## Build / run

```bash
# Android
./gradlew :composeApp:assembleDebug

# common tests (theme prefs / repository when added)
./gradlew :core:data:cleanAllTests :core:data:allTests --info
```

Run the Android app from Android Studio or:

```bash
./gradlew :composeApp:installDebug
```

iOS: open the existing Xcode project/workspace used by this repo and run on simulator/device.

## Manual validation (maps to SC-*)

1. **Bottom bar (SC-001)**  
   Cold start → bar shows Home / Address / Settings. Tap each within ~30s. Home = catalog cards; Address = existing list/picker flow; Settings = appearance options.

2. **Theme apply + persist (SC-002)**  
   Settings → Light → UI light within ~1s. Force-stop → relaunch → still Light. Repeat for Dark and System.

3. **System follows OS (SC-003)**  
   Settings → System. Toggle device dark mode → app chrome/screens follow without re-opening Settings.

4. **Visual checklist (SC-004)**  
   - Shared teal–slate look on shell + Settings (no orange accents)  
   - Standard switches/checkboxes/radios if used  
   - Scrollable catalog/address content not hidden under the bar  

5. **Regression (SC-005)**  
   Catalog: open a store → product list still works. Address: add/select/delete per existing rules.

6. **Guidance (SC-006)**  
   Confirm `.cursor/rules/design-system.mdc` exists and Settings/shell use `:core:ui` theme/components.

## Contract references

- [navigation.md](./contracts/navigation.md)
- [theme-repository.md](./contracts/theme-repository.md)
- [design-system.md](./contracts/design-system.md)
