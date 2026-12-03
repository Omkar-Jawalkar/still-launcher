# Still — minimalist text launcher (local build)

Text-only Android home screen: clock, favorites, searchable app list, per-app daily limits, notification filter. No network permission; everything stays on the phone.

## Build + install (phone on USB, USB debugging on)
```
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Use
- Swipe up or tap "all apps" → app list (type to search, Enter opens top match)
- Long-press an app → add to home / hide / daily limit / allow notifications / app info
- Long-press empty home space → Settings (permissions, favorites order, limits, hidden, filter)
- Tap the clock → alarms

## Known limits (v1)
- Limits only apply to apps opened from Still (not from notifications/recents).
- Held notifications open the app, not the specific message.
