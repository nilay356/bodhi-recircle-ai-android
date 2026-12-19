package com.example.myapplication.data.remote.model

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.local.GamificationManager
import com.example.myapplication.data.remote.ChatRequest
import com.example.myapplication.data.remote.ChatMessage
import com.example.myapplication.data.remote.Content
import com.example.myapplication.data.remote.ImageUrl
import com.example.myapplication.data.remote.network.RetrofitClient
import com.example.myapplication.data.local.ScanHistory
import com.example.myapplication.data.local.ScanHistoryRepository
import com.example.myapplication.utils.ImageUtils
import com.google.gson.Gson
import java.net.SocketTimeoutException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NvidiaRepository @Inject constructor(
    private val scanHistoryRepository: ScanHistoryRepository,
    private val gamificationManager: GamificationManager
) {
    private val api = RetrofitClient.api
    private val gson = Gson()

    private companion object {
        const val TAG = "NVIDIA"
    }

    suspend fun analyzeImage(
        context: Context,
        imageUri: Uri,
    ): ScanResult {
        try {
            Log.d(TAG, "Starting image analysis")

            val bitmap = ImageUtils.uriToBitmap(context, imageUri)
            val base64 = ImageUtils.bitmapToBase64(bitmap)

            Log.d(TAG, "Base64 Length = ${base64.length}")

            val request = ChatRequest(
                model = "meta/llama-3.2-11b-vision-instruct",
                max_tokens = 512,
                messages = listOf(
                    ChatMessage(
                        role = "user",
                        content = listOf(
                            Content(
                                type = "text",
                                text = """
You are an environmental scientist and waste management expert AI.

Analyze the object in the image and evaluate its environmental impact.

Your job:
1. Identify the item.
2. Estimate material composition realistically.
3. Classify waste category.
4. Evaluate environmental impact.
5. Estimate decomposition time.
6. Provide practical recycling instructions.
7. Suggest reuse ideas.
8. Estimate carbon savings potential.
9. Assign an ecoScore from 0–10.

DECOMPOSITION TIME RULES (VERY IMPORTANT):
- NEVER respond with "unknown", "N/A", or leave it blank.
- If the item does not biodegrade (e.g. electronics, plastics, glass, metal),
  give a realistic long-term estimate instead, for example:
  "Electronics: 500-1000+ years (does not fully biodegrade, contains hazardous e-waste)"
  "Plastic: 450-1000 years"
  "Glass: 1 million+ years (effectively permanent)"
  "Metal/Aluminum: 80-200 years"
  "Paper/Cardboard: 2-6 weeks"
  "Organic/Food waste: 2-8 weeks"
- Always give your best scientific estimate, even if approximate.

SCORING RULES:
- 0–3 = Highly harmful / non-recyclable
- 4–6 = Moderate environmental impact
- 7–8 = Mostly recyclable or reusable
- 9–10 = Very eco-friendly or biodegradable

CRITICAL OUTPUT RULES:
- Respond ONLY with valid JSON.
- Do NOT use markdown.
- Do NOT include explanations outside JSON.
- Do NOT add any extra characters, braces, or text after the final closing brace.
- ecoScore must be an integer between 0 and 10.
- materialComposition percentages must total approximately 100.
- Be concise and factual.

STRICT JSON FORMAT (return EXACTLY this structure, nothing more):

{
  "itemName": "",
  "material": "",
  "wasteCategory": "",
  "environmentalImpact": "",
  "decompositionTime": "",
  "recyclingInstructions": "",
  "reuseIdeas": "",
  "carbonSavings": "",
  "ecoScore": 0,
  "materialComposition": {
    "material1": 0,
    "material2": 0,
    "material3": 0,
    "material4": 0,
    "material5": 0,
    "material6": 0,
    "material7": 0,
    "material8": 0,
    "material9": 0,
    "material10": 0
  }
}

Return ONLY the JSON object above, with no extra braces or text.
                                """.trimIndent()
                            ),
                            Content(
                                type = "image_url",
                                image_url = ImageUrl("data:image/jpeg;base64,$base64")
                            )
                        )
                    )
                )
            )

            Log.d(TAG, "Sending request to NVIDIA...")
            val start = System.currentTimeMillis()

            val response = api.analyzeImage(
                auth = "Bearer ${BuildConfig.NVIDIA_API_KEY}",
                request = request
            )

            val elapsed = (System.currentTimeMillis() - start) / 1000.0
            Log.d(TAG, "Response received in ${elapsed}s")

            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                Log.e(TAG, "HTTP ${response.code()}: $errorBody")
                throw Exception("API Error ${response.code()}: $errorBody")
            }

            val body = response.body() ?: throw Exception("Empty response body")
            val json = body.choices.firstOrNull()?.message?.content
                ?: throw Exception("No content in response")

            Log.d(TAG, "Raw response: $json")

            var result = try {
                gson.fromJson(json.trim(), ScanResult::class.java)
            } catch (e: Exception) {
                Log.e(TAG, "JSON Parse Error: ${e.message}", e)
                Log.d(TAG, "Attempting to extract data from text response...")
                extractScanResultFromText(json)
            }

            // Safety net: never let decompositionTime be blank/unknown in the UI
            result = result.copy(
                decompositionTime = normalizeDecompositionTime(
                    time = result.decompositionTime,
                    category = result.wasteCategory,
                    material = result.material
                )
            )

            // Save scan AND update gamification
            saveScanAndUpdateGamification(result, imageUri)

            return result

        } catch (e: SocketTimeoutException) {
            Log.e(TAG, "Request timed out", e)
            throw Exception("Request timed out. Please try again.")
        } catch (e: Exception) {
            Log.e(TAG, "Analysis failed", e)
            throw e
        }
    }

    /**
     * Ensures decompositionTime is never blank/unknown.
     * Falls back to a scientifically reasonable estimate based on
     * waste category / material if the AI didn't provide a usable value.
     */
    private fun normalizeDecompositionTime(time: String?, category: String, material: String): String {
        val cleaned = time?.trim().orEmpty()
        val isUsable = cleaned.isNotBlank() &&
                !cleaned.equals("unknown", ignoreCase = true) &&
                !cleaned.equals("n/a", ignoreCase = true) &&
                !cleaned.equals("not applicable", ignoreCase = true)

        if (isUsable) return cleaned

        val cat = category.lowercase()
        val mat = material.lowercase()

        return when {
            cat.contains("electronic") || mat.contains("electronic") ||
                    mat.contains("circuit") || mat.contains("battery") ->
                "500-1000+ years (does not fully biodegrade — e-waste)"

            mat.contains("plastic") -> "450-1000 years"

            mat.contains("glass") -> "1 million+ years (effectively permanent)"

            mat.contains("metal") || mat.contains("aluminum") || mat.contains("steel") ->
                "80-200 years"

            mat.contains("paper") || mat.contains("cardboard") -> "2-6 weeks"

            mat.contains("organic") || cat.contains("organic") || cat.contains("food") ->
                "2-8 weeks"

            else -> "Varies — contains mixed materials"
        }
    }

    private suspend fun saveScanAndUpdateGamification(result: ScanResult, imageUri: Uri) {
        withContext(Dispatchers.IO) {
            // Step 1: Save scan to history
            try {
                val scanHistory = ScanHistory(
                    itemName = result.itemName,
                    material = result.material,
                    wasteCategory = result.wasteCategory,
                    environmentalImpact = result.environmentalImpact,
                    decompositionTime = result.decompositionTime,
                    recyclingInstructions = result.recyclingInstructions,
                    reuseIdeas = result.reuseIdeas,
                    carbonSavings = result.carbonSavings,
                    ecoScore = result.ecoScore,
                    materialComposition = gson.toJson(result.materialComposition),
                    timestamp = System.currentTimeMillis(),
                    imageUri = imageUri.toString()
                )
                scanHistoryRepository.insertScan(scanHistory)
                Log.d(TAG, "✅ Scan saved: ${result.itemName}")
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to save scan: ${e.message}", e)
            }

            // Step 2: Update gamification
            try {
                Log.d(TAG, "🎮 Updating gamification...")
                gamificationManager.onScanCompleted(result.ecoScore, result.wasteCategory)
                Log.d(TAG, "✅ Gamification updated!")
            } catch (e: Exception) {
                Log.e(TAG, "❌ Failed to update gamification: ${e.message}", e)
            }

            // Step 3: Update home screen widget
            try {
                Log.d(TAG, "📱 Widget data ready for update")
            } catch (e: Exception) {
                Log.e(TAG, "❌ Widget update failed: ${e.message}", e)
            }
        }
    }

    private fun extractScanResultFromText(text: String): ScanResult {
        val jsonStart = text.indexOf("{")
        val jsonEnd = text.lastIndexOf("}") + 1

        if (jsonStart != -1 && jsonEnd > jsonStart) {
            try {
                val jsonString = text.substring(jsonStart, jsonEnd)
                return gson.fromJson(jsonString, ScanResult::class.java)
            } catch (e: Exception) {
                Log.e(TAG, "Could not extract JSON from text: ${e.message}")
            }
        }

        Log.d(TAG, "Using regex extraction fallback...")

        fun extractField(fieldName: String): String {
            // 1) Try strict JSON-style match first: "fieldName": "value"
            val jsonPattern = Regex("\"(?:$fieldName)\"\\s*:\\s*\"([^\"]*)\"")
            jsonPattern.find(text)?.let {
                val value = it.groupValues[1].trim()
                if (value.isNotBlank()) return value
            }

            // 2) Fallback to loose freeform text match
            val pattern = Regex("\\*?\\*?(?:$fieldName)\\*?\\*?[:\\s]+([^\\n,}]+)")
            return pattern.find(text)?.groupValues?.get(1)
                ?.trim()
                ?.replace(Regex("[\"*\\-]"), "")
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: "Unknown"
        }

        fun extractEcoScore(): Int {
            val pattern = Regex("(?:EcoScore|Eco Score|ecoScore)[\"\\s:]+([0-9]+)")
            return pattern.find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        }

        fun extractMaterialComposition(): Map<String, Int> {
            return try {
                val compPattern = Regex("\"materialComposition\"\\s*:\\s*\\{([^}]+)\\}")
                val compMatch = compPattern.find(text)
                if (compMatch != null) {
                    val compStr = compMatch.groupValues[1]
                    val materials = mutableMapOf<String, Int>()
                    val itemPattern = Regex("\"([^\"]+)\"\\s*:\\s*([0-9]+)")
                    itemPattern.findAll(compStr).forEach {
                        materials[it.groupValues[1]] = it.groupValues[2].toIntOrNull() ?: 0
                    }
                    materials
                } else {
                    emptyMap()
                }
            } catch (e: Exception) {
                emptyMap()
            }
        }

        return ScanResult(
            itemName = extractField("Item Name|itemName").take(100),
            material = extractField("Material|material").take(50),
            wasteCategory = extractField("Waste Category|wasteCategory").take(50),
            environmentalImpact = extractField("Environmental Impact|environmentalImpact").take(200),
            decompositionTime = extractField("Decomposition Time|decompositionTime").take(100),
            recyclingInstructions = extractField("Recycling Instructions|recyclingInstructions").take(200),
            reuseIdeas = extractField("Reuse Ideas|reuseIdeas").take(200),
            carbonSavings = extractField("Carbon Savings|carbonSavings").take(150),
            ecoScore = extractEcoScore(),
            materialComposition = extractMaterialComposition()
        )
    }
}