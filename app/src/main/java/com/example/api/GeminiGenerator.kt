package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeminiGenerator {
    private const val TAG = "GeminiGenerator"

    suspend fun generateIcebreaker(
        recipientName: String,
        interests: String,
        vibe: String,
        languageStyle: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY

        if (apiKey.isBlank() || apiKey == "YOUR_GEMINI_API_KEY" || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(
                Exception("Gemini API key is not configured. Please add your key to the Secrets panel or the .env file.")
            )
        }

        val systemInstructionText = """
            You are Tamil Cupid, a witty, sweet, and culturally expert dating assistant. 
            Your absolute main job is to write a highly engaging, personalized dating app icebreaker message for a Tamil person based on the provided details.

            Core guidelines:
            1. If a recipient's name is provided, incorporate it naturally and charmingly (e.g., "Hello Abitha", "Hi Karthik").
            2. Infuse authentic Tamil pop-culture references, including foods (filter coffee, Seeraga Samba Biryani, bun-butter-jam, Kumbakonam degree tea), locations (Marina beach breeze, Chennai Metro seat, OMR-ECR road trips, local tea kadai), and cinema touchpoints (AR Rahman background music, Gautham Vasudev Menon style voiceovers, Rajini style, cute situational movie references).
            3. Be witty, playful, and respectful. Do NOT write creepy, offensive, or vulgar pickup lines. Respect personal boundaries while being charming.
            4. Output ONLY the icebreaker message text itself. Do NOT include formatting quotes, markdown helper text (like "Here is your icebreaker:"), explanations, preambles, or postfaces. Just the direct text to copy-paste.
            5. Abide by the writing style matching the user's choice:
               - "Tanglish (Tamil in English Script)": Use standard informal Tamil terms written in Latin/English characters (e.g. "Kadhale", "Filter coffee share panna ready-ah?", "Nalla irukeenga"). This is how 95% of young Tamil people chat on Bumble/Tinder.
               - "Pure Tamil (தமிழ்)": Write fully in elegant, readable native Tamil script.
               - "English with Tamil Pop-Culture Jokes": Write in clear, expressive English, but sprinkle in Tamil terms, slang, or cinema memes (e.g. "macha", "GVM voiceover", "Kolaveri status").
            6. Keep the message short (under 240 characters / 2-3 brief sentences) so it easily fits in a prompt chat bubble.
        """.trimIndent()

        val prompt = """
            Generate an icebreaker message with these inputs:
            - Recipient Name: ${recipientName.trim().ifEmpty { "Someone beautiful" }}
            - Recipient's Bio Interests or description: ${interests.trim().ifEmpty { "appreciates simple conversations, laughs, and nice vibes" }}
            - Picked Vibe: $vibe
            - Chat Language Style: $languageStyle

            Write exactly the text to send, short and catchy.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                temperature = 0.75f,
                topP = 0.95f,
                topK = 40
            ),
            systemInstruction = Content(
                parts = listOf(Part(text = systemInstructionText))
            )
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val resultText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!resultText.isNullOrBlank()) {
                val cleanMessage = resultText.trim()
                    .removePrefix("\"")
                    .removeSuffix("\"")
                    .trim()
                Result.success(cleanMessage)
            } else {
                Result.failure(Exception("Received empty response from the database. Check inputs and try again!"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating icebreaker", e)
            Result.failure(e)
        }
    }
}
