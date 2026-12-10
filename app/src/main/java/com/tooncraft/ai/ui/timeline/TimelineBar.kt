package com.tooncraft.ai.ui.timeline

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooncraft.ai.engine.Frame
import com.tooncraft.ai.ui.theme.Accent
import com.tooncraft.ai.ui.theme.Cyan
import com.tooncraft.ai.ui.theme.Danger
import com.tooncraft.ai.ui.theme.Surface2
import com.tooncraft.ai.ui.theme.Surface3
import com.tooncraft.ai.ui.theme.TextPrimary
import com.tooncraft.ai.ui.theme.TextSecondary

@Composable
fun TimelineBar(
    frames: List<Frame>,
    currentIndex: Int,
    isPlaying: Boolean,
    isExporting: Boolean = false,
    fps: Int = 12,
    onSelectFrame: (Int) -> Unit,
    onAddFrame: () -> Unit,
    onDeleteFrame: () -> Unit,
    onTogglePlay: () -> Unit,
    onExport: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface2)
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Play
            IconButton(
                onClick = onTogglePlay,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) Danger.copy(alpha = 0.2f) else Accent.copy(alpha = 0.25f))
            ) {
                Icon(
                    if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = if (isPlaying) Danger else Accent
                )
            }

            IconButton(onClick = onAddFrame, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.Add, null, tint = TextPrimary)
            }
            IconButton(onClick = onDeleteFrame, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.DeleteOutline, null, tint = Danger)
            }

            Spacer(Modifier.width(4.dp))

            if (isExporting) {
                CircularProgressIndicator(Modifier = Modifier.size(22.dp), color = Cyan, strokeWidth = 2.dp)
            } else {
                IconButton(
                    onClick = onExport,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Cyan.copy(alpha = 0.15f))
                ) {
                    Icon(Icons.Default.Download, "تصدير", tint = Cyan, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.weight(1f))

            Text(
                text = "Frame ${currentIndex + 1}/${frames.size}  ·  $fps FPS",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            frames.forEachIndexed { index, _ ->
                val selected = index == currentIndex
                Box(
                    modifier = Modifier
                        .size(52.dp, 40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Accent else Surface3)
                        .border(
                            width = if (selected) 0.dp else 1.dp,
                            color = Surface3,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectFrame(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = if (selected) TextPrimary else TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
