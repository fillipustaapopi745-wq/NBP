package com.example.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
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

@Serializable
data class PropertyListing(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val title: String = "",
    val description: String = "",
    @SerialName("listing_type") val listingType: String = "sale",
    @SerialName("property_type") val propertyType: String = "house",
    val region: String = "Khomas",
    val city: String = "Windhoek",
    val suburb: String = "",
    @SerialName("price_amount") val priceAmount: Long = 0L,
    @SerialName("price_period") val pricePeriod: String = "total",
    val bedrooms: Long = 0L,
    val bathrooms: Long = 0L,
    @SerialName("parking_spaces") val parkingSpaces: Long = 0L,
    @SerialName("floor_area_sqm") val floorAreaSqm: Long = 0L,
    @SerialName("erf_area_sqm") val erfAreaSqm: Long = 0L,
    val furnished: Boolean = false,
    @SerialName("provider_name") val providerName: String = "",
    @SerialName("provider_role") val providerRole: String = "",
    @SerialName("verification_label") val verificationLabel: String = "Business reviewed",
    @SerialName("badge_label") val badgeLabel: String? = null,
    val latitude: Double = -22.5609,
    val longitude: Double = 17.0658,
    @SerialName("duration_days") val durationDays: Long = 30L,
    @SerialName("expires_at") val expiresAt: String? = null,
    val status: String = "published",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    fun remainingDays(nowMillis: Long = System.currentTimeMillis()): Int? {
        val expiryMillis = Formatters.parseIsoTimestampMillis(expiresAt) ?: return null
        val diff = expiryMillis - nowMillis
        if (diff <= 0L) return 0
        return ceil(diff / 86_400_000.0).toInt()
    }

    fun isListingExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (status == "sold") return false
        val expiryMillis = Formatters.parseIsoTimestampMillis(expiresAt) ?: return false
        return expiryMillis <= nowMillis
    }

    fun isListingExpiringSoon(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (status != "published" || isListingExpired(nowMillis)) return false
        val left = remainingDays(nowMillis) ?: return false
        return left in 1..3
    }

    fun createdAtEpochMillis(): Long =
        Formatters.parseIsoTimestampMillis(createdAt) ?: 0L

    fun toInsertPayload(ownerUid: String): PropertyListingInsert {
        val safeDays = durationDays.coerceIn(1L, 365L)
        val expiryIso = expiresAt ?: Formatters.toIsoTimestamp(
            System.currentTimeMillis() + safeDays * 86_400_000L
        )
        return PropertyListingInsert(
            userId = ownerUid,
            title = title.trim(),
            description = description.trim(),
            listingType = listingType,
            propertyType = propertyType,
            region = region,
            city = city,
            suburb = suburb.trim(),
            priceAmount = priceAmount,
            pricePeriod = pricePeriod,
            bedrooms = bedrooms,
            bathrooms = bathrooms,
            parkingSpaces = parkingSpaces,
            floorAreaSqm = floorAreaSqm,
            erfAreaSqm = erfAreaSqm,
            furnished = furnished,
            providerName = providerName.trim(),
            providerRole = providerRole.trim(),
            verificationLabel = verificationLabel,
            badgeLabel = badgeLabel?.takeIf { it.isNotBlank() },
            latitude = latitude,
            longitude = longitude,
            durationDays = safeDays,
            expiresAt = expiryIso,
            status = status
        )
    }
}

@Serializable
data class PropertyListingInsert(
    @SerialName("user_id") val userId: String,
    val title: String,
    val description: String,
    @SerialName("listing_type") val listingType: String,
    @SerialName("property_type") val propertyType: String,
    val region: String,
    val city: String,
    val suburb: String,
    @SerialName("price_amount") val priceAmount: Long,
    @SerialName("price_period") val pricePeriod: String,
    val bedrooms: Long,
    val bathrooms: Long,
    @SerialName("parking_spaces") val parkingSpaces: Long,
    @SerialName("floor_area_sqm") val floorAreaSqm: Long,
    @SerialName("erf_area_sqm") val erfAreaSqm: Long,
    val furnished: Boolean,
    @SerialName("provider_name") val providerName: String,
    @SerialName("provider_role") val providerRole: String,
    @SerialName("verification_label") val verificationLabel: String,
    @SerialName("badge_label") val badgeLabel: String? = null,
    val latitude: Double,
    val longitude: Double,
    @SerialName("duration_days") val durationDays: Long,
    @SerialName("expires_at") val expiresAt: String,
    val status: String
)

