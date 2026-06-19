package com.example.digifinex.presentation.volumechart

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val TealColor = Color(0xFF26A69A)
private val DarkRedColor = Color(0xFF7B2D2D)

private const val BAR_WIDTH_DP = 24
private const val BAR_SPACING_DP = 6
private const val CHART_HEIGHT_DP = 200
private const val LABEL_HEIGHT_DP = 24
private const val CORNER_RADIUS_DP = 4
private const val MIN_BAR_HEIGHT_DP = 2

@Composable
fun VolumeBarChart(
    volumes: List<Int>,
    animationTrigger: Int,
    modifier: Modifier = Modifier
) {
    if (volumes.isEmpty()) return

    val density = LocalDensity.current
    val barWidthPx = with(density) { BAR_WIDTH_DP.dp.toPx() }
    val barSpacingPx = with(density) { BAR_SPACING_DP.dp.toPx() }
    val chartHeightPx = with(density) { CHART_HEIGHT_DP.dp.toPx() }
    val cornerRadiusPx = with(density) { CORNER_RADIUS_DP.dp.toPx() }
    val minBarHeightPx = with(density) { MIN_BAR_HEIGHT_DP.dp.toPx() }
    val labelTextSizePx = with(density) { 12.sp.toPx() }
    val labelHeightPx = with(density) { LABEL_HEIGHT_DP.dp.toPx() }

    val animatables = remember(volumes.size) {
        List(volumes.size) { Animatable(0f) }
    }

    // booleanArrayOf avoids State semantics — writes here must not trigger recomposition.
    val isFirstEffect = remember { booleanArrayOf(true) }

    LaunchedEffect(animationTrigger) {
        val maxVol = volumes.maxOrNull()?.toFloat()?.takeIf { it > 0f } ?: 1f
        val targets = volumes.map { vol ->
            maxOf((vol / maxVol) * chartHeightPx, minBarHeightPx)
        }
        val durationMs = when {
            animationTrigger == 0 -> 600
            isFirstEffect[0] -> 0
            else -> 400
        }
        isFirstEffect[0] = false

        animatables.forEachIndexed { index, animatable ->
            launch {
                animatable.animateTo(
                    targetValue = targets.getOrElse(index) { 0f },
                    animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val textPaint = remember(labelTextSizePx) {
        Paint().apply {
            color = android.graphics.Color.parseColor("#B0BEC5")
            textSize = labelTextSizePx
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
    }

    // Single Path instance reused across frames to avoid per-frame allocation in the draw loop.
    val barPath = remember { Path() }

    val average = remember(volumes) { volumes.average().toFloat() }

    val totalWidthDp = ((BAR_WIDTH_DP + BAR_SPACING_DP) * volumes.size - BAR_SPACING_DP).dp
    val totalHeightDp = (CHART_HEIGHT_DP + LABEL_HEIGHT_DP).dp

    Box(modifier = modifier.horizontalScroll(rememberScrollState())) {
        Canvas(
            modifier = Modifier
                .width(totalWidthDp)
                .height(totalHeightDp)
        ) {
            val nativeCanvas = drawContext.canvas.nativeCanvas
            val labelBaselineY = chartHeightPx + labelTextSizePx + (labelHeightPx - labelTextSizePx) / 2f

            volumes.forEachIndexed { index, volume ->
                val barColor = if (volume >= average) TealColor else DarkRedColor
                val barHeight = animatables[index].value
                val x = index * (barWidthPx + barSpacingPx)

                drawRoundedTopBar(
                    path = barPath,
                    topLeft = Offset(x, chartHeightPx - barHeight),
                    size = Size(barWidthPx, barHeight),
                    cornerRadius = cornerRadiusPx,
                    color = barColor
                )

                nativeCanvas.drawText(
                    volume.toString(),
                    x + barWidthPx / 2f,
                    labelBaselineY,
                    textPaint
                )
            }
        }
    }
}

private fun DrawScope.drawRoundedTopBar(
    path: Path,
    topLeft: Offset,
    size: Size,
    cornerRadius: Float,
    color: Color
) {
    if (size.height <= 0f) return
    val r = minOf(cornerRadius, size.height / 2f, size.width / 2f)
    path.reset()
    path.moveTo(topLeft.x, topLeft.y + r)
    path.quadraticTo(topLeft.x, topLeft.y, topLeft.x + r, topLeft.y)
    path.lineTo(topLeft.x + size.width - r, topLeft.y)
    path.quadraticTo(topLeft.x + size.width, topLeft.y, topLeft.x + size.width, topLeft.y + r)
    path.lineTo(topLeft.x + size.width, topLeft.y + size.height)
    path.lineTo(topLeft.x, topLeft.y + size.height)
    path.close()
    drawPath(path, color)
}
