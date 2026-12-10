package com.tooncraft.ai.engine

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color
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
    var durationMs: Int = 100
)

/** مشروع كامل */
data class Project(
    val id: String = UUID.randomUUID().toString(),
    var name: String = "Untitled",
    val frames: SnapshotStateList<Frame> = mutableStateListOf(
        Frame(index = 0)
    ),
    var fps: Int = 12,
    var canvasWidth: Int = 720,
    var canvasHeight: Int = 720
)

/** حالة الفرشاة الحالية */
data class BrushSettings(
    val color: Color = Color.Black,
    val size: Float = 8f,
    val opacity: Float = 1f,
    val tool: ToolType = ToolType.BRUSH
)

/** مزودو الذكاء الاصطناعي */
enum class AiProvider(
    val displayName: String,
    val baseUrl: String,
    val defaultModel: String,
    val isCustom: Boolean = false
) {
    OPENAI("OpenAI", "https://api.openai.com/v1", "gpt-4o-mini"),
    GROK("Grok (xAI)", "https://api.x.ai/v1", "grok-beta"),
    GROQ("Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    TOGETHER("Together AI", "https://api.together.xyz/v1", "meta-llama/Llama-3.3-70B-Instruct-Turbo"),
    DEEPSEEK("DeepSeek", "https://api.deepseek.com/v1", "deepseek-chat"),
    OPENROUTER("OpenRouter", "https://openrouter.ai/api/v1", "openai/gpt-4o-mini"),
    CUSTOM("متوافق مع OpenAI (مخصص)", "https://api.openai.com/v1", "gpt-4o-mini", isCustom = true)
}

/** أنواع الموشن المدعومة */
enum class MotionType {
    BOUNCE,          // كرة ترتد
    MOVE_LEFT_RIGHT, // حركة يمين يسار
    MOVE_UP_DOWN,    // حركة أعلى أسفل
    CIRCLE,          // حركة دائرية
    WAVE,            // موجة
    GROW_SHRINK,     // تكبير وتصغير
    FADE,            // ظهور واختفاء
    SPIN,            // دوران
    WALK,            // مشي بسيط
    CUSTOM           // مخصص من الوصف
}

/** أمر ناتج من الذكاء الاصطناعي */
@Immutable
sealed class AiCommand {
    data class GenerateDrawing(
        val prompt: String,
        val targetFrameIndex: Int? = null
    ) : AiCommand()

    data class AddFrames(
        val count: Int,
        val description: String = ""
    ) : AiCommand()

    data class CreateMotion(
        val description: String,
        val motionType: String = "bounce",
        val frameCount: Int = 12,
        val objectType: String = "ball",
        val color: String = "blue",
        val fromFrame: Int = 0,
        val toFrame: Int = 0
    ) : AiCommand()

    data class ModifyLayer(
        val layerName: String,
        val action: String
    ) : AiCommand()

    data class SetFps(val fps: Int) : AiCommand()

    data class ClearAll : AiCommand()

    data class Export(val format: String) : AiCommand()

    data class Unknown(val originalPrompt: String, val reason: String) : AiCommand()
}
