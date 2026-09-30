package com.deepwork.app.platform.accessibility.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class M3VerificationActivity : ComponentActivity() {
    @Inject
    lateinit var m3VerificationController: M3VerificationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialPackage = intent.getStringExtra(EXTRA_TARGET_PACKAGE).orEmpty()

        setContent {
            DeepWorkTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val report by m3VerificationController.report.collectAsState(M3VerificationReport())
                    val coroutineScope = rememberCoroutineScope()
                    var targetPackage by rememberSaveable { mutableStateOf(initialPackage) }
                    var status by rememberSaveable { mutableStateOf("") }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(text = "M3 accessibility verification", style = MaterialTheme.typography.headlineSmall)
                        OutlinedTextField(
                            value = targetPackage,
                            onValueChange = { targetPackage = it },
                            label = { Text("Target package") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    status = m3VerificationController.start(targetPackage)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Start 15-minute verification")
                        }
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    status = m3VerificationController.stop()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Clear verification")
                        }
                        Text(text = status, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Configured package: ${report.targetPackage ?: "None"}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Recorded redirects: ${report.attemptCount}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text =
                                "Latest redirect succeeded: " +
                                    (report.latestRedirectSucceeded?.toString() ?: "No attempt yet"),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text =
                                "Latest health: " +
                                    (
                                        report.latestHealthEvent?.let { event ->
                                            "${event.health} (${event.reason})"
                                        } ?: "No event yet"
                                    ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val EXTRA_TARGET_PACKAGE = "target_package"
    }
}
