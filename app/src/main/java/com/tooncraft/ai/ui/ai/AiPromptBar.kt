package com.tooncraft.ai.ui.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Panel = Color(0xFF1A1A2E)
private val Accent = Color(0xFF7C5CFF)
private val TextMain = Color(0xFFF2F2F7)
private val TextDim = Color(0xFFA0A0B8)
private val Ok = Color(0xFF2EE6A6)
private val Err = Color(0xFFFF5C7A)

@Composable
fun AiPromptBar(
    prompt: String,
    onPromptChange: (String) -> Unit,
    isLoading: Boolean,
    lastResponse: String?,
    error: String?,
    onSend: () -> Unit,
    onClear: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Panel)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, null, tint = Accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("الذكاء الاصطناعي", color = Accent, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Settings, null, tint = TextDim)
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = prompt,
                onValueChange = onPromptChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text("مثال: أنشئ موشن كرة زرقاء ترتد", color = TextDim, fontSize = 13.sp)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextMain,
                    unfocusedTextColor = TextMain,
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = Color(0xFF33334A),
                    cursorColor = Accent,
                    focusedContainerColor = Color(0xFF12121A),
                    unfocusedContainerColor = Color(0xFF12121A)
                )
            )
            Spacer(Modifier.width(6.dp))
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(28.dp), color = Accent, strokeWidth = 2.dp)
            } else {
                IconButton(onClick = onSend) {
                    Icon(Icons.AutoMirrored.Filled.Send, "إرسال", tint = Accent)
                }
            }
            if (prompt.isNotEmpty() || lastResponse != null || error != null) {
                IconButton(onClick = onClear) {
                    Icon(Icons.Default.Clear, "مسح", tint = TextDim)
                }
            }
        }

        if (lastResponse != null) {
            Spacer(Modifier.height(6.dp))
            Text(lastResponse, color = Ok, fontSize = 12.sp)
        }
        if (error != null) {
            Spacer(Modifier.height(6.dp))
            Text(error, color = Err, fontSize = 12.sp)
        }
    }
}
