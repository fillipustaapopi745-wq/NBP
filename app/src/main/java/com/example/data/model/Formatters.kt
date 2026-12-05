package com.example.data.model

import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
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

    fun formatShortTimestamp(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return "Just now"
        val diffMillis = (System.currentTimeMillis() - date.time).coerceAtLeast(0L)
        val minutes = diffMillis / 60_000L
        val hours = diffMillis / 3_600_000L
        val days = diffMillis / 86_400_000L
        return when {
            minutes < 1L -> "Just now"
            minutes < 60L -> "${minutes}m ago"
            hours < 24L -> "${hours}h ago"
            days < 7L -> "${days}d ago"
            else -> SimpleDateFormat("d MMM", Locale.US).format(date)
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
