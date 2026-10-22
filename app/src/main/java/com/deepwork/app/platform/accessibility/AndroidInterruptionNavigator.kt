package com.deepwork.app.platform.accessibility

import android.content.Context
import android.content.Intent
import com.deepwork.app.MainActivity
import com.deepwork.app.domain.repository.InterruptionNavigator
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidInterruptionNavigator
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : InterruptionNavigator {
        override fun openDeepWork(sessionId: String) {
            context.startActivity(
                Intent(context, MainActivity::class.java)
                    .putExtra(MainActivity.EXTRA_ACTIVE_SESSION_ID, sessionId)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            )
        }

        override fun openHome() {
            context.startActivity(
                Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_HOME)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
