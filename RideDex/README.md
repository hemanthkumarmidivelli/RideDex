# RideDex — Native Android Motorcycle Cockpit

RideDex is a standalone, zero-hardware Android motorcycle dashboard built with **Kotlin** and **Jetpack Compose**, featuring an **Obsidian Glass** UI, **MapLibre** vector navigation, **MediaSession** universal music controls, **Glove-Friendly Quick Dial**, **Voice Guidance**, **Rain Touch-Lock**, and **Trip History**.

## Build a Free APK in ~5 Minutes (No Android Studio Needed)

1. Create a new repository on GitHub and upload all files from this folder.
2. Open the **Actions** tab in your GitHub repository.
3. Wait ~5 minutes for **Build RideDex APK** to finish (or click **Run workflow**).
4. Download **RideDex-debug-apk** from the workflow run's **Artifacts** section, unzip it, and install `app-debug.apk` on your Android 8+ phone.

## Or Run Locally in Android Studio

1. Open this folder in **Android Studio** (Ladybug or newer).
2. Let Gradle sync.
3. Connect your Android phone via USB/Wi-Fi ADB and click **Run**.

## Permissions Used
- **Location (Fine/Coarse + Foreground Service):** Live GPS speedometer, compass heading, and trip recording.
- **Notification Access:** Universal play/pause/skip and album metadata for Spotify, YouTube Music, and other media apps.
- **Bluetooth & Audio:** Helmet headset status, auto-launch, and hands-free voice commands.
- **Phone / Contacts:** Glove-friendly quick-dial favorites.
