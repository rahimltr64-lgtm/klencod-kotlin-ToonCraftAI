package com.tooncraft.ai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tooncraft.ai.engine.ProjectViewModel
import com.tooncraft.ai.ui.ai.AiPromptBar
import com.tooncraft.ai.ui.canvas.DrawingCanvas
import com.tooncraft.ai.ui.timeline.TimelineBar
import com.tooncraft.ai.ui.tools.ToolBar

@Composable
fun MainScreen(
    viewModel: ProjectViewModel = viewModel()
) {
    var showSettings by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val previousFrames = if (viewModel.onionSkinEnabled && viewModel.currentFrameIndex > 0) {
        val start = (viewModel.currentFrameIndex - viewModel.onionSkinFrames).coerceAtLeast(0)
        viewModel.project.frames.subList(start, viewModel.currentFrameIndex)
    } else {
        emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
    ) {
        AiPromptBar(
            prompt = viewModel.aiPrompt,
            onPromptChange = { viewModel.aiPrompt = it },
            isLoading = viewModel.aiIsLoading || viewModel.isExporting,
            lastResponse = viewModel.aiLastResponse ?: viewModel.exportMessage,
            error = viewModel.aiError,
            onSend = { viewModel.sendAiPrompt() },
            onClear = { viewModel.clearAiPrompt() },
            onOpenSettings = { showSettings = true }
        )

        Row(modifier = Modifier.weight(1f)) {
            ToolBar(
                brushSettings = viewModel.brushSettings,
                onBrushChange = { color, size, tool ->
                    viewModel.updateBrush(color, size, tool)
                },
                onClearLayer = { viewModel.clearCurrentLayer() }
            )

            Box(modifier = Modifier.weight(1f)) {
                DrawingCanvas(
                    frame = viewModel.currentFrame,
                    previousFrames = previousFrames,
                    onionSkinEnabled = viewModel.onionSkinEnabled,
                    brushSettings = viewModel.brushSettings,
                    onStrokeFinished = { stroke -> viewModel.addStroke(stroke) }
                )
            }
        }

        TimelineBar(
            frames = viewModel.project.frames,
            currentIndex = viewModel.currentFrameIndex,
            isPlaying = viewModel.isPlaying,
            isExporting = viewModel.isExporting,
            onSelectFrame = { viewModel.selectFrame(it) },
            onAddFrame = { viewModel.addFrame() },
            onDeleteFrame = { viewModel.deleteCurrentFrame() },
            onTogglePlay = { viewModel.togglePlay() },
            onExport = { viewModel.exportGif(context) }
        )
    }

    if (showSettings) {
        SettingsSheet(
            selectedProvider = viewModel.selectedProvider,
            apiBaseUrl = viewModel.apiBaseUrl,
            apiKey = viewModel.apiKey,
            modelName = viewModel.modelName,
            onProviderSelected = { viewModel.selectProvider(it) },
            onApiBaseUrlChange = { viewModel.apiBaseUrl = it },
            onApiKeyChange = { viewModel.apiKey = it },
            onModelNameChange = { viewModel.modelName = it },
            onDismiss = { showSettings = false }
        )
    }
}
