package com.deepwork.app.domain.model

data class DiagnosticEvent(
    val id: Long = 0,
    val timestampEpochMs: Long,
    val eventType: String,
    val detail: String?,
)
