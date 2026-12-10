package com.tooncraft.ai.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tooncraft.ai.ai.AiService
import com.tooncraft.ai.ai.OpenAiCompatibleClient
import kotlinx.coroutines.launch

class ProjectViewModel : ViewModel() {

    var project by mutableStateOf(Project())
        private set

    var currentFrameIndex by mutableIntStateOf(0)
        private set

    var currentLayerIndex by mutableIntStateOf(0)
        private set

    var brushSettings by mutableStateOf(BrushSettings())
        private set

    var isPlaying by mutableStateOf(false)
        private set

    var onionSkinEnabled by mutableStateOf(true)
    var onionSkinFrames by mutableIntStateOf(2)

    // AI state
    var aiPrompt by mutableStateOf("")
    var aiIsLoading by mutableStateOf(false)
    var aiLastResponse by mutableStateOf<String?>(null)
    var aiError by mutableStateOf<String?>(null)

    // API config (OpenAI-compatible)
    var apiBaseUrl by mutableStateOf("https://api.openai.com/v1")
    var apiKey by mutableStateOf("")
    var modelName by mutableStateOf("gpt-4o-mini")

    private val aiService = AiService(
        client = OpenAiCompatibleClient(
            baseUrl = { apiBaseUrl },
            apiKey = { apiKey },
            model = { modelName }
        )
    )

    val currentFrame: Frame?
        get() = project.frames.getOrNull(currentFrameIndex)

    val currentLayer: Layer?
        get() = currentFrame?.layers?.getOrNull(currentLayerIndex)

    // ---------- Frame & Layer operations ----------

    fun selectFrame(index: Int) {
        if (index in project.frames.indices) {
            currentFrameIndex = index
            currentLayerIndex = 0
        }
    }

    fun addFrame() {
        val newIndex = project.frames.size
        project.frames.add(Frame(index = newIndex))
        currentFrameIndex = newIndex
        currentLayerIndex = 0
    }

    fun deleteCurrentFrame() {
        if (project.frames.size <= 1) return
        project.frames.removeAt(currentFrameIndex)
        // re-index
        project.frames.forEachIndexed { i, frame ->
            // frames are data classes, we need to replace
        }
        if (currentFrameIndex >= project.frames.size) {
            currentFrameIndex = project.frames.lastIndex
        }
    }

    fun addLayer(name: String = "Layer ${ (currentFrame?.layers?.size ?: 0) + 1 }") {
        currentFrame?.layers?.add(Layer(name = name))
        currentLayerIndex = (currentFrame?.layers?.size ?: 1) - 1
    }

    fun selectLayer(index: Int) {
        if (index in (currentFrame?.layers?.indices ?: emptyList())) {
            currentLayerIndex = index
        }
    }

    // ---------- Drawing ----------

    fun addStroke(stroke: Stroke) {
        val layer = currentLayer ?: return
        if (layer.isLocked) return
        layer.strokes.add(stroke)
    }

    fun clearCurrentLayer() {
        currentLayer?.strokes?.clear()
    }

    fun updateBrush(color: Color? = null, size: Float? = null, tool: ToolType? = null) {
        brushSettings = brushSettings.copy(
            color = color ?: brushSettings.color,
            size = size ?: brushSettings.size,
            tool = tool ?: brushSettings.tool
        )
    }

    // ---------- Playback ----------

    fun togglePlay() {
        isPlaying = !isPlaying
    }

    fun stopPlay() {
        isPlaying = false
    }

    // ---------- AI ----------

    fun sendAiPrompt() {
        val prompt = aiPrompt.trim()
        if (prompt.isEmpty() || apiKey.isBlank()) {
            aiError = if (apiKey.isBlank()) "أدخل مفتاح API أولاً في الإعدادات" else "اكتب برومبت"
            return
        }

        aiIsLoading = true
        aiError = null
        aiLastResponse = null

        viewModelScope.launch {
            try {
                val result = aiService.processPrompt(
                    prompt = prompt,
                    project = project,
                    currentFrameIndex = currentFrameIndex
                )
                aiLastResponse = result.message
                applyAiCommands(result.commands)
            } catch (e: Exception) {
                aiError = e.message ?: "حدث خطأ غير معروف"
            } finally {
                aiIsLoading = false
            }
        }
    }

    private fun applyAiCommands(commands: List<AiCommand>) {
        commands.forEach { cmd ->
            when (cmd) {
                is AiCommand.AddFrames -> {
                    repeat(cmd.count) { addFrame() }
                }
                is AiCommand.SetFps -> {
                    project = project.copy(fps = cmd.fps.coerceIn(1, 60))
                }
                is AiCommand.GenerateDrawing -> {
                    // في النسخة الحالية نعرض الرسالة فقط
                    // لاحقاً يمكن ربطها بتوليد صور حقيقية
                }
                is AiCommand.CreateMotion -> {
                    // placeholder
                }
                is AiCommand.ModifyLayer -> {
                    // placeholder
                }
                is AiCommand.Export -> {
                    // placeholder
                }
                is AiCommand.Unknown -> {
                    // already handled in message
                }
            }
        }
    }

    fun clearAiPrompt() {
        aiPrompt = ""
        aiLastResponse = null
        aiError = null
    }
}
