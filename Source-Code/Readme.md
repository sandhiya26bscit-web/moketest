# TRANSLIA — Tamil ↔ English Dictionary

A modern offline Android dictionary application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Navigation Compose**, **SQLite**, **DataStore Preferences**, and **Text-to-Speech**.

## Features

- **Instant Bilingual & Transliteration Search**: Look up words using English (`Water`), Tamil script (`தண்ணீர்`), or phonetic transliteration (`thanneer`) with automatic script detection and part-of-speech filtering.
- **Rich Offline Corpus**: Curated bilingual entries stored locally in SQLite (seeded on first launch from `app/src/main/assets/dictionary_seed.json`) covering 12 topics: Greetings, Family, Food, Nature, Travel, Time, Emotions, Education, Work, Health, Numbers, and Culture.
- **Word Details**: Full definitions in English and Tamil, IPA & phonetic transliteration, bilingual example sentences, clickable synonyms & antonyms, cultural/usage notes, clipboard copy, share intent, and previous/next navigation.
- **Pronunciation (TTS)**: Built-in Android Text-to-Speech support for both Tamil (`ta-IN` with transliteration fallback) and English (`en-US`) with adjustable speed.
- **Bookmarks & Lookup History**: Save favorite words and review recently opened entries with live filtering and confirmation-protected clear actions.
- **Practice Studio**: Interactive flip **Flashcards** (TA → EN / EN → TA) and **Multiple-Choice Quiz** with persistent best streak and accuracy tracking.
- **Personalization**: System/Light/Dark theme modes, default search direction, adjustable reading text scale, and offline data controls.

## Architecture & Project Structure

```text
app/src/main/java/com/translia/dictionary/
├── TransliaApp.kt                 # Application entry point & background seeding
├── MainActivity.kt                # Edge-to-edge host, splash screen, dynamic theme
├── di/
│   └── AppContainer.kt            # Clean manual dependency container
├── domain/
│   ├── model/                     # Immutable domain models
│   ├── repository/                # Repository interface contract
│   └── util/                      # SearchMatcher & QuizGenerator (pure Kotlin)
├── data/
│   ├── local/                     # SQLiteOpenHelper & JSON seed loader
│   ├── preferences/               # DataStore Preferences repository
│   ├── speech/                    # Android TextToSpeech wrapper
│   └── repository/                # Repository implementation
└── ui/
    ├── theme/                     # Warm Cream, Terracotta, Sage, Gold & Dark Brown M3 theme
    ├── navigation/                # Routes, bottom nav bar & NavHost
    ├── components/                # Reusable bilingual UI components
    ├── util/                      # Share & clipboard helpers
    └── screens/                   # Home, Search, Detail, Bookmarks, Practice, Category, Settings
```

## Build & Test

Open `Source-Code/` in Android Studio or run via Gradle:

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```
