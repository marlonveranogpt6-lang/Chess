<div align="center">

<img src="docs/assets/logo.png" alt="SlateMate Logo" width="96" height="96" />

# SlateMate

**A Tactical Slate & Emerald floating chess move helper for Android.**

[![Single-File App](https://img.shields.io/badge/Download%20HTML-docs%2Findex.html-10B981?style=for-the-badge&logo=googlechrome&logoColor=white)](docs/index.html)
[![APK Workflow](https://img.shields.io/badge/APK%20Workflow-build--apk.yml-1E2733?style=for-the-badge&logo=githubactions&logoColor=34D399)](github-workflow/build-apk.yml)

![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-34D399?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Stockfish](https://img.shields.io/badge/Web%20Engine-Stockfish%2010.0.2%20%2B%20Fallback-10B981?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-94A3B8?style=flat-square)

<br />

<img src="docs/assets/banner.png" alt="SlateMate Hero Showcase" width="100%" />

</div>

---

## Use Immediately on Android (No APK Needed)

1. On this GitHub page, open **Settings → Pages**.
2. Set **Source** to **Deploy from a branch**, pick **`main`** and **`/docs`**, then tap **Save**.
3. Wait ~1 minute and open `https://<your-username>.github.io/<repo-name>/` in **Chrome on Android**.
4. Tap **⋮ → Add to Home screen** to install it like an app.

---

## Build & Download `SlateMate.apk` on GitHub

Because web sync skips hidden `.github/` folders, enable the workflow once on GitHub:

1. Open **[`github-workflow/build-apk.yml`](github-workflow/build-apk.yml)** and copy all text.
2. Go to **Actions → New workflow → set up a workflow yourself**.
3. Name it **`.github/workflows/build-apk.yml`**, paste the text, and tap **Commit changes**.
4. Under **Settings → Actions → General → Workflow permissions**, select **Read and write permissions** and tap **Save**.
5. Wait ~2–3 minutes for **Build & Release SlateMate APK** to finish with a green checkmark, then download **`SlateMate.apk`** from **Releases** (or **Actions → Artifacts**).

---

## Features

| Feature | Native Android App | Single-File HTML (`docs/index.html`) |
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
