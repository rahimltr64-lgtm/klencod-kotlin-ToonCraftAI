package com.tooncraft.ai.engine

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import java.util.UUID

/** نقطة رسم واحدة */
data class StrokePoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 1f
)

/** ضربة فرشاة واحدة */
data class Stroke(
    val id: String = UUID.randomUUID().toString(),
    val points: List<StrokePoint>,
    val color: Color,
    val width: Float,
    val tool: ToolType = ToolType.BRUSH
)

enum class ToolType {
    BRUSH, ERASER, FILL
}

/** طبقة واحدة داخل فريم */
data class Layer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val strokes: SnapshotStateList<Stroke> = mutableStateListOf(),
    var isVisible: Boolean = true,
    var isLocked: Boolean = false,
    var opacity: Float = 1f
)

/** فريم واحد */
data class Frame(
    val id: String = UUID.randomUUID().toString(),
    val index: Int,
    val layers: SnapshotStateList<Layer> = mutableStateListOf(
        Layer(name = "Layer 1")
    ),
    var durationMs: Int = 100 // مدة الفريم بالميلي ثانية
)

/** مشروع كامل */
data class Project(
    val id: String = UUID.randomUUID().toString(),
    var name: String = "Untitled",
    val frames: SnapshotStateList<Frame> = mutableStateListOf(
        Frame(index = 0)
    ),
    var fps: Int = 12,
    var canvasWidth: Int = 1280,
    var canvasHeight: Int = 720
)

/** حالة الفرشاة الحالية */
data class BrushSettings(
    val color: Color = Color.Black,
    val size: Float = 8f,
    val opacity: Float = 1f,
    val tool: ToolType = ToolType.BRUSH
)

/** أمر ناتج من الذكاء الاصطناعي */
@Immutable
sealed class AiCommand {
    data class GenerateDrawing(
        val prompt: String,
        val targetFrameIndex: Int? = null
    ) : AiCommand()

    data class AddFrames(
        val count: Int,
        val description: String
    ) : AiCommand()

    data class CreateMotion(
        val description: String,
        val fromFrame: Int,
        val toFrame: Int
    ) : AiCommand()

    data class ModifyLayer(
        val layerName: String,
        val action: String
    ) : AiCommand()

    data class SetFps(val fps: Int) : AiCommand()

    data class Export(val format: String) : AiCommand()

    data class Unknown(val originalPrompt: String, val reason: String) : AiCommand()
}
