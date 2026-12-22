# Quran Pak by H.A.R.

An offline-first Android Quran application project using an emerald-green and gold visual identity.

## Implemented in the current scaffold
- Native Android app shell built with Kotlin and Jetpack Compose
- Emerald and gold theme
- Surah catalogue containing all 114 chapter names, transliterations, translations of chapter titles, and verse counts
- Juz navigation shell (30 entries)
- Digital tasbeeh counter
- GitHub Actions workflow configured to build and upload a debug APK artifact

## Important data status
The 114-chapter catalogue is metadata only. It is **not** the full Arabic Quran text, and it does not include verse-by-verse Urdu or English translations. Those datasets must be added and integrity-checked before the app can be described as a complete Quran reader.

## Source attribution
Chapter metadata is sourced from [risan/quran-json](https://github.com/risan/quran-json), specifically `data/tanzil/chapters.json`. The repository declares a Creative Commons Attribution-ShareAlike 4.0 International (CC BY-SA 4.0) license. Attribution and applicable ShareAlike terms must be retained in distributions.

## Audio
No offline recitation audio is currently bundled. Audio packs will only be added after completeness and redistribution rights are verified.

## Build
GitHub Actions workflow: `.github/workflows/android-apk.yml`. It builds a debug APK and uploads it as the `Quran-Pak-by-HAR-debug` artifact when the workflow runs successfully.
