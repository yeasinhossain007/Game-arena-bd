package com.example.data.ai

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Lightweight rate limiter to prevent user abuse of the AI Support feature.
 * Enforces a minimum interval between requests and a maximum request count within a sliding window.
 */
class AiRateLimiter(
    private val minIntervalMillis: Long = 2000L, // 2 seconds between consecutive taps
    private val maxRequestsPerMinute: Int = 12
) {
    private val lastRequestTimestamp = AtomicLong(0L)
    private val windowStartTimestamp = AtomicLong(System.currentTimeMillis())
    private val requestCountInWindow = AtomicInteger(0)

    sealed class RateLimitResult {
        data object Allowed : RateLimitResult()
        data class Limited(val reason: String) : RateLimitResult()
    }

    @Synchronized
    fun checkRateLimit(): RateLimitResult {
        val now = System.currentTimeMillis()

        // Check consecutive interval
        val timeSinceLast = now - lastRequestTimestamp.get()
        if (timeSinceLast < minIntervalMillis) {
            return RateLimitResult.Limited("Please wait a moment before sending another message.")
        }

        // Check sliding 1-minute window
        val windowDuration = now - windowStartTimestamp.get()
        if (windowDuration > 60_000L) {
            // Reset window
            windowStartTimestamp.set(now)
            requestCountInWindow.set(0)
        }

        if (requestCountInWindow.get() >= maxRequestsPerMinute) {
            val secondsRemaining = ((60_000L - windowDuration) / 1000).coerceAtLeast(1)
            return RateLimitResult.Limited("Rate limit reached. Please wait $secondsRemaining seconds before trying again.")
        }

        // Allow and update counters
        lastRequestTimestamp.set(now)
        requestCountInWindow.incrementAndGet()
        return RateLimitResult.Allowed
    }

    fun reset() {
        lastRequestTimestamp.set(0L)
        requestCountInWindow.set(0)
    }
}
