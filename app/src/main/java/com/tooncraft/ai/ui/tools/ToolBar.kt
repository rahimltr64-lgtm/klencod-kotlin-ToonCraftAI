package com.tooncraft.ai.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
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
import com.tooncraft.ai.engine.BrushSettings
import com.tooncraft.ai.engine.ToolType

private val Panel = Color(0xFF1E1E1E)
private val Accent = Color(0xFF7C5CFF)
private val TextMain = Color.White

private val palette = listOf(
    Color.Black,
    Color.White,
    Color.Red,
    Color(0xFFFF9800),
    Color.Yellow,
    Color(0xFF4CAF50),
    Color(0xFF2196F3),
    Color(0xFF9C27B0),
    Color(0xFFE91E63)
)

@Composable
fun ToolBar(
    brushSettings: BrushSettings,
    onBrushChange: (color: Color?, size: Float?, tool: ToolType?) -> Unit,
    onClearLayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(64.dp)
            .background(Panel)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToolButton(selected = brushSettings.tool == ToolType.BRUSH, onClick = {
            onBrushChange(null, null, ToolType.BRUSH)
        }) {
            Icon(Icons.Default.Create, null, tint = TextMain, modifier = Modifier.size(20.dp))
        }
        ToolButton(selected = brushSettings.tool == ToolType.ERASER, onClick = {
            onBrushChange(null, null, ToolType.ERASER)
        }) {
            Text("E", color = TextMain, fontSize = 15.sp)
        }
        IconButton(onClick = onClearLayer) {
            Icon(Icons.Default.Delete, null, tint = Color(0xFFFF8A80))
        }

        listOf(4f, 8f, 14f, 22f).forEach { size ->
            val selected = brushSettings.size == size
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (selected) Accent else Color(0xFF333333))
                    .clickable { onBrushChange(null, size, null) },
                contentAlignment = Alignment.Center
            ) {
                Text("${size.toInt()}", color = TextMain, fontSize = 10.sp)
            }
        }

        palette.forEach { color ->
            val selected = brushSettings.color == color && brushSettings.tool == ToolType.BRUSH
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (selected) 2.dp else 0.dp,
                        color = Color.White,
                        shape = CircleShape
                    )
                    .clickable { onBrushChange(color, null, ToolType.BRUSH) }
            )
        }
    }
}

@Composable
private fun ToolButton(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color(0xFF37474F) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = Accent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}
