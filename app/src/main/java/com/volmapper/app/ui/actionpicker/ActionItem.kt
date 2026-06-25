package com.volmapper.app.ui.actionpicker

import com.volmapper.app.actions.ActionType

sealed class ActionItem {
    data class Header(val title: String) : ActionItem()
    data class Entry(val actionType: ActionType) : ActionItem()
}

/**
 * Groups all ActionType entries into labelled categories for the picker UI.
 */
fun buildActionItems(): List<ActionItem> = buildList {
    add(ActionItem.Header("General"))
    add(ActionItem.Entry(ActionType.NONE))
    add(ActionItem.Entry(ActionType.LOCK_SCREEN))
    add(ActionItem.Entry(ActionType.POWER_DIALOG))
    add(ActionItem.Entry(ActionType.HOME))
    add(ActionItem.Entry(ActionType.BACK))
    add(ActionItem.Entry(ActionType.RECENTS))

    add(ActionItem.Header("Panels"))
    add(ActionItem.Entry(ActionType.NOTIFICATIONS))
    add(ActionItem.Entry(ActionType.QUICK_SETTINGS))
    add(ActionItem.Entry(ActionType.SCREENSHOT))

    add(ActionItem.Header("Camera & Flashlight"))
    add(ActionItem.Entry(ActionType.OPEN_CAMERA))
    add(ActionItem.Entry(ActionType.TOGGLE_FLASHLIGHT))

    add(ActionItem.Header("Media"))
    add(ActionItem.Entry(ActionType.PLAY_PAUSE_MEDIA))
    add(ActionItem.Entry(ActionType.NEXT_TRACK))
    add(ActionItem.Entry(ActionType.PREV_TRACK))

    add(ActionItem.Header("Sound & Ringer"))
    add(ActionItem.Entry(ActionType.TOGGLE_SILENT))
    add(ActionItem.Entry(ActionType.TOGGLE_VIBRATE))

    add(ActionItem.Header("Connectivity"))
    add(ActionItem.Entry(ActionType.TOGGLE_WIFI))
    add(ActionItem.Entry(ActionType.TOGGLE_BLUETOOTH))

    add(ActionItem.Header("Apps"))
    add(ActionItem.Entry(ActionType.OPEN_SETTINGS))
    add(ActionItem.Entry(ActionType.LAUNCH_APP))
    add(ActionItem.Entry(ActionType.OPEN_THIS_APP))
}
