package com.volmapper.app.models

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable?
) : Comparable<AppInfo> {
    override fun compareTo(other: AppInfo): Int = appName.compareTo(other.appName, ignoreCase = true)
}
