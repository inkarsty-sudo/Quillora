<div align="center">

<img src="assets/logo_src.jpg" width="112" alt="Quillora — white Q and fountain-pen nib on a Google-blue ribbon, rounded squircle icon">

# Quillora

**A novel-writing studio for Android — free forever, offline first, yours.**

[![Release](https://img.shields.io/github/v/release/inkarsty-sudo/Quillora?include_prereleases&label=v0.0.2-alpha&color=B0793F)](https://github.com/inkarsty-sudo/Quillora/releases)
[![API](https://img.shields.io/badge/API-26%2B-4F6B4A)](https://developer.android.com/about/versions)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.20-7A2E2E)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/license-MIT-1B1815)](LICENSE)

[Download the APK](https://github.com/inkarsty-sudo/Quillora/releases/download/v0.0.2-alpha/Quillora-v0.0.2-alpha.apk) · [What's inside](#whats-inside) · [Build it](#build-it-yourself)

</div>

---

Quillora is a writing suite built around one idea: **the tool should disappear and the book should remain.**
No account. No cloud. No subscription. No telemetry. Every word you write stays on your device,
in a plain local database you can back up to a file whenever you like.

It is made for the long haul of a novel — the messy first draft at midnight, the outline that
keeps changing, the character whose surname you fixed in chapter two and broke in chapter
eleven. Ten craft tables, one shelf.

---

## Your mark, your colors

The mark is now pure Google-ecosystem language: a white Q and fountain-pen nib riding a flowing
Google-blue ribbon, squircle-cropped so the corners stay clean. Eight hand-tuned colorways ship
with the app; pick yours in **Settings → Appearance → App icon** (or grab the files from
[`assets/logos/`](assets/logos/)):

| | | | |
|---|---|---|---|
| ![Sapphire](assets/logos/quillora-logo-sapphire.png) | ![Violet](assets/logos/quillora-logo-violet.png) | ![Emerald](assets/logos/quillora-logo-emerald.png) | ![Ruby](assets/logos/quillora-logo-ruby.png) |
| **Sapphire** | **Violet** | **Emerald** | **Ruby** |
| ![Amber](assets/logos/quillora-logo-amber.png) | ![Teal](assets/logos/quillora-logo-teal.png) | ![Indigo](assets/logos/quillora-logo-indigo.png) | ![Graphite](assets/logos/quillora-logo-graphite.png) |
| **Amber** | **Teal** | **Indigo** | **Graphite** |

## What's inside

| Craft table | What it does |
|---|---|
| **Manuscript** | Distraction-free editor with typewriter mode, focus highlight, smart punctuation, live word counts |
| **Structure** | Parts → chapters → scenes outline with drag-reorder, scene status, POV, story dates, structure templates |
| **Revision** | Inline scene comments, version snapshots with one-tap restore, project-wide find & replace |
| **Words** | Offline spell check in 9 languages with pick-to-replace suggestions; optional LanguageTool check |
| **World** | Character bible with relationship map, locations, research items with glossary and cover images |
| **Plot** | Plot grid, story timeline, beat types, deadline calculator, name generator |
| **Numbers** | Writing log, streaks, 28-day heatmap, readability & echo analytics, per-book stats |
| **Compile** | Export to TXT, Markdown, HTML, RTF, DOCX, EPUB, PDF — with chapter numbering, scene breaks, front matter, cover art |
| **Focus** | Sprint timer, daily goals, focus mode, quick-settings tiles, home-screen widget, launcher shortcuts |
| **Keep it safe** | PIN app lock, encrypted-key storage, automatic local backups, share-anything inbox |

Plus: multi-pane tablet layout, 8 switchable app icons, and an AI writing assistant
that only exists if you bring your own key.

## Pure Material You

Quillora is dressed head to toe in **Material 3 / Material You** — the same design language as
Google's own apps. On Android 12+ the whole app takes the colors of your wallpaper, dynamically,
and follows your system's light and dark style. Expressive shapes, bold type, floating pill
navigation: it looks like 2026, not like a template.

## Get it

**Just want to write?** Grab the APK from the [latest release](https://github.com/inkarsty-sudo/Quillora/releases)
and install it (allow installs from unknown sources). It's a pre-release alpha — solid enough
to draft in, and it will keep improving.

## Build it yourself

```bash
git clone https://github.com/inkarsty-sudo/Quillora.git
cd Quillora
./gradlew :app:assembleRelease
# APK lands in app/build/outputs/apk/release/
```

Requires JDK 17 and the Android SDK (compileSdk 35). CI builds the APK, runs the unit tests
and compiles the instrumented tests on every push.

## Tech stack

Pinned, boring, dependable — every version below is intentionally locked:

Kotlin 2.0.20 · AGP 8.7.3 · Gradle 8.9 · minSdk 26 / targetSdk 35 · Java 17 ·
Compose BOM 2024.10.01 (Material 3 1.3.0) · Navigation Compose · Lifecycle 2.8.x ·
Hilt · Room · DataStore · WorkManager 2.10.0 · Coil 3.0.3 · Vico 1.15.0 ·
OkHttp 4.12.0 · Apache POI 5.2.5 · Tink (crypto) · kotlinx-serialization · Glance widgets ·
Quick Settings tiles · Credential-free LanguageTool client (optional, online)

<sub>Test-only additions (not part of the locked stack): JUnit 4.13.2, androidx.test.ext:junit 1.2.1, androidx.test:runner 1.6.2.</sub>

## Project structure

```
app/src/main/java/com/quillora/novelwriter/
├── core/        theme, spell check, security, storage, crash reporting, utils
├── data/        Room database, DAOs, repositories, exporters, workers
├── domain/      models, repository contracts, use cases
├── ui/          Compose screens (editor, outline, stats, settings, …)
├── tile/        Quick Settings tiles
└── widget/      Glance home-screen widget
```

Every source file starts with a `// File:` header so the tree is easy to navigate.

## Testing

Four unit-test suites (word counting, mappers, book & outline use cases) run in CI on every
push, alongside a compile check of the instrumented Compose tests. The release APK is signed
with the repository's alpha keystore (`keystore/quillora-release.p12`).

## Where Quillora stands on the ultimate feature catalogue

Quillora was built against an exhaustive ~2,000-item novel-app feature catalogue. Honest status:

| Catalogue area | Status |
|---|---|
| Editor & formatting, focus/typewriter modes | ✅ Built |
| Focus sprint timer (15/25/45/60 min) | ✅ Built |
| Bottom navigation with one-tap "continue writing" | ✅ Built |
| Editor scene strip + dynamic-color selection handles | ✅ Built |
| Material 3 / Material You throughout (dynamic color, expressive shapes) | ✅ Built |
| Eight app-icon colorways — pick your mark in Appearance | ✅ Built |
| Books, parts, chapters, scenes, corkboard, templates | ✅ Built |
| Characters, relationship map, world bible, locations, research | ✅ Built |
| Plot grid, timeline, structure templates, name generator | ✅ Built |
| Stats, streaks, heatmap, goals, sprints, daily prompts, reading time | ✅ Built |
| Compile to TXT/MD/HTML/RTF/DOCX/EPUB/PDF + covers | ✅ Built |
| Offline-first, PIN lock, backups, share inbox, widgets & tiles | ✅ Built |
| **Manuscript review: continuity engine, style report, pace projection, forgotten-character detection** | ✅ Built |
| Scene-level character presence tracking | ✅ Built |
| Multi-language spell check + custom dictionary | ✅ Built |
| AI assistant (bring-your-own-key, never edits without confirmation) | ✅ Built |
| Connect any AI: OpenAI, Anthropic, Gemini, Groq, Mistral, OpenRouter, Ollama, custom | ✅ Built |
| In-app update engine (check GitHub releases, download, install) | ✅ Built |
| Readability & echo-word analytics | ✅ Built |
| Import of foreign formats, series management, cover designer | 🔶 Partial |
| Cloud sync, real-time collaboration, beta-reader workflows | ⏭ Skipped — local-first by design |
| Plugin marketplace, local LLMs, AR maps | ⏭ Skipped — out of scope |

The continuity engine is the quiet superpower: it extracts every name in your manuscript and
flags near-duplicates (Kael vs. Kaeld) and one-off spellings before your readers do.

## Not yet on the table

Cloud sync, collaboration, publishing integrations, iOS/desktop ports and a store release are
deliberately out of scope for now — see [PLAN.md](PLAN.md) for the reasoning and the full
progress log.

## License

MIT — take it, fork it, write your book with it.

<div align="center">
<sub>Built for writers, by way of ink, paper and a great deal of tea.</sub>
</div>
