package com.deepwork.app.domain.protection

data class ProtectionInterval(
    val startMs: Long,
    val endMs: Long,
) {
    init {
        require(endMs >= startMs) { "Protection interval end must not be before its start." }
    }

    val durationMs: Long
        get() = endMs - startMs
}
