package com.deepwork.app.domain.model

data class OemGuidance(
    val deviceLabel: String,
    val summary: String,
    val steps: List<String>,
    val isGenericFallback: Boolean,
)
