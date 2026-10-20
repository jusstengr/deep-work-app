package com.deepwork.app.feature.quitfriction

import com.deepwork.app.core.ui.components.ProtectionIndicatorTone
import com.deepwork.app.domain.model.SessionProtectionState

data class QuitFrictionHeaderProtectionStatus(
    val label: String,
    val indicatorTone: ProtectionIndicatorTone,
) {
    companion object {
        fun from(state: SessionProtectionState): QuitFrictionHeaderProtectionStatus =
            when (state) {
                SessionProtectionState.ACTIVE ->
                    QuitFrictionHeaderProtectionStatus(
                        label = "PROTECTED",
                        indicatorTone = ProtectionIndicatorTone.PROTECTED,
                    )

                SessionProtectionState.LIMITED ->
                    QuitFrictionHeaderProtectionStatus(
                        label = "PARTIALLY PROTECTED",
                        indicatorTone = ProtectionIndicatorTone.PARTIALLY_PROTECTED,
                    )

                SessionProtectionState.UNAVAILABLE,
                SessionProtectionState.NONE_SELECTED,
                ->
                    QuitFrictionHeaderProtectionStatus(
                        label = "UNPROTECTED",
                        indicatorTone = ProtectionIndicatorTone.UNPROTECTED,
                    )
            }
    }
}
