package com.volmapper.app.actions

/**
 * Every supported button action. Add new entries here to extend the system —
 * the ActionExecutor and UI resolve behaviour automatically from this enum.
 */
enum class ActionType(
    val displayName: String,
    val description: String,
    val iconName: String,
    val requiresExtra: Boolean = false
) {
    NONE(
        "No Action", "Do nothing when this button is pressed", "ic_block"
    ),
    LOCK_SCREEN(
        "Lock Screen", "Lock the device screen immediately", "ic_lock"
    ),
    HOME(
        "Home Screen", "Go to the home screen", "ic_home"
    ),
    BACK(
        "Go Back", "Navigate back", "ic_arrow_back"
    ),
    RECENTS(
        "Recent Apps", "Show the recent-apps overview", "ic_apps"
    ),
    NOTIFICATIONS(
        "Notifications", "Pull down the notification panel", "ic_notifications"
    ),
    QUICK_SETTINGS(
        "Quick Settings", "Pull down the quick-settings panel", "ic_tune"
    ),
    SCREENSHOT(
        "Take Screenshot", "Capture the current screen", "ic_screenshot"
    ),
    TOGGLE_FLASHLIGHT(
        "Toggle Flashlight", "Turn the flashlight on or off", "ic_flashlight"
    ),
    OPEN_CAMERA(
        "Open Camera", "Launch the default camera app", "ic_camera"
    ),
    PLAY_PAUSE_MEDIA(
        "Play / Pause Media", "Toggle media playback", "ic_play_arrow"
    ),
    NEXT_TRACK(
        "Next Track", "Skip to the next song", "ic_skip_next"
    ),
    PREV_TRACK(
        "Previous Track", "Go back to the previous song", "ic_skip_previous"
    ),
    TOGGLE_SILENT(
        "Toggle Silent Mode", "Switch between silent and normal ring mode", "ic_volume_off"
    ),
    TOGGLE_VIBRATE(
        "Toggle Vibrate", "Switch between vibrate and normal mode", "ic_vibration"
    ),
    TOGGLE_WIFI(
        "Toggle Wi-Fi", "Turn Wi-Fi on or off", "ic_wifi"
    ),
    TOGGLE_BLUETOOTH(
        "Toggle Bluetooth", "Turn Bluetooth on or off", "ic_bluetooth"
    ),
    OPEN_SETTINGS(
        "Open Settings", "Open the Android system settings", "ic_settings"
    ),
    LAUNCH_APP(
        "Launch App", "Open a specific installed application", "ic_launch",
        requiresExtra = true
    ),
    OPEN_THIS_APP(
        "Open This App", "Open Volume Button Mapper", "ic_phone_android"
    ),
    POWER_DIALOG(
        "Power Menu", "Show power off / restart options (same as long-pressing the power button)", "ic_power"
    );

    companion object {
        fun fromName(name: String): ActionType =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}
