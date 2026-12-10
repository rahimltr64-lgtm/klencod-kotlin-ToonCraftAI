package com.tooncraft.ai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tooncraft.ai.engine.ProjectViewModel
import com.tooncraft.ai.ui.ai.AiPromptBar
import com.tooncraft.ai.ui.canvas.DrawingCanvas
import com.tooncraft.ai.ui.timeline.TimelineBar
import com.tooncraft.ai.ui.tools.ToolBar

private val Bg = Color(0xFF0D0D12)
private val Panel = Color(0xFF16161F)
private val Accent = Color(0xFF7C5CFF)
private val TextMain = Color(0xFFF2F2F7)
private val TextDim = Color(0xFFA0A0B8)

@Composable
fun MainScreen(viewModel: ProjectViewModel = viewModel()) {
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
            .background(Bg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ToonCraft", color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(" AI", color = Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                "${viewModel.project.fps} FPS · ${viewModel.project.frames.size} frames",
                color = TextDim,
                fontSize = 12.sp
            )
        }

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

        Row(modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 6.dp)) {
            ToolBar(
                brushSettings = viewModel.brushSettings,
                onBrushChange = { color, size, tool -> viewModel.updateBrush(color, size, tool) },
                onClearLayer = { viewModel.clearCurrentLayer() }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Panel)
                    .border(1.dp, Color(0xFF2A2A3A), RoundedCornerShape(14.dp))
                    .padding(5.dp)
            ) {
                DrawingCanvas(
                    frame = viewModel.currentFrame,
                    previousFrames = previousFrames,
                    onionSkinEnabled = viewModel.onionSkinEnabled,
                    brushSettings = viewModel.brushSettings,
                    onStrokeFinished = { viewModel.addStroke(it) },
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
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
