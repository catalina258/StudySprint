# StudySprint – Android Productivity Timer

StudySprint is an Android productivity application developed in Kotlin using Android Studio.

The application helps users manage focused study sessions using a Pomodoro-style timer, track completed sessions, and maintain productivity through structured study workflows.

## Features

- Start / Pause / Stop study timer
- Multiple session categories:
    - Deep Work
    - Reading
    - Flashcards
    - Break
- Foreground Service timer running in the background
- Real-time countdown updates using BroadcastReceiver
- Session history stored locally using Room Database
- Configurable study duration
- Motivational quotes retrieved from an online API
- Share session status using Android Share Intent
- Material Design 3 UI
- Foreground notifications while timer is active

## Tech Stack

- Kotlin
- Android Studio
- Room Database
- SharedPreferences
- RecyclerView
- Foreground Services
- Broadcast Receivers
- Material Design 3
- Git & GitHub

## Architecture

ui/
- MainActivity
- HistoryActivity
- SettingsActivity
- SessionAdapter

service/
- TimerService

receiver/
- PowerReceiver

data/
- AppDatabase
- SessionDao
- SessionEntity
- Prefs

network/
- QuoteApi

## How the Timer Works

1. MainActivity starts TimerService as a Foreground Service
2. TimerService runs a background countdown
3. Timer updates are broadcast every second
4. MainActivity receives updates through BroadcastReceiver
5. Completed sessions are stored in Room Database

## Data Storage

- Room Database stores completed sessions
- SharedPreferences stores timer preferences
- Session history is displayed in reverse chronological order


## Screenshots

### Main Screen
![Main Screen](screenshots/main-screen.png)

### Timer
![Timer](screenshots/timer-screen.png)

### History
![History](screenshots/history-screen.png)

### Settings
![Settings](screenshots/settings-screen.png)

### Share
![Share](screenshots/share-screen.png)

## How to Run

1. Open the project in Android Studio
2. Build the project
3. Run on emulator or Android device (API 26+)

## Future Improvements

- Statistics dashboard
- Sound and vibration alerts
- Cloud synchronisation
- Widget support
- Unit testing
- Dark mode improvements

## Author

Catalina Corbu

GitHub:
https://github.com/catalina258