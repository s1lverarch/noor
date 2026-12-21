<div align="center">

![Noor](docs/noor-header.png)

# 🌙 Noor 1.13.11

**A private, ad-free, free and open-source (FOSS) Muslim prayer app for Android.**
No Google services · No ads · No trackers · Works offline

</div>

---

## ✨ Highlights

- 📅 **Hijri calendar** on the More tab: today's Hijri date and the next Islamic events, with the days left.
- 🧩 **Hijri home-screen widget**: today's date and the next event at a glance.
- 🧭 **Five-tab dock**: 🏠 Home · 📖 Quran · 📿 Athkar & Tasbih · ➕ More · ⚙️ Settings.
- 🌊 **Liquid-glass bottom bar** that folds and expands, adapted from Square (GPLv3).
- 🎬 **Animated splash screen**, and a clean white system splash on Android 12 and later.
- 🔔 **Update checks**: Noor checks GitHub for new releases at startup (at most every 6 hours) and from Settings.

---

## 🆕 What's new

### 🕌 Prayer
- Live countdown to the next prayer, with Iqamah offsets.
- Location by GPS, or pick a city from the built-in library of Islamic-world cities. The library works offline.
- Calculation methods and Asr juristic methods.
- Adhan notifications, a pre-Adhan reminder, and a test notification.
- 📅 **New:** Hijri calendar card with today's date and the next three events.

### 📖 Quran
- Full-screen reader with surah search and bookmarks.
- Reciter and translation selection, with audio playback.
- Quran text uses IBM Plex, so the recitation marks display correctly.

### 🤲 Worship tools
- 🧭 Qibla compass with bearing, distance to the Kaaba, and a calibration prompt.
- 📿 Tasbih counter with a custom target, daily total, and a cycle-complete alert.
- 🕊️ Athkar for daily remembrances.

### 📺 Live and TV
- Haramain live streams from Makkah and Madinah, in the app or on YouTube.
- Mosque TV mode with large prayer times and your mosque's name.

### 🧩 Widgets
- **Noor | Daily Verse:** a Quranic verse and the next prayer.
- **Noor | Hijri Calendar:** today's date and the next event. *New in this release.*

### 🎨 Look and feel
- Light and dark themes, with optional Material You colors.
- Liquid-glass surfaces, with a stronger blur on panels and bars.
- Adjustable interface size and text size in Settings.
- Comfortaa for Latin text, Baloo Bhaijaan 2 for Arabic text, and IBM Plex for Quran text.
- New app icon: the Noor mandala artwork, with a transparent background.

### 🌍 Languages
Arabic, Bengali, German, English, Spanish, French, Indonesian, Malay, Persian, Russian, Turkish, and Urdu. The app reopens in the language you last chose.

### 🚗 Android Auto
Prayer times on the car screen.

---

## 🐛 Fixes

- Arabic text now uses Baloo Bhaijaan 2. Quran text keeps IBM Plex, so the recitation marks are not lost.
- Fixed string resources that stopped some builds from compiling. Apostrophes in translated names were replaced with plain or typographic characters.
- Dark mode is kept on Android 12 and later.
- The Mosque TV screen uses the app's purple theme instead of green.
- Stronger glass blur on panels and the bottom bar.

---

## ⚠️ Known limitations

- Hijri dates are calculated with the Umm al-Qura calendar. Local moon sighting can differ by a day.
- Some Quran recitations and live streams depend on outside servers. If a server is down, that stream won't play.
- The launcher icon may look different on some phone launchers, because each launcher shapes icons its own way.

---

## 📲 Install

1. Download **`noor-1.13.11.apk`** from the **Assets** section below.
2. Open the file. If Android asks, allow installs from this source.
3. Open Noor.

Requirements: **Android 8.0 or later**.

Updates from this release install over earlier 1.x builds signed with the same release key. Android asks you to confirm each install.

---

## 🔐 Verify the download

Compare the APK's SHA-256 with the value below before you install:

```bash
sha256sum noor-1.13.11.apk
```

**SHA-256:** `<paste the value from the release build here>`

---

## 🔄 Updates

Noor checks GitHub for newer releases when it starts, at most every six hours, and from **Settings → Check for updates**. When a newer version exists, you get a notification. Tapping it downloads the APK and opens Android's installer. You always confirm the install yourself.

---

## 🛡️ Privacy

- No Firebase, analytics, or ad networks.
- Prayer times and the Qibla are calculated on your phone. Your location is never sent to a server.
- The update check contacts only `api.github.com` and `github.com`, to read the latest release.

---

## 🧑‍💻 Maintainer

Noor is made by **Silvercore**, part of the **SilverArch Linux Project**.

---

## 📜 Open source

Noor is **free and open-source software** under the **GNU General Public License v3.0**. You may use, study, share, and modify it. Any copy you distribute must also be released under GPLv3 with its source code.

The complete source code is at **[github.com/s1lverarch/noor](https://github.com/s1lverarch/noor)**.

Liquid-glass rendering is adapted from **[Square](https://github.com/Lelonio/Square)** (GPLv3).

---

## 🐞 Feedback

Report bugs and request features at **[github.com/s1lverarch/noor/issues](https://github.com/s1lverarch/noor/issues)**.

<div align="center">

**Made with love in Tunisia 🇹🇳**

</div>
