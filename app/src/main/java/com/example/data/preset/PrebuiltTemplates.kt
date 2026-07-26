package com.example.data.preset

import com.example.data.model.ActionEntity
import com.example.data.model.ActionType
import com.example.data.model.WorkflowEntity

data class RpaTemplate(
    val title: String,
    val description: String,
    val category: String,
    val iconName: String,
    val workflow: WorkflowEntity,
    val actions: List<ActionEntity>
)

object PrebuiltTemplates {

    val templates = listOf(
        RpaTemplate(
            title = "Game Auto Tapper",
            description = "High-speed multi-point tapper for games & clickers. Cycles rapidly between target points.",
            category = "Gaming",
            iconName = "sports_esports",
            workflow = WorkflowEntity(
                title = "Game Auto Tapper",
                description = "Rapid multi-point tapper with custom delay intervals",
                category = "Gaming",
                repeatCount = 0, // Infinite
                delayBetweenLoopsMs = 100L,
                iconName = "sports_esports"
            ),
            actions = listOf(
                ActionEntity(
                    stepOrder = 0,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.5f,
                    y = 0.6f,
                    durationMs = 50L,
                    delayAfterMs = 100L,
                    note = "Tap Center Target #1"
                ),
                ActionEntity(
                    stepOrder = 1,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.3f,
                    y = 0.6f,
                    durationMs = 50L,
                    delayAfterMs = 100L,
                    note = "Tap Left Target #2"
                ),
                ActionEntity(
                    stepOrder = 2,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.7f,
                    y = 0.6f,
                    durationMs = 50L,
                    delayAfterMs = 100L,
                    note = "Tap Right Target #3"
                )
            )
        ),

        RpaTemplate(
            title = "Social Media Auto Scroller",
            description = "Automatically scrolls feed videos/posts with customizable pause durations between swipes.",
            category = "Social",
            iconName = "smartphone",
            workflow = WorkflowEntity(
                title = "Social Media Auto Scroller",
                description = "Auto scroll short videos/feed with 3s interval pause",
                category = "Social",
                repeatCount = 10,
                delayBetweenLoopsMs = 500L,
                iconName = "smartphone"
            ),
            actions = listOf(
                ActionEntity(
                    stepOrder = 0,
                    workflowId = 0,
                    type = ActionType.SWIPE,
                    x = 0.5f,
                    y = 0.75f,
                    endX = 0.5f,
                    endY = 0.25f,
                    durationMs = 400L,
                    delayAfterMs = 3000L,
                    note = "Swipe up to next post"
                )
            )
        ),

        RpaTemplate(
            title = "Flash Sale Fast Buyer / Sniper",
            description = "Automates precise buy sequence: target button -> add to cart -> immediate checkout.",
            category = "E-Commerce",
            iconName = "shopping_cart",
            workflow = WorkflowEntity(
                title = "Flash Sale Fast Buyer",
                description = "High-precision buy sequence for time-sensitive deals",
                category = "E-Commerce",
                repeatCount = 1,
                delayBetweenLoopsMs = 0L,
                iconName = "shopping_cart"
            ),
            actions = listOf(
                ActionEntity(
                    stepOrder = 0,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.5f,
                    y = 0.85f,
                    durationMs = 50L,
                    delayAfterMs = 300L,
                    note = "Tap 'Buy Now' / 'Add to Cart'"
                ),
                ActionEntity(
                    stepOrder = 1,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.85f,
                    y = 0.9f,
                    durationMs = 50L,
                    delayAfterMs = 400L,
                    note = "Tap 'Proceed to Checkout'"
                ),
                ActionEntity(
                    stepOrder = 2,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.5f,
                    y = 0.92f,
                    durationMs = 50L,
                    delayAfterMs = 0L,
                    note = "Tap 'Place Order'"
                )
            )
        ),

        RpaTemplate(
            title = "Daily App Check-In",
            description = "Launches target app at scheduled time, clicks check-in button, and receives daily rewards.",
            category = "Productivity",
            iconName = "event_available",
            workflow = WorkflowEntity(
                title = "Daily App Check-In",
                description = "Auto launches app & claims daily check-in reward",
                category = "Productivity",
                repeatCount = 1,
                delayBetweenLoopsMs = 0L,
                iconName = "event_available"
            ),
            actions = listOf(
                ActionEntity(
                    stepOrder = 0,
                    workflowId = 0,
                    type = ActionType.LAUNCH_APP,
                    targetPackage = "com.example.sampleapp",
                    delayAfterMs = 3000L,
                    note = "Open Target App"
                ),
                ActionEntity(
                    stepOrder = 1,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.5f,
                    y = 0.5f,
                    durationMs = 100L,
                    delayAfterMs = 2000L,
                    note = "Tap 'Claim Reward' Button"
                ),
                ActionEntity(
                    stepOrder = 2,
                    workflowId = 0,
                    type = ActionType.SYSTEM_BUTTON,
                    systemButtonType = "BACK",
                    delayAfterMs = 500L,
                    note = "Return to Home Screen"
                )
            )
        ),

        RpaTemplate(
            title = "Form Auto-Filler & Submit",
            description = "Enters preset text into input fields and taps submit button.",
            category = "Utility",
            iconName = "edit_note",
            workflow = WorkflowEntity(
                title = "Form Auto-Filler & Submit",
                description = "Pastes custom text into form fields and submits",
                category = "Utility",
                repeatCount = 1,
                delayBetweenLoopsMs = 0L,
                iconName = "edit_note"
            ),
            actions = listOf(
                ActionEntity(
                    stepOrder = 0,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.5f,
                    y = 0.35f,
                    delayAfterMs = 500L,
                    note = "Tap input text field"
                ),
                ActionEntity(
                    stepOrder = 1,
                    workflowId = 0,
                    type = ActionType.TEXT_INPUT,
                    textContent = "Automated RPA Entry",
                    delayAfterMs = 800L,
                    note = "Fill field with text"
                ),
                ActionEntity(
                    stepOrder = 2,
                    workflowId = 0,
                    type = ActionType.TAP,
                    x = 0.5f,
                    y = 0.7f,
                    delayAfterMs = 500L,
                    note = "Tap Submit button"
                )
            )
        )
    )
}
