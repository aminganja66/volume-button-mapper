package com.volmapper.app.actions

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import com.volmapper.app.models.ButtonConfig
import com.volmapper.app.utils.FlashlightManager
import com.volmapper.app.utils.Logger

/**
 * Executes a [ButtonConfig] action using the given [AccessibilityService] context.
 * Each ActionType maps to a dedicated private method, making it trivial to add new actions.
 */
class ActionExecutor(
    private val context: Context,
    private val service: AccessibilityService
) {
    private val flashlight = FlashlightManager(context)
    private val audio = ContextCompat.getSystemService(context, AudioManager::class.java)

    fun execute(config: ButtonConfig) {
        Logger.d(TAG, "execute: ${config.actionType} extra='${config.extraData}'")
        try {
            when (config.actionType) {
                ActionType.NONE -> Unit
                ActionType.LOCK_SCREEN -> performGlobal(AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN)
                ActionType.HOME -> performGlobal(AccessibilityService.GLOBAL_ACTION_HOME)
                ActionType.BACK -> performGlobal(AccessibilityService.GLOBAL_ACTION_BACK)
                ActionType.RECENTS -> performGlobal(AccessibilityService.GLOBAL_ACTION_RECENTS)
                ActionType.NOTIFICATIONS -> performGlobal(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS)
                ActionType.QUICK_SETTINGS -> performGlobal(AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS)
                ActionType.SCREENSHOT -> performGlobal(AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT)
                ActionType.TOGGLE_FLASHLIGHT -> flashlight.toggle()
                ActionType.OPEN_CAMERA -> openCamera()
                ActionType.PLAY_PAUSE_MEDIA -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                ActionType.NEXT_TRACK -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
                ActionType.PREV_TRACK -> dispatchMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                ActionType.TOGGLE_SILENT -> toggleSilent()
                ActionType.TOGGLE_VIBRATE -> toggleVibrate()
                ActionType.TOGGLE_WIFI -> toggleWifi()
                ActionType.TOGGLE_BLUETOOTH -> toggleBluetooth()
                ActionType.OPEN_SETTINGS -> launchSystemSettings()
                ActionType.LAUNCH_APP -> launchApp(config.extraData)
                ActionType.OPEN_THIS_APP -> launchApp(context.packageName)
                ActionType.POWER_DIALOG -> performGlobal(AccessibilityService.GLOBAL_ACTION_POWER_DIALOG)
            }
        } catch (e: Exception) {
            Logger.e(TAG, "execute failed for ${config.actionType}", e)
        }
    }

    // ── Global accessibility actions ──────────────────────────────────────

    private fun performGlobal(action: Int): Boolean =
        service.performGlobalAction(action)

    // ── Media ─────────────────────────────────────────────────────────────

    private fun dispatchMediaKey(keyCode: Int) {
        audio?.apply {
            dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }

    // ── Camera ────────────────────────────────────────────────────────────

    private fun openCamera() = startActivity(
        Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
    )

    // ── Audio modes ───────────────────────────────────────────────────────

    private fun toggleSilent() {
        audio ?: return
        audio.ringerMode = when (audio.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> AudioManager.RINGER_MODE_NORMAL
            else -> AudioManager.RINGER_MODE_SILENT
        }
    }

    private fun toggleVibrate() {
        audio ?: return
        audio.ringerMode = when (audio.ringerMode) {
            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_NORMAL
            else -> AudioManager.RINGER_MODE_VIBRATE
        }
    }

    // ── Connectivity ──────────────────────────────────────────────────────

    @SuppressLint("WifiManagerPotentialLeak")
    private fun toggleWifi() {
        // API 29+: cannot toggle Wi-Fi directly; open the settings panel instead
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
        } else {
            @Suppress("DEPRECATION")
            val wm = context.applicationContext
                .getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
            @Suppress("DEPRECATION")
            wm?.isWifiEnabled = wm?.isWifiEnabled?.not() ?: false
        }
    }

    private fun toggleBluetooth() {
        // API 33+: cannot toggle directly; open settings
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        } else {
            val btm = ContextCompat.getSystemService(context, BluetoothManager::class.java)
            val adapter = btm?.adapter ?: return
            @Suppress("DEPRECATION")
            if (adapter.isEnabled) adapter.disable() else adapter.enable()
        }
    }

    // ── Apps / Settings ───────────────────────────────────────────────────

    private fun launchSystemSettings() =
        startActivity(Intent(Settings.ACTION_SETTINGS))

    private fun launchApp(packageName: String) {
        if (packageName.isBlank()) return
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) startActivity(intent)
        else Logger.w(TAG, "No launch intent for '$packageName'")
    }

    private fun startActivity(intent: Intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private companion object {
        const val TAG = "ActionExecutor"
    }
}
