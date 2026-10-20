package com.deepwork.app.feature.quitfriction.debug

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.DeepWorkTheme
import com.deepwork.app.feature.quitfriction.QuitFrictionRoute
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class M9QuitFrictionVerificationActivity : ComponentActivity() {
    @Inject
    lateinit var verificationController: M9QuitFrictionVerificationController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DeepWorkTheme {
                var preparation by remember { mutableStateOf<M9QuitFrictionPreparation?>(null) }
                var sessionQuit by mutableStateOf(false)

                LaunchedEffect(Unit) {
                    preparation = verificationController.prepareValidationSession()
                }

                when (val result = preparation) {
                    null -> VerificationStatusScreen("Preparing a validation session...")
                    M9QuitFrictionPreparation.ExistingLiveSession ->
                        VerificationStatusScreen("Finish the current Deep Work session before starting M9 validation.")

                    is M9QuitFrictionPreparation.Ready ->
                        if (sessionQuit) {
                            VerificationStatusScreen("Session quit recorded. Reflection will be added in M10.")
                        } else {
                            QuitFrictionRoute(
                                sessionId = result.sessionId,
                                onReturnToSession = ::finish,
                                onSessionQuit = { sessionQuit = true },
                            )
                        }
                }
            }
        }
    }

    @androidx.compose.runtime.Composable
    private fun VerificationStatusScreen(message: String) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = message, style = MaterialTheme.typography.bodyLarge)
                Button(
                    onClick = ::finish,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("DONE")
                }
            }
        }
    }
}
