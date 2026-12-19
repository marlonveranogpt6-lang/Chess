<div align="center">

<img src="docs/assets/logo.png" alt="SlateMate Logo" width="96" height="96" />

# SlateMate

**A Tactical Slate & Emerald floating chess move helper for Android.**

[![View Single-File HTML App](https://img.shields.io/badge/Single--File%20App-docs%2Findex.html-10B981?style=for-the-badge&logo=googlechrome&logoColor=white)](docs/index.html)
[![APK Build Workflow](https://img.shields.io/badge/APK%20Workflow-github--workflow%2Fbuild--apk.yml-1E2733?style=for-the-badge&logo=githubactions&logoColor=34D399)](github-workflow/build-apk.yml)

![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-34D399?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Stockfish](https://img.shields.io/badge/Web%20Engine-Stockfish%2010.0.2%20%2B%20JS%20Fallback-10B981?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-94A3B8?style=flat-square)

<br />

<img src="docs/assets/banner.png" alt="SlateMate Hero Showcase" width="100%" />

</div>

---

## Option 1 — Instant Android Chrome / PWA App (No APK Needed)

The complete single-file HTML/CSS/JS chess move helper is included right in **[`docs/index.html`](docs/index.html)** and works immediately on Android phones:

1. On this GitHub repo, open **Settings → Pages**.
2. Under **Build and deployment**, set **Source** to **Deploy from a branch**, select **`main`** and **`/docs`**, then tap **Save**.
3. Wait ~1 minute and open your live link (`https://<your-username>.github.io/<repo-name>/`) in **Chrome on Android** — tap **Add to Home screen** to install it like a native app!

*(You can also open [`docs/index.html`](docs/index.html) directly on GitHub and tap **Download raw file** to open `index.html` locally on your phone.)*

---

## Option 2 — Build & Download the Native Android APK on GitHub

> **Why was Releases empty before?** Many web-to-GitHub sync tools skip hidden dotfolders like `.github/`. That's why a visible copy of the workflow is stored at **[`github-workflow/build-apk.yml`](github-workflow/build-apk.yml)**.

If your **Actions** tab has no workflows yet, enable it once in 30 seconds:
1. Open **[`github-workflow/build-apk.yml`](github-workflow/build-apk.yml)** and copy its contents.
2. Go to the **Actions** tab → **New workflow** → **set up a workflow yourself**.
3. Name the file **`.github/workflows/build-apk.yml`**, paste the contents, and tap **Commit changes**.
4. Wait ~2–3 minutes — GitHub will automatically run tests, build **`SlateMate.apk`**, and publish it under **Releases** (`SlateMate v1.0`).

---

## Features

| Feature | Native Android App | Single-File HTML (`docs/index.html`) |
| :--- | :---: | :---: |
| **Tiny Pop-Up Mode** (draggable dark pill, `e2 to e4` only) | ✅ | ✅ |
| **System-Wide Floating Overlay** (`SYSTEM_ALERT_WINDOW`) | ✅ | — |
| **One-Tap Swap (`You: White / Black`) & `+` Expand** | ✅ | ✅ |
| **Stockfish 10.0.2 Blob Worker + Alpha-Beta Fallback** | Offline Kotlin Engine | ✅ |
| **Interactive 8×8 Board** (castling, en passant, auto-queen) | ✅ | ✅ |
| **Emerald Suggestion Arrow & 1-Line Tactical Tip** | ✅ | ✅ |
| **Strength (`Easy`/`Medium`/`Strong`), Opacity Slider, Paste FEN** | ✅ | ✅ |
| **Export Standalone HTML (`SlateMate.html`)** | ✅ (`HTML` button) | Built-in |

---

## Build From Source Locally

```bash
# Run unit tests (chess rules, FEN, castling, en passant, promotion, mate-in-1)
./gradlew :app:testDebugUnitTest

# Build debug APK (outputs to app/build/outputs/apk/debug/app-debug.apk)
./gradlew :app:assembleDebug
```

---

<div align="center">
<sub>Built with Kotlin, Jetpack Compose, Stockfish.js & Material 3 • Licensed under the <a href="LICENSE">MIT License</a></sub>
</div>
