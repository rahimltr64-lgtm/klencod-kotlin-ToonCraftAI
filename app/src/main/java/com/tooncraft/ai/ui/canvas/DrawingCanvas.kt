package com.tooncraft.ai.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.tooncraft.ai.engine.BrushSettings
import com.tooncraft.ai.engine.Frame
import com.tooncraft.ai.engine.Stroke as AppStroke
import com.tooncraft.ai.engine.StrokePoint
import com.tooncraft.ai.engine.ToolType

@Composable
fun DrawingCanvas(
    frame: Frame?,
    previousFrames: List<Frame>,
    onionSkinEnabled: Boolean,
    brushSettings: BrushSettings,
    onStrokeFinished: (AppStroke) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPoints = remember { mutableStateListOf<StrokePoint>() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .pointerInput(brushSettings) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPoints.clear()
                        currentPoints.add(StrokePoint(offset.x, offset.y))
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentPoints.add(StrokePoint(change.position.x, change.position.y))
                    },
                    onDragEnd = {
                        if (currentPoints.size >= 2) {
                            val stroke = AppStroke(
                                points = currentPoints.toList(),
                                color = if (brushSettings.tool == ToolType.ERASER) Color.White else brushSettings.color,
                                width = brushSettings.size,
                                tool = brushSettings.tool
                            )
                            onStrokeFinished(stroke)
                        }
                        currentPoints.clear()
                    }
                )
            }
    ) {
        // Onion skin (previous frames)
        if (onionSkinEnabled) {
            previousFrames.forEachIndexed { i, prev ->
                val alpha = 0.15f + (i * 0.08f)
                drawFrameStrokes(prev, Color.Blue.copy(alpha = alpha.coerceAtMost(0.4f)))
            }
        }

        // Current frame
        frame?.let { drawFrameStrokes(it, null) }

        // Live stroke being drawn
        if (currentPoints.size >= 2) {
            val path = Path()
            path.moveTo(currentPoints[0].x, currentPoints[0].y)
            for (i in 1 until currentPoints.size) {
                path.lineTo(currentPoints[i].x, currentPoints[i].y)
            }
            drawPath(
                path = path,
                color = if (brushSettings.tool == ToolType.ERASER) Color.White else brushSettings.color,
                style = Stroke(
                    width = brushSettings.size,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFrameStrokes(
    frame: Frame,
    forceColor: Color?
) {
    frame.layers
        .filter { it.isVisible }
        .forEach { layer ->
            layer.strokes.forEach { stroke ->
                if (stroke.points.size < 2) return@forEach
                val path = Path()
                path.moveTo(stroke.points[0].x, stroke.points[0].y)
                for (i in 1 until stroke.points.size) {
                    path.lineTo(stroke.points[i].x, stroke.points[i].y)
                }
                drawPath(
                    path = path,
                    color = (forceColor ?: stroke.color).copy(alpha = layer.opacity),
                    style = Stroke(
                        width = stroke.width,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
}
