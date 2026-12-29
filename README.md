<div align="center">

<img src="docs/images/icon.png" width="120" alt="Literature Clock icon" />

# Literature Clock — Wear OS Watch Face

A watch face that tells the time with literature. Every minute it shows a
passage from a book in which that exact time is mentioned, with the time
phrase highlighted in **bold**.

</div>

## Preview

Four built‑in themes, switchable on the watch:

| Light | Dark |
|:---:|:---:|
| <img src="docs/images/face_light.png" width="260" /> | <img src="docs/images/face_dark.png" width="260" /> |
| **Sepia** | **High Contrast** |
| <img src="docs/images/face_sepia.png" width="260" /> | <img src="docs/images/face_high_contrast.png" width="260" /> |

## Features

- **Time told through quotes** — a literary passage for every minute of the day, updated each minute.
- **Four themes** — Light, Dark, Sepia, High Contrast.
- **Safe Mode** — hides mature‑content quotes (on by default).
- **Hide Easter Eggs** — optionally hides the custom easter‑egg quotes.
- **On‑watch customization** — a native Wear Compose settings editor with a live preview.
- **Complication data source** — also exposes the current quote as a *Literature Quote* complication that other watch faces can display.
- **Ambient mode** — a simplified, low‑power rendering for always‑on.

## Installation

> **Why not Google Play?** As of January 2026, Google Play only accepts watch
> faces built with the declarative [Watch Face Format](https://developer.android.com/training/wearables/wff).
> This is a code‑based AndroidX watch face, so it's distributed here for
> sideloading instead.

1. Download `app-release.apk` from the [latest release](https://github.com/MaybeItsSoftware/literature-clock-watchface/releases/latest).
2. Enable **Wireless debugging** on your watch (Settings → Developer options).
3. Connect and install with adb:
   ```bash
   adb connect <watch-ip>:<port>
   adb install app-release.apk
   ```
4. On the watch, long‑press the current face → **Add** → choose **Literature Clock**, then **Customize** to pick a theme.

Requires **Wear OS 4** (API 33) or newer.

## Building

Debug build:
```bash
./gradlew :app:assembleDebug
```

Signed release (APK + AAB) — provide your keystore via environment variables:
```bash
KEYSTORE_FILE="$(pwd)/your-release.jks" \
KEYSTORE_PASSWORD='…' KEY_ALIAS='…' KEY_PASSWORD='…' \
./gradlew :app:assembleRelease :app:bundleRelease
```

Tagging a `v*` commit triggers the GitHub Actions release workflow, which builds
and publishes the signed APK and AAB automatically.

## Credits

- Quote dataset based on the open **Literature Clock** project, itself inspired by Jaap Meijers' original.
- Typeface: [Merriweather](https://github.com/SorkinType/Merriweather) (SIL Open Font License).

## Licence

AGPL-3.0. See [LICENSE](./LICENSE). The book quotations belong to their authors and are not covered by it.
