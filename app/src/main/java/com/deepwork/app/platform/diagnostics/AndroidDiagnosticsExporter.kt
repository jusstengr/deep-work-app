package com.deepwork.app.platform.diagnostics

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.deepwork.app.BuildConfig
import com.deepwork.app.core.time.Clock
import com.deepwork.app.domain.model.DiagnosticEvent
import com.deepwork.app.domain.repository.DiagnosticEventRepository
import com.deepwork.app.domain.repository.DiagnosticsExporter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidDiagnosticsExporter
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val clock: Clock,
        private val diagnosticEventRepository: DiagnosticEventRepository,
    ) : DiagnosticsExporter {
        override suspend fun exportAndShare() {
            val events = diagnosticEventRepository.observeEvents().first()
            val exportFile = writeExport(events)
            val uri =
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.diagnostics",
                    exportFile,
                )
            val shareIntent =
                Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_STREAM, uri)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(
                Intent
                    .createChooser(shareIntent, "Export Deep Work diagnostics")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }

        private suspend fun writeExport(events: List<DiagnosticEvent>): File =
            withContext(kotlinx.coroutines.Dispatchers.IO) {
                val file = File(context.cacheDir, EXPORT_FILE_NAME)
                file.writeText(
                    buildString {
                        appendLine("Deep Work diagnostics")
                        appendLine("Generated: ${clock.currentTimeMillis().asIsoTimestamp()}")
                        appendLine("App version: ${BuildConfig.VERSION_NAME}")
                        appendLine("Manufacturer: ${android.os.Build.MANUFACTURER}")
                        appendLine("Model: ${android.os.Build.MODEL}")
                        appendLine(
                            "Android: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})",
                        )
                        appendLine()
                        appendLine("timestamp,event,detail")
                        events.forEach { event ->
                            append(event.timestampEpochMs.asIsoTimestamp())
                            append(',')
                            append(event.eventType.csvValue())
                            append(',')
                            appendLine(event.detail.orEmpty().csvValue())
                        }
                    },
                )
                file
            }

        private fun Long.asIsoTimestamp(): String =
            Instant
                .ofEpochMilli(this)
                .atOffset(ZoneOffset.UTC)
                .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

        private fun String.csvValue(): String =
            buildString {
                append('"')
                append(this@csvValue.replace("\"", "\"\""))
                append('"')
            }

        private companion object {
            const val EXPORT_FILE_NAME = "deep-work-diagnostics.csv"
        }
    }
