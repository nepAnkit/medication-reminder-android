# Medication Reminder

A modern Android sample app that reminds individuals or caregivers of upcoming and missed medications.

## Features

- Displays today's medications ordered by time.
- Shows upcoming, due, taken, and missed states with color-coded cards.
- Enables the **Taken** action during the five-minute window around the dose time.
- Posts a chime notification at dose time and a louder alarm-sound notification five minutes later.
- Persists medications locally with DataStore and restores alarms after reboot.

## Technology stack

- Kotlin and Gradle Kotlin DSL
- Android Gradle Plugin 8.7.3 and Gradle 8.9
- Jetpack Compose and Material 3
- DataStore with kotlinx.serialization
- AlarmManager, BroadcastReceiver, and NotificationCompat
- JUnit 4 unit tests

## Getting started

1. Install Android Studio with Android SDK 35.
2. Clone this repository.
3. Open the project in Android Studio and let Gradle sync.
4. Run the app on a device or emulator with API 26 or newer.

On Android 13 or newer, grant notification permission when prompted. On Android 12 or newer, enable exact alarms from the in-app banner to keep the five-minute reminder window precise; otherwise reminders use inexact delivery.

## Tests

```bash
./gradlew test
```
