package com.example.ui.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateTimeUtils {
    private val dhakaTimeZone: TimeZone = TimeZone.getTimeZone("Asia/Dhaka")

    fun formatDhakaDay(timeMillis: Long): String {
        val sdf = SimpleDateFormat("EEEE", Locale.US).apply {
            timeZone = dhakaTimeZone
        }
        return sdf.format(Date(timeMillis)).uppercase(Locale.US)
    }

    fun formatDhakaDate(timeMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.US).apply {
            timeZone = dhakaTimeZone
        }
        return sdf.format(Date(timeMillis))
    }

    fun formatDhakaDateShort(timeMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM", Locale.US).apply {
            timeZone = dhakaTimeZone
        }
        return sdf.format(Date(timeMillis))
    }

    fun formatDhakaTime(timeMillis: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.US).apply {
            timeZone = dhakaTimeZone
        }
        return sdf.format(Date(timeMillis))
    }

    fun formatFullDateTime(timeMillis: Long): String {
        val sdf = SimpleDateFormat("EEEE, dd MMM yyyy • hh:mm a", Locale.US).apply {
            timeZone = dhakaTimeZone
        }
        return sdf.format(Date(timeMillis))
    }

    fun formatTimeAgo(timeMillis: Long): String {
        val diff = System.currentTimeMillis() - timeMillis
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        return when {
            seconds < 60 -> "Just now"
            minutes < 60 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> formatDhakaDateShort(timeMillis)
        }
    }

    data class CountdownState(
        val label: String,
        val formattedTime: String,
        val isLive: Boolean = false,
        val isEnded: Boolean = false
    )

    fun calculateCountdown(startTimeMillis: Long, status: String): CountdownState {
        val now = System.currentTimeMillis()
        val diff = startTimeMillis - now

        if (status.equals("completed", ignoreCase = true) || status.equals("cancelled", ignoreCase = true)) {
            return CountdownState("STATUS", "TOURNAMENT ENDED", isLive = false, isEnded = true)
        }

        if (status.equals("live", ignoreCase = true) || (diff <= 0 && diff > -4 * 3600_000L)) {
            return CountdownState("LIVE NOW", "● MATCH IN PROGRESS", isLive = true, isEnded = false)
        }

        if (diff <= 0) {
            return CountdownState("STATUS", "MATCH CONCLUDED", isLive = false, isEnded = true)
        }

        val totalSeconds = diff / 1000
        val days = totalSeconds / 86400
        val hours = (totalSeconds % 86400) / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        val formatted = if (days > 0) {
            String.format(Locale.US, "%02dD %02dH %02dM %02dS", days, hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02dH %02dM %02dS", hours, minutes, seconds)
        }

        return CountdownState("STARTS IN", formatted, isLive = false, isEnded = false)
    }

    fun formatMatchTime(timeMillis: Long): String = formatFullDateTime(timeMillis)
}

fun formatMatchTime(timeMillis: Long): String = DateTimeUtils.formatMatchTime(timeMillis)
