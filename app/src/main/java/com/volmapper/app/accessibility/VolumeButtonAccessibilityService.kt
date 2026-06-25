package com.volmapper.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import com.volmapper.app.actions.ActionExecutor
import com.volmapper.app.actions.ActionType
import com.volmapper.app.models.AppSettings
import com.volmapper.app.models.ButtonConfig
import com.volmapper.app.models.ButtonKey
import com.volmapper.app.repository.SettingsRepository
import com.volmapper.app.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class VolumeButtonAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: VolumeButtonAccessibilityService? = null
            private set

        val isRunning: Boolean get() = instance != null

        private const val TAG = "VolumeAccessSvc"
    }

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private lateinit var repository: SettingsRepository
    private lateinit var actionExecutor: ActionExecutor
    private lateinit var gestureDetector: GestureDetector

    private var configs: Map<ButtonKey, ButtonConfig> = emptyMap()
    private var appSettings: AppSettings = AppSettings()

    // ── Lifecycle ─────────────────────────────────────────────────────────

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        repository = SettingsRepository(this)
        actionExecutor = ActionExecutor(this, this)

        // Ensure FLAG_REQUEST_FILTER_KEY_EVENTS is active at runtime
        serviceInfo = serviceInfo?.apply {
            flags = flags or AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS
        }

        // Rebuild gesture detector when settings change
        serviceScope.launch {
            repository.getAppSettings().collect { settings ->
                appSettings = settings
                rebuildGestureDetector(settings)
            }
        }

        serviceScope.launch {
            repository.getButtonConfigs().collect { configs = it }
        }

        // Initial detector with defaults before DataStore fires
        rebuildGestureDetector(appSettings)
        Logger.i(TAG, "Service connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) = Unit

    override fun onInterrupt() {
        Logger.i(TAG, "Service interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        gestureDetector.reset()
        serviceScope.cancel()
        instance = null
        Logger.i(TAG, "Service destroyed")
    }

    // ── Key interception ──────────────────────────────────────────────────

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val button = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> GestureDetector.HardwareButton.VOLUME_UP
            KeyEvent.KEYCODE_VOLUME_DOWN -> GestureDetector.HardwareButton.VOLUME_DOWN
            else -> return false
        }

        // If every gesture for this button is NONE, let the system change volume normally.
        if (!buttonHasAnyAction(button)) return false

        return when (event.action) {
            KeyEvent.ACTION_DOWN -> {
                if (event.repeatCount == 0) gestureDetector.onKeyDown(button)
                true
            }
            KeyEvent.ACTION_UP -> {
                gestureDetector.onKeyUp(button)
                true
            }
            else -> false
        }
    }

    // ── Gesture handling ──────────────────────────────────────────────────

    private fun handleGesture(
        button: GestureDetector.HardwareButton,
        gesture: GestureDetector.GestureType
    ) {
        val buttonKey = resolveButtonKey(button, gesture) ?: return
        val config = configs[buttonKey] ?: return
        if (config.actionType == ActionType.NONE) {
            // We consumed the key event (because another gesture on this button IS configured),
            // so manually simulate the volume change the system would have done.
            simulateVolumeChange(button)
            return
        }
        if (appSettings.vibrateOnAction) vibrate()
        actionExecutor.execute(config)
    }

    private fun resolveButtonKey(
        button: GestureDetector.HardwareButton,
        gesture: GestureDetector.GestureType
    ): ButtonKey? = when (button) {
        GestureDetector.HardwareButton.VOLUME_UP -> when (gesture) {
            GestureDetector.GestureType.SINGLE -> ButtonKey.VOL_UP_SINGLE
            GestureDetector.GestureType.DOUBLE -> ButtonKey.VOL_UP_DOUBLE
            GestureDetector.GestureType.LONG -> ButtonKey.VOL_UP_LONG
        }
        GestureDetector.HardwareButton.VOLUME_DOWN -> when (gesture) {
            GestureDetector.GestureType.SINGLE -> ButtonKey.VOL_DOWN_SINGLE
            GestureDetector.GestureType.DOUBLE -> ButtonKey.VOL_DOWN_DOUBLE
            GestureDetector.GestureType.LONG -> ButtonKey.VOL_DOWN_LONG
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    /** Returns true if at least one gesture for [button] has a non-NONE action assigned. */
    private fun buttonHasAnyAction(button: GestureDetector.HardwareButton): Boolean {
        val keys = when (button) {
            GestureDetector.HardwareButton.VOLUME_UP ->
                listOf(ButtonKey.VOL_UP_SINGLE, ButtonKey.VOL_UP_DOUBLE, ButtonKey.VOL_UP_LONG)
            GestureDetector.HardwareButton.VOLUME_DOWN ->
                listOf(ButtonKey.VOL_DOWN_SINGLE, ButtonKey.VOL_DOWN_DOUBLE, ButtonKey.VOL_DOWN_LONG)
        }
        return keys.any { configs[it]?.actionType != ActionType.NONE }
    }

    /**
     * Called when a gesture fires but its action is NONE while another gesture on the same
     * button IS configured (so we consumed the key event). Replays the volume change the
     * system would have produced.
     */
    private fun simulateVolumeChange(button: GestureDetector.HardwareButton) {
        val audio = ContextCompat.getSystemService(this, AudioManager::class.java) ?: return
        val direction = when (button) {
            GestureDetector.HardwareButton.VOLUME_UP -> AudioManager.ADJUST_RAISE
            GestureDetector.HardwareButton.VOLUME_DOWN -> AudioManager.ADJUST_LOWER
        }
        audio.adjustVolume(direction, AudioManager.FLAG_SHOW_UI)
    }

    private fun rebuildGestureDetector(settings: AppSettings) {
        if (::gestureDetector.isInitialized) gestureDetector.reset()
        gestureDetector = GestureDetector(
            longPressDurationMs = settings.longPressDurationMs,
            doublePressDelayMs = settings.doublePressDelayMs,
            scope = serviceScope,
            onGesture = ::handleGesture
        )
    }

    private fun vibrate() {
        val duration = 50L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = ContextCompat.getSystemService(this, VibratorManager::class.java)
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
            )
        } else {
            @Suppress("DEPRECATION")
            val v = ContextCompat.getSystemService(this, Vibrator::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v?.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                v?.vibrate(duration)
            }
        }
    }

}
