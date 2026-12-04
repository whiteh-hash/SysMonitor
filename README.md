# SysMonitor

Android real-time system monitor built with Kotlin, Jetpack Compose, Material 3, MVVM, Hilt, and Room dependencies.

## Implemented
- CPU utilization from `/proc/stat` when the device permits access.
- Device-wide RAM usage via `ActivityManager.MemoryInfo`.
- Battery percentage and device uptime.
- Compose dashboard refreshing once per second.
- GitHub Actions workflow for a debug build.

## Build
Use Android Studio with JDK 17 and Android SDK 35. Run `gradle assembleDebug` or open the project in Android Studio.

## Notes
CPU readings may be unavailable on devices that restrict `/proc/stat`. RAM describes the whole device, not this app's private memory. Room dependencies are present, but persistent metric history is not implemented yet.

## CI artifact

Successful workflow runs publish `SysMonitor-debug.apk` as a downloadable GitHub Actions artifact for 14 days.

## Status
Initial application implementation. Compilation must be confirmed by a successful CI run.
