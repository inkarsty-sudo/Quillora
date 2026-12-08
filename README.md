# Quillora: Novel Writer

**Write Your Novel. Distraction-Free.**

A production-grade, offline-first Android novel-writing app built with 100% Kotlin and Jetpack
Compose. Everything lives on your device — no accounts, no tracking, no cloud dependency.

## Feature roadmap

| Phase | Scope | Status |
| --- | --- | --- |
| 1 | Project setup, 4-theme design system, MainActivity, type-safe navigation, Splash + Onboarding | ✅ done |
| 1.5 | Android foundation: notifications, folders, FileProvider, shortcuts, Glance widget, QS tiles, share-to-inbox, encrypted key store | ✅ done |
| 2 | Data layer V2: Room schema (9 tables, CASCADE), DAOs, domain models, mappers, repositories, use cases, WordCounter | ✅ done |
| 3 | Bookshelf + Files Browser | ⬜ next |
| 4 | Book structure (Parts → Chapters → Scenes) + Corkboard, drag reorder | ⬜ |
| 5 | Editor Pro: focus mode, auto-save, snapshots, find & replace, markdown preview, Smart Mentions | ⬜ |
| 6 | Story Bible 2.0 + Research Vault + Timeline | ⬜ |
| 7 | Statistics + notification settings | ⬜ |
| 8 | Export (TXT/MD/DOCX/PDF/EPUB) + Backup/Restore ZIP | ⬜ |
| 9 | AI BYOK (Gemini / OpenAI / Anthropic) with streaming | ⬜ |
| 10 | Polish & release | ⬜ |

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Kotlin 2.0.20 (100%, no Java) |
| UI | Jetpack Compose + Material 3 (BOM 2024.10.01), no XML layouts |
| Architecture | MVVM + Clean Architecture (UI → UseCase → Repository → Data) |
| DI | Hilt 2.51.1 |
| Async | Coroutines + Flow |
| Storage | Room 2.6.1 (schema V2, exportSchema on) + DataStore 1.1.1 |
| Navigation | Navigation Compose 2.8.3 with type-safe routes |
| Widgets / tiles | Glance 1.1.1, Quick Settings TileService |
| Background | WorkManager 2.10.0 |
| Build | Gradle 8.9, AGP 8.7.3, minSdk 26, targetSdk/compileSdk 35, Java 17 |

## Design system

- Colors: Paper `#F7F3EB`, Ink `#1A1A1A`, Accent Amber `#C19A5B`, Dark BG `#121212`, Dark Surface `#1E1E1E`
- Fonts: **Inter** (UI) and **Lora** (editor serif), bundled as static instances of the SIL OFL
  variable fonts in `app/src/main/res/font/`
- Themes: Paper, Dark Ink, Sepia, Midnight — stored in DataStore; dynamic color intentionally OFF
- Rules: 16dp screen padding, 48dp minimum touch targets, full font-scaling support

## Architecture

```
com.quillora.novelwriter/
  core/          theme, di, files, notifications, shortcuts, security, navigation, utils (WordCounter)
  data/
    local/       entity, dao, db (Room database + converters)
    mapper/      entity ↔ domain mapping
    preferences/ DataStore
    repository/  repository implementations
    work/        WorkManager workers
  domain/
    model/       Book, Part, Chapter, Scene, Character, Location, ResearchItem, Snapshot, WritingLog
    repository/  repository contracts
    usecase/     one use-case layer between UI and repositories
  ui/            main, splash, onboarding, home, components, navigation
  widget/        Glance home-screen widget
  tile/          Quick Settings tiles (sprint, focus mode)
```

### Database (Room, schema V2)

Nine tables with UUID string primary keys: `books`, `parts`, `chapters`, `scenes`, `characters`,
`locations`, `research_items`, `snapshots`, `writing_logs`.

- Ownership edges cascade: deleting a book deletes its parts, chapters, scenes, characters,
  locations and research; deleting a chapter deletes its scenes; snapshots die with their scene.
- Reference edges null out instead: deleting a character/location clears POV/location on scenes;
  research survives scene deletion with a cleared link; writing logs keep a plain scene reference
  so statistics history is never lost.
- All DAOs expose `Flow` observation; reorders run in `@Transaction` blocks.

## Build & test

```bash
./gradlew :app:assembleDebug     # build
./gradlew :app:testDebugUnitTest # JVM unit tests (WordCounter, mappers, use cases)
```

Open in Android Studio (Ladybug or newer) with JDK 17. The first build exports the Room schema
JSON to `app/schemas/` (commit it — it is the migration baseline).

## Privacy

Offline-first by design. The only optional network feature is the AI assistant (Phase 9), which
uses your own API key stored exclusively in EncryptedSharedPreferences (Android Keystore) — never
in Room, DataStore, logs or backups.
