package com.deepwork.app.feature.block

data class ActiveQuickBlockUiModel(
    val id: String,
    val appCount: Int,
    val remainingTime: String,
    val endsAtLabel: String,
    val endsAtEpochMs: Long,
)
