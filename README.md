# ⌨️ Ops-Keyboard

A fast, customizable Android keyboard built in Kotlin with **GitHub Actions** automatic APK builds.

## ✨ Features

- **25 Languages & Scripts** (switchable from Globe key or language list):
  - English (US QWERTY)
  - বাংলা (**Bangla Avro/Phonetic** + **Bangla Probhat**)
  - हिन्दी (Hindi), العربية (Arabic RTL), اردو (Urdu RTL), فارسی (Persian RTL)
  - Español, Français (AZERTY), Deutsch (QWERTZ), Português, Italiano
  - Русский (Russian), Українська (Ukrainian), Türkçe (Turkish)
  - Bahasa Indonesia/Melayu, Tiếng Việt, Polski, Ελληνικά
  - 한국어 (Korean Hangul composer), 日本語 (Hiragana), ไทย (Thai)
  - অসমীয়া (Assamese), தமிழ் (Tamil), తెలుగు (Telugu)
- **Number Row**: Dedicated 1–0 row above letters with localized digits toggle (e.g. `১২৩৪৫৬৭৮৯০`)
- **Emoji Panel**: Recent emojis, 8 categories, and keyword search (`love`, `fire`, `bd`, `smile`, etc.)
- **All Stickers**:
  - Built-in **Bangla Reactions**, **English Vibes**, **Love**, and **Mood** PNG sticker packs (sent via Android `commitContent` API, with smart text fallback)
  - **Kaomoji / Text Art** stickers
  - **Custom Stickers** — pick any photo from your gallery to turn it into a 512×512 PNG sticker
- **Clipboard History**: Automatic background clip capture (up to 40 items), Pin/Unpin, Delete, Clear, quick paste
- **Word Suggestions**: Built-in multilingual dictionaries + live user-learned word history + Bangla phonetic preview
- **Dark / Light / 10 Presets / Custom Theme Studio**:
  - Follow System, Dark, Light
  - 10 Presets (Ops Dark, Ops Light, AMOLED Black, Cyber Neon, Ocean Blue, Sunset Glow, Forest Mint, Rose Gold, Royal Purple, BD Emerald)
  - Full **Custom Theme Editor** with live preview, color swatches, corner radius, borders, and **custom photo background** with dim overlay
- **Vibration & Sound**: Toggleable haptics + strength slider, keypress sound + volume slider, floating key popup, keyboard height & font size sliders, spacebar cursor swipe, double-space period, auto-capitalization

## 📦 Download APK (No Android Studio Needed)

1. Go to the **Actions** tab of this repository.
2. Open the latest **Build Ops-Keyboard APK** workflow run.
3. Scroll down to **Artifacts** and download **Ops-Keyboard-APK**.
4. Extract the zip and install `Ops-Keyboard-v1.0.0.apk` on your Android phone (Android 7.0+).
5. Open **Ops-Keyboard** → tap **1. Enable** → tap **2. Select** → start typing!

## 🛠️ Tech Stack

- Kotlin + Android SDK (API 34, minSdk 24)
- Material 3 + AndroidX (`core-ktx`, `appcompat`, `activity-ktx`, `recyclerview`)
- Gradle 8.7 + GitHub Actions CI
