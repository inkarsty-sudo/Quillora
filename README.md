# Quillora: Novel Writer

Production-ready, offline-first Android novel-writing studio. 100% Kotlin + Jetpack Compose.

## Status

- **Phase 1 & 1.5 — Foundation** (done): Gradle 8.9 / AGP 8.7.3 / Kotlin 2.0.20 project, Material 3
  theme (Paper / Dark Ink / Sepia / Midnight, dynamic color OFF), Inter + OFL Lora fonts, splash,
  3-step onboarding, type-safe navigation skeleton, notification channels, quick settings tiles
  (Sprint, Focus), app shortcuts, `SendToQuilloraActivity` share-to-inbox, Glance writing widget.
- **Phase 2 — Data & Domain Core** (done): Room `quillora.db` (9 entities, CASCADE deletes,
  `@Transaction` reordering, exportSchema), DataStore preferences + theme selection, full
  UseCase → Repository → DAO layering, word counting, writers-block shuffler, streak/sprint/log
  models, 4 unit-test suites.
- **Phase 3 — Library** (done): Bookshelf with search, 8-color cover system, create/edit dialog,
  swipe-to-delete with undo (soft delete + restore), empty states; Files Browser (backups, exports,
  research, avatars, inbox) with share/open/delete and storage gauge.
- **Phase 4 — Manuscript Structure** (done): Book Detail with Parts → Chapters → Scenes outline,
  inline create/rename/delete with confirmations, drag-and-drop reordering (sh.calvin reorderable)
  persisting every move transactionally, Corkboard view with scene cards (POV, location, words,
  status) and cross-chapter drag.
- **Phase 5 — Editor Pro** (done): 100k-word-safe `BasicTextField` + `TextFieldValue` surface with
  Lora 18sp, focus mode (hides system bars), live words/chars/reading-time bar with save state,
  2000ms-debounce auto-save, metadata panel (POV, location, story date, status, goal, conflict,
  outcome), smart `@` character mentions with tap-to-open card, snapshot history with restore,
  find & replace, markdown preview with clickable mentions.
- **Phase 6 — Story Bible, Research Vault, Timeline** (done): character and location profiles with
  image avatars (photo picker → private storage), typed research items with scene attachments and
  link opening, story timeline with editable story dates.
- **Phase 7 — Statistics** (done): per-book word totals, day streak, best day, sessions, average;
  Vico 1.15 column chart (words/day, 14 days) and cumulative line chart; editor now logs writing
  sessions with word deltas automatically.
- **Phase 8 — Export & Backup** (done): export book to TXT, Markdown, DOCX (POI), EPUB 3,
  PDF (paginated); full ZIP backup/restore of database + attachments with app-restart handoff;
  daily AutoBackupWorker keeping the newest 7 archives.
- **Phase 9 — AI BYOK** (done): streaming assistant (OpenAI-compatible + Anthropic over OkHttp SSE)
  with Continue / Improve / Brainstorm / Describe presets, custom instructions, insert-into-scene;
  API keys live only in EncryptedSharedPreferences (Keystore), never in Room, DataStore or backups.
- **Phase 10 — Polish, Settings & Tests** (done): Settings hub (theme, files, auto-backup facts,
  standalone BYOK key screen, about), edit-book from Book Detail, instrumented Compose UI tests
  (editor stats/find-replace, scene card, chapter dialog, markdown/mentions).

- **Batch 1 — Editor experience** (done): typewriter scrolling, focus highlighting, smart
  punctuation, on-screen accessory toolbar, hardware keyboard shortcuts (Ctrl+B/I/Z/Y/F),
  customizable typography (font/size/line-height/margin) + editor settings sheet, [[Location]]
  wiki links, scene notes field, 7-stage scene statuses, AMOLED theme. See `PLAN.md` for the
  full feature roadmap (Batch 2/3 + out-of-scope rationale).
- **Batch 2 — Manuscript tools** (done): scene split/merge, boneyard (with DB migration),
  plot grid, story-structure templates (Three Act / Save the Cat / Hero's Journey / Seven Point),
  regex search + project-wide replace, TTS read-aloud, readability & echo analytics,
  28-day writing heatmap, deadline calculator, sprint timer, HTML + RTF export with
  front matter, name generator, PIN app lock (Settings → Privacy).
- **Batch 3 — Advanced** (done): inline scene comments, character relationship map,
  glossary research type, tablet split-view editing, EPUB cover + chapter numbering
  + scene breaks on compile.

All ten phases are complete. Current release: **v0.0.1-alpha** (pre-release).

## Releases

- **v0.0.2-alpha** (pre-release): full feature set (Batches 1–3) + multi-language spell
  check + design systems + **installable APK** (CI-built, release-keystore signed,
  unminified ~25 MB — minification deferred after the R8 build crashed on open) —
  CI runs the unit tests and compiles the instrumented tests
  on every push — https://github.com/inkarsty-sudo/Quillora/releases/tag/v0.0.2-alpha

- **v0.0.1-alpha** — first alpha: the complete feature set above. Build the APK with
  `./gradlew :app:assembleRelease` (ProGuard rules included for POI/OkHttp/serialization).

## Tech stack (locked versions)

Kotlin 2.0.20 · AGP 8.7.3 · Gradle 8.9 · minSdk 26 / target+compile 35 · Java 17 ·
Compose BOM 2024.10.01 (Material 3) · Hilt 2.51.1 · Coroutines/Flow 1.8.1 · Room 2.6.1 ·
DataStore 1.1.1 · Navigation Compose 2.8.3 (type-safe @Serializable routes) · Coil 3.0.3 ·
Vico 1.15.0 · WorkManager 2.10.0 · Glance 1.1.1 · Security-Crypto 1.1.0 · DocumentFile 1.0.1 ·
OkHttp 4.12.0 · reorderable 2.3.0 (sh.calvin) · kotlinx-serialization-json 1.7.3 · Apache POI 5.2.5

## Architecture

`UI (Compose + UiState sealed Loading/Success/Error)` → `Domain UseCase` → `Repository` →
`Data (Room DAO / DataStore / files)`. The UI layer never touches Room. All DB work runs on
`Dispatchers.IO`; UUID string PKs; word count = `trim().split(Regex("\\s+")).size` (blank → 0).

## Build

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```
