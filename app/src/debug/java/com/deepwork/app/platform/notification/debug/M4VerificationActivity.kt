package com.deepwork.app.platform.notification.debug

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
import com.deepwork.app.domain.repository.DndPolicyAccessNavigator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class M4VerificationActivity : ComponentActivity() {
    @Inject
    lateinit var m4VerificationController: M4VerificationController

    @Inject
    lateinit var dndPolicyAccessNavigator: DndPolicyAccessNavigator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DeepWorkTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val report by m4VerificationController.report.collectAsState(initialReport())
                    val coroutineScope = rememberCoroutineScope()
                    var status by rememberSaveable { mutableStateOf("") }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(text = "M4 DND verification", style = MaterialTheme.typography.headlineSmall)
                        Button(
                            onClick = { dndPolicyAccessNavigator.openDndPolicyAccessSettings() },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Open Do Not Disturb access")
                        }
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    status = m4VerificationController.start()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Start priority DND")
                        }
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    status = m4VerificationController.restore()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Restore saved DND")
                        }
                        Button(
                            onClick = { m4VerificationController.refresh() },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Refresh status")
                        }
                        Text(text = status, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "DND access granted: ${report.policyAccessGranted}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Current DND filter: ${report.currentInterruptionFilter}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Saved prior filter: ${report.storedPriorInterruptionFilter ?: "None"}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text =
                                "Controller health: ${report.healthSnapshot.health} " +
                                    "(${report.healthSnapshot.reason})",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "User-change safeguards logged: ${report.userChangeLogCount}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        m4VerificationController.refresh()
    }

    private fun initialReport() =
        M4VerificationReport(
            policyAccessGranted = false,
            currentInterruptionFilter = "Unknown",
            storedPriorInterruptionFilter = null,
            healthSnapshot =
                com.deepwork.app.domain.model.HealthSnapshot(
                    mechanism = com.deepwork.app.domain.model.Mechanism.NOTIFICATION,
                    health = com.deepwork.app.domain.model.ProtectionHealth.UNAVAILABLE,
                    reason = com.deepwork.app.domain.model.HealthReason.DND_ACCESS_MISSING,
                ),
            userChangeLogCount = 0,
        )
}
