package com.deepwork.app.feature.interruption

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.deepwork.app.core.ui.theme.DeepWorkTheme
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.repository.InterruptionNavigator
import com.deepwork.app.domain.repository.InterruptionPresentationReporter
import com.deepwork.app.feature.interruption.ui.InterruptionScreen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class InterruptionActivity : ComponentActivity() {
    @Inject
    lateinit var interruptionNavigator: InterruptionNavigator

    @Inject
    lateinit var interruptionPresentationReporter: InterruptionPresentationReporter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val ownerType =
            ownerTypeFromIntent() ?: run {
                finish()
                return
            }
        val content =
            InterruptionContentFactory().create(
                ownerType = ownerType,
                quickBlockEndsAtLabel = intent.getStringExtra(EXTRA_QUICK_BLOCK_ENDS_AT_LABEL),
            )

        setContent {
            DeepWorkTheme {
                InterruptionScreen(
                    content = content,
                    onAction = {
                        if (content.opensDeepWork) {
                            intent
                                .getStringExtra(EXTRA_OWNER_ID)
                                ?.let(interruptionNavigator::openDeepWork)
                        } else {
                            interruptionNavigator.openHome()
                        }
                        finish()
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        intent.getStringExtra(EXTRA_PRESENTATION_ID)?.let(interruptionPresentationReporter::reportVisible)
    }

    private fun ownerTypeFromIntent(): OwnerType? =
        intent
            .getStringExtra(EXTRA_OWNER_TYPE)
            ?.let { value -> runCatching { OwnerType.valueOf(value) }.getOrNull() }

    companion object {
        private const val EXTRA_OWNER_TYPE = "owner_type"
        private const val EXTRA_OWNER_ID = "owner_id"
        private const val EXTRA_QUICK_BLOCK_ENDS_AT_LABEL = "quick_block_ends_at_label"
        private const val EXTRA_PRESENTATION_ID = "presentation_id"

        fun createIntent(
            context: Context,
            ownerType: OwnerType,
            ownerId: String,
            quickBlockEndsAtLabel: String?,
            presentationId: String,
        ): Intent =
            Intent(context, InterruptionActivity::class.java)
                .putExtra(EXTRA_OWNER_TYPE, ownerType.name)
                .putExtra(EXTRA_OWNER_ID, ownerId)
                .putExtra(EXTRA_QUICK_BLOCK_ENDS_AT_LABEL, quickBlockEndsAtLabel)
                .putExtra(EXTRA_PRESENTATION_ID, presentationId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
