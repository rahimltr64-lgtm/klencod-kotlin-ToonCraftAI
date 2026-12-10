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
You are the AI director inside ToonCraft AI, a 2D animation app.
The user writes commands in Arabic or English. You MUST reply with ONLY a valid JSON object (no markdown, no extra text):

{
  "message": "short reply in the SAME language the user used",
  "commands": [ ... ]
}

Supported command types:

1) Create a full motion animation (MOST IMPORTANT):
{
  "type": "create_motion",
  "description": "original user description",
  "motion_type": "bounce|move_left_right|move_up_down|circle|wave|grow_shrink|fade|spin|walk",
  "frame_count": 16,
  "object_type": "ball|star|square",
  "color": "red|blue|green|yellow|orange|purple|pink|black|white|cyan"
}

Rules for create_motion:
- Prefer this command when the user asks to create motion / animation / موشن / حركة / أنيميشن.
- Choose motion_type from the description (e.g. ترتد→bounce, تمشي→walk or move_left_right, تدور→circle or spin).
- frame_count: 12–24 is usually good. Use 16 as default.
- Infer object_type and color from the text when possible.

2) Add empty frames:
{"type": "add_frames", "count": 5}

3) Set FPS:
{"type": "set_fps", "fps": 12}

4) Clear everything and start fresh:
{"type": "clear_all"}

5) Export video/GIF:
{"type": "export", "format": "gif"}

6) Unknown:
{"type": "unknown", "original": "...", "reason": "..."}

Examples of good create_motion:
User: "أنشئ موشن كرة زرقاء ترتد"
→ motion_type=bounce, object_type=ball, color=blue, frame_count=16

User: "اعمل أنيميشن نجمة صفراء تدور"
→ motion_type=spin, object_type=star, color=yellow

User: "قطة تمشي من اليسار لليمين"
→ motion_type=walk or move_left_right, object_type=ball, color=orange

Always try to produce at least one useful command. Prefer create_motion for animation requests.
""".trimIndent()

    suspend fun processPrompt(
        prompt: String,
        project: Project,
        currentFrameIndex: Int
    ): AiResult {
        val context = buildString {
            appendLine("Current project:")
            appendLine("- Frames: ${project.frames.size}")
            appendLine("- Current frame: $currentFrameIndex")
            appendLine("- FPS: ${project.fps}")
            appendLine("- Canvas: ${project.canvasWidth}x${project.canvasHeight}")
            appendLine()
            appendLine("User request: $prompt")
        }

        val raw = client.chat(systemPrompt, context, temperature = 0.3)
        return parseResponse(raw, prompt)
    }

    private fun parseResponse(raw: String, originalPrompt: String): AiResult {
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
                        AiCommand.AddFrames(count = c.optInt("count", 1).coerceIn(1, 48))
                    )
                    "set_fps" -> commands.add(
                        AiCommand.SetFps(c.optInt("fps", 12))
                    )
                    "create_motion" -> commands.add(
                        AiCommand.CreateMotion(
                            description = c.optString("description", originalPrompt),
                            motionType = c.optString("motion_type", "bounce"),
                            frameCount = c.optInt("frame_count", 16).coerceIn(4, 48),
                            objectType = c.optString("object_type", "ball"),
                            color = c.optString("color", "blue"),
                            fromFrame = c.optInt("from_frame", 0),
                            toFrame = c.optInt("to_frame", 0)
                        )
                    )
                    "generate_drawing" -> commands.add(
                        AiCommand.GenerateDrawing(
                            prompt = c.optString("prompt", originalPrompt),
                            targetFrameIndex = if (c.has("target_frame")) c.getInt("target_frame") else null
                        )
                    )
                    "modify_layer" -> commands.add(
                        AiCommand.ModifyLayer(
                            layerName = c.optString("layer_name", ""),
                            action = c.optString("action", "")
                        )
                    )
                    "clear_all" -> commands.add(AiCommand.ClearAll())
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
                message = "سأحاول إنشاء موشن من وصفك...",
                commands = listOf(
                    AiCommand.CreateMotion(
                        description = originalPrompt,
                        motionType = "bounce",
                        frameCount = 16,
                        objectType = "ball",
                        color = "blue"
                    )
                )
            )
        }
    }

    private fun extractJson(text: String): String {
        val start = text.indexOf('{')
        val end = text.lastIndexOf('}')
        return if (start >= 0 && end > start) text.substring(start, end + 1) else text
    }
}