@Serializable
data class ConstructionProject(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    val title: String = "",
    val description: String = "",
    @SerialName("builder_name") val builderName: String = "",
    @SerialName("project_type") val projectType: String = "Residential Development",
    val stage: String = "under_construction",
    val region: String = "Khomas",
    val city: String = "Windhoek",
    val suburb: String = "",
    @SerialName("units_available") val unitsAvailable: Long = 0L,
    @SerialName("starting_price_amount") val startingPriceAmount: Long = 0L,
    @SerialName("estimated_completion") val estimatedCompletion: String = "",
    @SerialName("area_sqm") val areaSqm: Long = 0L,
    val status: String = "published",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    fun createdAtEpochMillis(): Long =
        Formatters.parseIsoTimestampMillis(createdAt) ?: 0L

    fun toInsertPayload(ownerUid: String): ConstructionProjectInsert = ConstructionProjectInsert(
        userId = ownerUid,
        title = title.trim(),
        description = description.trim(),
        builderName = builderName.trim(),
        projectType = projectType.trim(),
        stage = stage,
        region = region,
        city = city,
        suburb = suburb.trim(),
        unitsAvailable = unitsAvailable,
        startingPriceAmount = startingPriceAmount,
        estimatedCompletion = estimatedCompletion.trim(),
        areaSqm = areaSqm,
        status = status
    )
}

@Serializable
data class ConstructionProjectInsert(
    @SerialName("user_id") val userId: String,
    val title: String,
    val description: String,
    @SerialName("builder_name") val builderName: String,
    @SerialName("project_type") val projectType: String,
    val stage: String,
    val region: String,
    val city: String,
    val suburb: String,
    @SerialName("units_available") val unitsAvailable: Long,
    @SerialName("starting_price_amount") val startingPriceAmount: Long,
    @SerialName("estimated_completion") val estimatedCompletion: String,
    @SerialName("area_sqm") val areaSqm: Long,
    val status: String
)

@Serializable
data class FavouriteListing(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("listing_id") val listingId: String = "",
    val title: String = "",
    val city: String = "",
    val region: String = "",
    @SerialName("price_amount") val priceAmount: Long = 0L,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class EnquiryLead(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("target_id") val targetId: String = "",
    @SerialName("target_title") val targetTitle: String = "",
    @SerialName("target_type") val targetType: String = "listing",
    @SerialName("provider_name") val providerName: String = "",
    val city: String = "",
    val region: String = "",
    @SerialName("contact_channel") val contactChannel: String = "form",
    val message: String = "",
    val status: String = "new",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    fun createdAtEpochMillis(): Long =
        Formatters.parseIsoTimestampMillis(createdAt) ?: 0L
}

@Serializable
data class ListingLike(
    val id: String = "",
    @SerialName("listing_id") val listingId: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class ListingComment(
    val id: String = "",
    @SerialName("listing_id") val listingId: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("author_name") val authorName: String = "",
    val text: String = "",
    @SerialName("created_at") val createdAt: String? = null
) {
    fun createdAtEpochMillis(): Long =
        Formatters.parseIsoTimestampMillis(createdAt) ?: Long.MAX_VALUE
}

@Serializable
data class Conversation(
    val id: String = "",
    @SerialName("listing_id") val listingId: String = "",
    @SerialName("listing_title") val listingTitle: String = "",
    @SerialName("listing_city") val listingCity: String = "",
    @SerialName("participant_uids") val participantUids: List<String> = emptyList(),
    @SerialName("participant_names") val participantNames: Map<String, String> = emptyMap(),
    @SerialName("last_message") val lastMessage: String = "",
    @SerialName("last_sender_id") val lastSenderId: String = "",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
) {
    fun updatedAtEpochMillis(): Long =
        Formatters.parseIsoTimestampMillis(updatedAt) ?: 0L
}

@Serializable
data class DirectMessage(
    val id: String = "",
    @SerialName("conversation_id") val conversationId: String = "",
    @SerialName("sender_id") val senderId: String = "",
    @SerialName("sender_name") val senderName: String = "",
    @SerialName("participant_uids") val participantUids: List<String> = emptyList(),
    val text: String = "",
    @SerialName("created_at") val createdAt: String? = null
) {
    fun createdAtEpochMillis(): Long =
        Formatters.parseIsoTimestampMillis(createdAt) ?: Long.MAX_VALUE
}

@Serializable
data class UserProfile(
    @SerialName("user_id") val userId: String = "",
    @SerialName("display_name") val displayName: String = "",
    @SerialName("company_name") val companyName: String? = null,
    @SerialName("account_role") val accountRole: String = "buyer",
    val region: String = "Khomas",
    val city: String = "Windhoek",
    @SerialName("verification_status") val verificationStatus: String = "email_verified",
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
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
