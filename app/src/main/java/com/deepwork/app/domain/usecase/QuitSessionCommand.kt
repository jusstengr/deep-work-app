package com.deepwork.app.domain.usecase

data class QuitSessionCommand(
    val sessionId: String,
    val quitReason: String,
    val currentBootId: Int?,
)
