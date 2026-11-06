package com.deepwork.app.feature.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.NearBlack

@Composable
fun ProfileLegalDocumentScreen(
    title: String,
    body: String,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = NearBlack,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .deepWorkScreenContentPadding(),
        ) {
            DeepWorkScreenHeader(featureName = "PROFILE")
            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            Text(
                text = body,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}
