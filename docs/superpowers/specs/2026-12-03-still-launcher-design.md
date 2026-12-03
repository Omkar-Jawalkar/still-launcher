# Still — a local minimalist Android launcher

## Intent
Replace the home screen with a calm, text-only launcher built and installed
locally (no third-party app, no account, no network). Goal: pick up the phone
less, open distracting apps less.

## Goals (v1)
1. **Text home**: black background, large clock + date, 4–7 favorite apps as
   plain text. Long-press home to edit favorites.
2. **App list**: swipe up (or tap "all apps") → alphabetical text list,
   search box auto-focused, launch on tap, long-press → hide / set limit / app info.
   Hidden apps reachable only via search.
3. **Time limits**: per-app daily minutes. Launching a limited app from Still
   first shows a 5-second "pause" screen with today's usage. Over the limit →
   blocked screen ("Open anyway for 1 minute" escape hatch). Usage measured
   with Android's UsageStatsManager (needs "Usage access" permission).
4. **Notification filter**: NotificationListenerService. Apps on an allowlist
   pass through; all others are dismissed and stored. Home shows
   "N held" → tap to read the batch, then clear.

## Non-goals (v1)
- Blocking apps opened from outside Still (notification taps, recents).
  Doing that needs an AccessibilityService; possible v2.
- Widgets, icon packs, themes, cloud sync, Play Store release.
- System-wide grayscale (possible v2 via adb-granted secure setting).

## Constraints
- Kotlin + Jetpack Compose, minSdk 29, target/compile SDK 35, JDK 17.
- No INTERNET permission. All data on-device (DataStore).
- Installed via USB + adb, debug-signed.

## Approaches
| Option | Trade-off |
|---|---|
| **Native Kotlin + Compose (picked)** | Smallest/fastest, direct access to launcher, usage-stats and notification APIs. |
| Kotlin + Views | Same power, more boilerplate. |
| Flutter | Extra SDK + platform-channel glue for every system API. |
Picked: native Compose — user's choice, best fit for system-level APIs.

## Architecture
- `data/` — `AppRepository` (PackageManager query), `Prefs` (DataStore:
  favorites, hidden, limits, allowlist), `HeldNotificationStore`.
- `domain/` — pure Kotlin, unit-tested: app sorting/search filter,
  limit decision (`Allow | Pause | Blocked`), notification allow/hold decision.
- `ui/` — `HomeScreen`, `AppListScreen`, `PauseScreen`, `SettingsScreen`,
  `HeldNotificationsScreen`.
- `service/` — `StillNotificationListener`.

## Left to the builder
Exact typography/spacing (keep it monochrome), animation choices, settings layout.
