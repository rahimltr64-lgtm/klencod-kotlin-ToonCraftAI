package com.tooncraft.ai.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tooncraft.ai.engine.AiProvider

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    selectedProvider: AiProvider,
    apiBaseUrl: String,
    apiKey: String,
    modelName: String,
    onProviderSelected: (AiProvider) -> Unit,
    onApiBaseUrlChange: (String) -> Unit,
    onApiKeyChange: (String) -> Unit,
    onModelNameChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1E1E1E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Text(
                text = "إعدادات الذكاء الاصطناعي",
                color = Color.White,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "اختر مزودًا أو استخدم أي خدمة متوافقة مع OpenAI",
                color = Color.Gray,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            Text(text = "المزود", color = Color(0xFFBB86FC), fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiProvider.entries.forEach { provider ->
                    val selected = provider == selectedProvider
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) Color(0xFFBB86FC) else Color(0xFF2A2A2A))
                            .border(
                                width = 1.dp,
                                color = if (selected) Color(0xFFBB86FC) else Color(0xFF444444),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onProviderSelected(provider) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = provider.displayName,
                            color = if (selected) Color.Black else Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedProvider.isCustom || selectedProvider == AiProvider.CUSTOM) {
                OutlinedTextField(
                    value = apiBaseUrl,
                    onValueChange = onApiBaseUrlChange,
                    label = { Text("Base URL") },
                    placeholder = { Text("https://api.example.com/v1") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            } else {
                Text(
                    text = "الرابط: ${selectedProvider.baseUrl}",
                    color = Color.Gray,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            OutlinedTextField(
                value = apiKey,
                onValueChange = onApiKeyChange,
                label = { Text("API Key") },
                placeholder = { Text("sk-... أو مفتاح المزود") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = modelName,
                onValueChange = onModelNameChange,
                label = { Text("اسم النموذج (Model)") },
                placeholder = { Text(selectedProvider.defaultModel) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = when (selectedProvider) {
                    AiProvider.OPENAI -> "احصل على المفتاح من platform.openai.com"
                    AiProvider.GROK -> "احصل على المفتاح من console.x.ai"
                    AiProvider.GROQ -> "احصل على المفتاح من console.groq.com"
                    AiProvider.DEEPSEEK -> "احصل على المفتاح من platform.deepseek.com"
                    AiProvider.OPENROUTER -> "احصل على المفتاح من openrouter.ai"
                    AiProvider.TOGETHER -> "احصل على المفتاح من api.together.xyz"
                    AiProvider.CUSTOM -> "أي خدمة تدعم /v1/chat/completions"
                },
                color = Color.Gray,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("حفظ وإغلاق")
            }
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
