package com.deepwork.app.core.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.deepwork.app.core.ui.theme.Black
import com.deepwork.app.core.ui.theme.Graphite
import com.deepwork.app.core.ui.theme.MutedGray
import com.deepwork.app.core.ui.theme.White
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SlideToConfirm(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val density = LocalDensity.current
    val thumbWidth = 72.dp
    val thumbHeight = 48.dp
    val horizontalInset = 4.dp
    val thumbWidthPx = with(density) { thumbWidth.toPx() }
    val horizontalInsetPx = with(density) { horizontalInset.toPx() }
    val thumbOffset = remember { Animatable(0f) }
    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()
    var trackWidthPx by remember { mutableFloatStateOf(0f) }
    val maxOffsetPx = (trackWidthPx - thumbWidthPx - (horizontalInsetPx * 2)).coerceAtLeast(0f)
    val slideProgress =
        if (maxOffsetPx > 0f) {
            (thumbOffset.value / maxOffsetPx).coerceIn(0f, 1f)
        } else {
            0f
        }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(MaterialTheme.shapes.small)
                .background(if (enabled) Graphite else Black)
                .border(
                    width = 1.dp,
                    color = if (enabled) MutedGray else Graphite,
                    shape = MaterialTheme.shapes.small,
                ).onSizeChanged { size -> trackWidthPx = size.width.toFloat() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (enabled) White else MutedGray,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.graphicsLayer { alpha = 1f - (slideProgress * 0.72f) },
        )
        Box(
            modifier =
                Modifier
                    .align(Alignment.CenterStart)
                    .offset {
                        IntOffset(
                            x = (thumbOffset.value + horizontalInsetPx).roundToInt(),
                            y = 0,
                        )
                    }.width(thumbWidth)
                    .height(thumbHeight)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (enabled) White else MutedGray)
                    .pointerInput(enabled, maxOffsetPx) {
                        if (!enabled || maxOffsetPx <= 0f) {
                            return@pointerInput
                        }
                        detectDragGestures(
                            onDrag = { change, dragAmount: Offset ->
                                change.consume()
                                coroutineScope.launch {
                                    thumbOffset.snapTo(
                                        (thumbOffset.value + dragAmount.x).coerceIn(0f, maxOffsetPx),
                                    )
                                }
                            },
                            onDragEnd = {
                                coroutineScope.launch {
                                    if (thumbOffset.value >= maxOffsetPx * CONFIRMATION_THRESHOLD) {
                                        onConfirmed()
                                        thumbOffset.animateTo(
                                            0f,
                                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        )
                                    } else {
                                        thumbOffset.animateTo(
                                            0f,
                                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                coroutineScope.launch {
                                    thumbOffset.animateTo(
                                        0f,
                                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    )
                                }
                            },
                        )
                    },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = Black,
            )
        }
    }
}

private const val CONFIRMATION_THRESHOLD = 0.9f
