# VoltageOS Launcher3 — Standalone Android App

Standalone Gradle port of `VoltageOS/packages_apps_Launcher3` (branch `17`, including all custom commits like Big Folders `2x2` / `3x1` / `3x3` and App Drawer horizontal spacing).

## Key Standalone Changes
- **Package ID:** `com.voltage.launcher3` (Java namespace remains `com.android.launcher3`), so it installs side-by-side with your stock launcher without conflicting.
- **Compatibility:** `minSdk = 30` (Android 11+), `compileSdk = 36`, `targetSdk = 36`.
- **Vendored AOSP libraries** (`standalone/sysui-libs/`): `iconloaderlib`, `animationlib`, and `msdllib` from AOSP `frameworks/libs/systemui` (`android-cts-17.2_r1`, Apache-2.0).
- **Compatibility shims** (`standalone/compat-src/` & `standalone/compat-res/`): Lightweight replacements for `SettingsLib` (`CollapsingToolbarBaseActivity`, `SliderPreference`, `SelectorWithWidgetPreference`, `AdaptiveIconShapeDrawable`), `PluginCoreLib`, `SysUiStatsLog`, `PackageMonitor`, `OmniJawsClient` (no-op weather stub), `UserType`, and hidden/aconfig flags.
- **Flags generator** (`standalone/generate_flags.py`): Generates `com.android.launcher3.Flags` from `aconfig/*.aconfig`.
- **Note:** Because it runs as a regular user-installed app (not privileged `system_ext`), **Quickstep/Recents gestures**, **App Lock ROM hooks**, and **OmniJaws weather** are not available on unrooted stock ROMs. Home screen, Big Folders, App Drawer, Widgets, Icon Packs, Notification Dots (via Notification Access), and Settings work as a normal Android launcher.

## Build Locally
```bash
python3 standalone/generate_flags.py
./gradlew :app:assembleDebug
```
Output APK: `app/build/outputs/apk/debug/app-debug.apk`

## Build via GitHub Actions
Every push to `standalone-app` (or manual **Run workflow** in the **Actions** tab) builds both:
- `VoltageLauncher3-debug.apk`
- `VoltageLauncher3-release.apk` (uses your repo keystore secrets if set, otherwise falls back to debug signing so it installs directly)
