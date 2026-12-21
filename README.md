<div align="center">
 <img width="64" height="64" alt="img_noor_icon_fg" src="https://github.com/user-attachments/assets/53b5ede6-76e8-444c-9c7c-7c2a28a711f9" />

  <p><strong>A private, ad-free, free and open-source (FOSS) Muslim prayer app for Android.</strong></p>

  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPLv3-8839ef?style=for-the-badge&logo=gnu&logoColor=white&color=8839ef" alt="License: GPLv3" /></a>
    <img src="https://img.shields.io/badge/Platform-Android%208%2B-f865ff?style=for-the-badge&logo=android&logoColor=white&color=f865ff" alt="Android 6+" />
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-8839ef?style=for-the-badge&logo=kotlin&logoColor=white&color=8839ef" alt="Kotlin and Jetpack Compose" />
    <img src="https://img.shields.io/badge/JDK-17-c26bff?style=for-the-badge&logo=openjdk&logoColor=white&color=c26bff" alt="JDK 17" />
    <a href="https://github.com/s1lverarch/noor/actions"><img src="https://img.shields.io/badge/CI-GitHub%20Actions-8839ef?style=for-the-badge&logo=githubactions&logoColor=white&color=8839ef" alt="CI" /></a>
    <a href="https://github.com/s1lverarch/noor/releases"><img src="https://img.shields.io/github/v/release/s1lverarch/noor?display_name=release&style=for-the-badge&logo=github&logoColor=white&color=8839ef" alt="Latest release" /></a>
    <img src="https://img.shields.io/badge/Google-free-f865ff?style=for-the-badge&logo=android&logoColor=white&color=f865ff" alt="No Google services" />
    <img src="https://img.shields.io/badge/Ads-none-8839ef?style=for-the-badge&color=c26bff" alt="No ads" />
  </p>

  <p>
    <a href="#features">Features</a> ·
    <a href="#install">Install</a> ·
    <a href="#build-from-source">Build</a> ·
    <a href="#releases-and-updates">Releases</a> ·
    <a href="#privacy">Privacy</a> ·
    <a href="#license">License</a>
  </p>
</div>

---

## 🌙 Why Noor

- **No Google services.** No Play Services, no Firebase, no analytics, no trackers.
- **Free and open source (FOSS).** Every line is public under GPLv3, so anyone can read, build, change, and share it.
- **No ads.** No ads, now or later.
- **Works offline.** Prayer times, the Hijri calendar, and the city library run on the device.
- **Your location stays on your phone.** It's used only to calculate prayer times and the Qibla.

## 📸 Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center"><b>🕌 Prayer (dark)</b><br/><img src="docs/screenshots/prayer-dark.png" width="220" alt="Prayer, dark mode" /></td>
      <td align="center"><b>☀️ Prayer (light)</b><br/><img src="docs/screenshots/prayer-light.png" width="220" alt="Prayer, light mode" /></td>
      <td align="center"><b>📖 Quran</b><br/><img src="docs/screenshots/quran.png" width="220" alt="Quran reader" /></td>
    </tr>
    <tr>
      <td align="center"><b>🧭 Qibla</b><br/><img src="docs/screenshots/qibla.png" width="220" alt="Qibla compass" /></td>
      <td align="center"><b>📿 Athkar & Tasbih</b><br/><img src="docs/screenshots/athkar-tasbih.png" width="220" alt="Athkar and Tasbih" /></td>
      <td align="center"><b>➕ More</b><br/><img src="docs/screenshots/more.png" width="220" alt="More tab" /></td>
    </tr>
    <tr>
      <td align="center"><b>📺 Mosque TV</b><br/><img src="docs/screenshots/mosque-tv.png" width="220" alt="Mosque TV mode" /></td>
      <td align="center"><b>⚙️ Settings</b><br/><img src="docs/screenshots/settings.png" width="220" alt="Settings" /></td>
      <td align="center"><b>🧩 Widgets</b><br/><img src="docs/screenshots/widgets.png" width="220" alt="Home screen widgets" /></td>
    </tr>
  </table>
