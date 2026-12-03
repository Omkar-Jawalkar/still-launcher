<div align="center">

# Still

**A calm, text-only home screen for Android.**
Fewer icons, fewer notifications, fewer "just checking" moments.

[![Download APK](https://img.shields.io/badge/Download-APK-black?style=for-the-badge&logo=android)](https://github.com/Omkar-Jawalkar/still-launcher/releases/latest/download/still-launcher.apk)
&nbsp;
![Android 10+](https://img.shields.io/badge/Android-10%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
&nbsp;
![No internet permission](https://img.shields.io/badge/Internet-none-555?style=for-the-badge)
&nbsp;
[![MIT License](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](LICENSE)

<br>

<a href="https://github.com/Omkar-Jawalkar/still-launcher/blob/main/docs/video/still-intro.mp4"><img src="docs/images/video-poster.png" width="720" alt="Watch the 43-second intro video"></a>

<br>

| Default | Japanese | Techno | Hacker |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/home-default.png" width="190"> | <img src="docs/images/home-japanese.png" width="190"> | <img src="docs/images/home-techno.png" width="190"> | <img src="docs/images/home-hacker.png" width="190"> |

</div>

---

## Why

Colourful icon grids are designed to pull you in. Still replaces them with a quiet list of words: the time, the date and the handful of apps you actually need. Everything else is one swipe away, but never staring at you.

Still runs entirely on your phone. It has **no internet permission**, no account, no analytics and no ads.

## Features

| | |
|---|---|
| 🕰 **Text home screen** | Big clock, date and up to a few favourite apps as plain text. Tap the clock to open alarms. |
| 🔎 **Instant app search** | Swipe up: the keyboard opens and results filter as you type. Press Enter to open the top match. |
| ⏳ **Daily time limits** | Give any app a daily budget (5–90 min). Opening it from Still shows a 5-second *pause* first; over the limit, it's *blocked* (with a "1 more minute" escape hatch). |
| 🔕 **Notification filter** | Only apps you allow can notify you. Everything else is silently held in a list you read when *you* choose. |
| 🙈 **Hide apps** | Hidden apps disappear from the list but are still found by search. |
| 🎨 **4 themes** | Default, Japanese, Techno and Hacker. Each one restyles every screen. |
| 🔒 **Matching lock screen** | One tap sets a lock-screen wallpaper that matches your theme. Your PIN/fingerprint lock is untouched. |
| ⚡ **Light and fast** | ~2 MB APK, R8-optimized, 99% of frames under budget on a real 120 Hz phone. |

## Screenshots

| App list | Pause | Limit reached | Held notifications | Settings |
|:---:|:---:|:---:|:---:|:---:|
| <img src="docs/images/app-list.png" width="150"> | <img src="docs/images/pause.png" width="150"> | <img src="docs/images/blocked.png" width="150"> | <img src="docs/images/held.png" width="150"> | <img src="docs/images/settings.png" width="150"> |

### Lock screens

| Default | Japanese | Techno | Hacker |
|:---:|:---:|:---:|:---:|
| <img src="docs/images/lock-default.png" width="170"> | <img src="docs/images/lock-japanese.png" width="170"> | <img src="docs/images/lock-techno.png" width="170"> | <img src="docs/images/lock-hacker.png" width="170"> |

## Install

1. Download **[still-launcher.apk](https://github.com/Omkar-Jawalkar/still-launcher/releases/latest/download/still-launcher.apk)** on your phone (or see all [releases](https://github.com/Omkar-Jawalkar/still-launcher/releases)).
2. Open it. If Android asks, allow your browser or file manager to *install unknown apps*.
3. Open **Still**, long-press any empty space → **Settings**, and tap each ✗ to grant:
   - **Default home app**: makes Still your home screen
   - **Usage access**: needed for time limits
   - **Notification access**: needed for the notification filter
4. Press Home. Swipe up, long-press an app → **Add to home**.

To go back to your old launcher: *Android Settings → Apps → Default apps → Home app*.

> **Xiaomi, Vivo/iQOO, Oppo, Realme, Huawei:** these phones can stop apps running in the background. To keep the notification filter running, set Still's battery usage to **Allow / No restrictions**.

## How to use

| Gesture | What it does |
|---|---|
| Swipe up / tap **all apps** | Open the app list with search |
| Long-press an app | Add to home · Hide · Daily limit · Allow notifications · App info |
| Long-press empty space on home | Settings (themes, permissions, favourites, limits, hidden apps, filter) |
| Tap the clock | Open alarms |
| Tap **N held notifications** | Read what the filter held back, then *clear all* |
| Back / Home | Always return to the home screen |

## Permissions and privacy

| Permission | Why |
|---|---|
| `QUERY_ALL_PACKAGES` | List your installed apps. That's what a launcher does. |
| `PACKAGE_USAGE_STATS` | Count today's minutes per app for time limits (you grant it in system settings). |
| Notification listener | Hold notifications from apps you haven't allowed (you grant it in system settings). |
| `SET_WALLPAPER` | Only when you tap *Match lock screen to theme*. |

There is **no `INTERNET` permission**, so Still cannot send anything anywhere. Settings and held notifications are stored only on the device.

## Build from source

Requirements: JDK 17 and the Android SDK (platform 35).

```bash
git clone https://github.com/Omkar-Jawalkar/still-launcher.git
cd still-launcher
./gradlew testDebugUnitTest      # unit tests
./gradlew assembleRelease        # app/build/outputs/apk/release/app-release.apk
adb install -r app/build/outputs/apk/release/app-release.apk
```

Release builds are signed with the key configured in `~/.gradle/gradle.properties`
(`STILL_STORE_FILE`, `STILL_STORE_PASSWORD`, `STILL_KEY_ALIAS`, `STILL_KEY_PASSWORD`).
Without those, they fall back to your local debug key, so anyone can build and install.

## Project layout

```
app/src/main/java/dev/local/still/
├── domain/    pure Kotlin, unit-tested: search, limit decisions, usage math, notification policy, lock-screen art layout
├── data/      Android wrappers: installed apps, usage stats, permissions, DataStore settings, held notifications
├── service/   notification listener (the filter)
└── ui/        Jetpack Compose screens, themes and the lock-screen wallpaper renderer
```

Design notes live in [`docs/superpowers/`](docs/superpowers).

## Known limitations

- Time limits apply to apps opened **from Still**. Opening an app from a notification or the recents screen skips the check.
- Tapping a held notification opens its app, not the specific message.
- Android doesn't allow apps to replace the secure lock screen itself, so Still only sets its wallpaper.

## Contributing

Issues and pull requests are welcome. Please keep the spirit of the app: monochrome, text-first, offline, and light on battery. Run `./gradlew testDebugUnitTest` before opening a PR.

## Credits

- Intro video music: "Sleepy Cat" by Alejandro Magaña, from [Mixkit](https://mixkit.co) ([Mixkit Stock Music Free License](https://mixkit.co/license/#musicFree)).
- Intro video voice: [Kokoro](https://github.com/hexgrad/kokoro), an open-source text-to-speech model.

## License

[MIT](LICENSE)
