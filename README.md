# 🎙️ Audio Recorder Pro

An offline audio recorder for Android, written in Java. No account, no cloud and no internet permission: your recordings stay on your phone.

## ✨ Features

- **Quick Record:** start recording with one tap, using your saved settings
- **Background recording:** a foreground service with Pause and Stop & Save in the notification
- **Quality options:** Low, Medium and High, saved as M4A
- **Auto-Save:** stop and save automatically after a chosen time (up to 12 hours)
- **Scheduled recording:** plan recordings in advance, with history and a readiness check
- **Recording library:** play, rename, share, delete and favourite recordings, with filters
- **Storage Manager:** see free space and the space used by recordings
- **App Lock:** 4-digit PIN, stored only as a salted SHA-256 hash
- **Recording issues:** interrupted recordings are logged, and playable segments can be recovered
- **Themes and Help:** theme setting and a built-in FAQ

## 🛠️ Tech Stack

| Item | Value |
|---|---|
| Language | Java 11 |
| UI | XML layouts, Material Components, AppCompat, ConstraintLayout |
| Min SDK | 26 (Android 8.0) |
| Target / Compile SDK | 36 |
| Build | Gradle 8.11.1 (Kotlin DSL), Android Gradle Plugin 8.9.2 |

## 🚀 Getting Started

### Requirements

- A recent version of Android Studio
- JDK 17 or newer
- Android SDK 36

### Build and run

```bash
git clone https://github.com/Anshul-Dave/AudioRecorderPro.git
cd AudioRecorderPro
./gradlew assembleDebug      # Windows: gradlew.bat assembleDebug
```

Or open the folder in Android Studio, wait for Gradle sync, and press **Run**.

The debug APK is created in `app/build/outputs/apk/debug/`.

## 🔐 Permissions

| Permission | Why |
|---|---|
| Microphone | Record audio |
| Notifications (Android 13+) | Show recording controls |
| Foreground service | Keep recording in the background |
| Exact alarms, boot completed | Run scheduled recordings and restore them after restart |
| Wake lock, full-screen intent, vibrate | Support recording and alerts |

## 📁 Project Structure

```
app/src/main/
├── java/com/example/audiorecorderpro/   # Activities, services, receivers
├── res/                                 # Layouts, drawables, themes
└── AndroidManifest.xml
```

## ⚠️ Notes

- Recordings are kept in the app's own storage. **Uninstalling the app deletes them**, so share or back up important files first.
- Some phones stop background apps aggressively. Set battery usage to *Unrestricted* if recordings end early.
- If you forget the PIN, clearing the app's storage resets it, but also deletes app data.
- Follow your local laws and get consent before recording other people.

## 👤 Author

**Anshul Dave** · [GitHub](https://github.com/Anshul-Dave)
