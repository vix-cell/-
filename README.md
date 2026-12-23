# Android Locker Demo v3

A harmless Android ransomware-style presentation for cybersecurity awareness.

## Demo unlock code
`230213`

## Features
- Full-screen immersive presentation (Android system gestures remain available)
- Dark red/black warning screen
- Persistent app-local countdown (continues elapsing while the app is closed)
- Demo device identifier
- Numeric code entry and `ACCESS GRANTED` screen
- Reset Demo and Exit buttons
- No sound, no network permission, no background service, no boot receiver
- GitHub Actions workflow to build a debug APK

## Safety boundaries
This app does not access, scan, encrypt, rename, delete, upload, or modify personal files.
It does not prevent Android navigation, lock the device, run at boot, hide itself, or persist as a background process.
The timer is cosmetic. The app starts only when the user opens it.

## Build APK with GitHub
1. Create a new GitHub repository.
2. Upload the contents of this ZIP to the repository root.
3. Open **Actions** and select **Build Android Locker Demo APK**.
4. Press **Run workflow** (or push to `main`).
5. Open the completed workflow run and download the `locker-demo-apk` artifact.
6. Extract the artifact to get `app-debug.apk`.

The workflow uses Java 17, Gradle, and Android SDK setup actions.
