<p align="center">
  <img src="docs/noor.png" width="112" alt="">
</p>

<h1 align="center">Noor</h1>

**Noor** is a privacy-first **FOSS Android app** designed with a dark charcoal-plum and lilac interface—built from the ground up **without Google Play Services, Firebase, or proprietary SDKs**.

![Platform](https://img.shields.io/badge/Platform-Android-c4a7e7?style=flat-square&logo=android&logoColor=141318)
![Distribution](https://img.shields.io/badge/Distribution-FOSS%20%7C%20F--Droid%20Soon-d8b4fe?style=flat-square)
![Build](https://img.shields.io/badge/CI-GitHub%20Actions-9333ea?style=flat-square&logo=githubactions&logoColor=white)
![JDK](https://img.shields.io/badge/JDK-21-c4a7e7?style=flat-square&logo=openjdk&logoColor=141318)
![Gradle](https://img.shields.io/badge/Gradle-9.3.1-e879f9?style=flat-square&logo=gradle&logoColor=141318)

---

## Why Noor Is Different

- **100% De-googled & Ad-Free** — No Google Play Services, no Firebase (`google-services` removed), no trackers, and no ads (`100% FOSS • No Ads`).
- **Native Location Engine** — Uses Android's built-in `LocationManager` and `LocationListener` (`NETWORK_PROVIDER`, `GPS_PROVIDER`, `PASSIVE_PROVIDER`) with an 8-second live fix timeout and `getLastKnownLocation` fallback.
- **Charcoal-Plum & Lilac Palette** — Styled around `#141318` deep surfaces paired with `#9333ea`, `#c4a7e7`, `#d8b4fe`, and `#e879f9` accents.
- **Bundled Typography** — Ships with local `Comfortaa` and `IBM Plex Sans Arabic` font files in `res/font/`—no runtime font downloads required.
- **Home Screen Widget** — Includes **Noor | Daily Verse** for a daily Quranic verse and next prayer time right on your home screen.
- **Coming Soon to F-Droid** — Built with open-source components in mind for F-Droid availability.

---

## Star History

<a href="https://www.star-history.com/?repos=s1lverarch%2Fnoor&type=date&legend=top-left">
 <picture>
   <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=s1lverarch/noor&type=Date&theme=dark" />
   <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=s1lverarch/noor&type=Date" />
   <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=s1lverarch/noor&type=Date" />
 </picture>
</a>

---

## Navigation & Core Tabs

| Tab | Glyph | Features Included |
| :--- | :---: | :--- |
| **Your Prayer** | `󰥔` | Live next-prayer countdown (`in %1$s`), `Iqamah +%1$d min` offsets, `Detect GPS` & `Select City`, `Adhan & Alerts` (with test notification & pre-Adhan reminder offset), `Daily Inspiration`, `Mosque TV Mode`, and `Settings`. |
| **Quran** | `󰂺` | Search by Surah name or number, filter by `Bookmarks`, view `Mecca` / `Medinan` origin and `%1$d Ayahs`, choose `Reciter` & `Translation`, toggle translation visibility, and play/pause Surah audio. |
| **Qibla** | `󰀸` | Compass bearing (`%1$d° from North`), distance to Kaaba (`%1$d km to Kaaba`), `Aligned with Qibla` state, figure-8 calibration prompt, and true-bearing fallback when compass hardware is unavailable. |
| **Tasbih** | `󰙵` | Fast `Tap to Count` counter, customizable `Target`, `Today's Total: %1$d`, `Cycle Completed!` alert, and one-tap `Reset`. |
| **Live** | `󰐊` | `Haramain Live` streams for **Saudi Quran TV — Makkah** and **Saudi Sunnah TV — Madinah** (`LIVE` badge) with `In-App Stream`, `YouTube Live`, and `Open in YouTube`. |

---

## Prayers, Mosque TV Mode & Customization

- **Prayer Schedule:** Supports `Fajr`, `Sunrise`, `Dhuhr`, `Asr`, `Maghrib`, `Isha`, and `Jumu'ah`, configurable by **Calculation Method** and **Asr Juristic Method**.
- **Mosque TV Mode:** Large-format display mode with dedicated `Adhan` and `Iqamah` headers, custom **Mosque Display Name**, `Exit TV Mode`, and compatibility notes for **Android Auto & Mosque TV**.
- **Localization & Appearance:** Switch **App & Translation Language**, configure **Adhan Recitation** and **Pre-Adhan Reminder**, and explore **Liquid Glass & Material You** styling.

---

## Getting the Beta APK

Download The

*(F-Droid listing coming soon.)*

---

## CI / GitHub Actions

- **Workflow:** `.github/workflows/beta.yml` running on `ubuntu-latest` with **JDK 21** (Temurin) and **Gradle 9.3.1**.
- **Triggers:** Pushes to `beta`, tags matching `v*-beta*`, and manual `workflow_dispatch`.
- **Signing & Artifact:** Automatically generates a temporary `debug.keystore` via `keytool`, builds the debug/beta APK, and uploads it as **`noor-beta-apk`**.

---

## Privacy

- Zero Firebase SDKs, analytics pipelines, or ad networks.
- Location access is only used through Android's `LocationManager` for prayer times and Qibla calculations.

---

## License

Free and Open Source Software (FOSS). See the repository license file for full terms.
