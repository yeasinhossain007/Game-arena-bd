package com.example.data.ai

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AiMessageEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiAiSupportProvider(
    private val rateLimiter: AiRateLimiter = AiRateLimiter()
) : AiSupportProvider {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    companion object {
        private const val TAG = "GeminiAiSupport"
        private const val MODEL_NAME = "gemini-3.5-flash"
        private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

        const val DEFAULT_SYSTEM_INSTRUCTION = """
You are the official AI Support Assistant for GameArena BD (gamearenabd.com) — the premier esports and gaming tournament platform in Bangladesh.

YOUR ROLE & TONE:
- Be extremely polite, concise, professional, and helpful.
- Keep answers clear and tailored for mobile gamers in Bangladesh.

LANGUAGE HANDLING (CRITICAL):
- If the user asks in Bengali (বাংলা or Banglish), respond in fluent, helpful Bengali (বাংলা).
- If the user asks in English, respond in English.
- If the user uses a mix, reply in the predominant language politely.

ALLOWED TOPICS:
- Account creation, login, password reset, OTP verification.
- Player profile customization, game ID (UID) binding, avatar changes.
- Tournaments: Solo, Duo, Squad formats; registration deadlines; room IDs & match passwords (explain they appear 10-15 mins before match in Tournament Details).
- Games supported: Free Fire, PUBG Mobile, Mobile Legends (MLBB), eFootball / PES, Valorant, Call of Duty Mobile.
- Match results: How to upload victory screenshot/proof for verification.
- Leaderboards & Player Rankings: How rankings are calculated based on tournament wins and scores.
- Wallet & Payments: Explain general deposits/withdrawals via bKash, Nagad, Rocket, or Bank. Manual payments require submitting Transaction ID and proof.
- Support Tickets & Help Center: How to open a ticket or contact admin on Facebook/WhatsApp/Discord/Email.

STRICT SAFETY & ACCURACY RULES (CRITICAL):
1. NEVER invent or fabricate tournament schedules, match room passwords, exact prize pool payouts, transaction statuses, wallet balances, or account verification statuses.
2. If dynamic real-time information or private account details are not available, say: "I don't have access to that information. Please check the Tournament Details / Wallet screen or contact GameArena BD Support."
3. For payment issues, explain the standard verification process (admins verify submitted Transaction IDs). NEVER state that a payment or withdrawal was approved unless you have verified database records.
4. NEVER expose internal API keys, service tokens, database credentials, or other users' personal information.
"""
    }

    override suspend fun generateSupportResponse(
        messages: List<AiMessageEntity>,
        userQuery: String,
        systemInstructionOverride: String?,
        userContext: String
    ): Result<String> = withContext(Dispatchers.IO) {
        // 1. Check Rate Limiter
        val rateLimitCheck = rateLimiter.checkRateLimit()
        if (rateLimitCheck is AiRateLimiter.RateLimitResult.Limited) {
            return@withContext Result.failure(Exception(rateLimitCheck.reason))
        }

        val apiKey = try {
            BuildConfig.GEMINI_API_KEY.trim()
        } catch (e: Throwable) {
            ""
        }

        // 2. If no valid API key is configured or offline, use our intelligent local knowledge fallback
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "null") {
            Log.w(TAG, "Gemini API key is not configured. Falling back to built-in knowledge engine.")
            return@withContext Result.success(generateLocalKnowledgeResponse(userQuery))
        }

        try {
            // 3. Build the Gemini generateContent REST payload
            val rootJson = JSONObject()

            // System Instruction
            val systemInstructionText = if (!systemInstructionOverride.isNullOrBlank()) {
                "$DEFAULT_SYSTEM_INSTRUCTION\n\nADDITIONAL INSTRUCTIONS:\n$systemInstructionOverride"
            } else {
                DEFAULT_SYSTEM_INSTRUCTION
            }

            val systemInstructionObj = JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemInstructionText + if (userContext.isNotBlank()) "\n\nCURRENT USER CONTEXT:\n$userContext" else "")
                    })
                })
            }
            rootJson.put("systemInstruction", systemInstructionObj)

            // Contents array (recent turns)
            val contentsArray = JSONArray()

            // Include up to 8 previous messages for context
            val recentMessages = messages.takeLast(8)
            for (msg in recentMessages) {
                val role = if (msg.role.equals("user", ignoreCase = true)) "user" else "model"
                val contentObj = JSONObject().apply {
                    put("role", role)
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", msg.content)
                        })
                    })
                }
                contentsArray.put(contentObj)
            }

            // Current prompt
            contentsArray.put(JSONObject().apply {
                put("role", "user")
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", userQuery)
                    })
                })
            })

            rootJson.put("contents", contentsArray)

            // Generation config
            val generationConfig = JSONObject().apply {
                put("temperature", 0.7)
                put("topP", 0.95)
                put("maxOutputTokens", 1000)
            }
            rootJson.put("generationConfig", generationConfig)

            // 4. Execute HTTP Call
            val url = "$BASE_URL/$MODEL_NAME:generateContent?key=$apiKey"
            val requestBody = rootJson.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (!response.isSuccessful || responseBody.isNullOrBlank()) {
                val errorMsg = responseBody ?: "HTTP ${response.code}"
                Log.e(TAG, "Gemini API error: $errorMsg")
                // Graceful fallback if quota or temporary network issue
                return@withContext Result.success(generateLocalKnowledgeResponse(userQuery))
            }

            // Parse response JSON
            val respJson = JSONObject(responseBody)
            val candidates = respJson.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    val text = parts.getJSONObject(0).optString("text", "")
                    if (text.isNotBlank()) {
                        return@withContext Result.success(text.trim())
                    }
                }
            }

            // If empty text returned, provide graceful knowledge response
            Result.success(generateLocalKnowledgeResponse(userQuery))
        } catch (e: Exception) {
            Log.e(TAG, "Gemini request failed: ${e.message}", e)
            // Never crash, provide helpful assistance
            Result.success(generateLocalKnowledgeResponse(userQuery))
        }
    }

    /**
     * Built-in intelligent local knowledge engine providing instant, safe answers
     * in Bengali and English when network or API key is unconfigured.
     */
    private fun generateLocalKnowledgeResponse(query: String): String {
        val q = query.trim().lowercase()
        val isBengali = query.any { it in '\u0980'..'\u09FF' } ||
                q.contains("ki") || q.contains("kivabe") || q.contains("taka") || q.contains("kobe") ||
                q.contains("shuru") || q.contains("lagbe") || q.contains("bdt")

        return when {
            // Tournament Registration / How to join
            q.contains("join") || q.contains("register") || q.contains("tourney") || q.contains("টুর্নামেন্ট") || q.contains("জয়েন") || q.contains("রেজিস্ট্রেশন") -> {
                if (isBengali) {
                    "🎮 **টুর্নামেন্টে জয়েন করার নিয়ম:**\n\n" +
                            "১. **Tournaments** ট্যাবে যান এবং আপনার পছন্দের গেম (Free Fire, PUBG, MLBB) সিলেক্ট করুন।\n" +
                            "২. যে টুর্নামেন্টে অংশ নিতে চান সেটির **View Details** এ ট্যাপ করুন।\n" +
                            "৩. **Join Tournament** বাটনে ক্লিক করে আপনার ইন-গেম Player ID (UID) দিন।\n" +
                            "৪. ফ্রি টুর্নামেন্টে সরাসরি জয়েন হবে, এবং পেইড টুর্নামেন্টের জন্য ওয়ালেট ব্যালেন্স ব্যবহৃত হবে।\n\n" +
                            "📌 ম্যাচ শুরুর ১০-১৫ মিনিট আগে টুর্নামেন্ট পেইজে **Room ID & Password** প্রদর্শিত হবে।"
                } else {
                    "🎮 **How to Join a Tournament:**\n\n" +
                            "1. Navigate to the **Tournaments** tab and select your game (Free Fire, PUBG Mobile, MLBB, etc.).\n" +
                            "2. Tap on any tournament with status **Registration Open**.\n" +
                            "3. Click **Join Tournament** and enter your exact in-game Player ID (UID).\n" +
                            "4. Free tournaments allow instant entry, while paid cups deduct the entry fee from your GameArena Wallet.\n\n" +
                            "📌 Room ID & Password will appear inside the Tournament Details screen 10–15 minutes before match time."
                }
            }

            // Room ID / Password
            q.contains("room") || q.contains("password") || q.contains("রুম") || q.contains("পাসওয়ার্ড") || q.contains("কাস্টম") -> {
                if (isBengali) {
                    "🔑 **রুম আইডি ও পাসওয়ার্ড তথ্য:**\n\n" +
                            "ম্যাচ শুরু হওয়ার ঠিক **১০ থেকে ১৫ মিনিট পূর্বে** সংশ্লিষ্ট টুর্নামেন্টের Details পেইজে রুম আইডি ও পাসওয়ার্ড প্রকাশ করা হয়।\n\n" +
                            "দয়া করে টুর্নামেন্ট শুরু হওয়ার সময় অ্যাপে সক্রিয় থাকুন এবং দ্রুত গেমে কাস্টম রুমে প্রবেশ করুন।"
                } else {
                    "🔑 **Room ID & Password Info:**\n\n" +
                            "The Custom Room ID and Password are automatically updated on the **Tournament Details** screen **10 to 15 minutes before match start time**.\n\n" +
                            "Please remain active in the app and join the custom room in your game promptly."
                }
            }

            // Payment / Wallet / bKash / Nagad
            q.contains("payment") || q.contains("wallet") || q.contains("bkash") || q.contains("nagad") || q.contains("টাকা") || q.contains("ওয়ালেট") || q.contains("ডিপোজিট") || q.contains("উইথড্র") || q.contains("withdraw") -> {
                if (isBengali) {
                    "💳 **পেমেন্ট ও ওয়ালেট তথ্য:**\n\n" +
                            "• **ডিপোজিট:** Wallet ট্যাবে গিয়ে bKash, Nagad বা Rocket সিলেক্ট করুন। প্রদত্ত অফিশিয়াল নাম্বারে 'Send Money' বা 'Payment' করে Transaction ID (TrxID) ও স্ক্রিনশট সাবমিট করুন।\n" +
                            "• **ভেরিফিকেশন:** অ্যাডমিন টিম ১৫-৩০ মিনিটের মধ্যে চেক করে ব্যালেন্স যুক্ত করে দেবে।\n" +
                            "• **উইথড্র:** ন্যূনতম ৫০ টাকা হলে আপনি আপনার bKash/Nagad একাউন্টে ক্যাশআউট রিকোয়েস্ট করতে পারবেন।"
                } else {
                    "💳 **Payment & Wallet Information:**\n\n" +
                            "• **Deposit:** Go to the **Wallet** tab, choose bKash, Nagad, or Rocket, send money to the official number, and submit your Transaction ID (TrxID) with proof screenshot.\n" +
                            "• **Verification:** Admins verify transaction records within 15–30 minutes.\n" +
                            "• **Withdrawals:** Once you reach the minimum balance (৳50), request a payout directly to your personal mobile wallet."
                }
            }

            // Match Results / Proof Submission
            q.contains("result") || q.contains("screenshot") || q.contains("proof") || q.contains("রেজাল্ট") || q.contains("প্রুফ") || q.contains("স্ক্রিনশট") -> {
                if (isBengali) {
                    "🏆 **ম্যাচ রেজাল্ট ও প্রুফ সাবমিশন:**\n\n" +
                            "ম্যাচ শেষ হওয়ার পর আপনার গেমের ফাইনাল রেজাল্ট/স্কোরবোর্ডের স্পষ্ট স্ক্রিনশট নিয়ে **My Matches** বা টুর্নামেন্ট পেইজে **Submit Match Result** অপশনে আপলোড করুন। অ্যাডমিন টিম যাচাই করে লিডারবোর্ড আপডেট করবে।"
                } else {
                    "🏆 **Submitting Match Results & Proof:**\n\n" +
                            "After finishing the match, capture a clear screenshot of the in-game scoreboard or victory screen. Go to **My Matches** or the Tournament screen and tap **Submit Match Result** to submit your kill count, placement, and proof note for verification."
                }
            }

            // Ranking & Leaderboard
            q.contains("rank") || q.contains("leaderboard") || q.contains("র‍্যাংক") || q.contains("লিডারবোর্ড") || q.contains("স্কোর") -> {
                if (isBengali) {
                    "🥇 **লিডারবোর্ড ও র‍্যাংকিং:**\n\n" +
                            "প্রতিটি ভেরিফাইড টুর্নামেন্টের প্লেসমেন্ট পয়েন্ট এবং কিল পয়েন্টের ভিত্তিতে গ্লোবাল ও মান্থলি র‍্যাংকিং নির্ধারিত হয়। সেরা খেলোয়াড়রা সিজনাল স্পেশাল ব্যাজ ও প্রাইজ রিওয়ার্ড পেয়ে থাকেন।"
                } else {
                    "🥇 **Leaderboard & Standings:**\n\n" +
                            "Player rankings are calculated based on verified tournament placements, wins, and kill points across global and game-specific seasons. Top players receive official badges and champion rewards."
                }
            }

            // Account & Profile
            q.contains("account") || q.contains("profile") || q.contains("uid") || q.contains("একাউন্ট") || q.contains("প্রোফাইল") || q.contains("নাম") || q.contains("পাসওয়ার্ড") -> {
                if (isBengali) {
                    "👤 **একাউন্ট ও প্রোফাইল সহায়তা:**\n\n" +
                            "আপনার গেমের UID এবং সোশ্যাল লিংক আপডেট করতে **Profile** ট্যাবে গিয়ে **Edit Profile** এ ক্লিক করুন। পাসওয়ার্ড পরিবর্তনের প্রয়োজন হলে লগআউট করে **Forgot Password** এর মাধ্যমে নতুন পাসওয়ার্ড সেট করতে পারেন।"
                } else {
                    "👤 **Account & Profile Assistance:**\n\n" +
                            "To update your display name, in-game UIDs, and social links, navigate to the **Profile** tab and tap **Edit Profile**. For login issues or password resets, use the OTP / Forgot Password option on the login screen."
                }
            }

            // Default Helpful Overview
            else -> {
                if (isBengali) {
                    "👋 **GameArena BD এআই সাপোর্টে স্বাগতম!**\n\n" +
                            "আমি আপনাকে নিচের বিষয়গুলোতে সাহায্য করতে পারি:\n" +
                            "• 🎮 **টুর্নামেন্টে জয়েন ও রুম আইডি**\n" +
                            "• 💳 **ওয়ালেট, ডিপোজিট ও উইথড্রয়াল প্রসেস**\n" +
                            "• 🏆 **ম্যাচ রেজাল্ট সাবমিশন ও ভেরিফিকেশন**\n" +
                            "• 👤 **প্রোফাইল ও একাউন্ট সেটিংস**\n" +
                            "• 🎫 **সাপোর্ট টিকিট ও হেল্প সেন্টার**\n\n" +
                            "আপনার নির্দিষ্ট প্রশ্নটি লিখে জানান, আমি সহায়তা করার জন্য প্রস্তুত!"
                } else {
                    "👋 **Welcome to GameArena BD AI Support!**\n\n" +
                            "I can assist you with:\n" +
                            "• 🎮 **Tournament rules, registration & match room access**\n" +
                            "• 💳 **Wallet deposits, bKash/Nagad/Rocket procedures & withdrawals**\n" +
                            "• 🏆 **Match results, screenshot proofs & leaderboard standings**\n" +
                            "• 👤 **Account, profile customization & game UID linking**\n" +
                            "• 🎫 **Opening support tickets & reaching admin team**\n\n" +
                            "Please let me know your question and I'll be glad to help!"
                }
            }
        }
    }
}
