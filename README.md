<div align="center">

# 🎙️ Audio Recorder Pro

### *Record. Schedule. Keep It Private.*

---

![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![XML](https://img.shields.io/badge/XML-005FAD?style=flat-square)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat-square&logo=gradle&logoColor=white)
![Material Design](https://img.shields.io/badge/Material%20Design-757575?style=flat-square&logo=materialdesign&logoColor=white)

![Min SDK](https://img.shields.io/badge/Min%20SDK-26-blue?style=flat-square)
![Offline](https://img.shields.io/badge/Works-Offline-brightgreen?style=flat-square)
![Made With Love](https://img.shields.io/badge/Made%20with-%E2%9D%A4%EF%B8%8F-red?style=flat-square)

</div>

---

## 📖 About The Project

**Audio Recorder Pro** is an offline voice recording app for Android. Record with one tap, schedule recordings in advance and manage everything in a built-in library.

> 💡 **Idea:** Your voice stays on *your phone*. No account, no cloud, no internet permission.

---

## 🚀 Features

<table>
<tr>
<td width="50%" valign="top">

### 🎙️ Recording
- ✅ One-tap Quick Record
- ✅ Background recording
- ✅ Pause and Stop & Save from notification
- ✅ Low / Medium / High quality
- ✅ Auto-Save (up to 12 hours)
- ✅ Scheduled recordings

</td>
<td width="50%" valign="top">

### 📂 Manage & Secure
- ✅ Play, rename, share, delete
- ✅ Favourites and filters
- ✅ Storage Manager
- ✅ 4-digit PIN App Lock
- ✅ Recording issue log and recovery
- ✅ Themes and built-in Help

</td>
</tr>
</table>

---

## 🛠️ Built With

| Layer | Technology |
|---|---|
| 📱 Platform | Android (min SDK 26, target SDK 36) |
| ⚙️ Language | Java 11 |
| 🎨 UI | XML, Material Components, ConstraintLayout |
| 🗄️ Storage | M4A files and SharedPreferences |
| 🔧 Build | Gradle 8.11.1 (Kotlin DSL), AGP 8.9.2 |

---

## 📁 Project Structure

```
AudioRecorderPro/
│
├── 📂 app/src/main/
│   ├── 📂 java/com/example/audiorecorderpro/
│   │   ├── MainActivity.java             ← Home Screen
│   │   ├── RecordingActivity.java        ← Recording Screen
│   │   ├── AudioRecordingService.java    ← Background Recording
│   │   ├── RecordingLibraryActivity.java ← Library
│   │   ├── ScheduledActivity.java        ← Schedules
│   │   ├── ScheduleReceiver.java         ← Alarm Handling
│   │   ├── AppLock.java                  ← PIN Security
│   │   └── SettingsActivity.java         ← Recording Settings
│   ├── 📂 res/                           ← Layouts, Icons, Themes
│   └── 📄 AndroidManifest.xml
│
├── 📂 gradle/
├── 📄 build.gradle.kts
└── 📄 settings.gradle.kts
```

---

## ⚙️ Local Setup

### Prerequisites
- Android Studio (recent version)
- JDK 17 or newer
- Android SDK 36
- Git

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/Anshul-Dave/AudioRecorderPro.git
```

**2. Open in Android Studio** and wait for Gradle sync.

**3. Run** on an emulator or a phone with Android 8.0 or newer.

**Or build the APK from the terminal**
```bash
cd AudioRecorderPro
./gradlew assembleDebug     # Windows: gradlew.bat assembleDebug
```

---

## 🔐 Permissions

| Permission | Purpose |
|---|---|
| Microphone | Record audio |
| Notifications | Show recording controls |
| Foreground service | Record in the background |
| Exact alarms & boot completed | Scheduled recordings |
| Wake lock, full-screen intent, vibrate | Recording and alerts |

> ⚠️ Uninstalling the app deletes its recordings. Share or back up important files first. Always get consent before recording others.

---

## 🔮 Future Plans

- [ ] ✂️ Audio trimming
- [ ] 🔇 Noise reduction
- [ ] 🎵 More audio formats (MP3 / WAV)
- [ ] 🌐 Multi-language (Gujarati / Hindi / English)
- [ ] ☁️ Optional backup

---

## 🤝 Contributing

```bash
git checkout -b feature/FeatureName
git commit -m "Add: FeatureName"
git push origin feature/FeatureName
# Then open a Pull Request
```

---

<div align="center">

## 👨‍💻 Developer

| | |
|:---:|:---|
| **Name** | Anshul Dave |
| **Email** | [ahdave1573@gmail.com](mailto:ahdave1573@gmail.com) |
| **GitHub** | [@Anshul-Dave](https://github.com/Anshul-Dave) |

---

*Made with ❤️ by **Anshul Dave***

</div>
