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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooncraft.ai.engine.Frame

@Composable
fun TimelineBar(
    frames: List<Frame>,
    currentIndex: Int,
    isPlaying: Boolean,
    isExporting: Boolean = false,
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
            .background(Color(0xFF1E1E1E))
            .padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(onClick = onTogglePlay) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Stop" else "Play",
                    tint = Color.White
                )
            }
            IconButton(onClick = onAddFrame) {
                Icon(Icons.Default.Add, contentDescription = "Add Frame", tint = Color.White)
            }
            IconButton(onClick = onDeleteFrame) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Frame", tint = Color(0xFFFF6B6B))
            }

            Spacer(modifier = Modifier.width(4.dp))

            if (isExporting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color(0xFF80CBC4),
                    strokeWidth = 2.dp
                )
            } else {
                IconButton(onClick = onExport) {
                    Icon(
                        Icons.Default.Download,
                        contentDescription = "تصدير GIF",
                        tint = Color(0xFF80CBC4)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Frame ${currentIndex + 1} / ${frames.size}",
                color = Color.White,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            frames.forEachIndexed { index, _ ->
                val selected = index == currentIndex
                Box(
                    modifier = Modifier
                        .size(48.dp, 36.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) Color(0xFF4FC3F7) else Color(0xFF333333))
                        .border(
                            width = if (selected) 2.dp else 0.dp,
                            color = Color.White,
                            shape = RoundedCornerShape(6.dp)
                        )
                        .clickable { onSelectFrame(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = if (selected) Color.Black else Color.White,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
