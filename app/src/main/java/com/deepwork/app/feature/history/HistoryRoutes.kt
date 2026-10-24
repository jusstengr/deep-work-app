package com.deepwork.app.feature.history

import android.net.Uri

object HistoryRoutes {
    const val SESSION_ID_ARGUMENT = "sessionId"
    const val SESSION_DETAIL = "history/session/{$SESSION_ID_ARGUMENT}"

    fun sessionDetail(sessionId: String): String = "history/session/${Uri.encode(sessionId)}"
}
