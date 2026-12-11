package com.example.data.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

object Formatters {
    fun formatCurrencyNamb(amount: Long, period: String = "total"): String {
        if (period == "poa" || amount <= 0L) return "POA"
        val formatter = NumberFormat.getIntegerInstance(Locale.US)
        val formatted = formatter.format(amount)
        return when (period) {
            "monthly" -> "N$ $formatted/mo"
            else -> "N$ $formatted"
        }
    }

    fun formatCompactNamb(amount: Long, period: String = "total"): String {
        if (period == "poa" || amount <= 0L) return "POA"
        val base = when {
            amount >= 1_000_000L -> {
                val millions = amount / 1_000_000.0
                if (millions % 1.0 == 0.0) {
                    "N$ ${millions.toLong()}M"
                } else {
                    String.format(Locale.US, "N$ %.2fM", millions)
                }
            }
            amount >= 1_000L -> "N$ ${amount / 1_000L}k"
            else -> "N$ $amount"
        }
        return if (period == "monthly") "$base/mo" else base
    }

    fun straightLineDistanceKm(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun toIsoTimestamp(epochMillis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date(epochMillis))
    }

    fun parseIsoTimestampMillis(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        val trimmed = iso.trim()
        val normalized = normalizeIsoString(trimmed)
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in patterns) {
            val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = false
            }
            val parsed = runCatching { sdf.parse(normalized)?.time }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }

    private fun normalizeIsoString(raw: String): String {
        // Normalize PostgREST fractional seconds (e.g. .123456 -> .123) and Z / +00:00 offsets
        var s = raw.replace(" ", "T")
        val dotIndex = s.indexOf('.')
        if (dotIndex != -1) {
            var tzStart = s.indexOfAny(charArrayOf('Z', '+', '-'), startIndex = dotIndex + 1)
            if (tzStart == -1) tzStart = s.length
            val frac = s.substring(dotIndex + 1, tzStart)
            val ms = frac.take(3).padEnd(3, '0')
            s = s.substring(0, dotIndex + 1) + ms + s.substring(tzStart)
        }
        if (s.endsWith("Z")) {
            s = s.dropLast(1) + "+0000"
        } else {
            // Convert +HH:MM or -HH:MM to +HHMM / -HHMM for SimpleDateFormat Z
            val tzRegex = Regex("([+-]\\d{2}):(\\d{2})$")
            s = tzRegex.replace(s, "$1$2")
        }
        return s
    }

    fun formatShortTimestamp(timestamp: String?): String {
        val millis = parseIsoTimestampMillis(timestamp) ?: return "Just now"
        val diffMillis = (System.currentTimeMillis() - millis).coerceAtLeast(0L)
        val minutes = diffMillis / 60_000L
        val hours = diffMillis / 3_600_000L
        val days = diffMillis / 86_400_000L
        return when {
            minutes < 1L -> "Just now"
            minutes < 60L -> "${minutes}m ago"
            hours < 24L -> "${hours}h ago"
            days < 7L -> "${days}d ago"
            else -> SimpleDateFormat("d MMM", Locale.US).format(Date(millis))
        }
    }

    fun formatExpiryStatus(listing: PropertyListing): String {
        if (listing.status == "sold") return "Sold"
        if (listing.status == "draft") return "Draft"
        if (listing.status == "archived") return "Archived"
        if (listing.isListingExpired()) return "Expired • Renew"
        val days = listing.remainingDays() ?: return "Active"
        return if (days <= 3) "Expiring • ${days}d left" else "Active • ${days}d left"
    }
}
