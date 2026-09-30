package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.BlockAttemptEntity
import com.deepwork.app.domain.model.BlockAttempt

fun BlockAttemptEntity.toDomain(): BlockAttempt =
    BlockAttempt(
        id = id,
        ownerId = ownerId,
        ownerType = ownerType,
        packageName = packageName,
        timestampEpochMs = timestampEpochMs,
        redirectSucceeded = redirectSucceeded,
    )

fun BlockAttempt.toEntity(): BlockAttemptEntity =
    BlockAttemptEntity(
        id = id,
        ownerId = ownerId,
        ownerType = ownerType,
        packageName = packageName,
        timestampEpochMs = timestampEpochMs,
        redirectSucceeded = redirectSucceeded,
    )
