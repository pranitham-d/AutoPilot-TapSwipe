package com.example.data.model

enum class ActionType(val label: String, val iconName: String) {
    TAP("Single Tap", "touch_app"),
    DOUBLE_TAP("Double Tap", "double_tap"),
    LONG_PRESS("Long Press", "touch_hold"),
    SWIPE("Swipe / Scroll", "swipe"),
    DELAY("Delay / Pause", "timer"),
    TEXT_INPUT("Text Input", "keyboard"),
    LAUNCH_APP("Launch App", "launch"),
    SYSTEM_BUTTON("System Button", "smart_button"),
    LOOP("Loop / Repeat", "repeat");

    companion object {
        fun fromString(type: String): ActionType {
            return entries.firstOrNull { it.name == type } ?: TAP
        }
    }
}
