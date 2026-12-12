# Zuno Music 2.4.6 — Windows 11

Zuno Music is an Electron desktop music library and player for Windows 11.

## Included in 2.4.6

- Updated Zuno Music desktop shell and five-second icon-only startup splash.
- Local audio library: import supported audio files from your device.
- Local playback with play/pause, previous/next, seek, volume and playback speed.
- Shuffle, repeat modes, queue controls and sleep timer.
- Liked songs, recently played history and playlist creation.
- Search across the local library.
- Spotify OAuth connection and catalogue search using the configured Spotify application.
- Appearance accent choices and keyboard shortcuts.
- Local library backup export/import for likes, history, playlists and preferences.
- In-app update check, download progress, release information and restart/install controls.
- Windows NSIS installer and portable build targets.

## Important limitations

- This is the Windows desktop app. The mobile introduction is a separate Android/iOS project and is not included as an installable mobile build in this repository.
- Local audio playback works with files the user imports. Zuno does not include music.
- Spotify catalogue search is available after connecting. Spotify streaming playback is not implemented by this release and remains subject to Spotify API access and account requirements.
- A playlist backup stores playlist metadata and IDs, not copies of the imported audio files. Back up original audio files separately.
- Automatic updates require a published GitHub release with the matching installer and update metadata. A successful source commit alone does not publish a release.

## Build on Windows

1. Install Node.js 22 or newer.
2. Clone or download this repository.
3. Run `npm install`.
4. Run `npm start` for development.
5. Run `npm run dist:win` to create the installer and portable executable in `dist/`.

GitHub Actions builds Windows artifacts when the main branch changes. Download the build from the workflow run's **Artifacts** section.
