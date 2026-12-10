package com.tooncraft.ai.engine

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tooncraft.ai.ai.AiService
import com.tooncraft.ai.ai.OpenAiCompatibleClient
import com.tooncraft.ai.export.GifExporter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ProjectViewModel(application: Application) : AndroidViewModel(application) {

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

    private var playJob: Job? = null

    var onionSkinEnabled by mutableStateOf(true)
    var onionSkinFrames by mutableIntStateOf(2)

    // AI state
    var aiPrompt by mutableStateOf("")
    var aiIsLoading by mutableStateOf(false)
    var aiLastResponse by mutableStateOf<String?>(null)
    var aiError by mutableStateOf<String?>(null)
    var isExporting by mutableStateOf(false)
    var exportMessage by mutableStateOf<String?>(null)

    // Provider settings
    var selectedProvider by mutableStateOf(AiProvider.OPENAI)
    var apiBaseUrl by mutableStateOf(AiProvider.OPENAI.baseUrl)
    var apiKey by mutableStateOf("")
    var modelName by mutableStateOf(AiProvider.OPENAI.defaultModel)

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

    fun selectProvider(provider: AiProvider) {
        selectedProvider = provider
        if (!provider.isCustom) {
            apiBaseUrl = provider.baseUrl
            modelName = provider.defaultModel
        }
    }

    // ---------- Frame & Layer ----------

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
        if (currentFrameIndex >= project.frames.size) {
            currentFrameIndex = project.frames.lastIndex
        }
    }

    fun clearAllFrames() {
        project.frames.clear()
        project.frames.add(Frame(index = 0))
        currentFrameIndex = 0
        currentLayerIndex = 0
    }

    fun replaceAllFrames(frames: List<Frame>) {
        project.frames.clear()
        frames.forEach { project.frames.add(it) }
        currentFrameIndex = 0
        currentLayerIndex = 0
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
        if (isPlaying) {
            stopPlay()
        } else {
            startPlay()
        }
    }

    private fun startPlay() {
        if (project.frames.size <= 1) return
        isPlaying = true
        playJob?.cancel()
        playJob = viewModelScope.launch {
            while (isPlaying) {
                val delayMs = (1000L / project.fps.coerceIn(1, 60))
                delay(delayMs)
                val next = (currentFrameIndex + 1) % project.frames.size
                currentFrameIndex = next
            }
        }
    }

    fun stopPlay() {
        isPlaying = false
        playJob?.cancel()
        playJob = null
    }

    // ---------- AI ----------

    fun sendAiPrompt() {
        val prompt = aiPrompt.trim()
        if (prompt.isEmpty()) {
            aiError = "اكتب برومبت أولاً"
            return
        }
        if (apiKey.isBlank()) {
            aiError = "أدخل مفتاح API من زر الإعدادات"
            return
        }

        aiIsLoading = true
        aiError = null
        aiLastResponse = null
        exportMessage = null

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
                is AiCommand.CreateMotion -> {
                    val frames = MotionEngine.generateMotion(
                        project = project,
                        motionType = cmd.motionType,
                        frameCount = cmd.frameCount,
                        objectType = cmd.objectType,
                        colorName = cmd.color,
                        description = cmd.description
                    )
                    replaceAllFrames(frames)
                    // تشغيل تلقائي بعد الإنشاء
                    startPlay()
                }
                is AiCommand.ClearAll -> {
                    stopPlay()
                    clearAllFrames()
                }
                is AiCommand.Export -> {
                    exportGif()
                }
                is AiCommand.GenerateDrawing -> {
                    // لاحقاً: توليد صورة
                }
                is AiCommand.ModifyLayer -> {
                    when (cmd.action.lowercase()) {
                        "clear" -> clearCurrentLayer()
                    }
                }
                is AiCommand.Unknown -> {
                    // الرسالة موجودة في aiLastResponse
                }
            }
        }
    }

    fun exportGif() {
        if (isExporting) return
        isExporting = true
        exportMessage = null
        aiError = null

        viewModelScope.launch {
            try {
                val result = GifExporter.exportGif(
                    context = getApplication(),
                    project = project
                )
                exportMessage = result.message
                if (!result.success) {
                    aiError = result.message
                }
            } catch (e: Exception) {
                aiError = "فشل التصدير: ${e.message}"
            } finally {
                isExporting = false
            }
        }
    }

    fun clearAiPrompt() {
        aiPrompt = ""
        aiLastResponse = null
        aiError = null
        exportMessage = null
    }
}
