package com.volmapper.app.accessibility

import com.volmapper.app.utils.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Stateful gesture detector for hardware buttons.
 *
 * Contract:
 *  - Call [onKeyDown] when ACTION_DOWN fires (repeatCount == 0 only).
 *  - Call [onKeyUp] when ACTION_UP fires.
 *  - The [onGesture] callback fires on the scope's dispatcher.
 *
 * Detection logic:
 *  - LONG : key held for >= [longPressDurationMs]
 *  - DOUBLE: second short-press UP received before [doublePressDelayMs] expires
 *  - SINGLE: single short-press with no follow-up within [doublePressDelayMs]
 */
class GestureDetector(
    private val longPressDurationMs: Long,
    private val doublePressDelayMs: Long,
    private val scope: CoroutineScope,
    private val onGesture: (HardwareButton, GestureType) -> Unit
) {
    enum class HardwareButton { VOLUME_UP, VOLUME_DOWN }
    enum class GestureType { SINGLE, DOUBLE, LONG }

    private val downTimes = mutableMapOf<HardwareButton, Long>()
    private val pressCounts = mutableMapOf<HardwareButton, Int>()
    private val pendingJobs = mutableMapOf<HardwareButton, Job?>()

    fun onKeyDown(button: HardwareButton): Boolean {
        // Cancel any pending single-press timer so we can track a second press
        pendingJobs[button]?.cancel()
        pendingJobs[button] = null
        downTimes[button] = System.currentTimeMillis()
        Logger.d(TAG, "DOWN $button")
        return true
    }

    fun onKeyUp(button: HardwareButton): Boolean {
        val downTime = downTimes[button] ?: return true
        val elapsed = System.currentTimeMillis() - downTime
        Logger.d(TAG, "UP $button elapsed=${elapsed}ms")

        if (elapsed >= longPressDurationMs) {
            // Long press — fire immediately and reset counter
            pressCounts[button] = 0
            pendingJobs[button]?.cancel()
            pendingJobs[button] = null
            fire(button, GestureType.LONG)
        } else {
            val count = (pressCounts[button] ?: 0) + 1
            pressCounts[button] = count

            if (count >= 2) {
                // Second short press — it's a double press
                pressCounts[button] = 0
                pendingJobs[button]?.cancel()
                pendingJobs[button] = null
                fire(button, GestureType.DOUBLE)
            } else {
                // First short press — wait to see if a second follows
                pendingJobs[button] = scope.launch {
                    delay(doublePressDelayMs)
                    val finalCount = pressCounts[button] ?: 0
                    pressCounts[button] = 0
                    if (finalCount >= 1) fire(button, GestureType.SINGLE)
                }
            }
        }
        return true
    }

    fun reset() {
        HardwareButton.entries.forEach { btn ->
            pendingJobs[btn]?.cancel()
            pendingJobs[btn] = null
            pressCounts[btn] = 0
            downTimes[btn] = 0L
        }
    }

    private fun fire(button: HardwareButton, type: GestureType) {
        Logger.d(TAG, "GESTURE $button $type")
        onGesture(button, type)
    }

    private companion object {
        const val TAG = "GestureDetector"
    }
}
