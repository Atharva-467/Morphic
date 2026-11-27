# Morphic — Manual QA & Release Hardening Checklist

App: **Morphic** (`com.morphic.habittracker`)  
Architecture: 100% Local-First (Zero `INTERNET` permission, Room + DataStore, SAF JSON/CSV backups)

---

## 1. Privacy & Build Integrity
- [ ] Verify `AndroidManifest.xml` (and merged release manifest) contains **no** `android.permission.INTERNET`, `SCHEDULE_EXACT_ALARM`, or `USE_EXACT_ALARM`.
- [ ] Verify release APK (`assembleRelease`) installs and launches cleanly with `isMinifyEnabled = true` and `isShrinkResources = true`.
- [ ] Confirm all navigation transitions (`Today` <-> `Stats` <-> `Settings`, `HabitDetail`, `HabitEditor`, `StudyTimer`) work in release build (no R8 stripping of `@Serializable` routes).

---

## 2. Device Reboot Recovery (`BOOT_COMPLETED`)
1. Create an active habit with an enabled reminder 5–10 minutes in the future.
2. Confirm `"Habit Reminders"` is enabled in Settings and notification permission is granted.
3. Reboot the device (or run `adb reboot`).
4. Wait for boot completion; do **not** open Morphic manually.
5. **Expected:** `BootAndTimeChangeReceiver` invokes `ReminderScheduler.reconcileAllReminders()`, and the reminder notification fires within the expected inexact window.

---

## 3. Timezone, Clock & Day-Rollover Shifts
1. **Timezone travel:**
   - Complete a habit on today's local date (`Today`).
   - Change device timezone in Android System Settings (e.g., `UTC-5` -> `UTC+5:30`).
   - **Expected:** Existing completion remains pinned to its `LocalDate.toEpochDay()` and streak counts do not shift or break; `BootAndTimeChangeReceiver` reconciles alarms on `TIMEZONE_CHANGED`.
2. **Manual clock change (`TIME_SET`):**
   - Advance system clock forward/backward by 1 day and verify alarms reschedule cleanly without duplicates.
3. **Day-rollover hour boundary:**
   - Set **Day-Rollover Hour** to `4:00 AM` in Settings.
   - Set device time to `03:55 AM` -> verify Today screen shows `"Late night · Counting for <PrevDay>"` badge and completions log to the previous calendar day.
   - Advance time to `04:05 AM` -> verify Today header advances to the new calendar day and badge clears.

---

## 4. Doze Mode & Background Delivery
1. Enable a habit reminder 5 minutes ahead, lock the screen, and force Doze via ADB:
   ```bash
   adb shell dumpsys deviceidle force-idle
   ```
2. **Expected:** `AlarmManager.setAndAllowWhileIdle` delivers the reminder cleanly; if the habit was already marked done before the alarm fired, `ReminderReceiver` suppresses the notification silently and schedules the next occurrence.
3. Test notification actions directly from the shade without opening the app:
   - Tap **Mark done** / **Log Xm** -> notification dismisses and Today screen reflects completion on next open.
   - Tap **Snooze (15 min)** -> notification dismisses and re-fires ~15 minutes later.

---

## 5. Permission Denial & Recovery (Android 13+ / API 33+)
1. Fresh install on Android 13+: verify **no** `POST_NOTIFICATIONS` prompt appears on cold launch.
2. Open **New Habit** and tap **Add Reminder**: verify the contextual permission prompt appears.
3. Tap **Deny**:
   - **Expected:** Non-blocking banner appears in Habit Editor and Today screen with an **Open Settings** button; app never crashes or loops prompts.
4. Tap **Open Settings**, grant Notifications, return to Morphic:
   - **Expected:** Banner disappears immediately on resume and scheduled alarms reconcile.

---

## 6. Uninstall / Reinstall Backup & Restore Survival
1. Populate at least 3 habits (`CHECK`, `TIMED`, `WEEKLY_TARGET`), completions with notes, reminders, and custom settings (e.g., Dark theme, `SUNDAY` week start, rollover `4:00 AM`).
2. In **Settings > Data & Backup**, tap **Export Backup (JSON)** and save via SAF picker.
3. Also tap **Export CSV** and verify spreadsheet columns (`habitId,habitName,habitType,date,epochDay,value,note`) open cleanly.
4. Uninstall Morphic completely (`adb uninstall com.morphic.habittracker`) and reinstall the release build.
5. Open **Settings > Import Backup (JSON)**, select the exported `.json` file:
   - **Expected:** `BackupPreviewDialog` displays exact habit, completion, and reminder counts before modifying Room.
6. Test **Replace All** restore -> verify all habits, completions, notes, reminders, settings, and streaks match pre-uninstall state.
7. Modify a completion, then import again with **Merge** -> verify higher completion values win deterministically and a pre-import safety snapshot exists in `filesDir/snapshots/`.
8. Attempt to import a corrupted JSON or modified `schemaVersion: 99` file -> verify clean error snackbar with zero partial DB corruption.

---

## 7. Foreground Study Timer Survival
1. Start a `TIMED` habit timer in **Countdown** mode on `StudyTimerScreen`.
2. Background Morphic and lock the device for 2+ minutes.
3. **Expected:** Ongoing silent notification updates elapsed time cleanly (`StudyTimerService` foreground service).
4. Tap **Pause** / **Resume** from the notification, then tap **Finish & Log** -> verify logged minutes add to today's `CompletionEntity` and update the Today progress bar.
