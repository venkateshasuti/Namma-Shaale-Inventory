# Namma-Shaale Inventory

A production-ready Android application for managing school assets, performing health checks, and logging issues.

## Tech Stack
- **Language**: Kotlin
- **Architecture**: MVVM with Repository pattern
- **UI**: Jetpack Compose (Material 3)
- **Database**: Room
- **Async**: Coroutines & Flow
- **Navigation**: Navigation Compose
- **Camera**: CameraX
- **Background Tasks**: WorkManager
- **Image Loading**: Coil
- **PDF Generation**: PdfDocument API

## Features
- **Dashboard**: Overview of asset health and recent issues.
- **Asset Management**: Add, edit, search, and filter assets.
- **Health Checks**: Guided workflow for monthly auditing.
- **Issue Log**: Report lost or damaged items.
- **Repair Queue**: Track items sent for repair.
- **Reporting**: Generate PDF reports and share text summaries.
- **Camera Integration**: Capture photos of assets.
- **Notifications**: Monthly reminders for health checks.

## Setup & Run
1. Open the project in Android Studio.
2. Sync Gradle dependencies.
3. Run the `app` module on an emulator or physical device (Min SDK 26).
4. The database is pre-populated with 10 sample assets on first launch.
