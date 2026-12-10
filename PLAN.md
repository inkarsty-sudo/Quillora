# Quillora Feature Plan

Triage of the full feature catalog. Status: ✅ done · 🔨 building (batch) · 📋 planned · ⛔ out of scope (with reason).

## 1. Core Writing & Distraction-Free Editor
- ✅ Distraction-Free / Zen (focus) mode — hides system bars + all UI
- 🔨 Typewriter scrolling — keep active line centered (batch 1)
- 🔨 Focus highlighting — dim all but current paragraph (batch 1)
- 🔨 Customizable typography — font family (serif/sans/mono), size, line height, margins (batch 1; first-line indent/paragraph spacing are layout-level and excluded by the 100k-safe BasicTextField choice)
- ✅ Markdown + live preview (preview with bold/italic/headings/quotes)
- 🔨 Smart punctuation — curly quotes, em-dash, ellipsis (batch 1)
- ⛔ Multi-cursor — not supported by Android text editing APIs
- 🔨 On-screen accessory toolbar — em-dash, quotes, scene break, undo/redo, tab, @ (batch 1)
- 🔨 Hardware keyboard shortcuts — Ctrl+B/I/Z/Y/F (batch 1)
- ⛔ Voice-to-text — Android IME dictation already covers this; audio memos deferred (recording permissions/UX)

## 2. Manuscript Hierarchy & Organization
- ✅ Nested binder Parts → Chapters → Scenes (Beats = scene notes)
- ✅ Drag-and-drop reordering (transactional, survives restart)
- 📋 Scene splitting & merging (batch 2)
- ✅ Status tracking (extending to Idea/Outlined/First Draft/Revised/Final — batch 1)
- 📋 Cut-room floor / Boneyard (soft-deleted scenes) (batch 2)
- ⛔ Series/shared-world linking — multi-book schema redesign, deferred past alpha

