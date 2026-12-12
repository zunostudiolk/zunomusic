# Zuno Music

Zuno Music desktop application and Android companion.

## Windows desktop
The Electron Windows app lives in `src/`. Build it with `npm install` and `npm run dist:win`.

## Android app (2.4.6)
The native Android application lives in `app/` and is built with Kotlin, Jetpack Compose and AndroidX Media3.

### Android features in this initial build
- Uses the Zuno purple-gradient rounded-square adaptive launcher icon.
- Five-second icon splash screen.
- No sign-up or account required.
- Empty-by-default music library; no bundled tracks.
- Import audio files from device storage using Android's system document picker.
- Keep read access to selected audio files across restarts.
- Local playback with play/pause and next track.
- Search local tracks, liked songs and listening history.
- Create playlist names and view library, history and settings.
- Dark interface with Zuno orange accent.

### Build an APK
Open the repository in Android Studio (Giraffe or newer) and sync Gradle, then run the app on an Android device or emulator.

The GitHub Actions workflow `.github/workflows/android.yml` builds a debug APK on pushes to `android-app`. Download `Zuno-Music-Android-2.4.6` from the workflow run's Artifacts section.

### Current Android limitations
Spotify integration, playlist track assignment, full lock-screen/media notification controls, background playback service, in-app Android updates, and a signed release APK are not included yet. The CI artifact is a debug APK, not a Play Store release.
