package com.deepwork.app.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.Charcoal
import com.deepwork.app.core.ui.theme.DeepWorkSpacing
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.SoftWhite
import com.deepwork.app.core.ui.theme.White
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DurationPickerBottomSheet(
    initialDurationMinutes: Int,
    onDismiss: () -> Unit,
    onDurationSelected: (Int) -> Unit,
    title: String = "Custom duration",
) {
    var selectedMinutes by rememberSaveable(initialDurationMinutes) {
        mutableIntStateOf(initialDurationMinutes.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Charcoal,
        contentColor = White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = DeepWorkSpacing.Large,
                        end = DeepWorkSpacing.Large,
                        bottom = DeepWorkSpacing.Large,
                    ),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            Text(
                text = formatDurationMinutes(selectedMinutes),
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = "Duration",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
            )
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Medium))
            DurationSlider(
                selectedMinutes = selectedMinutes,
                onDurationChanged = { selectedMinutes = it },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatDurationMinutes(MIN_DURATION_MINUTES),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = formatDurationMinutes(MAX_DURATION_MINUTES),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Spacer(modifier = Modifier.height(DeepWorkSpacing.Large))
            DeepWorkPrimaryButton(
                text = "Use ${formatDurationMinutes(selectedMinutes)}",
                onClick = { onDurationSelected(selectedMinutes) },
            )
        }
    }
}

@Composable
private fun DurationSlider(
    selectedMinutes: Int,
    onDurationChanged: (Int) -> Unit,
) {
    val selectedFraction =
        (selectedMinutes - MIN_DURATION_MINUTES).toFloat() /
            (MAX_DURATION_MINUTES - MIN_DURATION_MINUTES)

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(DURATION_SLIDER_HEIGHT),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sideInset = DURATION_TRACK_SIDE_INSET.toPx()
            val trackStart = sideInset
            val trackEnd = size.width - sideInset
            val trackLength = trackEnd - trackStart
            val trackY = size.height / 2
            val selectedX = trackStart + trackLength * selectedFraction

            drawLine(
                color = Graphite,
                start = Offset(trackStart, trackY),
                end = Offset(trackEnd, trackY),
                strokeWidth = DURATION_TRACK_WIDTH.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = White,
                start = Offset(trackStart, trackY),
                end = Offset(selectedX, trackY),
                strokeWidth = DURATION_TRACK_WIDTH.toPx(),
                cap = StrokeCap.Round,
            )
            repeat(DURATION_SLIDER_TICK_COUNT - 1) { index ->
                val tickFraction = (index + 1).toFloat() / DURATION_SLIDER_TICK_COUNT
                if (tickFraction > selectedFraction + MIN_TICK_DISTANCE_FROM_THUMB) {
                    drawCircle(
                        color = SoftWhite.copy(alpha = INACTIVE_TICK_ALPHA),
                        radius = DURATION_TICK_RADIUS.toPx(),
                        center = Offset(trackStart + trackLength * tickFraction, trackY),
                    )
                }
            }
            drawCircle(
                color = White,
                radius = DURATION_THUMB_RADIUS.toPx(),
                center = Offset(selectedX, trackY),
            )
        }
        Slider(
            value = selectedMinutes.toFloat(),
            onValueChange = { value -> onDurationChanged(value.roundToDurationStep()) },
            modifier = Modifier.fillMaxSize(),
            valueRange = MIN_DURATION_MINUTES.toFloat()..MAX_DURATION_MINUTES.toFloat(),
            colors =
                SliderDefaults.colors(
                    thumbColor = Color.Transparent,
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                ),
        )
    }
}

private const val MIN_DURATION_MINUTES = 5
private const val MAX_DURATION_MINUTES = 24 * 60
private const val DURATION_STEP_MINUTES = 5
private const val DURATION_SLIDER_TICK_COUNT = 6
private const val MIN_TICK_DISTANCE_FROM_THUMB = 0.04f
private const val INACTIVE_TICK_ALPHA = 0.7f
private val DURATION_SLIDER_HEIGHT = 56.dp
private val DURATION_TRACK_SIDE_INSET = 12.dp
private val DURATION_TRACK_WIDTH = 4.dp
private val DURATION_TICK_RADIUS = 3.dp
private val DURATION_THUMB_RADIUS = 10.dp

private fun Float.roundToDurationStep(): Int {
    val nearestStep =
        ((roundToInt() - MIN_DURATION_MINUTES).toFloat() / DURATION_STEP_MINUTES)
            .roundToInt() * DURATION_STEP_MINUTES + MIN_DURATION_MINUTES
    return nearestStep.coerceIn(MIN_DURATION_MINUTES, MAX_DURATION_MINUTES)
}
