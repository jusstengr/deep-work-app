package com.deepwork.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.components.DeepWorkScreenHeader
import com.deepwork.app.core.ui.components.deepWorkScreenContentPadding
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.NearBlack
import com.deepwork.app.domain.model.ProtectionHealth

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenPersonal: () -> Unit,
    onOpenFocusDefaults: () -> Unit,
    onOpenProtection: () -> Unit,
    onManageApps: () -> Unit,
    onOpenDataAndPrivacy: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()
    val name = uiState.settings.userName?.takeIf(String::isNotBlank) ?: "Your profile"
    val protectionSummary =
        when {
            uiState.appBlockingHealth?.health != ProtectionHealth.ACTIVE ->
                "App blocking needs attention"

            uiState.settings.notificationProtectionDefault && !uiState.dndAccessGranted ->
                "Do Not Disturb needs access"

            uiState.settings.notificationProtectionDefault ->
                "App blocking and Do Not Disturb are ready"

            else -> "App blocking is ready"
        }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    modifier =
                        Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Graphite)
                            .padding(14.dp),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
                Column(modifier = Modifier.padding(start = DeepWorkSpacing.Medium)) {
                    Text(text = name, style = MaterialTheme.typography.titleLarge)
                }
            }

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XXLarge))
            Text(
                text = "SETTINGS",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            ProfileSettingsRow(
                icon = Icons.Outlined.Person,
                title = "Personal",
                subtitle = "Name and appearance",
                onClick = onOpenPersonal,
            )
            ProfileSettingsRow(
                icon = Icons.Outlined.Tune,
                title = "Focus defaults",
                subtitle = "Deep Work, Quick Block, and Do Not Disturb",
                onClick = onOpenFocusDefaults,
            )
            ProfileSettingsRow(
                icon = Icons.Outlined.Security,
                title = "Protection",
                subtitle = protectionSummary,
                onClick = onOpenProtection,
            )
            ProfileSettingsRow(
                icon = Icons.Outlined.Apps,
                title = "Blocked apps",
                subtitle = "Manage the apps available for blocking",
                onClick = onManageApps,
            )

            Spacer(modifier = Modifier.height(DeepWorkSpacing.XLarge))
            Text(
                text = "DATA & PRIVACY",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Small))
            ProfileSettingsRow(
                icon = Icons.Outlined.Storage,
                title = "Data & privacy",
                subtitle = "Export, delete, privacy policy, and terms",
                onClick = onOpenDataAndPrivacy,
            )
        }
    }
}
