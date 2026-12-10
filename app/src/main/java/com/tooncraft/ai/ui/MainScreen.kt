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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tooncraft.ai.engine.ProjectViewModel
import com.tooncraft.ai.ui.ai.AiPromptBar
import com.tooncraft.ai.ui.canvas.DrawingCanvas
import com.tooncraft.ai.ui.theme.Bg
import com.tooncraft.ai.ui.theme.Surface
import com.tooncraft.ai.ui.theme.TextPrimary
import com.tooncraft.ai.ui.theme.TextSecondary
import com.tooncraft.ai.ui.timeline.TimelineBar
import com.tooncraft.ai.ui.tools.ToolBar

@Composable
fun MainScreen(viewModel: ProjectViewModel = viewModel()) {
    var showSettings by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val previousFrames = if (viewModel.onionSkinEnabled && viewModel.currentFrameIndex > 0) {
        val start = (viewModel.currentFrameIndex - viewModel.onionSkinFrames).coerceAtLeast(0)
        viewModel.project.frames.subList(start, viewModel.currentFrameIndex)
    } else emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ToonCraft",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = " AI",
                color = com.tooncraft.ai.ui.theme.AccentSoft,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${viewModel.project.fps} FPS · ${viewModel.project.frames.size} frames",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        // AI bar
        AiPromptBar(
            prompt = viewModel.aiPrompt,
            onPromptChange = { viewModel.aiPrompt = it },
            isLoading = viewModel.aiIsLoading || viewModel.isExporting,
            lastResponse = viewModel.aiLastResponse ?: viewModel.exportMessage,
            error = viewModel.aiError,
            onSend = { viewModel.sendAiPrompt() },
            onClear = { viewModel.clearAiPrompt() },
            onOpenSettings = { showSettings = true },
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(Modifier.height(8.dp))

        // Canvas area with tools
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            ToolBar(
                brushSettings = viewModel.brushSettings,
                onBrushChange = { c, s, t -> viewModel.updateBrush(c, s, t) },
                onClearLayer = { viewModel.clearCurrentLayer() },
                modifier = Modifier.padding(end = 8.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .shadow(8.dp, RoundedCornerShape(16.dp))
                    .background(Surface)
                    .border(1.dp, com.tooncraft.ai.ui.theme.Surface3, RoundedCornerShape(16.dp))
                    .padding(6.dp)
            ) {
                DrawingCanvas(
                    frame = viewModel.currentFrame,
                    previousFrames = previousFrames,
                    onionSkinEnabled = viewModel.onionSkinEnabled,
                    brushSettings = viewModel.brushSettings,
                    onStrokeFinished = { viewModel.addStroke(it) },
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp))
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        TimelineBar(
            frames = viewModel.project.frames,
            currentIndex = viewModel.currentFrameIndex,
            isPlaying = viewModel.isPlaying,
            isExporting = viewModel.isExporting,
            fps = viewModel.project.fps,
            onSelectFrame = { viewModel.selectFrame(it) },
            onAddFrame = { viewModel.addFrame() },
            onDeleteFrame = { viewModel.deleteCurrentFrame() },
            onTogglePlay = { viewModel.togglePlay() },
            onExport = { viewModel.exportGif(context) },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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
