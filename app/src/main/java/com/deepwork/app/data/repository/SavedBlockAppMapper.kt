package com.deepwork.app.data.repository

import com.deepwork.app.data.local.db.SavedBlockAppEntity
import com.deepwork.app.domain.model.SavedBlockApp

fun SavedBlockAppEntity.toDomain(): SavedBlockApp =
    SavedBlockApp(
        packageName = packageName,
        addedAt = addedAt,
    )

fun SavedBlockApp.toEntity(): SavedBlockAppEntity =
    SavedBlockAppEntity(
        packageName = packageName,
        addedAt = addedAt,
    )
