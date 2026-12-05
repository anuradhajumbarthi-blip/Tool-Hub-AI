package com.example.data.ai

import android.util.Log
import com.example.data.model.AiTool
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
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
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiSearchService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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

data class AiToolRecommendation(
    val toolId: String,
    val matchReason: String,
)

data class AiSearchResult(
    val summary: String,
    val workflowTip: String,
    val recommendations: List<AiToolRecommendation>,
)

class AiSearchService {
    private val searchSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "Concise 1-2 sentence overview addressing the user's goal."),
            "workflowTip" to Schema.string(description = "Practical 1-sentence tip on combining the recommended tools."),
            "recommendations" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "toolId" to Schema.string(description = "Exact ID from the provided catalog."),
                        "matchReason" to Schema.string(description = "Short, specific reason why this tool fits the query."),
                    ),
                ),
                description = "Top 1 to 5 matching tools ordered by relevance.",
            ),
        ),
    )

    private val systemPrompt = content {
        text(
            "You are the AI Tool Hub Discovery Engine. Given a user's goal and a JSON catalog of available AI tools, " +
                "select the best matching tools strictly using IDs from the provided catalog. Never invent tool IDs. " +
                "Prioritize free tools when the user asks for free options. Keep explanations sharp, modern, and practical.",
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = searchSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt,
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt,
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun searchToolsWithAi(
        userQuery: String,
        catalog: List<AiTool>,
    ): AiSearchResult {
        val compactCatalog = catalog.joinToString("\n") { tool ->
            "- id=${tool.id} | name=${tool.name} | category=${tool.category} | pricing=${tool.pricingModel} | tier=${tool.requiredTier} | tags=${tool.tags.joinToString(",")} | tagline=${tool.tagline}"
        }
        val prompt = """
            User goal: "$userQuery"
            
            Available AI Tool Hub Catalog:
            $compactCatalog
            
            Return the best matching tools from this catalog.
        """.trimIndent()

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI Search returned an empty response.")
        }

        val json = JSONObject(rawJson)
        val summary = json.optString("summary", "Here are the top AI tools matching your workflow.")
        val workflowTip = json.optString("workflowTip", "")
        val recsArray = json.optJSONArray("recommendations")
        val validIds = catalog.map { it.id }.toSet()
        val recommendations = buildList {
            if (recsArray != null) {
                for (i in 0 until recsArray.length()) {
                    val item = recsArray.optJSONObject(i) ?: continue
                    val id = item.optString("toolId")
                    val reason = item.optString("matchReason")
                    if (id in validIds) {
                        add(AiToolRecommendation(toolId = id, matchReason = reason))
                    }
                }
            }
        }

        return AiSearchResult(
            summary = summary,
            workflowTip = workflowTip,
            recommendations = recommendations,
        )
    }
}
