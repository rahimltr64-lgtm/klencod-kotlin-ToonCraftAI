package com.tooncraft.ai.ui.ai

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooncraft.ai.ui.theme.Accent
import com.tooncraft.ai.ui.theme.AccentSoft
import com.tooncraft.ai.ui.theme.Cyan
import com.tooncraft.ai.ui.theme.Danger
import com.tooncraft.ai.ui.theme.Surface2
import com.tooncraft.ai.ui.theme.Surface3
import com.tooncraft.ai.ui.theme.TextPrimary
import com.tooncraft.ai.ui.theme.TextSecondary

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
            .clip(RoundedCornerShape(16.dp))
            .background(Surface2)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = AccentSoft,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("أمر الذكاء الاصطناعي", color = AccentSoft, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Settings, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = prompt,
                onValueChange = onPromptChange,
                modifier = Modifier.weight(1f),
                placeholder = {
                    Text(
                        "مثال: أنشئ موشن كرة زرقاء ترتد",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = Accent,
                    unfocusedBorderColor = Surface3,
                    cursorColor = Accent,
                    focusedContainerColor = Surface3.copy(alpha = 0.4f),
                    unfocusedContainerColor = Surface3.copy(alpha = 0.25f)
                )
            )
            Spacer(Modifier.width(8.dp))

            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(36.dp).padding(6.dp),
                    color = Accent,
                    strokeWidth = 2.5.dp
                )
            } else {
                IconButton(
                    onClick = onSend,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Accent)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "إرسال",
                        tint = TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (prompt.isNotEmpty() || lastResponse != null || error != null) {
                IconButton(onClick = onClear, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Close, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                }
            }
        }

        AnimatedVisibility(visible = lastResponse != null) {
            Column {
                Spacer(Modifier.height(8.dp))
                Text(lastResponse.orEmpty(), color = Cyan, fontSize = 12.sp)
            }
        }
        AnimatedVisibility(visible = error != null) {
            Column {
                Spacer(Modifier.height(8.dp))
                Text(error.orEmpty(), color = Danger, fontSize = 12.sp)
            }
        }
    }
}
