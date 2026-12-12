# Zuno Music — Windows 11

Zuno Music is a Windows desktop music-player shell designed from the supplied interface references.

## Version 1.0
- Windows 11 desktop app built with Electron.
- No sign-up or account required.
- Custom rounded-square Zuno app icon and launch screen.
- Selectable navigation for Home, Search, Listening, Liked Songs, Playlists, Albums, Files, Downloads, History, Your Story, Community, Leaderboard, Import and Settings.
- Empty library by default: no bundled songs, artists, albums or demo playlists.
- API settings screen stores provider name, API base URL and API key locally on the device.

**Important:** saving API settings does not connect a music service yet. A provider-specific API integration is needed before catalogue search, streaming and playback can work. No API provider has been assumed. The API key is stored in the local app profile and is not encrypted by this first version.

## Build on Windows
1. Install Node.js 22 or newer.
2. Clone or download this repository.
3. Run `npm install`.
4. Run `npm start` for development.
5. Run `npm run dist:win` to create the Windows installer and portable executable in `dist/`.

GitHub Actions also builds both Windows executables on pushes to `main` and on manual workflow dispatch. Download the build from the workflow run's **Artifacts** section.
