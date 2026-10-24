package com.deepwork.app.feature.block

import android.net.Uri

object BlockRoutes {
    const val QUICK_BLOCK_ID_ARGUMENT = "quickBlockId"
    const val QUICK_BLOCK_DETAIL = "block/quick-block/{$QUICK_BLOCK_ID_ARGUMENT}"
    const val MANAGE_APPS = "block/manage-apps"

    fun quickBlockDetail(quickBlockId: String): String = "block/quick-block/${Uri.encode(quickBlockId)}"
}
