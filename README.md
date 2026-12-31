# Pulse M3 Widgets (`com.pulsem3.widgets`)

A complete, Play-Store-ready **Material 3 / Material You** Android home-screen widget studio built with **Kotlin**, **Jetpack Compose**, and **Jetpack Glance 1.2.0**, targeting **Android 16 (API 36)**.

## Included v1.0 Widgets
1. **M3 Clock & Date** — Live formatted time & date pill; tap on the home screen to toggle 12/24h.
2. **M3 System & Battery** — Real device battery %, charging indicator, RAM usage, and free storage bars.
3. **M3 Water Tracker** — Interactive `+1 Cup` / `-1` buttons persisted in DataStore.
4. **M3 Quick To-Do** — Interactive checklist with check/uncheck toggles straight from your home screen.
5. **M3 Sticky Note** — Clean M3 card synced live from the companion studio app.
6. **M3 Focus Timer** — Pomodoro preset card (`15m / 25m / 50m`) with instant Start/Pause state.

## Companion Studio App Features
- **5 Theme Palettes:** Material You (wallpaper dynamic), Expressive Violet, Mint Calm, AMOLED Dark, Warm Sunset.
- **1-Tap Widget Pinning:** Uses `AppWidgetManager.requestPinAppWidget()`.
- **Live Editors:** Sync Sticky Note text and To-Do items directly to all placed widgets.

## How to Open & Run
1. Unzip `M3WidgetStudio.zip`.
2. Open the `M3WidgetStudio` folder in **Android Studio** (or **Google Antigravity**).
3. Wait for Gradle Sync to download dependencies (requires JDK 17+ and Android SDK 36/37).
   - If your local AGP or Gradle wrapper differs, accept Android Studio's prompt to generate/update the wrapper.
4. Run on an Android 8.0+ (API 26+) device or emulator.

## Play Store Release Checklist
- Change `applicationId` in `app/build.gradle.kts` to your own unique package name.
- Generate a release upload keystore and build **Build → Generate Signed App Bundle (`.aab`)**.
- Keep `targetSdk = 36` (required by Google Play since August 31, 2026).
- On a new personal Play Console account (created after Nov 13, 2023), run a closed test with **at least 12 opted-in testers continuously for 14 days** before applying for production access.
