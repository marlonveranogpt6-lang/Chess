<div align="center">

<img src="assets/logo.png" alt="SlateMate Logo" width="96" height="96" />

# SlateMate

**A Tactical Slate & Emerald floating chess move helper for Android.**

[![Download SlateMate.apk](https://img.shields.io/badge/⬇%20DOWNLOAD-SlateMate.apk-10B981?style=for-the-badge&logo=android&logoColor=white)](assets/SlateMate.apk?raw=true)
[![Download SlateMate.html](https://img.shields.io/badge/⬇%20DOWNLOAD-SlateMate.html-1E2733?style=for-the-badge&logo=googlechrome&logoColor=34D399)](assets/SlateMate.html?raw=true)
[![Open assets folder](https://img.shields.io/badge/Browse-assets%2F-1A2532?style=for-the-badge&logo=github&logoColor=F1F5F9)](assets)

![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-34D399?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Stockfish](https://img.shields.io/badge/Web%20Engine-Stockfish%2010.0.2%20%2B%20Fallback-10B981?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-94A3B8?style=flat-square)

<br />

<img src="assets/banner.png" alt="SlateMate Hero Showcase" width="100%" />

</div>

---

## Direct Downloads (`assets/` Folder)

Everything ready to download is inside the **[`assets/`](assets)** folder:

| File | Description | Download |
| :--- | :--- | :--- |
| **`SlateMate.apk`** | Full native Android app with floating system overlay | [Download APK](assets/SlateMate.apk?raw=true) |
| **`SlateMate.html`** | Single-file HTML/CSS/JS chess helper (works in Chrome) | [Download HTML](assets/SlateMate.html?raw=true) |
| **`logo.png`** | App knight emblem icon | [Download Logo](assets/logo.png?raw=true) |
| **`banner.png`** | Repository showcase hero banner | [Download Banner](assets/banner.png?raw=true) |

*(Note: If AI Studio's GitHub push skips binary `.apk` files, you can download `assets/SlateMate.apk` directly from the AI Studio file explorer, or copy [`github-workflow/build-apk.yml`](github-workflow/build-apk.yml) into **Actions → New workflow** on GitHub so GitHub attaches it to **Releases** automatically.)*

---

## Instant Browser / PWA Mode (No APK Needed)

1. Open **Settings → Pages** on GitHub.
2. Set **Source** to **Deploy from a branch**, pick **`main`** and **`/docs`**, then tap **Save**.
3. Open `https://<your-username>.github.io/<repo-name>/` in **Chrome on Android** and tap **⋮ → Add to Home screen**.

---

## Features

| Feature | Native Android App | Single-File HTML (`assets/SlateMate.html`) |
| :--- | :---: | :---: |
| **Tiny Pop-Up Mode** (draggable dark pill, `e2 to e4` only) | ✅ | ✅ |
| **System-Wide Floating Overlay** (`SYSTEM_ALERT_WINDOW`) | ✅ | — |
| **One-Tap Swap (`You: White / Black`) & `+` Expand** | ✅ | ✅ |
| **Engine** | Offline Kotlin Alpha-Beta | Stockfish 10.0.2 + Alpha-Beta Fallback |
| **Interactive 8×8 Board** (castling, en passant, auto-queen) | ✅ | ✅ |
| **Emerald Suggestion Arrow & 1-Line Tactical Tip** | ✅ | ✅ |
| **Strength (`Easy`/`Medium`/`Strong`), Opacity Slider, Paste FEN** | ✅ | ✅ |
| **Export Standalone HTML (`SlateMate.html`)** | ✅ (`Save Standalone HTML App`) | Built-in |

---

## Build From Source Locally

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
*(Outputs APK to `app/build/outputs/apk/debug/app-debug.apk`.)*

---

<div align="center">
<sub>Built with Kotlin, Jetpack Compose, Stockfish.js & Material 3 • Licensed under the <a href="LICENSE">MIT License</a></sub>
</div>
