# Volume Button Mapper

Remap your Android volume buttons to any action — lock the screen, toggle the flashlight, open the camera, show the power menu, and more. Built for devices with broken or inaccessible power buttons.

<p align="center">
  <img src="readme_images/1.png" width="30%" alt="Dashboard"/>
  &nbsp;&nbsp;
  <img src="readme_images/2.png" width="30%" alt="Action Picker"/>
  &nbsp;&nbsp;
  <img src="readme_images/3.png" width="30%" alt="Settings"/>
</p>

---

## Features

- **6 configurable gestures** — Single Press, Double Press, and Long Press for both Volume Up and Volume Down
- **20+ actions** including:
  - Lock Screen / Power Menu (power off & restart)
  - Home, Back, Recent Apps
  - Notifications & Quick Settings panel
  - Screenshot
  - Toggle Flashlight
  - Open Camera
  - Play/Pause, Next/Prev Track
  - Toggle Silent / Vibrate mode
  - Toggle Wi-Fi / Bluetooth
  - Launch any installed app
- **Smart pass-through** — gestures with no action assigned behave exactly like a normal volume button
- **Haptic & sound feedback** on action fire
- **Adjustable timing** — tune the double-press window (100–800 ms) and long-press threshold (300–1200 ms)
- **Export / Import settings** as JSON for backup or device migration
- **Start on Boot** support
- Material Design 3 dark theme

---

## Screenshots

| Dashboard | Action Picker | Settings |
|:---------:|:-------------:|:--------:|
| ![Dashboard](readme_images/1.png) | ![Action Picker](readme_images/2.png) | ![Settings](readme_images/3.png) |

---

## How It Works

The app uses an Android `AccessibilityService` with `FLAG_REQUEST_FILTER_KEY_EVENTS` to intercept hardware volume key events before the system processes them. A state-machine gesture detector distinguishes single, double, and long presses and fires the mapped action via the appropriate Android API.

If a gesture has no action assigned, the key event is passed through so normal volume control continues to work.

---

## Setup

1. Install the APK
2. Open the app and tap **Accessibility Service → Enable**
3. Grant the accessibility permission for *Volume Button Mapper*
4. (Recommended) Tap **Fix** on the Battery Optimization warning to prevent the service from being killed in the background
5. Assign actions to any gesture row on the Dashboard
6. The service runs silently in the background — no notification required

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 2.1 |
| Min SDK | API 26 (Android 8.0) |
| Architecture | MVVM + StateFlow |
| UI | Material Design 3, ViewBinding |
| Persistence | DataStore Preferences |
| Async | Coroutines + Flow |
| Build | AGP 9.2.1 |

---

## Permissions

| Permission | Reason |
|-----------|--------|
| `BIND_ACCESSIBILITY_SERVICE` | Intercept hardware key events |
| `VIBRATE` | Haptic feedback on action |
| `CAMERA` | Required to control torch/flashlight |
| `FLASHLIGHT` | Toggle the camera flash |
| `RECEIVE_BOOT_COMPLETED` | Re-prompt to enable service after reboot |
| `QUERY_ALL_PACKAGES` | Populate the app-launch picker |
| `BLUETOOTH_CONNECT` | Toggle Bluetooth on API 31+ |

---

## License

MIT
