# B22 OS — Android Launcher

Native Android HOME launcher starter for package `com.bzgcreations.b22os`.

## Features
- Android HOME launcher entry point and regular app icon.
- Automatic light/dark palette based on Android system theme.
- Clock/date, search affordance, favorites and dock.
- Searchable app drawer and app launching.
- Android Settings and file picker shortcuts.

## Build
Open in Android Studio with JDK 17 and Android SDK Platform 35, sync Gradle, then Build > Build APK(s).

Install the debug APK, press Home, select B22 OS, then choose Always to set it as the default launcher.

The repository also contains a GitHub Actions workflow that builds a debug APK and uploads it as an artifact.

## Current limitations
This is an early launcher, not a replacement for Android itself. Android still provides the kernel, lock screen, notifications, quick settings, permissions, and system services. Drag-and-drop, widgets, icon packs, gesture customization, wallpaper settings, and custom notification shade are not implemented yet.
