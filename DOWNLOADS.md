# Zuno Music downloads

Current tested build artifacts:

## Windows 11 — version 2.4.6
Build run: https://github.com/zunostudiolk/zunomusic/actions/runs/48997724881

Download the artifact named **Zuno-Music-Windows-2.4.6**, then extract the ZIP. It contains:
- `Zuno Music Setup 2.4.6.exe` — standard installer.
- `Zuno-Music-2.4.6-portable.exe` — portable build; run without installing.

## Android — version 2.4.6
Build run: https://github.com/zunostudiolk/zunomusic/actions/runs/48999455003

Download the artifact named **Zuno-Music-Android-2.4.6**, extract the ZIP, and install `app-debug.apk` on an Android device.

## Windows security warning
The Windows executables in this build are not code-signed. Windows SmartScreen or a browser may therefore show an unknown-publisher or unrecognized-app warning. This is not proof that the file is malicious, but it also is not a malware scan. Only install if you intentionally downloaded it from this repository and your security software does not flag it. A trusted code-signing certificate is required to remove publisher warnings reliably.

## Artifact retention
GitHub Actions artifacts are temporary and expire according to the workflow retention policy. A permanent public release should be created for long-term distribution.
