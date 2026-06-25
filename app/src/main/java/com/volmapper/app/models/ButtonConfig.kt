package com.volmapper.app.models

import com.volmapper.app.actions.ActionType

enum class ButtonKey(val displayName: String, val shortName: String) {
    VOL_UP_SINGLE("Volume Up — Single Press", "Single"),
    VOL_UP_DOUBLE("Volume Up — Double Press", "Double"),
    VOL_UP_LONG("Volume Up — Long Press", "Long"),
    VOL_DOWN_SINGLE("Volume Down — Single Press", "Single"),
    VOL_DOWN_DOUBLE("Volume Down — Double Press", "Double"),
    VOL_DOWN_LONG("Volume Down — Long Press", "Long");

    val isVolumeUp: Boolean get() = name.startsWith("VOL_UP")
}

data class ButtonConfig(
    val buttonKey: ButtonKey,
    val actionType: ActionType = ActionType.NONE,
    val extraData: String = ""
)
