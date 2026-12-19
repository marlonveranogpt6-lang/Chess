<div align="center">

<img src="assets/logo.png" alt="SlateMate Logo" width="96" height="96" />

# SlateMate

**A Tactical Slate & Emerald floating chess move helper for Android.**

[![Single-File App](https://img.shields.io/badge/Single--File%20App-SlateMate.html-10B981?style=for-the-badge&logo=googlechrome&logoColor=white)](assets/SlateMate.html)
[![APK Workflow](https://img.shields.io/badge/APK%20Builder-build--apk.yml-1E2733?style=for-the-badge&logo=githubactions&logoColor=34D399)](github-workflow/build-apk.yml)

![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-34D399?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Stockfish](https://img.shields.io/badge/Web%20Engine-Stockfish%2010.0.2%20%2B%20Fallback-10B981?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-94A3B8?style=flat-square)

<br />

<img src="assets/banner.png" alt="SlateMate Hero Showcase" width="100%" />

</div>

---

## Use Right Now on Android Chrome (Zero APK Needed)

1. Open **Settings → Pages** in this repository.
2. Under **Build and deployment**, set **Source** to **Deploy from a branch**, select **`main`** and **`/docs`**, then tap **Save**.
3. Wait ~1 minute and open `https://<your-username>.github.io/<repo-name>/` in **Chrome on Android**.
4. Tap **⋮ → Add to Home screen** to install SlateMate.

*(You can also open **[`assets/SlateMate.html`](assets/SlateMate.html)** and download the raw 50 KB file directly.)*

---

## Download `SlateMate.apk` (Built by GitHub Actions)

Binary `.apk` files (20 MB) are too heavy for normal repo browsing and web sync, so GitHub Actions builds and publishes **`SlateMate.apk`** directly to **Releases**:

1. Open **[`github-workflow/build-apk.yml`](github-workflow/build-apk.yml)** and copy the whole file.
2. Tap **Actions → New workflow → set up a workflow yourself**.
3. Name it **`.github/workflows/build-apk.yml`**, paste, and tap **Commit changes**.
4. Open **Settings → Actions → General → Workflow permissions**, pick **Read and write permissions**, and tap **Save**.
5. After the run finishes (~2–3 min), download **`SlateMate.apk`** from **Releases** (or **Actions → Artifacts**).

---

## Files in `assets/`

- **[`assets/SlateMate.html`](assets/SlateMate.html)** — Standalone single-file HTML/CSS/JS chess move helper (50 KB)
- **[`assets/logo.png`](assets/logo.png)** — App knight emblem
- **[`assets/banner.png`](assets/banner.png)** — Repository showcase banner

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
