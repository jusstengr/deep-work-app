package com.deepwork.app.feature.interruption

import com.deepwork.app.domain.model.OwnerType

class InterruptionContentFactory {
    fun create(
        ownerType: OwnerType,
        quickBlockEndsAtLabel: String?,
    ): InterruptionContent =
        when (ownerType) {
            OwnerType.SESSION ->
                InterruptionContent(
                    title = "Your attention is\nprotected.",
                    message = "You chose to give this time to your work.",
                    actionLabel = "BACK TO DEEP WORK",
                    opensDeepWork = true,
                )

            OwnerType.QUICK_BLOCK ->
                InterruptionContent(
                    title = "Quick Block\nis on.",
                    message = "You chose to block this app until ${quickBlockEndsAtLabel.orEmpty()}.",
                    actionLabel = "BACK TO HOME",
                    opensDeepWork = false,
                )
        }
}
