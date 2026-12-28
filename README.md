# TEFLPath — Personal Job-Match Assistant

#### Video Demo: `<URL HERE>`

#### Description

**TEFLPath** is an Android application built with Kotlin and Jetpack Compose that acts as a personal job-match assistant with multimodal CV analysis powered by Gemini via Firebase AI Logic and App Check. Users can upload their CV (PDF, JPG/PNG/WEBP image, or plain text), automatically extract their skills, certifications, experience, and search keywords, receive accurate CV-aligned job matches across live remote/international job boards, generate tailored cover letters and pitches, chat with a streaming AI career coach, and track applications locally with Room.

## Key Features

- **Multimodal CV Upload & AI Parsing** (`CvMatchCard.kt`, `AiApplicationAssistant.kt`, `DocumentVaultHelper.kt`): Zero-permission Android document picker (`ActivityResultContracts.OpenDocument`) supporting PDF, JPG/PNG/WEBP images, and TXT/CSV/MD files. Gemini extracts candidate details, skills, certifications, and job-search keywords into structured JSON using `responseSchema`.
- **Accurate CV-Based Job Matching** (`JobFeedService.kt`, `MainViewModel.kt`): Fetches live job openings from Remotive, Jobicy, and Arbeitnow, runs CV keyword-driven queries, immediately re-scores existing matches on CV upload, and supports Gemini AI batch reviews that refine match scores and explain why each role fits or where gaps exist.
- **Personal AI Job Assistant & Application Packets** (`AssistantScreen.kt`, `AiApplicationAssistant.kt`): Streaming multi-turn career coach grounded in the user's CV and live matched jobs, plus one-tap tailored cover letter, outreach pitch, readiness score, and strengths/gaps generation.
- **Application Tracker & Local Vault** (`DashboardScreen.kt`, `ProfileScreen.kt`, `LocalRepository.kt`, `TeflDatabase.kt`): Full on-device Room persistence for profile, certifications, uploaded documents (app-private storage), saved/applied jobs, status pipeline, offline report exports, and home-screen widget (`TeflPathWidgetProvider.kt`).
- **Background Match Checks & Alerts** (`JobMatchWorker.kt`, `JobNotificationHelper.kt`): Optional periodic background scanning and notifications for high-scoring matches.
- **Combined Source Bundle**: `TEFLPATH_FULL_CODE.md` includes the concatenated Kotlin, Gradle, and XML source files in one readable document.

## Project Structure

- `app/src/main/java/com/example/MainActivity.kt` — App entry point, edge-to-edge setup, and Firebase App Check initialization.
- `app/src/main/java/com/example/core/` — App Check helper (`AppCheckInit.kt`), document vault (`DocumentVaultHelper.kt`), bundled CV seeder, notifications, shortcuts, and offline export utilities.
- `app/src/main/java/com/example/data/` — Domain models (`Models.kt`), Gemini AI Logic assistant (`AiApplicationAssistant.kt`), job-board fetcher and scorer (`JobFeedService.kt`), Room database and repository (`local/`, `LocalRepository.kt`), preferences (`PrefsStore.kt`), background worker (`JobMatchWorker.kt`), and opportunity directory (`OpportunityDirectory.kt`).
- `app/src/main/java/com/example/ui/` — Material 3 theme (`theme/`), navigation shell (`AppNavigation.kt`), shared state manager (`MainViewModel.kt`), reusable components (`components/CvMatchCard.kt`, etc.), and screens (`DirectDashboardScreen.kt`, `JobsScreen.kt`, `DashboardScreen.kt`, `AssistantScreen.kt`, `ProfileScreen.kt`).
- `app/src/main/java/com/example/widget/` — Home-screen widget provider.
- `app/src/main/res/` — Strings, colors, themes, drawables, fonts, launcher icons, layouts, and XML configs.
- `app/src/main/assets/` — Sample bundled PDF CV asset.
- `gradle/` — Version catalog (`libs.versions.toml`) and Gradle wrapper.
- `TEFLPATH_FULL_CODE.md` — Single-file readable source bundle.

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3, Navigation / adaptive NavigationRail
- **Architecture:** MVVM (`ViewModel`, `StateFlow`, `collectAsStateWithLifecycle`) + Repository pattern
- **AI:** Firebase AI Logic (`Firebase.ai`, `gemini-4-hydrogen` with `gemini-3.5-flash-lite` failover) + Firebase App Check (no client-side API keys)
- **Networking & Images:** OkHttp, Coil
- **Persistence & Background:** Room, DataStore Preferences, WorkManager

## How to Build & Run

1. Open the project folder in **Android Studio**.
2. Add your own Firebase project configuration file (`app/google-services.json`) with **Firebase AI Logic** and **App Check** enabled (matching `applicationId` in `app/build.gradle.kts`, or update it to your package name).
3. Sync Gradle and run the `app` configuration on an Android emulator or device (API 24+).

> **Excluded from this submission archive for security/size:** `build/` directories, `.gradle/`, `debug.keystore*`, `.env`, `app/google-services.json`, and `firebase_applet_config.xml`.
