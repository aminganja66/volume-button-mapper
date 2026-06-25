package com.volmapper.app.utils

import android.util.Log

object Logger {
    private const val APP_TAG = "VolumeMapper"
    private val isDebug = true // set false for release builds

    fun d(tag: String, msg: String) {
        if (isDebug) Log.d("$APP_TAG/$tag", msg)
    }

    fun i(tag: String, msg: String) {
        Log.i("$APP_TAG/$tag", msg)
    }

    fun w(tag: String, msg: String, throwable: Throwable? = null) {
        Log.w("$APP_TAG/$tag", msg, throwable)
    }

    fun e(tag: String, msg: String, throwable: Throwable? = null) {
        Log.e("$APP_TAG/$tag", msg, throwable)
    }
}
