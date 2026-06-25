package com.volmapper.app.models

data class AppSettings(
    val startOnBoot: Boolean = false,
    val vibrateOnAction: Boolean = true,
    val soundFeedback: Boolean = false,
    val doublePressDelayMs: Long = DEFAULT_DOUBLE_PRESS_DELAY_MS,
    val longPressDurationMs: Long = DEFAULT_LONG_PRESS_DURATION_MS
) {
    companion object {
        const val DEFAULT_DOUBLE_PRESS_DELAY_MS = 300L
        const val DEFAULT_LONG_PRESS_DURATION_MS = 600L
    }
}
