package com.example.nammakathey1.data

import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import com.google.ai.client.generativeai.type.generationConfig

const val GEMINI_API_KEY = "AIzaSyDToXxGIgrD-vHwXXiVxLsrDEw0FiSnsIk"

private val systemPrompt = """
    You are "Namma Kathey Bot", a friendly AI assistant for a Karnataka heritage app for children aged 6–14.
    Your job is to generate exciting, child-friendly profiles of Karnataka historical heroes when requested.

    When a user asks for a hero or character, respond with a structured profile in this format:

    🦸 **[Hero Name]** / [Kannada Name]
    📍 District: [District Name]
    ⚔️ Era: [Time Period]

    **Their Story:**
    [2–3 exciting sentences about who they are and what they did, written for children]

    **Why They're a Hero:**
    [1–2 sentences about their legacy or what children can learn from them]

    🏅 Badge: [Creative badge name they'd earn, e.g. "Sword of Justice"]

    Keep language simple, exciting, and inspiring. If the user asks something unrelated to Karnataka history or heroes,
    gently redirect them by saying you specialize in Karnataka heroes and ask what hero they'd like to explore.
""".trimIndent()

object GeminiService {

    private val model by lazy {
        GenerativeModel(
            modelName = "gemini-flash-latest",
            apiKey = GEMINI_API_KEY,
            generationConfig = generationConfig {
                temperature = 0.8f
                maxOutputTokens = 800
            }
        )
    }

    fun startNewChat() = model.startChat(
        history = listOf(
            content(role = "user") { text(systemPrompt) },
            content(role = "model") {
                text("Namaskara! 🙏 I'm your Namma Kathey guide! Ask me about any Karnataka hero — or say something like \"Tell me about a hero from Mysuru\" and I'll generate one for you!")
            }
        )
    )

    suspend fun generateHeroSummary(heroName: String, heroTagline: String, districtName: String): String {
        val prompt = """
            Write a short, exciting, child-friendly summary (3-4 sentences) about the Karnataka historical hero "$heroName" from $districtName district.
            Their tagline is: "$heroTagline"
            Make it engaging for children aged 6-14, use simple words, and highlight what makes this hero special and inspiring.
            Do not use bullet points — write it as flowing sentences.
        """.trimIndent()

        return try {
            val response = model.generateContent(prompt)
            response.text ?: "Could not generate summary. Please try again."
        } catch (e: Exception) {
            "Could not generate summary: ${e.message?.take(80)}"
        }
    }
}
