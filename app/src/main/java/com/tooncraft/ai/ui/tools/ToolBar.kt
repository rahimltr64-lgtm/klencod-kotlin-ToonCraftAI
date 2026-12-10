package com.tooncraft.ai.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.DeleteOutline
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
import com.tooncraft.ai.ui.theme.Accent
import com.tooncraft.ai.ui.theme.Danger
import com.tooncraft.ai.ui.theme.Surface2
import com.tooncraft.ai.ui.theme.Surface3
import com.tooncraft.ai.ui.theme.TextPrimary
import com.tooncraft.ai.ui.theme.TextSecondary

private val palette = listOf(
    Color(0xFF1A1A1A),
    Color(0xFFFFFFFF),
    Color(0xFFE53935),
    Color(0xFFFB8C00),
    Color(0xFFFDD835),
    Color(0xFF43A047),
    Color(0xFF1E88E5),
    Color(0xFF8E24AA),
    Color(0xFFD81B60),
    Color(0xFF00ACC1)
)

@Composable
fun ToolBar(
    brushSettings: BrushSettings,
    onBrushChange: (Color?, Float?, ToolType?) -> Unit,
    onClearLayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface2)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ToolChip(
            selected = brushSettings.tool == ToolType.BRUSH,
            onClick = { onBrushChange(null, null, ToolType.BRUSH) }
        ) {
            Icon(Icons.Default.Brush, null, tint = TextPrimary, modifier = Modifier.size(20.dp))
        }

        ToolChip(
            selected = brushSettings.tool == ToolType.ERASER,
            onClick = { onBrushChange(null, null, ToolType.ERASER) }
        ) {
            Text("E", color = TextPrimary, fontSize = 15.sp)
        }

        IconButton(onClick = onClearLayer, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.DeleteOutline, "مسح", tint = Danger, modifier = Modifier.size(20.dp))
        }

        Text("${brushSettings.size.toInt()}", color = TextSecondary, fontSize = 11.sp)

        Slider(
            value = brushSettings.size,
            onValueChange = { onBrushChange(null, it, null) },
            valueRange = 2f..36f,
            modifier = Modifier.width(28.dp).height(110.dp),
            colors = SliderDefaults.colors(
                thumbColor = Accent,
                activeTrackColor = Accent,
                inactiveTrackColor = Surface3
            )
        )

        palette.forEach { color ->
            val selected = brushSettings.color == color && brushSettings.tool == ToolType.BRUSH
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(color)
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) Accent else Surface3,
                        shape = CircleShape
                    )
                    .clickable { onBrushChange(color, null, ToolType.BRUSH) }
            )
        }
    }
}

@Composable
private fun ToolChip(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Accent.copy(alpha = 0.25f) else Color.Transparent)
            .border(
                width = if (selected) 1.5.dp else 0.dp,
                color = if (selected) Accent else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}
