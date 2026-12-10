package com.tooncraft.ai.engine

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * محرك يولّد موشن بسيط فريم-باي-فريم من وصف نصي.
 * ينشئ strokes هندسية (دوائر، خطوط، أشكال) على سلسلة فريمات.
 */
object MotionEngine {

    fun generateMotion(
        project: Project,
        motionType: String,
        frameCount: Int,
        objectType: String,
        colorName: String,
        description: String
    ): List<Frame> {
        val count = frameCount.coerceIn(4, 48)
        val color = parseColor(colorName)
        val w = project.canvasWidth.toFloat()
        val h = project.canvasHeight.toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val size = min(w, h) * 0.08f

        val type = when {
            motionType.contains("bounce", true) || description.contains("ترتد") || description.contains("نط") -> MotionType.BOUNCE
            motionType.contains("left", true) || motionType.contains("right", true) ||
                description.contains("يمين") || description.contains("يسار") || description.contains("تمشي") || description.contains("يمشي") -> MotionType.MOVE_LEFT_RIGHT
            motionType.contains("up", true) || motionType.contains("down", true) ||
                description.contains("أعلى") || description.contains("أسفل") || description.contains("تصعد") -> MotionType.MOVE_UP_DOWN
            motionType.contains("circle", true) || description.contains("دائر") || description.contains("تدور حول") -> MotionType.CIRCLE
            motionType.contains("wave", true) || description.contains("موج") -> MotionType.WAVE
            motionType.contains("grow", true) || motionType.contains("shrink", true) ||
                description.contains("تكبير") || description.contains("تصغير") -> MotionType.GROW_SHRINK
            motionType.contains("fade", true) || description.contains("ظهور") || description.contains("اختفاء") -> MotionType.FADE
            motionType.contains("spin", true) || description.contains("دوران") || description.contains("تلف") -> MotionType.SPIN
            motionType.contains("walk", true) || description.contains("مشي") || description.contains("يمشي") -> MotionType.WALK
            else -> MotionType.BOUNCE
        }

        val isBall = objectType.contains("ball", true) || objectType.contains("كرة") ||
            description.contains("كرة") || description.contains("ball")
        val isStar = objectType.contains("star", true) || description.contains("نجمة")
        val isSquare = objectType.contains("square", true) || objectType.contains("مربع") || description.contains("مربع")

        return List(count) { i ->
            val t = i / (count - 1).toFloat().coerceAtLeast(0.001f)
            val (x, y, scale, alpha, rotation) = computeTransform(type, t, w, h, cx, cy)

            val strokes = mutableStateListOf<Stroke>()
            val drawColor = color.copy(alpha = alpha.coerceIn(0.15f, 1f))
            val s = size * scale

            when {
                isStar -> strokes.addAll(starStrokes(x, y, s, drawColor, rotation))
                isSquare -> strokes.addAll(rectStrokes(x, y, s, drawColor, rotation))
                else -> strokes.addAll(circleStrokes(x, y, s, drawColor)) // default ball
            }

            // ظل بسيط للكرة المرتدة
            if (type == MotionType.BOUNCE && isBall) {
                val shadowY = h * 0.85f
                val shadowScale = 0.3f + 0.7f * (1f - abs(y - shadowY) / (h * 0.5f)).coerceIn(0f, 1f)
                strokes.addAll(
                    ellipseStrokes(x, shadowY, s * shadowScale * 1.2f, s * shadowScale * 0.35f, Color.Black.copy(alpha = 0.2f * alpha))
                )
            }

            Frame(
                index = i,
                layers = mutableStateListOf(
                    Layer(name = "Motion", strokes = strokes)
                ),
                durationMs = (1000 / project.fps.coerceIn(1, 60))
            )
        }
    }

    private data class Transform(val x: Float, val y: Float, val scale: Float, val alpha: Float, val rotation: Float)

    private fun computeTransform(
        type: MotionType,
        t: Float,
        w: Float,
        h: Float,
        cx: Float,
        cy: Float
    ): Transform {
        return when (type) {
            MotionType.BOUNCE -> {
                // قفز مكافئي
                val x = w * 0.15f + t * w * 0.7f
                val bounce = abs(sin(t * PI * 3)).toFloat()
                val y = h * 0.75f - bounce * h * 0.45f
                Transform(x, y, 1f - bounce * 0.15f, 1f, 0f)
            }
            MotionType.MOVE_LEFT_RIGHT -> {
                val x = w * 0.1f + t * w * 0.8f
                Transform(x, cy, 1f, 1f, 0f)
            }
            MotionType.MOVE_UP_DOWN -> {
                val y = h * 0.85f - t * h * 0.7f
                Transform(cx, y, 1f, 1f, 0f)
            }
            MotionType.CIRCLE -> {
                val angle = t * 2 * PI
                val r = min(w, h) * 0.28f
                val x = cx + (cos(angle) * r).toFloat()
                val y = cy + (sin(angle) * r).toFloat()
                Transform(x, y, 1f, 1f, (angle * 180 / PI).toFloat())
            }
            MotionType.WAVE -> {
                val x = w * 0.1f + t * w * 0.8f
                val y = cy + (sin(t * 4 * PI) * h * 0.2).toFloat()
                Transform(x, y, 1f, 1f, 0f)
            }
            MotionType.GROW_SHRINK -> {
                val scale = 0.3f + 0.7f * (0.5f + 0.5f * sin(t * 2 * PI).toFloat())
                Transform(cx, cy, scale, 1f, 0f)
            }
            MotionType.FADE -> {
                val alpha = if (t < 0.5f) t * 2f else (1f - t) * 2f
                Transform(cx, cy, 1f, alpha.coerceIn(0.1f, 1f), 0f)
            }
            MotionType.SPIN -> {
                Transform(cx, cy, 1f, 1f, t * 360f)
            }
            MotionType.WALK -> {
                val x = w * 0.1f + t * w * 0.8f
                val bob = (sin(t * 6 * PI) * h * 0.03).toFloat()
                Transform(x, cy + bob, 1f, 1f, 0f)
            }
            MotionType.CUSTOM -> {
                val x = w * 0.1f + t * w * 0.8f
                Transform(x, cy, 1f, 1f, 0f)
            }
        }
    }

