<div align="center">

<img src=".github/assets/logo.png" alt="SlateMate Logo" width="96" height="96" />

# SlateMate

**A Tactical Slate & Emerald floating chess move helper for Android.**

[![Download SlateMate.apk](https://img.shields.io/badge/⬇%20DOWNLOAD%20APK-SlateMate.apk-10B981?style=for-the-badge&logo=android&logoColor=white)](dist/SlateMate.apk?raw=true)
[![Open APK File](https://img.shields.io/badge/Open%20File-dist%2FSlateMate.apk-1E2733?style=for-the-badge&logo=github&logoColor=34D399)](dist/SlateMate.apk)

![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-34D399?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Engine](https://img.shields.io/badge/Engine-Offline%20Alpha--Beta-10B981?style=flat-square)
![License](https://img.shields.io/badge/License-MIT-94A3B8?style=flat-square)

<br />

<img src=".github/assets/banner.png" alt="SlateMate Hero Showcase" width="100%" />

</div>

---

## Download & Install on Android

> **Direct APK Download:** Tap the green **DOWNLOAD APK** button above (make sure you are signed into GitHub if this repository is private).

1. Tap **[Download SlateMate.apk](dist/SlateMate.apk?raw=true)** (or open **[`dist/SlateMate.apk`](dist/SlateMate.apk)** and tap the **Download raw file** icon).
2. Open the downloaded **`SlateMate.apk`** in your phone's **Files** app.
3. Allow **Install unknown apps** if Android prompts you, then tap **Install**.
4. *(Optional)* Open **SlateMate**, tap **`+`**, and enable **Overlay** to float the move pill above other chess apps.

---

## Features

| Feature | What It Does |
| :--- | :--- |
| **Tiny Pop-Up Mode** | Launches directly into a compact, draggable dark floating pill near the top of the screen showing only coordinate moves like `e2 to e4`. |
| **System-Wide Overlay** | Uses Android's `SYSTEM_ALERT_WINDOW` + foreground notification controls (`Board` / `Stop`) to float cleanly over other chess apps. |
| **One-Tap Swap & Expand** | Edge buttons switch **You: White / You: Black** or expand/collapse the 8×8 tracking board in one tap. |
| **Interactive 8×8 Board** | Touch-friendly dark slate board supporting full legal moves, castling, en passant, and automatic queen promotion. |
| **Learning Arrows & Tips** | Toggleable emerald suggestion arrow on the board plus a concise 1-line tactical **Tip** inside the expanded panel (*e.g., "Develops knight", "Gives check", "Captures pawn"*). |
| **Custom Opacity & FEN** | Adjust floating pill transparency (`30%–100%`), `Undo`, `Flip Board`, `New Game`, or jump to any position with **Paste FEN**. |
| **100% Offline Engine** | Built-in Kotlin Iterative-Deepening Alpha-Beta engine with Quiescence Search, Zobrist Transposition Table, Piece-Square Tables, and Opening Book. |

---

## Engine Strength Presets

| Preset | Search Depth | Behavior |
| :--- | :--- | :--- |
| **Easy** | Depth 2 | Fast, casual replies without opening book lock-in |
| **Medium** | Depth 4 + Quiescence | Balanced tactical accuracy & opening book (default) |
| **Strong** | Iterative Deepening (Depth 6) | Deepest tactical calculation with transposition table & move ordering |

---

## Build From Source

```bash
# Run unit tests (chess rules, FEN, castling, en passant, promotion, mate-in-1)
./gradlew :app:testDebugUnitTest

# Build debug APK (outputs to app/build/outputs/apk/debug/app-debug.apk)
./gradlew :app:assembleDebug
```

---

## Privacy & Permissions

- **100% Offline:** No network calls, no telemetry, no ads, and no account required.
- **`SYSTEM_ALERT_WINDOW` & `FOREGROUND_SERVICE_SPECIAL_USE`:** Used strictly when you turn on the optional system-wide floating overlay pill.
- **`POST_NOTIFICATIONS`:** Displays the persistent `SlateMate Overlay Active` notification with quick **Board** and **Stop** actions while overlay mode is running.

---

<div align="center">
<sub>Built with Kotlin, Jetpack Compose & Material 3 • Licensed under the <a href="LICENSE">MIT License</a></sub>
</div>
