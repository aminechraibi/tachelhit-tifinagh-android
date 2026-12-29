# Tachelhit — Learn Neo-Tifinagh Offline

An offline-first, privacy-respecting Android app for learning **Souss/Agadir Tachelhit**, starting with **Chapter 1: Alphabet** (the 33-letter IRCAM Neo-Tifinagh standard).

![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-234173)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF)
![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2B%20Material%203-2F6F5E)
![Offline First](https://img.shields.io/badge/Offline--First-No%20Internet%20Permission-B85A3A)

> **Note on screenshots & repository links:** No GitHub remote or screenshots are currently committed in this workspace. Once you push this project to GitHub, add your repository URL, release link, and real screenshots under `docs/screenshots/`.

## Features

- **Isolated Chapter Architecture:** Every chapter is a self-contained module. Enter **Chapter 1: Alphabet** to access everything inside it without cluttering the Home, Chapters, Practice, or Progress tabs.
- **33 IRCAM Neo-Tifinagh Letters:** Organized into 7 small progressive batches using the bundled `Noto Sans Tifinagh` font (plus optional Latin, IPA, and bundled `Noto Sans Arabic` aids).
- **8-Step Reusable Letter Lesson:** *See → Hear → Understand → Say → Trace → Write → Recall → Use*.
- **Guided Handwriting & Free Recall:** Observe animated strokes, trace guides, copy side-by-side, write from memory, and overlay to compare.
- **12 Recall Activities & Games:** Find the letter, Hear and choose, Letter to sound, Match pairs, Odd one out, Missing letter, Memory match, Listen detective, Build a word, Quick flash (optional timer), Write from memory, and Mixed challenge.
- **Adaptive Spaced Repetition & Multi-Skill Mastery:** Backed by Room database (schema v2 with `chapterId` indexing and safe migration). Progress is never reset if you miss a day.
- **Chapter 1 Assessment:** Skill-by-skill breakdown pointing straight to letters needing review.
- **Offline Audio & Local Voice Practice:** On-device reference cues behind a swappable `AudioPlayer` interface ready for reviewed native-speaker audio packs. Optional local-only voice recording requests `RECORD_AUDIO` only when you tap Record.
- **Settings, Themes & Accessibility:** Light theme default (Dark and System options), Latin/Arabic/IPA toggles, larger glyphs, reduced motion, slow audio default.
- **Backup, Restore & Diagnostics:** Validated JSON backup/restore via Storage Access Framework (SAF), plus a local deduplicated error/crash log strictly capped at **500 KB** with View, Copy, Save, Share, and Clear tools.

## Privacy & Security

- **Zero `INTERNET` permission** — all core lessons, fonts, database storage, and backups stay local on the device.
- **No accounts, no ads, no tracking, no analytics SDKs.**
- **No embedded developer API keys** — `.env.example` contains only commented placeholders.
- **Auto Backup rules** exclude local diagnostics logs and private voice recordings.
- Support link opens `https://ko-fi.com/P5P21ZQGK2` via `Intent.ACTION_VIEW` without requesting network permission.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose, Material 3 (Light default), adaptive `NavigationBar` / `NavigationRail`
- **Persistence:** Room (SQLite, schema v2, `MIGRATION_1_2`), DataStore Preferences
- **Testing:** JUnit 4, Robolectric (`@Config(sdk = [36])`), Compose UI tests
- **Build & Hardening:** Gradle 9.3.1, JDK 21, R8 minification & resource shrinking

## Local Build & Test

Requires **JDK 21** and the **Android SDK** (API 37 compile/target, minSdk 24).

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:minifyReleaseWithR8
```

## Automated GitHub Releases

The workflow at `.github/workflows/release.yml` runs CI on pushes/PRs to `main` or `master` and automatically builds, signs, verifies, tags, and publishes a GitHub Release whenever **both** `versionName` increases and `versionCode` strictly increases in `app/build.gradle.kts`.

> **Important:** Do **not** manually create `v<versionName>` tags before CI runs—the workflow creates and pushes the tag automatically after verification.

Configure these **exact four GitHub repository secrets** for automated signed releases:

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

### Checksum Verification (Release APK)

Expected asset naming pattern: `tachelhit-v<versionName>-release.apk` and `.sha256`

- **Linux:** `sha256sum -c tachelhit-v1.1.0-release.apk.sha256`
- **macOS:** `shasum -a 256 -c tachelhit-v1.1.0-release.apk.sha256`
- **Windows (PowerShell):** `Get-FileHash .\tachelhit-v1.1.0-release.apk -Algorithm SHA256`

## Minimum Android Version

- **Android 7.0 (API 24)** or higher.

## License

No license has been assigned yet. Add a license file (e.g., MIT or Apache-2.0) before public redistribution.

---

## Support

Found this useful? A coffee goes a long way ☕

<a href='https://ko-fi.com/P5P21ZQGK2' target='_blank'><img height='72' style='border:0px;height:72px;' src='https://storage.ko-fi.com/cdn/kofi6.png?v=6' border='0' alt='Buy Me a Coffee at ko-fi.com' /></a>
