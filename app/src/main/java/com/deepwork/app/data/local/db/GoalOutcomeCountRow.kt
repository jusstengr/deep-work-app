package com.deepwork.app.data.local.db

import com.deepwork.app.domain.model.GoalOutcome

data class GoalOutcomeCountRow(
    val goalOutcome: GoalOutcome?,
    val count: Long,
)
