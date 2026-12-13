# StudyTrack — Offline Android Study Planner

StudyTrack is a complete offline-first Android study planner built with **Kotlin**, **Jetpack Compose (Material 3)**, **MVVM**, **Room**, **AlarmManager**, **NotificationManager**, and **WorkManager**.

## Features Implemented
- **Subject & Chapter Management**: Unlimited subjects with custom accent colors, unlimited chapters per subject, 3-state progress (`Not Started`, `In Progress`, `Completed`), up/down chapter reordering, and edit/delete support.
- **Chapter-Based Reminder System**: Schedule multiple date/time reminders per chapter, edit/enable/disable/delete reminders, receive notifications with subject & chapter names even when closed, avoid duplicate notifications, and restore alarms after reboot or time/timezone changes (`BootReceiver` + `ReminderReconcileWorker`).
- **Routine Management**: Switch between **List View** (Upcoming / Missed / Completed / All) and **Calendar View**, mark tasks completed, or reschedule.
- **Daily Study Statistics & Timer**: Live Study Timer recording actual study sessions (scheduled reminders never inflate actual study time), Daily/Weekly/Monthly metrics, 7-day bar chart, and subject progress breakdown.
- **Exam Countdown**: Track multiple exams with nearest exam highlight and remaining-day countdowns.
- **Bilingual & Themeable**: Full **English** and **Bangla (`bn`)** localization, Light/Dark/System theme modes, and JSON Backup & Restore via Android Storage Access Framework.

## How to Build the Debug APK
1. Extract `StudyTrack-Android-Project.zip`.
2. Open the `StudyTrack/` folder in **Android Studio** (Ladybug 2024.2.1 or newer recommended, JDK 17).
3. Let Gradle sync and download dependencies (or generate the Gradle wrapper if using CLI: `gradle wrapper`).
4. Build the debug APK:
   - **Android Studio**: `Build > Build Bundle(s) / APK(s) > Build APK(s)`
   - **Command Line**:
     ```bash
     ./gradlew assembleDebug
     ```
   The APK will be generated at:
   `app/build/outputs/apk/debug/app-debug.apk`
5. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
