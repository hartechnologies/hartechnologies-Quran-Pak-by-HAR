# Quran Pak by H.A.R.

An offline-first native Android Quran reader with an emerald-green and gold visual identity.

## Current implementation
- Kotlin + Jetpack Compose Android application
- Full 114-surah catalogue
- Offline Arabic Uthmani Quran dataset, loaded from packaged app assets at build time
- Urdu Junagarhi and English Saheeh translation datasets, loaded from packaged app assets at build time
- Build-time dataset integrity checks: 114 chapters and 6,236 sequential verses per dataset
- Surah reader with Arabic, Urdu and English display controls
- 30 Juz navigation entries
- Local bookmarks
- Adjustable Arabic text size
- Digital tasbeeh with locally persisted count
- GitHub Actions debug APK build and artifact upload

## Dataset provenance and license
Datasets are fetched at build time from [risan/quran-json](https://github.com/risan/quran-json), pinned to commit `f32a94c1d49f60ac7e2c711a67e386042bfc5a3f`. The source repository declares CC BY-SA 4.0. The source project and relevant editions must be credited, and the applicable ShareAlike terms must be retained when redistributing derived datasets. See the upstream repository for edition-specific attribution and details.

Files:
- `data/tanzil/uthmani.json`
- `data/quranenc/urdu_junagarhi.json`
- `data/quranenc/english_saheeh.json`

The build script validates 114 chapters and 6,236 verses, checks sequential verse numbering, and packages the datasets into the APK so reading works offline after installation.

## Not yet implemented
- Offline recitation audio packs (awaiting verified complete recordings and redistribution permissions)
- Audio playback controls
- Reading-position resume and cross-device sync
- Final device testing and release signing

## Build
GitHub Actions workflow: `.github/workflows/android-apk.yml`. Successful builds publish the debug APK as the `Quran-Pak-by-HAR-debug` artifact.
