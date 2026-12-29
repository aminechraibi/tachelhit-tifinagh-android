# Changelog

All notable changes to **Tachelhit** are documented in this file.
This project follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.2.0] - 2026-12-29

### Added
- Reusable **Formation des syllabes / Syllable Formation** module integrated into Chapter 1 right after alphabet recognition/pronunciation and before simple words (`sec_syllables`).
- Interactive **Syllable Lab** with animated `C + V → CV` joining (starting with `ⴱ + ⴰ → ⴱⴰ`, `ⴱ + ⵉ → ⴱⵉ`, `ⴱ + ⵓ → ⴱⵓ`), orthographic vs. phonetic readouts, honest reference audio status, and optional local pronunciation recording.
- All 6 varied activities (**A. Discover**, **B. Listen & Identify**, **C. Read Aloud**, **D. Build a Syllable**, **E. Memory Challenge**, **F. Quick Challenge**) across 6 progressive levels (including Level 5 sound sequences and Level 6 bridges to verified `ExampleWord` entries).
- Linguistic safeguards: only the 3 full IRCAM vowels (`ⴰ`, `ⵉ`, `ⵓ`) combine freely; schwa `ⴻ` is flagged epenthetic; labiovelar `ⴽⵯ`/`ⴳⵯ` omit redundant `*kʷu`/`*gʷu`; emphatic `ⵟ`/`ⴹ` include pharyngeal vowel coloring IPA/notes.
- Full localization in **Arabic** (default RTL), **French**, and **English**, with LTR-isolated syllable cards so joining order stays faithful.
- Unit & Robolectric tests (`SyllableFormationDomainTest` and isolated Room syllable progress persistence).

### Changed
- Bumped `versionName` to `1.2.0` (`versionCode = 3`) and Chapter 1 `contentVersion` to `2`.
- Hardened `.github/workflows/release.yml` for initial releases (no prior release 404 handling), markdown-bold `versionCode` parsing, and whitespace-safe `ANDROID_KEYSTORE_BASE64` decoding.

## [1.1.0] - 2026-12-28

### Added
- Isolated **Chapter 1 Hub** so all Chapter 1 lessons, batches, alphabet chart, games, review, and assessment live cleanly inside Chapter 1 instead of being spread across top-level tabs.
- Chapter-scoped **Practice** selector preparing the app for future independent chapters.
- Room database v2 schema with indexed `chapterId` columns and safe `MIGRATION_1_2` preserving existing progress.
- Validated, credential-free JSON **Backup & Restore** via Android Storage Access Framework (SAF) in Settings.
- Lightweight, deduplicated **Diagnostics Logger** strictly capped at 500 KB with View, Copy, Save, Share, and Clear controls in Settings.
- **Support** card linking to Buy Me a Coffee (`https://ko-fi.com/P5P21ZQGK2`) via `Intent.ACTION_VIEW` with no `INTERNET` permission.
- **About** card reading actual app name and `versionName` directly from `PackageManager`.
- Dedicated flat minimalist monochrome adaptive launcher icon layer (`ic_launcher_monochrome.xml`).
- Automated GitHub Actions CI & version-based signed release workflow (`.github/workflows/release.yml`).

### Changed
- Enabled R8 minification and resource shrinking for release builds with Room, DataStore, and enum keep rules.
- Refactored `HomeScreen` and `LearnScreen` into calm chapter hubs with Light theme remaining the default.
- Hardened `.gitignore` and Auto Backup exclusion rules (`backup_rules.xml`, `data_extraction_rules.xml`).
- Updated `signingConfigs.release` to read `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD` with fallback compatibility.

## [1.0.0] - 2026-12-28

### Added
- Initial Chapter 1: **IRCAM Neo-Tifinagh Alphabet** (33 letters across 7 progressive batches).
- Reusable 8-step letter lessons with bundled `Noto Sans Tifinagh`, `Noto Sans Arabic`, `Fraunces`, and `Plus Jakarta Sans` fonts.
- Guided handwriting canvas (Observe, Trace, Copy, Recall, Compare) with animated stroke paths.
- Local-only voice self-recording and playback comparison (runtime `RECORD_AUDIO` permission only when tapped).
- 12 practice activities & mini-games, adaptive spaced-repetition scheduler, and Chapter 1 skill assessment.
- Offline-first Room & DataStore persistence defaulting to Light theme.
