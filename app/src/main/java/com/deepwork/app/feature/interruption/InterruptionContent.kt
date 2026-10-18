package com.deepwork.app.feature.interruption

data class InterruptionContent(
    val title: String,
    val message: String,
    val actionLabel: String,
    val opensDeepWork: Boolean,
)
