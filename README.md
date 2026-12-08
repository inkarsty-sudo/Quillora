# Quillora: Novel Writer

**Write Your Novel. Distraction-Free.**

A production-grade, offline-first Android novel-writing app built with 100% Kotlin and Jetpack Compose.

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin 2.0.20 |
| UI | Jetpack Compose + Material 3 (BOM 2024.10.01) |
| Architecture | MVVM + Clean Architecture (UI → UseCase → Repository → Data) |
| DI | Hilt 2.51.1 |
| Async | Coroutines + Flow |
| Storage | DataStore 1.1.1 (Room 2.6.1 arrives with the data layer) |
| Navigation | Navigation Compose 2.8.3 (type-safe routes) |
| Widgets / tiles | Glance 1.1.1, Quick Settings TileService |
| Build | Gradle 8.9, AGP 8.7.3, minSdk 26, targetSdk/compileSdk 35, Java 17 |

## Design system

- Colors: Paper `#F7F3EB`, Ink `#1A1A1A`, Accent Amber `#C19A5B`, Dark BG `#121212`, Dark Surface `#1E1E1E`
- Fonts: **Inter** (UI) and **Lora** (editor serif), bundled as static instances of the SIL OFL variable fonts (see `app/src/main/res/font/`)
- Themes: Paper, Dark Ink, Sepia, Midnight — stored in DataStore, dynamic color intentionally OFF

## Project structure

```
com.quillora.novelwriter/
  core/       theme, di, files, notifications, shortcuts, security, navigation
  data/       preferences, repository implementations, work (workers)
  domain/     repository contracts, use cases
  ui/         main, splash, onboarding, home, components, navigation
  widget/     Glance home-screen widget
  tile/       Quick Settings tiles (sprint, focus mode)
```

## Build

```bash
./gradlew :app:assembleDebug
```

Open in Android Studio (Ladybug or newer) with JDK 17.

## Build status (phased plan)

- [x] Phase 1 — Project setup, 4-theme design system, MainActivity, type-safe navigation, Splash + Onboarding
- [x] Phase 1.5 — Android foundation: notifications channels, internal folders, FileProvider, shortcuts, Glance widget, Quick Settings tiles, share-to-inbox, encrypted key store
- [ ] Phase 2+ — Data layer V2 (Room), bookshelf, editor, story bible, statistics, export/backup, AI BYOK
