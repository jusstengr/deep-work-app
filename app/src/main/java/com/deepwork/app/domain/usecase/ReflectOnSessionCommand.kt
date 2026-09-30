package com.deepwork.app.domain.usecase

import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome

data class ReflectOnSessionCommand(
    val sessionId: String,
    val goalOutcome: GoalOutcome,
    val distractionBucket: DistractionBucket,
    val distractionCategories: Set<String>,
)