## 3. Plotting, Outlining & Visual Storyboarding
- ✅ Digital corkboard (index cards, drag, POV/location/words/status)
- 📋 Plot grid / matrix view (batch 2)
- 📋 Story structure templates (Three-Act, Save the Cat, Hero's Journey, 7-Point) (batch 2)
- ✅ Interactive timeline with editable story dates
- ⛔ Mind-map canvas — standalone graphics editor, out of scope
- ✅ Scene synopsis & beat notes (goal/conflict/outcome + notes field — notes editable in batch 1)

## 4. Worldbuilding & Story Bible
- ✅ Linked wiki @mentions in prose → character card
- 🔨 [[Location]] wiki links → location card (batch 1)
- ✅ Character sheets (traits, backstory, arc, voice, avatar)
- 📋 Relationship web (batch 3, list-based)
- ✅ Location profiles (type, climate, description, avatar)
- 📋 Lore/glossary entries via Research Vault categories (batch 3)
- ✅ Moodboards-lite (one image per character/location)
- 📋 In-scene appearance tracker on character cards (batch 2)

## 5. Revision, Editing & Self-Critique
- ✅ Snapshots with restore (+ list with dates/word counts)
- 📋 Inline comments & marginalia (batch 3)
- 🔨 Regex / case / whole-word find & replace (batch 1 editor-scoped; project-wide in batch 2)
- 📋 Pacing & readability analytics (Flesch-Kincaid, dialogue ratio, sentence length) (batch 2)
- 📋 Overused word & echo detector (batch 2)
- 📋 Text-to-speech read-aloud (batch 2)
- ⛔ Track changes — full diff engine, out of scope

## 6. Android-Specific UX
- ✅ True offline-first (everything works with zero network; only optional BYOK AI touches network)
- 📋 Adaptive multi-pane for tablets (batch 3)
- ✅ Split-screen / floating windows compatible (standard Compose activity)
- 🔨 AMOLED pure-black theme (batch 1)
- ✅ Quick-capture widget + inbox + quick-settings tiles
- ⛔ Stylus handwriting — needs androidx handwriting APIs outside the locked stack
- ✅ Performance (LazyColumn, BasicTextField+TextFieldValue, bounded lists)

## 7. Sync, Backup & Data Ownership
- ⛔ Real-time multi-platform sync — needs servers/apps on other platforms
- ⛔ Google Drive/Dropbox/OneDrive/WebDAV — OAuth SDKs outside the locked stack; BYOC roadmap post-alpha
- ✅ Open human-readable formats (TXT, Markdown, EPUB, HTML planned) + ZIP backups
- ✅ Automated rolling backups (daily, keeps 7)
- ⛔ Smart merge conflict resolution — depends on multi-device sync

## 8. Productivity, Goals & Gamification
- ✅ Daily + total word targets (per book) + deadline-driven quota (batch 2 adds deadline)
- 📋 Streak heatmap (GitHub-style) (batch 2)
- ✅ Writing sprints (worker + notifications) — 📋 in-app sprint timer UI (batch 2)
- ✅ Session statistics (words logged per save with duration)
- 📋 Name generator + writing prompts (batch 2)

## 9. Formatting, Compiling & Exporting
- ✅ One-click compile (parts/chapters/scenes → file)
- 📋 Front matter (title page, copyright, dedication) + chapter numbering + scene breaks (batch 2)
- ✅ DOCX/EPUB/PDF/TXT/MD — 📋 HTML + RTF (batch 2), EPUB cover (batch 3)
- 📋 Compile profiles (choose chapters, synopsis-only, Bible export) (batch 3)

## 10. Privacy, Security & Business Model
- ✅ BYOK AI — user picks provider or none at all
- 📋 App PIN lock (Keystore-backed) (batch 2; biometric needs an out-of-stack artifact)
- ⛔ E2EE cross-device sharing — depends on sync infrastructure
- ✅ Free forever, no accounts, no analytics

## Batches
- **Batch 1 (now)**: typewriter scrolling, focus highlighting, smart punctuation, accessory toolbar, keyboard shortcuts, typography settings, [[Location]] links, scene notes field, extended scene statuses, AMOLED theme.
- **Batch 2**: scene split/merge, boneyard, plot grid, structure templates, regex + project-wide find/replace, echo/readability analytics, TTS, heatmap, sprint timer UI, name generator, deadline calculator, front matter/numbering/scene breaks, HTML+RTF export, PIN lock, appearance tracker.
- **Batch 3**: inline comments, relationships, glossary/lore categories, adaptive multi-pane, compile profiles, EPUB cover, [[worldbuilding]] links.

## Progress log
- Batch 1 (editor experience) — DONE (commit d80e84b).
- Batch 2 (manuscript tools) — DONE (commits a83b232 + PIN lock follow-up): scene
  split/merge, boneyard + DB v3 migration, plot grid + 4 structure templates, regex +
  project-wide replace, TTS read-aloud, readability/echo analytics, 28-day heatmap,
  deadline calculator, sprint timer, HTML+RTF export with front matter, name generator,
  PIN app lock. Remaining: Batch 3 (inline comments, relationship web, glossary,
  adaptive multi-pane, compile profiles, EPUB cover).
- Batch 3 (advanced) — DONE (commits 788b7a7 + follow-up): inline scene comments
  (DB v4), character relationship map, glossary research type, tablet split-view
  editing, EPUB cover (app logo) + compile improvements (chapter numbering, scene
  breaks in TXT/MD/HTML/RTF/EPUB). Launcher icon = user logo (adaptive, commit c08b0e1).

- Batch 4 (quality, DONE): unit-test suites green in CI (WordCounter, Mappers,
  BookUseCases, OutlineUseCases — 12 tests), instrumented tests compile-checked in
  CI (3 files), CI failure logs auto-published to release notes, and the release
  APK is R8-minified (8.6 MB, `-ignorewarnings` for POI's optional classes).

- Crash-on-open fix: the R8-minified APK crashed at startup (type-safe navigation
  @Serializable route serializers). Minification disabled again; keep rules for
  serialization/navigation/workers staged in proguard-rules.pro for a future retry.

- Editorial redesign (DONE): Lora/Inter editorial type scale, small-caps section
  labels, hairline rules, cover-block book cards, today strip (words/goal/streak),
  daily writing prompts, reading-time estimates on scenes, redesigned splash wordmark,
  attractive visitor-facing README.

- Batch 5 — manuscript review (DONE): ContinuityChecker (name extraction, near-duplicate
  detection via edit distance, single-use flags), ProseAnalyzer (dialogue ratio, filler
  words, repeated phrases, sentence shape), ReviewScreen + ReviewRoute, pace projection
  with projected finish date. Catalogue coverage table added to README.

- Batch 6 — scene presence (DONE): Scene.participatingCharacterIds (DB v6 migration),
  character chips in the editor metadata sheet, review engine gains presence tracking
  and forgotten-character detection (vanishes before 60% of the book).

- Modern redesign (DONE): Nebula violet-dark theme (MIDNIGHT recolored, now default),
  violet accent added, "Write. Weave. Wow." tagline, editor workspace tab strip
  (Editor/Outline/Characters/World/Notes), chapter+scene manuscript header, floating
  pill toolbar with Markdown bold/italic, settings & appearance pages restyled with
  editorial section labels.

- Batch 7 — updates + AI providers (DONE): in-app update engine (GitHub releases check,
  version compare, APK download + system installer, auto-check on launch + Settings row);
  AiProvider extended to OpenAI, Anthropic, Gemini, Groq, Mistral, OpenRouter, Ollama and
  custom endpoints (OpenAI-compatible + Gemini + Anthropic wire formats).

- Batch 8 — identity + polish (DONE): fountain-pen logo redesign (pencil tail replaced by an
  ink pen, same bold flat style) with 8 colorways (sapphire, violet, emerald, ruby, amber,
  teal, indigo, graphite); runtime launcher-icon switching via activity-aliases
  (Settings → Appearance → App icon); editor save-state indicator; focus sprint timer.

- Batch 9 — design language (DONE): ornament fleuron dividers (OrnamentDivider), fountain-pen
  mark in the splash wordmark, splash entrance animation, tactile book cards (spine + page
  edges + press micro-interaction), library empty-state with faded mark, ornament in the
  manuscript header.

- Batch 10 — navigation + editor (DONE): persistent editorial bottom bar (Library, Focus,
  pen-mark Write quick-resume to the last scene, Names, Settings) on top-level destinations;
  editor scene strip (titled chips, prev/next in book order); accent text-selection colors
  app-wide; manuscript placeholder; last-scene memory.

- Batch 11 — Material You everywhere (DONE): exclusive Material 3 / Material You design —
  dynamic wallpaper colors (Android 12+), Google baseline M3 schemes elsewhere, system
  light/dark; expressive type scale + shapes; floating pill bottom bar; theme/design/accent
  pickers removed (onboarding + appearance) in favor of pure Material You.

- Batch 12 — global search (DONE): search every book at once from the Library (scenes with
  highlighted snippets, characters, places), one tap into the scene or book.

- Batch 13 — editor binder (DONE): bottom tab bar removed; editor drawer sidebar with the
  full manuscript tree (parts/chapters/scenes, current scene highlighted) plus book tools
  (structure, characters, world, AI, sprint); Library gains a Continue-writing resume card.

- Batch 14 — design rescue & Google-form identity (DONE): wave path direction bug fixed
  (bottom edges now draw right-to-left, verified via PIL render), editor reduced to
  back+sidebar+title+find with ALL tools in the binder drawer, bundled Roboto variable
  (Material You type) with Lora display, Gemini-style sparkle AI loader + shimmer,
  Library book carousel with page dots, new 3D gradient Q logo with pen nib in 8 colorways.
