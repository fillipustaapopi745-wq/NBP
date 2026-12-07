package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date
import kotlin.math.ceil

enum class PropertyCategory(val key: String, val label: String, val shortLabel: String) {
    ALL("all", "All", "All"),
    HOUSE("house", "House", "House"),
    APARTMENT("apartment", "Apartment", "Flat"),
    ERF_LAND("erf_land", "Erf / Land", "Land"),
    TOWNHOUSE("townhouse", "Townhouse", "Duplex"),
    COMMERCIAL("commercial", "Commercial", "Retail");

    companion object {
        fun fromKey(key: String?): PropertyCategory =
            entries.firstOrNull { it.key == key } ?: HOUSE
    }
}

enum class ListingType(val key: String, val label: String) {
    SALE("sale", "For Sale"),
    RENT("rent", "To Rent"),
    DEVELOPMENT("development", "New Build");

    companion object {
        fun fromKey(key: String?): ListingType =
            entries.firstOrNull { it.key == key } ?: SALE
    }
}

enum class ProjectStage(val key: String, val label: String) {
    CONCEPT("concept", "Concept"),
    PLANNING("planning", "Planning"),
    UNDER_CONSTRUCTION("under_construction", "Under Construction"),
    COMPLETED("completed", "Completed");

    companion object {
        fun fromKey(key: String?): ProjectStage =
            entries.firstOrNull { it.key == key } ?: PLANNING
    }
}

enum class AccountRole(val key: String, val label: String) {
    BUYER("buyer", "Buyer / Tenant"),
    AGENT("agent", "Estate Agent"),
    BUILDER("builder", "Construction Company"),
    DEVELOPER("developer", "Property Developer"),
    LANDLORD("landlord", "Landlord"),
    PRIVATE_SELLER("private_seller", "Private Seller");

    companion object {
        fun fromKey(key: String?): AccountRole =
            entries.firstOrNull { it.key == key } ?: BUYER
    }
}

@Keep
@IgnoreExtraProperties
data class PropertyListing(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val listingType: String = "sale",
    val propertyType: String = "house",
    val region: String = "Khomas",
    val city: String = "Windhoek",
    val suburb: String = "",
    val priceAmount: Long = 0L,
    val pricePeriod: String = "total",
    val bedrooms: Long = 0L,
    val bathrooms: Long = 0L,
    val parkingSpaces: Long = 0L,
    val floorAreaSqm: Long = 0L,
    val erfAreaSqm: Long = 0L,
    val furnished: Boolean = false,
    val providerName: String = "",
    val providerRole: String = "",
    val verificationLabel: String = "Business reviewed",
    val badgeLabel: String? = null,
    val latitude: Double = -22.5609,
    val longitude: Double = 17.0658,
    val durationDays: Long = 30L,
    val expiresAt: Timestamp? = null,
    val status: String = "published",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun remainingDays(nowMillis: Long = System.currentTimeMillis()): Int? {
        val expiryMillis = expiresAt?.toDate()?.time ?: return null
        val diff = expiryMillis - nowMillis
        if (diff <= 0L) return 0
        return ceil(diff / 86_400_000.0).toInt()
    }

    fun isListingExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (status == "sold") return false
        val expiryMillis = expiresAt?.toDate()?.time ?: return false
        return expiryMillis <= nowMillis
    }

    fun isListingExpiringSoon(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (status != "published" || isListingExpired(nowMillis)) return false
        val left = remainingDays(nowMillis) ?: return false
        return left in 1..3
    }

    fun toCreateMap(ownerUid: String): Map<String, Any> {
        val safeDays = durationDays.coerceIn(1L, 365L)
        val expiry = expiresAt ?: Timestamp(Date(System.currentTimeMillis() + safeDays * 86_400_000L))
        val raw = mutableMapOf<String, Any?>(
            "userId" to ownerUid,
            "title" to title.trim(),
            "description" to description.trim(),
            "listingType" to listingType,
            "propertyType" to propertyType,
            "region" to region,
            "city" to city,
            "suburb" to suburb.trim(),
            "priceAmount" to priceAmount,
            "pricePeriod" to pricePeriod,
            "bedrooms" to bedrooms,
            "bathrooms" to bathrooms,
            "parkingSpaces" to parkingSpaces,
            "floorAreaSqm" to floorAreaSqm,
            "erfAreaSqm" to erfAreaSqm,
            "furnished" to furnished,
            "providerName" to providerName.trim(),
            "providerRole" to providerRole.trim(),
            "verificationLabel" to verificationLabel,
            "badgeLabel" to badgeLabel?.takeIf { it.isNotBlank() },
            "latitude" to latitude,
            "longitude" to longitude,
            "durationDays" to safeDays,
            "expiresAt" to expiry,
            "status" to status,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        @Suppress("UNCHECKED_CAST")
        return raw.filterValues { it != null } as Map<String, Any>
    }
}

@Keep
@IgnoreExtraProperties
data class ConstructionProject(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val description: String = "",
    val builderName: String = "",
    val projectType: String = "Residential Development",
    val stage: String = "under_construction",
    val region: String = "Khomas",
    val city: String = "Windhoek",
    val suburb: String = "",
    val unitsAvailable: Long = 0L,
    val startingPriceAmount: Long = 0L,
    val estimatedCompletion: String = "",
    val areaSqm: Long = 0L,
    val status: String = "published",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(ownerUid: String): Map<String, Any> {
        return mapOf(
            "userId" to ownerUid,
            "title" to title.trim(),
            "description" to description.trim(),
            "builderName" to builderName.trim(),
            "projectType" to projectType.trim(),
            "stage" to stage,
            "region" to region,
            "city" to city,
            "suburb" to suburb.trim(),
            "unitsAvailable" to unitsAvailable,
            "startingPriceAmount" to startingPriceAmount,
            "estimatedCompletion" to estimatedCompletion.trim(),
            "areaSqm" to areaSqm,
            "status" to status,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class FavouriteListing(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val title: String = "",
    val city: String = "",
    val region: String = "",
    val priceAmount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EnquiryLead(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetId: String = "",
    val targetTitle: String = "",
    val targetType: String = "listing",
    val providerName: String = "",
    val city: String = "",
    val region: String = "",
    val contactChannel: String = "form",
    val message: String = "",
    val status: String = "new",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ListingLike(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val userId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ListingComment(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val userId: String = "",
    val authorName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val listingId: String = "",
    val listingTitle: String = "",
    val listingCity: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DirectMessage(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val companyName: String? = null,
    val accountRole: String = "buyer",
    val region: String = "Khomas",
    val city: String = "Windhoek",
    val verificationStatus: String = "email_verified",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class BuilderCompany(
    val id: String,
    val name: String,
    val specialty: String,
    val region: String,
    val primaryCity: String,
    val serviceCities: List<String>,
    val completedProjects: Int,
    val verificationLabel: String,
    val phoneNumber: String,
    val description: String
)
