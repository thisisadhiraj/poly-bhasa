# PolyBhasa Pro: ABCD to IELTS 8

Offline-first native Android application built in **Kotlin**, **Jetpack Compose**, and **Material 3** — taking learners from ABCD/A1 fundamentals all the way to **IELTS Band 8.0 / PTE 79+**.

## Key Features
- **Single-Color Theme Switcher (Never Mixed):** Choose pure **Turquoise Mode** (`#0D9488`) or pure **Blue Mode** (`#0284C7`) with crisp `#FFFFFF` / `#F8FAFC` light surfaces and `#0F172A` high-contrast ink.
- **Fast 600ms Splash Screen:** Branded with the PolyBhasa app mark and **"Powered by InfoGiant Pte Ltd"** attribution pill with the InfoGiant logo on its left.
- **Ultra-Lightweight for Older Devices (`minSdk 24`):** Single-pass startup parsing of `app/src/main/assets/abcd_to_ielts8_offline_database.json`, `@Immutable` models, `LazyColumn` with stable keys, zero blur/heavy shadows, and Jetpack DataStore persistence.
- **English-First + Duolingo-Style Tap-to-Reveal Nepali Meanings:** Every vocabulary card shows English definitions by default and toggles its inline Nepali meaning on tap, with normal (`1.0x`) and slow (`0.72x`) native `TextToSpeech`.
- **Score Entry, Placement Diagnostic & Feasible Target Planner:** Enter IELTS (`4.0–8.5`) or PTE (`10–90`) scores, pick 1/2/3-month targets with feasibility guidance, or take the 6-question placement diagnostic test.
- **4 Core Tabs:**
  1. **Path:** Tier roadmap, IELTS/PTE daily blueprint, and 60-minute daily session timer (15m Vocab · 20m Grammar/Skill · 15m Quiz · 10m Speaking Out Loud).
  2. **Learn:** Filterable lessons across ABCD Phonics, Parts of Speech, 12 Grammar/Tense lessons, 7 Nepali/Hindi Pronunciation Traps, and IELTS Band 6–8 Upgrades with TTS playback.
  3. **Words:** Searchable & filterable 270+ word flashcards (by Day, Part of Speech, or Basic vs IELTS 6.0–8.0+).
  4. **Speak & Quiz:** Graded speaking prompts (A1 to IELTS Part 2/3) with TTS model answers, `SpeechRecognizer` keyword matching + offline manual fallback, plus interactive quizzes & diagnostic test.
- **Daily Reminder:** `WorkManager` daily study reminder with time picker and safe Android 13+ `POST_NOTIFICATIONS` permission handling.

## Build in Android Studio
1. Open the project root (`PolyBhasaPro`) in **Android Studio Ladybug / Meerkat** or newer.
2. Let Gradle sync (`compileSdk 35`, `minSdk 24`, JDK 17).
3. Connect an Android device or emulator and click **Run (`app`)**.
4. To build a release APK with R8 shrinking: `./gradlew assembleRelease` (or **Build > Generate Signed Bundle / APK**).

---
Powered by **InfoGiant Pte Ltd**
