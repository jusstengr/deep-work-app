package com.deepwork.app.domain.model

data class BlockAttempt(
    val id: Long = 0,
    val ownerId: String,
    val ownerType: OwnerType,
    val packageName: String,
    val timestampEpochMs: Long,
    val redirectSucceeded: Boolean,
)
