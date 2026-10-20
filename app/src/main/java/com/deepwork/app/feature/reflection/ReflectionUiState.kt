package com.deepwork.app.feature.reflection

import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome

data class ReflectionUiState(
    val isLoading: Boolean = true,
    val isReflectionAvailable: Boolean = false,
    val isRePrompt: Boolean = false,
    val goal: String = "",
    val goalOutcome: GoalOutcome? = null,
    val distractionBucket: DistractionBucket? = null,
    val distractionCategories: Set<String> = emptySet(),
    val otherDistraction: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
) {
    val canSubmit: Boolean
        get() =
            isReflectionAvailable &&
                goalOutcome != null &&
                distractionBucket != null &&
                !isSaving
}
