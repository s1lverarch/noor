<div align="center">
  <img src="docs/noor.png" width="120" alt="Noor logo" />

  <h1>Noor</h1>

  <p>
    <strong>Privacy-first FOSS Android app</strong> for prayer times, Quran reader & MP3, Qibla compass, Tasbih, Haramain live streams, Mosque TV mode, Android Auto, and daily verse widgets.
  </p>

  <p>
    <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPLv3-9333ea?style=for-the-badge&logo=gnu&logoColor=white" alt="License: GPLv3" /></a>
    <img src="https://img.shields.io/badge/Platform-Android-c4a7e7?style=for-the-badge&logo=android&logoColor=141318" alt="Platform: Android" />
    <a href="https://github.com/s1lverarch/noor/actions"><img src="https://img.shields.io/badge/CI-GitHub%20Actions-9333ea?style=for-the-badge&logo=githubactions&logoColor=white" alt="CI: GitHub Actions" /></a>
    <img src="https://img.shields.io/badge/JDK-17-c4a7e7?style=for-the-badge&logo=openjdk&logoColor=141318" alt="JDK 17" />
    <a href="https://github.com/s1lverarch/noor/stargazers"><img src="https://img.shields.io/github/stars/s1lverarch/noor?style=for-the-badge&color=f865ff&labelColor=141318" alt="GitHub Stars" /></a>
    <a href="https://github.com/s1lverarch/noor/releases"><img src="https://img.shields.io/github/v/release/s1lverarch/noor?style=for-the-badge&color=c4a7e7&labelColor=141318" alt="Latest Release" /></a>
  </p>

  <p>
    <a href="#-screenshots">Screenshots</a> •
    <a href="#-highlights">Highlights</a> •
    <a href="#-core-tabs">Core Tabs</a> •
    <a href="#-build--ci">Build & CI</a> •
    <a href="#-star-history">Star History</a> •
    <a href="#-license">License</a>
  </p>
</div>

---

## 📸 Screenshots

> *Add your screenshots inside `docs/screenshots/` and they will render automatically in this grid.*

<div align="center">
  <table>
    <tr>
      <td align="center"><b>Prayer Times</b><br/><img src="docs/screenshots/prayer.png" width="220" alt="Prayer Times" /></td>
      <td align="center"><b>Quran Reader</b><br/><img src="docs/screenshots/quran.png" width="220" alt="Quran Reader" /></td>
      <td align="center"><b>Qibla Compass</b><br/><img src="docs/screenshots/qibla.png" width="220" alt="Qibla Compass" /></td>
    </tr>
    <tr>
      <td align="center"><b>Tasbih Counter</b><br/><img src="docs/screenshots/tasbih.png" width="220" alt="Tasbih Counter" /></td>
      <td align="center"><b>Haramain Live</b><br/><img src="docs/screenshots/live.png" width="220" alt="Haramain Live" /></td>
      <td align="center"><b>Mosque TV Mode</b><br/><img src="docs/screenshots/tv.png" width="220" alt="Mosque TV Mode" /></td>
    </tr>
  </table>
</div>

---

## ✨ Highlights

- **De-googled & Ad-Free** — Built without Google Play Services, Firebase tracking SDKs, or ads.
- **Native Location Engine** — Uses Android's built-in `LocationManager` (`GPS_PROVIDER`, `NETWORK_PROVIDER`, `PASSIVE_PROVIDER`) with fallback handling.
- **Liquid Glass UI** — Charcoal-plum (`#141318`) and lilac (`#c4a7e7` / `#f865ff`) surfaces with rounded `28.dp` glass geometry and bundled `Comfortaa` + `Baloo Bhaijaan 2` typography in `res/font/`.
- **Home Screen Widget** — Includes **Noor | Daily Verse** for daily Quranic verses and next prayer times.
- **Multi-Language Support** — Localized across 11 languages in `strings.xml`.

---

## 🧭 Core Tabs

| Tab | What's Included |
| :--- | :--- |
| **Prayer** | Live next-prayer countdown, Iqamah offsets, GPS/city selection, Adhan alerts & test notification, Mosque TV Mode. |
| **Quran** | Surah search, bookmarks, reciter/translation switching, translation toggle, and audio playback. |
| **Qibla** | Bearing to Kaaba, distance readout, figure-8 calibration prompt, and fallback bearing. |
| **Tasbih** | Tap counter, customizable target, daily total, cycle completion alert, and one-tap reset. |
| **Live** | Haramain live streams (Makkah & Madinah) with in-app and YouTube options. |

---

## ⚙️ Build & CI

- **Workflow:** `.github/workflows/build-apk.yml` running on `ubuntu-latest` with **Temurin JDK 17** and Gradle caching.
- **Triggers:** Pushes to `main`, `v*` tags, and manual `workflow_dispatch`.
- **Output Artifact:** Automatically builds and uploads `noor-1.12.18.apk`.

### Local Build
```bash
git clone [https://github.com/s1lverarch/noor.git](https://github.com/s1lverarch/noor.git)
cd noor
chmod +x gradlew
./gradlew :app:assembleDebug
```

---

## 📈 Star History

<div align="center">
  <a href="https://www.star-history.com/?repos=s1lverarch%2Fnoor&type=date&legend=top-left">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=s1lverarch/noor&type=Date&theme=dark" />
      <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=s1lverarch/noor&type=Date" />
      <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=s1lverarch/noor&type=Date" width="100%" />
    </picture>
  </a>
</div>

---

## 📊 Repository Activity

<div align="center">
  <img src="https://github-readme-stats.vercel.app/api/pin/?username=s1lverarch&repo=noor&bg_color=141318&title_color=f865ff&text_color=ece4f5&icon_color=c4a7e7&border_color=9333ea" alt="Noor Repo Card" />
</div>

---

## 🛡️ Privacy

- Zero Firebase SDKs, analytics pipelines, or ad networks.
- Location access is used solely on-device via Android's `LocationManager` for prayer time and Qibla calculations.

---

## 📜 License

This project is licensed under the **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE) for the full terms.
