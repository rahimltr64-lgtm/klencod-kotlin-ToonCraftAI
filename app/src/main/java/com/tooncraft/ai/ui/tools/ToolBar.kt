package com.tooncraft.ai.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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

private val presetColors = listOf(
    Color.Black,
    Color.White,
    Color.Red,
    Color(0xFFFF9800),
    Color.Yellow,
    Color(0xFF4CAF50),
    Color(0xFF2196F3),
    Color(0xFF9C27B0),
    Color(0xFF795548),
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
            .width(72.dp)
            .background(Color(0xFF1E1E1E))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brush
        ToolButton(
            selected = brushSettings.tool == ToolType.BRUSH,
            onClick = { onBrushChange(null, null, ToolType.BRUSH) }
        ) {
            Icon(Icons.Default.Brush, contentDescription = "Brush", tint = Color.White, modifier = Modifier.size(22.dp))
        }

        // Eraser
        ToolButton(
            selected = brushSettings.tool == ToolType.ERASER,
            onClick = { onBrushChange(null, null, ToolType.ERASER) }
        ) {
            Text("E", color = Color.White, fontSize = 16.sp)
        }

        // Clear
        IconButton(onClick = onClearLayer) {
            Icon(Icons.Default.Clear, contentDescription = "Clear Layer", tint = Color(0xFFFF8A80))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Size
        Text("${brushSettings.size.toInt()}", color = Color.Gray, fontSize = 11.sp)
        Slider(
            value = brushSettings.size,
            onValueChange = { onBrushChange(null, it, null) },
            valueRange = 2f..40f,
            modifier = Modifier
                .height(120.dp)
                .width(28.dp),
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF4FC3F7),
                activeTrackColor = Color(0xFF4FC3F7)
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Colors
        presetColors.forEach { color ->
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (brushSettings.color == color && brushSettings.tool == ToolType.BRUSH) 2.dp else 0.dp,
                        color = Color.White,
                        shape = CircleShape
                    )
                    .clickable { onBrushChange(color, null, ToolType.BRUSH) }
            )
        }
    }
}

@Composable
private fun ToolButton(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color(0xFF37474F) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = Color(0xFF4FC3F7),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
