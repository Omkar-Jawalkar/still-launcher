# Still Launcher Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Text-only Android home launcher with favorites, searchable app list, per-app daily limits, and a notification filter.
**Architecture:** Single-module Compose app. Pure-Kotlin `domain/` (unit-tested, TDD) decides filtering/limits/notification holds; `data/` wraps Android APIs + DataStore; `ui/` renders; `service/` hosts the NotificationListenerService.
**Tech Stack:** Kotlin 2.0.21, AGP 8.7.3, Gradle wrapper 8.11.1, Compose BOM 2024.12.01, DataStore 1.1.1, JUnit 4.
**Spec:** docs/superpowers/specs/2026-12-03-still-launcher-design.md

## Global Constraints
- minSdk 29, compile/target 35, JDK 17. Package `dev.local.still`.
- No INTERNET permission. Monochrome UI (black bg, white/grey text).

## Review Focus
1. Launcher returns to Home on Home-button press (singleTask + HOME category).
2. Apps installed/uninstalled while launcher is open refresh the list.
3. Limit check when Usage access is NOT granted → must not crash; treat as unknown and show prompt.
4. Notification listener when permission revoked → app works, filter shows "off".
5. Own notifications / ongoing (media, calls) never dismissed.

## Tasks
### Task 1: Scaffold
- [ ] Gradle project, manifest with HOME intent-filter, empty Compose activity
- [ ] `./gradlew assembleDebug` passes; commit
### Task 2: Domain (TDD)
- [ ] Tests for `AppFilter.filter(apps, query, hidden)` (case-insensitive, sorted, hidden only via search)
- [ ] Tests for `LimitPolicy.decide(limitMin, usedMs, graceUntil, now)` → Allow/Pause/Blocked
- [ ] Tests for `NotificationPolicy.shouldHold(pkg, ongoing, allowlist, ownPkg, enabled)`
- [ ] Implement until green; commit
### Task 3: Data
- [ ] `Prefs` (DataStore), `AppRepository` (+package change receiver), `UsageTracker`, `HeldNotificationStore`; commit
### Task 4: UI
- [ ] Home, AppList, Pause/Blocked, Settings (favorites, limits, allowlist, permissions), Held notifications; commit
### Task 5: Notification service
- [ ] `StillNotificationListener` uses NotificationPolicy, stores held items; commit
### Task 6: Verify
- [ ] Unit tests green, APK builds, run on emulator, screenshot each screen, install on phone
