package com.deepwork.app.platform.accessibility

import android.content.ActivityNotFoundException
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionOwner
import com.deepwork.app.feature.interruption.InterruptionActivity
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InterruptionActivityLauncher
    @Inject
    constructor(
        private val clock: Clock,
        private val presentationTracker: InterruptionPresentationTracker,
    ) {
        fun launch(
            source: Context,
            owner: ProtectionOwner,
            ownerWindow: EnforcementOwnerWindow,
        ) {
            val presentationId = UUID.randomUUID().toString()
            val interruptionIntent =
                InterruptionActivity.createIntent(
                    context = source,
                    ownerType = owner.type,
                    ownerId = owner.id,
                    quickBlockEndsAtLabel = quickBlockEndsAtLabel(owner, ownerWindow),
                    presentationId = presentationId,
                )
            presentationTracker.prepare(presentationId)

            mainHandler.postDelayed(
                {
                    startActivity(source, interruptionIntent)
                    mainHandler.postDelayed(
                        {
                            if (!presentationTracker.wasVisible(presentationId)) {
                                startActivity(source, interruptionIntent)
                            }
                            mainHandler.postDelayed(
                                { presentationTracker.forget(presentationId) },
                                PRESENTATION_RETRY_DELAY_MS,
                            )
                        },
                        PRESENTATION_RETRY_DELAY_MS,
                    )
                },
                HOME_SETTLE_DELAY_MS,
            )
        }

        private fun startActivity(
            source: Context,
            interruptionIntent: android.content.Intent,
        ) {
            try {
                source.startActivity(interruptionIntent)
            } catch (_: ActivityNotFoundException) {
                // The Home redirect is already complete; no further enforcement action is needed here.
            } catch (_: SecurityException) {
                // Android can deny a background activity start on some device builds.
            }
        }

        private fun quickBlockEndsAtLabel(
            owner: ProtectionOwner,
            ownerWindow: EnforcementOwnerWindow,
        ): String? =
            if (owner.type == OwnerType.QUICK_BLOCK) {
                DateTimeFormatter
                    .ofPattern("HH:mm", Locale.getDefault())
                    .format(Instant.ofEpochMilli(ownerWindow.endsAtEpochMs).atZone(clock.zoneId()))
            } else {
                null
            }

        private companion object {
            const val HOME_SETTLE_DELAY_MS = 400L
            const val PRESENTATION_RETRY_DELAY_MS = 800L

            val mainHandler = Handler(Looper.getMainLooper())
        }
    }
