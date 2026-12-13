# Zuno Music downloads

## Windows 11 — version 2.4.6

Open the [Windows build history](https://github.com/zunostudiolk/zunomusic/actions/workflows/windows-build.yml). Open the latest successful run, then download the **Zuno-Music-Windows-2.4.6** artifact from its Artifacts section. Extract the ZIP.

It contains:
- `Zuno Music Setup 2.4.6.exe` — standard installer.
- `Zuno-Music-2.4.6-portable.exe` — portable build.
- `SHA256SUMS.txt` — SHA-256 hashes to verify that the downloaded EXE files were not altered.

The Windows workflow now checks that both EXE files exist and generates checksums. It also supports code signing when the repository owner configures the GitHub Actions secrets `WINDOWS_CERTIFICATE` and `WINDOWS_CERTIFICATE_PASSWORD` with a trusted Windows signing certificate.

## Android — version 2.4.6

Open the [Android build history](https://github.com/zunostudiolk/zunomusic/actions/workflows/android.yml). Open the latest successful run, then download the **Zuno-Music-Android-2.4.6** artifact. Extract the ZIP and install `app-debug.apk` on an Android device.

## Windows security warning

Without a trusted code-signing certificate, Windows SmartScreen or a browser may still show an unknown-publisher or unrecognized-app warning. Rebuilding the app or adding a checksum does not remove that warning. A checksum helps verify file integrity; it is not a malware scan. Do not ignore an antivirus or browser malware alert.

## Artifact retention

GitHub Actions artifacts are temporary and expire according to the workflow retention policy. A permanent public release should be created for long-term distribution.
