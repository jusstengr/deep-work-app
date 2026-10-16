package com.deepwork.app.platform.service.debug

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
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
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.HealthSnapshot
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.ProtectionHealth
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class M5VerificationActivity : ComponentActivity() {
    @Inject
    lateinit var m5VerificationController: M5VerificationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DeepWorkTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val report by m5VerificationController.report.collectAsState(initialReport())
                    val coroutineScope = rememberCoroutineScope()
                    var targetPackage by rememberSaveable { mutableStateOf("com.whatsapp") }
                    var status by rememberSaveable { mutableStateOf("") }
                    val notificationPermissionLauncher =
                        rememberLauncherForActivityResult(
                            ActivityResultContracts.RequestPermission(),
                        ) { granted ->
                            status =
                                if (granted) {
                                    "Protection notifications allowed."
                                } else {
                                    "Protection notifications were not allowed."
                                }
                        }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(text = "M5 lifecycle verification", style = MaterialTheme.typography.headlineSmall)
                        OutlinedTextField(
                            value = targetPackage,
                            onValueChange = { value -> targetPackage = value },
                            label = { Text("Target package") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            Button(
                                onClick = {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Allow protection notifications")
                            }
                        }
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    status = m5VerificationController.startSession(targetPackage)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Start 15-minute session")
                        }
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    status = m5VerificationController.startQuickBlock(targetPackage)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Start 2-minute Quick Block")
                        }
                        Button(
                            onClick = {
                                m5VerificationController.reconcile()
                                status = "Lifecycle reconciliation requested."
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Reconcile now")
                        }
                        Text(text = status, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Foreground service running: ${report.serviceRunning}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Verification session: ${report.sessionStatus ?: "None"}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "Verification Quick Block active: ${report.quickBlockActive}",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text =
                                "Blocking health: ${report.blockingHealth.health} " +
                                    "(${report.blockingHealth.reason})",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text =
                                "Notification health: ${report.notificationHealth.health} " +
                                    "(${report.notificationHealth.reason})",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        m5VerificationController.reconcile()
    }

    private fun initialReport() =
        M5VerificationReport(
            serviceRunning = false,
            sessionStatus = null,
            quickBlockActive = false,
            blockingHealth = unavailableBlockingHealth(),
            notificationHealth = unavailableNotificationHealth(),
        )

    private fun unavailableBlockingHealth() =
        HealthSnapshot(
            mechanism = Mechanism.APP_BLOCKING,
            health = ProtectionHealth.UNAVAILABLE,
            reason = HealthReason.ACCESSIBILITY_NOT_CONNECTED,
        )

    private fun unavailableNotificationHealth() =
        HealthSnapshot(
            mechanism = Mechanism.NOTIFICATION,
            health = ProtectionHealth.UNAVAILABLE,
            reason = HealthReason.DND_ACCESS_MISSING,
        )
}
