package com.example.data.repository

import android.util.Log
import com.example.data.model.ConstructionProject
import com.example.data.model.Conversation
import com.example.data.model.DirectMessage
import com.example.data.model.EnquiryLead
import com.example.data.model.FavouriteListing
import com.example.data.model.Formatters
import com.example.data.model.ListingComment
import com.example.data.model.ListingLike
import com.example.data.model.PropertyListing
import com.example.data.model.UserProfile
import com.example.data.remote.SupabaseClientProvider
import com.example.data.seed.NamibiaCatalogSeed
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.security.MessageDigest
import java.util.UUID

class MarketplaceRepository(
    private val client: SupabaseClient? = SupabaseClientProvider.clientOrNull()
) {
    private val mutationSignals = MutableSharedFlow<String>(extraBufferCapacity = 64)

    private fun requireClient(): SupabaseClient =
        client ?: throw IllegalStateException(
            "Supabase is not configured. Add SUPABASE_URL and SUPABASE_ANON_KEY in AI Studio Secrets."
        )

    private fun currentUidOrNull(): String? =
        runCatching { client?.auth?.currentUserOrNull()?.id }.getOrNull()

    private fun requireUserId(): String =
        currentUidOrNull() ?: throw IllegalStateException("Please sign in to perform this action.")

    private fun <T> observeTableWithRealtime(
        tableName: String,
        fetcher: suspend (SupabaseClient) -> T
    ): Flow<T> = callbackFlow {
        val sb = requireClient()
        suspend fun emitLatest() {
            try {
                trySend(fetcher(sb))
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.w(TAG, "Error fetching $tableName", e)
                close(e)
            }
        }

        emitLatest()

        val signalJob = mutationSignals
            .onEach { changedTable ->
                if (changedTable == tableName) {
                    emitLatest()
                }
            }
            .launchIn(this)

        val channel = runCatching {
            sb.channel("rt_${tableName}_${UUID.randomUUID().toString().take(8)}")
        }.getOrNull()

        val realtimeJob = if (channel != null) {
            val changeFlow = runCatching {
                channel.postgresChangeFlow<PostgresAction>(schema = "public") {
                    table = tableName
                }
            }.getOrNull()

            val collectorJob = changeFlow?.onEach {
                emitLatest()
            }?.launchIn(this)

            launch {
                runCatching { channel.subscribe() }
                    .onFailure { Log.w(TAG, "Realtime subscribe skipped for $tableName: ${it.message}") }
            }
            collectorJob
        } else {
            null
        }

        awaitClose {
            signalJob.cancel()
            realtimeJob?.cancel()
            if (channel != null) {
                CoroutineScope(SupervisorJob()).launch {
                    withContext(NonCancellable) {
                        runCatching { channel.unsubscribe() }
                    }
                }
            }
        }
    }

    fun observePublishedListings(): Flow<List<PropertyListing>> = flow {
        val sb = client
        if (sb == null) {
            emit(NamibiaCatalogSeed.baselineListings)
            return@flow
        }
        emitAll(
            observeTableWithRealtime("property_listings") { db ->
                val now = System.currentTimeMillis()
                val remote = db.from("property_listings")
                    .select {
                        filter { eq("status", "published") }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<PropertyListing>()
                    .filter { !it.isListingExpired(now) }
                (remote + NamibiaCatalogSeed.baselineListings)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAtEpochMillis() }
            }
        )
    }

    fun observeMyListings(userId: String): Flow<List<PropertyListing>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        emitAll(
            observeTableWithRealtime("property_listings") { db ->
                db.from("property_listings")
                    .select {
                        filter { eq("user_id", uid) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<PropertyListing>()
                    .sortedByDescending { it.createdAtEpochMillis() }
            }
        )
    }

    fun observePublishedProjects(): Flow<List<ConstructionProject>> = flow {
        val sb = client
        if (sb == null) {
            emit(NamibiaCatalogSeed.baselineProjects)
            return@flow
        }
        emitAll(
            observeTableWithRealtime("construction_projects") { db ->
                val remote = db.from("construction_projects")
                    .select {
                        filter { eq("status", "published") }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<ConstructionProject>()
                (remote + NamibiaCatalogSeed.baselineProjects)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAtEpochMillis() }
            }
        )
    }

    fun observeMyProjects(userId: String): Flow<List<ConstructionProject>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        emitAll(
            observeTableWithRealtime("construction_projects") { db ->
                db.from("construction_projects")
                    .select {
                        filter { eq("user_id", uid) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<ConstructionProject>()
                    .sortedByDescending { it.createdAtEpochMillis() }
            }
        )
    }

    fun observeFavourites(userId: String): Flow<List<FavouriteListing>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        emitAll(
            observeTableWithRealtime("favourite_listings") { db ->
                db.from("favourite_listings")
                    .select {
                        filter { eq("user_id", uid) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<FavouriteListing>()
            }
        )
    }

    fun observeEnquiries(userId: String): Flow<List<EnquiryLead>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        emitAll(
            observeTableWithRealtime("enquiries") { db ->
                db.from("enquiries")
                    .select {
                        filter { eq("user_id", uid) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<EnquiryLead>()
                    .sortedByDescending { it.createdAtEpochMillis() }
            }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        emitAll(
            observeTableWithRealtime("user_profiles") { db ->
                db.from("user_profiles")
                    .select {
                        filter { eq("user_id", uid) }
                    }
                    .decodeSingleOrNull<UserProfile>()
            }
        )
    }

    fun observeAllLikes(): Flow<List<ListingLike>> = flow {
        requireUserId()
        emitAll(
            observeTableWithRealtime("listing_likes") { db ->
                db.from("listing_likes")
                    .select()
                    .decodeList<ListingLike>()
            }
        )
    }

    fun observeCommentsForListing(listingId: String): Flow<List<ListingComment>> = flow {
        requireUserId()
        emitAll(
            observeTableWithRealtime("listing_comments") { db ->
                db.from("listing_comments")
                    .select {
                        filter { eq("listing_id", listingId) }
                        order("created_at", Order.DESCENDING)
                    }
                    .decodeList<ListingComment>()
                    .sortedByDescending { it.createdAtEpochMillis() }
            }
        )
    }

    fun observeAllCommentCounts(): Flow<Map<String, Int>> = flow {
        requireUserId()
        emitAll(
            observeTableWithRealtime("listing_comments") { db ->
                db.from("listing_comments")
                    .select()
                    .decodeList<ListingComment>()
            }.map { comments ->
                comments.groupingBy { it.listingId }.eachCount()
            }
        )
    }

    fun observeConversations(userId: String): Flow<List<Conversation>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        emitAll(
            observeTableWithRealtime("conversations") { db ->
                db.from("conversations")
                    .select {
                        filter { contains("participant_uids", listOf(uid)) }
                        order("updated_at", Order.DESCENDING)
                    }
                    .decodeList<Conversation>()
                    .sortedByDescending { it.updatedAtEpochMillis() }
            }
        )
    }

    fun observeMessages(conversationId: String, userId: String): Flow<List<DirectMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        emitAll(
            observeTableWithRealtime("direct_messages") { db ->
                db.from("direct_messages")
                    .select {
                        filter {
                            eq("conversation_id", conversationId)
                            contains("participant_uids", listOf(uid))
                        }
                        order("created_at", Order.ASCENDING)
                    }
                    .decodeList<DirectMessage>()
                    .sortedBy { it.createdAtEpochMillis() }
            }
        )
    }

    suspend fun toggleLike(listingId: String, currentlyLiked: Boolean): Result<Unit> {
        val uid = currentUidOrNull()
            ?: return Result.failure(IllegalStateException("Sign in required."))
        return try {
            val db = requireClient()
            if (currentlyLiked) {
                db.from("listing_likes").delete {
                    filter {
                        eq("listing_id", listingId.take(128))
                        eq("user_id", uid)
                    }
                }
            } else {
                db.from("listing_likes").upsert(
                    ListingLikeInsert(
                        listingId = listingId.take(128),
                        userId = uid
                    )
                ) {
                    onConflict = "listing_id,user_id"
                }
            }
            mutationSignals.tryEmit("listing_likes")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "toggleLike failed", e)
            Result.failure(e)
        }
    }

    suspend fun addComment(listingId: String, authorName: String, text: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val cleanText = text.trim()
            require(cleanText.length in 1..600) { "Comment must be 1 to 600 characters." }
            val cleanAuthor = authorName.trim().ifBlank { "NamBuild User" }.take(80)
            requireClient().from("listing_comments").insert(
                ListingCommentInsert(
                    listingId = listingId.take(128),
                    userId = uid,
                    authorName = cleanAuthor,
                    text = cleanText
                )
            )
            mutationSignals.tryEmit("listing_comments")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "addComment failed", e)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(commentId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(commentId.isNotBlank()) { "Comment ID required." }
            requireClient().from("listing_comments").delete {
                filter {
                    eq("id", commentId)
                    eq("user_id", uid)
                }
            }
            mutationSignals.tryEmit("listing_comments")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "deleteComment failed", e)
            Result.failure(e)
        }
    }

    suspend fun sendMessageForListing(
        listing: PropertyListing,
        senderName: String,
        text: String
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val db = requireClient()
            val cleanText = text.trim()
            require(cleanText.length in 1..1000) { "Message must be 1 to 1000 characters." }
            val recipientUid = listing.userId.takeIf { it.isNotBlank() && it != "catalog_seed" }
                ?: "provider_${listing.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32)}"
            require(recipientUid != uid) { "You cannot start a buyer chat on your own listing." }

            val participants = listOf(uid, recipientUid).sorted()
            val convId = deterministicConversationId(listing.id, participants[0], participants[1])
            val cleanSender = senderName.trim().ifBlank { "NamBuild User" }.take(80)
            val cleanRecipient = listing.providerName.trim().ifBlank { "Seller" }.take(80)

            val existing = db.from("conversations")
                .select { filter { eq("id", convId) } }
                .decodeSingleOrNull<Conversation>()

            if (existing == null) {
                db.from("conversations").insert(
                    ConversationInsert(
                        id = convId,
                        listingId = listing.id.take(128),
                        listingTitle = listing.title.take(120),
                        listingCity = listing.city.take(50),
                        participantUids = participants,
                        participantNames = mapOf(uid to cleanSender, recipientUid to cleanRecipient),
                        lastMessage = cleanText,
                        lastSenderId = uid
                    )
                )
            } else {
                db.from("conversations").update({
                    set("last_message", cleanText)
                    set("last_sender_id", uid)
                }) {
                    filter { eq("id", convId) }
                }
            }

            db.from("direct_messages").insert(
                DirectMessageInsert(
                    conversationId = convId,
                    senderId = uid,
                    senderName = cleanSender,
                    participantUids = participants,
                    text = cleanText
                )
            )
            mutationSignals.tryEmit("conversations")
            mutationSignals.tryEmit("direct_messages")
            Result.success(convId)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "sendMessageForListing failed", e)
            Result.failure(e)
        }
    }

    suspend fun replyInConversation(
        conversation: Conversation,
        senderName: String,
        text: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val db = requireClient()
            require(uid in conversation.participantUids) { "Not a participant in this conversation." }
            val cleanText = text.trim()
            require(cleanText.length in 1..1000) { "Message must be 1 to 1000 characters." }
            val cleanSender = senderName.trim().ifBlank { "NamBuild User" }.take(80)

            db.from("direct_messages").insert(
                DirectMessageInsert(
                    conversationId = conversation.id,
                    senderId = uid,
                    senderName = cleanSender,
                    participantUids = conversation.participantUids,
                    text = cleanText
                )
            )

            db.from("conversations").update({
                set("last_message", cleanText)
                set("last_sender_id", uid)
            }) {
                filter { eq("id", conversation.id) }
            }
            mutationSignals.tryEmit("direct_messages")
            mutationSignals.tryEmit("conversations")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "replyInConversation failed", e)
            Result.failure(e)
        }
    }

    private fun deterministicConversationId(listingId: String, uidA: String, uidB: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("${listingId}|${uidA}|${uidB}".toByteArray())
        val hex = digest.joinToString("") { "%02x".format(it) }
        return "conv_${hex.take(28)}"
    }

    suspend fun toggleFavourite(listing: PropertyListing, currentlySaved: Boolean): Result<Unit> {
        val uid = currentUidOrNull()
            ?: return Result.failure(IllegalStateException("Sign in required."))
        return try {
            val db = requireClient()
            if (currentlySaved) {
                db.from("favourite_listings").delete {
                    filter {
                        eq("user_id", uid)
                        eq("listing_id", listing.id)
                    }
                }
            } else {
                db.from("favourite_listings").upsert(
                    FavouriteListingInsert(
                        userId = uid,
                        listingId = listing.id,
                        title = listing.title.take(120),
                        city = listing.city.take(50),
                        region = listing.region.take(40),
                        priceAmount = listing.priceAmount.coerceAtLeast(0L)
                    )
                ) {
                    onConflict = "user_id,listing_id"
                }
            }
            mutationSignals.tryEmit("favourite_listings")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "toggleFavourite failed", e)
            Result.failure(e)
        }
    }

    suspend fun submitEnquiry(
        targetId: String,
        targetTitle: String,
        targetType: String,
        providerName: String,
        city: String,
        region: String,
        contactChannel: String,
        message: String
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(message.trim().length in 2..1500) { "Message must be between 2 and 1500 characters." }
            requireClient().from("enquiries").insert(
                EnquiryInsert(
                    userId = uid,
                    targetId = targetId.take(128),
                    targetTitle = targetTitle.take(120),
                    targetType = targetType,
                    providerName = providerName.take(100),
                    city = city.take(50),
                    region = region.take(40),
                    contactChannel = contactChannel,
                    message = message.trim().take(1500),
                    status = "new"
                )
            )
            mutationSignals.tryEmit("enquiries")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "submitEnquiry failed", e)
            Result.failure(e)
        }
    }

    suspend fun createListing(listing: PropertyListing): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(listing.title.trim().length in 3..120) { "Title must be 3 to 120 characters." }
            require(listing.description.trim().length in 5..2000) { "Description must be 5 to 2000 characters." }
            require(listing.suburb.trim().isNotEmpty()) { "Suburb is required." }
            require(listing.durationDays in 1L..365L) { "Duration must be between 1 and 365 days." }
            requireClient().from("property_listings").insert(listing.toInsertPayload(uid))
            mutationSignals.tryEmit("property_listings")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "createListing failed", e)
            Result.failure(e)
        }
    }

    suspend fun extendListingDuration(listingId: String, durationDays: Long): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank." }
            val safeDays = durationDays.coerceIn(1L, 365L)
            val nextExpiry = Formatters.toIsoTimestamp(System.currentTimeMillis() + safeDays * 86_400_000L)
            requireClient().from("property_listings").update({
                set("duration_days", safeDays)
                set("expires_at", nextExpiry)
                set("status", "published")
            }) {
                filter {
                    eq("id", listingId)
                    eq("user_id", uid)
                }
            }
            mutationSignals.tryEmit("property_listings")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "extendListingDuration failed", e)
            Result.failure(e)
        }
    }

    suspend fun updateListingStatus(listingId: String, newStatus: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank." }
            require(newStatus in listOf("published", "draft", "archived", "sold")) { "Invalid status." }
            requireClient().from("property_listings").update({
                set("status", newStatus)
            }) {
                filter {
                    eq("id", listingId)
                    eq("user_id", uid)
                }
            }
            mutationSignals.tryEmit("property_listings")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "updateListingStatus failed", e)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank." }
            requireClient().from("property_listings").delete {
                filter {
                    eq("id", listingId)
                    eq("user_id", uid)
                }
            }
            mutationSignals.tryEmit("property_listings")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "deleteListing failed", e)
            Result.failure(e)
        }
    }

    suspend fun createProject(project: ConstructionProject): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(project.title.trim().length in 3..120) { "Project title must be 3 to 120 characters." }
            require(project.description.trim().length in 5..2000) { "Description must be 5 to 2000 characters." }
            require(project.suburb.trim().isNotEmpty()) { "Suburb is required." }
            requireClient().from("construction_projects").insert(project.toInsertPayload(uid))
            mutationSignals.tryEmit("construction_projects")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "createProject failed", e)
            Result.failure(e)
        }
    }

    suspend fun saveUserProfile(
        displayName: String,
        companyName: String?,
        accountRole: String,
        region: String,
        city: String,
        isExistingProfile: Boolean
    ): Result<Unit> {
        val uid = currentUidOrNull()
            ?: return Result.failure(IllegalStateException("Sign in required."))
        return try {
            val cleanName = displayName.trim().ifBlank { "NamBuild Member" }.take(80)
            val cleanCompany = companyName?.trim()?.takeIf { it.isNotEmpty() }?.take(100)
            val db = requireClient()
            if (isExistingProfile) {
                db.from("user_profiles").update({
                    set("display_name", cleanName)
                    set("company_name", cleanCompany)
                    set("account_role", accountRole)
                    set("region", region)
                    set("city", city)
                }) {
                    filter { eq("user_id", uid) }
                }
            } else {
                db.from("user_profiles").upsert(
                    UserProfileUpsert(
                        userId = uid,
                        displayName = cleanName,
                        companyName = cleanCompany,
                        accountRole = accountRole,
                        region = region,
                        city = city,
                        verificationStatus = "email_verified"
                    )
                ) {
                    onConflict = "user_id"
                }
            }
            mutationSignals.tryEmit("user_profiles")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.e(TAG, "saveUserProfile failed", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "SupabaseRepo"
    }
}

@Serializable
private data class ListingLikeInsert(
    @SerialName("listing_id") val listingId: String,
    @SerialName("user_id") val userId: String
)

@Serializable
private data class ListingCommentInsert(
    @SerialName("listing_id") val listingId: String,
    @SerialName("user_id") val userId: String,
    @SerialName("author_name") val authorName: String,
    val text: String
)

@Serializable
private data class FavouriteListingInsert(
    @SerialName("user_id") val userId: String,
    @SerialName("listing_id") val listingId: String,
    val title: String,
    val city: String,
    val region: String,
    @SerialName("price_amount") val priceAmount: Long
)

@Serializable
private data class EnquiryInsert(
    @SerialName("user_id") val userId: String,
    @SerialName("target_id") val targetId: String,
    @SerialName("target_title") val targetTitle: String,
    @SerialName("target_type") val targetType: String,
    @SerialName("provider_name") val providerName: String,
    val city: String,
    val region: String,
    @SerialName("contact_channel") val contactChannel: String,
    val message: String,
    val status: String
)

@Serializable
private data class ConversationInsert(
    val id: String,
    @SerialName("listing_id") val listingId: String,
    @SerialName("listing_title") val listingTitle: String,
    @SerialName("listing_city") val listingCity: String,
    @SerialName("participant_uids") val participantUids: List<String>,
    @SerialName("participant_names") val participantNames: Map<String, String>,
    @SerialName("last_message") val lastMessage: String,
    @SerialName("last_sender_id") val lastSenderId: String
)

@Serializable
private data class DirectMessageInsert(
    @SerialName("conversation_id") val conversationId: String,
    @SerialName("sender_id") val senderId: String,
    @SerialName("sender_name") val senderName: String,
    @SerialName("participant_uids") val participantUids: List<String>,
    val text: String
)

@Serializable
private data class UserProfileUpsert(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("company_name") val companyName: String? = null,
    @SerialName("account_role") val accountRole: String,
    val region: String,
    val city: String,
    @SerialName("verification_status") val verificationStatus: String
)
