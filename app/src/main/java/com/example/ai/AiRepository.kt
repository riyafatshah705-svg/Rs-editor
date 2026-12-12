package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.AiStudioSpec
import com.example.data.SavedCharacter
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "RsAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class EnhancedPromptResult(
    val enhancedPrompt: String,
    val suggestedTitle: String,
    val keyTags: List<String>
)

sealed interface StreamChunkEvent {
    data class Delta(val accumulatedText: String) : StreamChunkEvent
    data class Completed(val fullText: String) : StreamChunkEvent
}

class AiRepository {

    private val systemPrompt = content {
        text(
            "You are the creative intelligence engine inside RS Editor, an all-in-one AI creative platform. " +
                "Deliver crisp, structured, production-ready outputs tailored to the requested studio discipline " +
                "(visual art, video storyboards, voice scripts, music cues, brand kits, 3D materials, architecture, comics, or clean code)."
        )
    }

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryTextModel by lazy {
        // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400
        createGeneralModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackTextModel by lazy {
        createGeneralModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val promptAssistSchema = Schema.obj(
        properties = mapOf(
            "suggestedTitle" to Schema.string(description = "A concise 2-5 word project title"),
            "enhancedPrompt" to Schema.string(description = "Rich, detailed creative prompt optimized for the studio"),
            "keyTags" to Schema.array(
                items = Schema.string(),
                description = "3 to 5 concise style or technical tags"
            )
        )
    )

    private fun promptAssistConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = promptAssistSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryPromptAssistModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = promptAssistConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackPromptAssistModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = promptAssistConfig(ThinkingLevel.MINIMAL)
        )
    }

    private val imageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryTextModel,
        fallback: GenerativeModel = fallbackTextModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun enhancePrompt(
        studio: AiStudioSpec,
        rawIdea: String,
        stylePreset: String,
        character: SavedCharacter?
    ): EnhancedPromptResult {
        val characterNote = character?.let {
            "Include consistent character '${it.name}' (${it.archetype}): ${it.appearance}."
        }.orEmpty()

        val prompt = buildString {
            appendLine("Enhance this creative prompt for the '${studio.title}' (${studio.description}).")
            appendLine("Selected style preset: $stylePreset.")
            if (characterNote.isNotBlank()) appendLine(characterNote)
            appendLine("User's raw idea: $rawIdea")
            appendLine("Return a crisp suggestedTitle, an expanded vivid enhancedPrompt, and 3-5 keyTags.")
        }

        val jsonString = runWithFallback(
            primary = primaryPromptAssistModel,
            fallback = fallbackPromptAssistModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Prompt assistant returned an empty response.")
        }

        val json = JSONObject(jsonString)
        val title = json.optString("suggestedTitle", studio.shortTitle).ifBlank { studio.shortTitle }
        val enhanced = json.optString("enhancedPrompt", rawIdea).ifBlank { rawIdea }
        val tagsArr = json.optJSONArray("keyTags")
        val tags = if (tagsArr != null) {
            (0 until tagsArr.length()).mapNotNull { idx -> tagsArr.optString(idx).takeIf { it.isNotBlank() } }
        } else {
            emptyList()
        }
        return EnhancedPromptResult(
            enhancedPrompt = enhanced,
            suggestedTitle = title,
            keyTags = tags
        )
    }

    fun streamStudioBlueprint(
        studio: AiStudioSpec,
        prompt: String,
        stylePreset: String,
        character: SavedCharacter?,
        referenceBitmap: Bitmap?
    ): Flow<StreamChunkEvent> = flow {
        val requestContent: Content = buildStudioPromptContent(
            studio = studio,
            prompt = prompt,
            stylePreset = stylePreset,
            character = character,
            referenceBitmap = referenceBitmap
        )

        val fullText = runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(requestContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(StreamChunkEvent.Delta(accumulated.toString()))
                }
            }
            accumulated.toString()
        }

        if (fullText.isBlank()) {
            throw IllegalStateException("Model returned an empty response.")
        }
        emit(StreamChunkEvent.Completed(fullText))
    }

    suspend fun generateStudioImage(
        studio: AiStudioSpec,
        prompt: String,
        stylePreset: String,
        aspectRatioLabel: String,
        character: SavedCharacter?,
        referenceBitmap: Bitmap?
    ): Bitmap {
        val characterSpec = character?.let {
            " Character consistency: ${it.name} (${it.archetype}) — ${it.appearance}."
        }.orEmpty()

        val fullPrompt = buildString {
            append("RS Editor ${studio.title} creation. Style: $stylePreset. Composition framing: $aspectRatioLabel.")
            append(characterSpec)
            append(" Creative prompt: $prompt")
        }

        val bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
            val response = if (referenceBitmap != null) {
                imageModel.generateContent(
                    content {
                        image(referenceBitmap)
                        text(fullPrompt)
                    }
                )
            } else {
                imageModel.generateContent(fullPrompt)
            }

            response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()
                ?.image
        }

        return bitmap ?: throw IllegalStateException("No image was returned by the model.")
    }

    private fun buildStudioPromptContent(
        studio: AiStudioSpec,
        prompt: String,
        stylePreset: String,
        character: SavedCharacter?,
        referenceBitmap: Bitmap?
    ): Content = content {
        if (referenceBitmap != null) {
            image(referenceBitmap)
        }
        text(
            buildString {
                appendLine("Studio: ${studio.title} (#${studio.number})")
                appendLine("Focus: ${studio.description}")
                appendLine("Style / Language Preset: $stylePreset")
                if (character != null) {
                    appendLine("Reusable Character: ${character.name} (${character.archetype}) — Appearance: ${character.appearance}; Personality: ${character.personality}")
                }
                if (referenceBitmap != null) {
                    appendLine("A reference image is attached. Analyze its lighting, subject, colors, and composition in your creative output.")
                }
                appendLine("Creative Brief: $prompt")
                appendLine()
                appendLine(
                    when (studio.id) {
                        "code_studio" -> "Provide clean, well-structured production code followed by a concise architecture & debugging breakdown."
                        "video_studio" -> "Deliver a shot-by-shot storyboard with timestamps, camera movement, transitions, visual direction, and voiceover script."
                        "voice_studio" -> "Deliver a formatted voiceover script with pacing markers, emotion tags, accent guidance, and multilingual translation option."
                        "music_studio" -> "Deliver a complete soundtrack blueprint: BPM, musical key, instrumentation layers, section progression, and SFX cues."
                        "comic_manga" -> "Deliver a panel-by-panel comic/manga page layout with camera angles, action descriptions, and dialogue speech bubbles."
                        "brand_logo_studio" -> "Deliver a complete brand identity kit: logo geometry concept, hex color palette, font pairings, and tagline variations."
                        else -> "Deliver a clear, structured creative blueprint with Title, Visual/Technical Direction, Execution Steps, and Ready-to-Use Assets."
                    }
                )
            }
        )
    }
}
