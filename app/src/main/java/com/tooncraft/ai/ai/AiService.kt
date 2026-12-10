package com.tooncraft.ai.ai

import com.tooncraft.ai.engine.AiCommand
import com.tooncraft.ai.engine.Project
import org.json.JSONArray
import org.json.JSONObject

data class AiResult(
    val message: String,
    val commands: List<AiCommand>
)

class AiService(
    private val client: OpenAiCompatibleClient
) {

    private val systemPrompt = """
You are an AI assistant inside a 2D animation app called ToonCraft AI.
The user gives you natural language commands in Arabic or English.
You must respond with a JSON object only (no markdown, no extra text) in this exact format:

{
  "message": "short human-readable reply in the same language the user used",
  "commands": [
    // list of commands, can be empty
  ]
}

Supported commands (use exactly these types):

1. Add frames:
{"type": "add_frames", "count": 5, "description": "optional"}

2. Set FPS:
{"type": "set_fps", "fps": 12}

3. Generate drawing (describe what to draw):
{"type": "generate_drawing", "prompt": "a cat walking", "target_frame": 0}

4. Create motion between frames:
{"type": "create_motion", "description": "ball bouncing", "from_frame": 0, "to_frame": 5}

5. Modify layer:
{"type": "modify_layer", "layer_name": "Layer 1", "action": "clear" or "hide" or "show"}

6. Export:
{"type": "export", "format": "gif" or "mp4"}

If you cannot understand the request, return:
{"message": "...", "commands": [{"type": "unknown", "original": "...", "reason": "..."}]}

Current project context will be provided by the user message.
""".trimIndent()

    suspend fun processPrompt(
        prompt: String,
        project: Project,
        currentFrameIndex: Int
    ): AiResult {
        val context = buildString {
            appendLine("Current project state:")
            appendLine("- Name: ${project.name}")
            appendLine("- Frames: ${project.frames.size}")
            appendLine("- Current frame index: $currentFrameIndex")
            appendLine("- FPS: ${project.fps}")
            appendLine("- Canvas: ${project.canvasWidth}x${project.canvasHeight}")
            appendLine()
            appendLine("User request: $prompt")
        }

        val raw = client.chat(systemPrompt, context)

        return parseResponse(raw, prompt)
    }

    private fun parseResponse(raw: String, originalPrompt: String): AiResult {
        // محاولة استخراج JSON حتى لو أضاف النموذج نصًا إضافيًا
        val jsonText = extractJson(raw)

        return try {
            val obj = JSONObject(jsonText)
            val message = obj.optString("message", "تم")
            val commandsArray = obj.optJSONArray("commands") ?: JSONArray()
            val commands = mutableListOf<AiCommand>()

            for (i in 0 until commandsArray.length()) {
                val c = commandsArray.getJSONObject(i)
                when (c.optString("type")) {
                    "add_frames" -> commands.add(
                        AiCommand.AddFrames(
                            count = c.optInt("count", 1).coerceIn(1, 50),
                            description = c.optString("description", "")
                        )
                    )
                    "set_fps" -> commands.add(
                        AiCommand.SetFps(c.optInt("fps", 12))
                    )
                    "generate_drawing" -> commands.add(
                        AiCommand.GenerateDrawing(
                            prompt = c.optString("prompt", originalPrompt),
                            targetFrameIndex = if (c.has("target_frame")) c.getInt("target_frame") else null
                        )
                    )
                    "create_motion" -> commands.add(
                        AiCommand.CreateMotion(
                            description = c.optString("description", ""),
                            fromFrame = c.optInt("from_frame", 0),
                            toFrame = c.optInt("to_frame", 0)
                        )
                    )
                    "modify_layer" -> commands.add(
                        AiCommand.ModifyLayer(
                            layerName = c.optString("layer_name", ""),
                            action = c.optString("action", "")
                        )
                    )
                    "export" -> commands.add(
                        AiCommand.Export(c.optString("format", "gif"))
                    )
                    "unknown" -> commands.add(
                        AiCommand.Unknown(
                            originalPrompt = c.optString("original", originalPrompt),
                            reason = c.optString("reason", "غير مفهوم")
                        )
                    )
                }
            }

            AiResult(message = message, commands = commands)
        } catch (e: Exception) {
            AiResult(
                message = "تعذر فهم رد النموذج: ${e.message}",
                commands = listOf(AiCommand.Unknown(originalPrompt, e.message ?: "parse error"))
            )
        }
    }

    private fun extractJson(text: String): String {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start >= 0 && end > start) {
            text.substring(start, end + 1)
        } else {
            text
        }
    }
}