</div>

---

## ✨ Features

**🕌 Prayer**
- Live countdown to the next prayer, with Iqamah offsets.
- Location by GPS, or from a library of Islamic-world cities.
- Calculation methods and Asr juristic methods.
- Adhan notifications, a pre-Adhan reminder, and a test notification.
- Hijri calendar card with today's date and the next Islamic events.

**📖 Quran**
- Full-screen reader with surah search and bookmarks.
- Reciter and translation selection, with audio playback.

**🤲 Worship tools**
- Qibla compass with bearing, distance, and a calibration prompt.
- Tasbih counter with a custom target, daily total, and a cycle alert.
- Athkar for daily remembrances.

**📺 Live and TV**
- Haramain live streams from Makkah and Madinah.
- Mosque TV mode with large prayer times and your mosque's name.

**🧩 Widgets**
- Noor | Daily Verse, with a verse and the next prayer.
- Noor | Hijri Calendar, with today's date and the next event.

**🎨 Look and feel**
- Light and dark themes, with optional Material You colors.
- Liquid-glass bottom bar and surfaces, adapted from [Square](https://github.com/Lelonio/Square) (GPLv3).
- Adjustable interface and text size.
- Comfortaa for Latin text, Baloo Bhaijaan 2 for Arabic text, and IBM Plex for Quran text.
- Animated splash screen.

**🌍 Languages**
Arabic, Bengali, German, English, Spanish, French, Indonesian, Malay, Persian, Russian, Turkish, and Urdu. The app reopens in the language you last chose.

**🚗 Android Auto**
Prayer times on the car screen.

## 📲 Install

Download the APK from the [latest release](https://github.com/s1lverarch/noor/releases/latest) and open it. Android will ask you to allow installs from this source the first time.

## 🛠️ Build from source

You need **JDK 17** and the Android SDK. Android Studio can install both.

```bash
git clone https://github.com/s1lverarch/noor.git
cd noor
chmod +x gradlew
./gradlew :app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

## 🚀 Releases and updates

- `build-apk.yml` builds a debug APK on each push to `main`, for testing.
- `release.yml` builds a signed release when you push a version tag such as `v1.13.11`. The signing key is stored in GitHub Secrets and is never in the repository.

```bash
git tag v1.13.11
git push origin v1.13.11
```

The tag must match `versionName` in `app/build.gradle.kts`.

**Updates.** Noor checks GitHub for a newer release when it starts, at most every six hours, and from Settings. A notification appears when an update is available. You always confirm the install yourself.

**Keep the release key safe.** All updates must be signed with the same key. Back it up with its passwords. If it is lost, existing installs cannot be updated.

## 🔒 Privacy

- No Firebase, analytics, or ad networks.
- Prayer times and the Qibla are calculated on the device. Location is never sent to a server.
- The update check contacts only `api.github.com` and `github.com` to read the latest release.

## 🤝 Contributing

Issues and pull requests are welcome. Because Noor is FOSS, please don't add proprietary SDKs or closed-source dependencies.

## 🙏 Credits

- Liquid-glass rendering adapted from [Square](https://github.com/Lelonio/Square), GPLv3.
- Typefaces: Comfortaa, Baloo Bhaijaan 2, and IBM Plex Sans Arabic, under the SIL Open Font License.

## 👤 Maintainer

Noor is made by **Silvercore**, part of the **SilverArch Linux Project**.


## 📜 License

Noor is free and open-source software under the **GNU General Public License v3.0**. You may use, study, share, and modify it. Any copy you distribute must also be released under GPLv3 with its source code. See [LICENSE](LICENSE).

---
  <img width="1500" height="400" alt="template" src="https://github.com/user-attachments/assets/2873e05f-50ae-42e0-869b-89c4b0d148c0" />