    // ----- Shape helpers -----

    private fun circleStrokes(cx: Float, cy: Float, radius: Float, color: Color): List<Stroke> {
        val points = mutableListOf<StrokePoint>()
        val steps = 36
        for (i in 0..steps) {
            val a = i / steps.toFloat() * 2 * PI
            points.add(StrokePoint(cx + (cos(a) * radius).toFloat(), cy + (sin(a) * radius).toFloat()))
        }
        // تعبئة تقريبية بعدة دوائر أصغر
        val strokes = mutableListOf(
            Stroke(points = points, color = color, width = radius * 0.35f)
        )
        // دائرة داخلية أفتح
        val inner = mutableListOf<StrokePoint>()
        for (i in 0..steps) {
            val a = i / steps.toFloat() * 2 * PI
            val r = radius * 0.55f
            inner.add(StrokePoint(cx + (cos(a) * r).toFloat() - radius * 0.15f, cy + (sin(a) * r).toFloat() - radius * 0.15f))
        }
        strokes.add(Stroke(points = inner, color = Color.White.copy(alpha = 0.35f), width = radius * 0.2f))
        return strokes
    }

    private fun ellipseStrokes(cx: Float, cy: Float, rx: Float, ry: Float, color: Color): List<Stroke> {
        val points = mutableListOf<StrokePoint>()
        val steps = 28
        for (i in 0..steps) {
            val a = i / steps.toFloat() * 2 * PI
            points.add(StrokePoint(cx + (cos(a) * rx).toFloat(), cy + (sin(a) * ry).toFloat()))
        }
        return listOf(Stroke(points = points, color = color, width = (rx + ry) * 0.15f))
    }

    private fun rectStrokes(cx: Float, cy: Float, size: Float, color: Color, rotationDeg: Float): List<Stroke> {
        val half = size
        val corners = listOf(
            -half to -half, half to -half, half to half, -half to half, -half to -half
        )
        val rad = rotationDeg * PI / 180.0
        val points = corners.map { (px, py) ->
            val rx = (px * cos(rad) - py * sin(rad)).toFloat()
            val ry = (px * sin(rad) + py * cos(rad)).toFloat()
            StrokePoint(cx + rx, cy + ry)
        }
        return listOf(Stroke(points = points, color = color, width = size * 0.25f))
    }

    private fun starStrokes(cx: Float, cy: Float, size: Float, color: Color, rotationDeg: Float): List<Stroke> {
        val points = mutableListOf<StrokePoint>()
        val spikes = 5
        val rad = rotationDeg * PI / 180.0
        for (i in 0..spikes * 2) {
            val r = if (i % 2 == 0) size else size * 0.45f
            val a = rad + i * PI / spikes
            points.add(StrokePoint(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat()))
        }
        points.add(points.first())
        return listOf(Stroke(points = points, color = color, width = size * 0.2f))
    }

    private fun parseColor(name: String): Color {
        return when {
            name.contains("red", true) || name.contains("أحمر") || name.contains("احمر") -> Color(0xFFE53935)
            name.contains("blue", true) || name.contains("أزرق") || name.contains("ازرق") -> Color(0xFF1E88E5)
            name.contains("green", true) || name.contains("أخضر") || name.contains("اخضر") -> Color(0xFF43A047)
            name.contains("yellow", true) || name.contains("أصفر") || name.contains("اصفر") -> Color(0xFFFDD835)
            name.contains("orange", true) || name.contains("برتقالي") -> Color(0xFFFB8C00)
            name.contains("purple", true) || name.contains("بنفسج") || name.contains("موف") -> Color(0xFF8E24AA)
            name.contains("pink", true) || name.contains("وردي") -> Color(0xFFD81B60)
            name.contains("black", true) || name.contains("أسود") || name.contains("اسود") -> Color(0xFF212121)
            name.contains("white", true) || name.contains("أبيض") || name.contains("ابيض") -> Color(0xFFFAFAFA)
            name.contains("cyan", true) || name.contains("سماوي") -> Color(0xFF00ACC1)
            else -> Color(0xFF1E88E5)
        }
    }
}
