package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.ConstructionProject
import com.example.data.model.Conversation
import com.example.data.model.DirectMessage
import com.example.data.model.EnquiryLead
import com.example.data.model.FavouriteListing
import com.example.data.model.ListingComment
import com.example.data.model.ListingLike
import com.example.data.model.PropertyListing
import com.example.data.model.UserProfile
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.data.seed.NamibiaCatalogSeed
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.Date

class MarketplaceRepository(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth? = runCatching {
        if (db != null) Firebase.auth else null
    }.getOrNull()
) {
    constructor(context: Context) : this(
        db = if (com.example.data.remote.ensureFirebaseInitialized(context)) {
            FirebaseFirestore.getInstance(
                context.applicationContext.getString(R.string.firestore_database_id)
            )
        } else {
            null
        }
    )

    private fun requireDb(): FirebaseFirestore {
        return db
            ?: throw IllegalStateException("Firebase is not configured. Add app/google-services.json to enable cloud features.")
    }

    private fun requireUserId(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observePublishedListings(): Flow<List<PropertyListing>> = flow {
        val uid = auth?.currentUser?.uid
        val firestore = db
        if (firestore == null || uid.isNullOrBlank()) {
            emit(NamibiaCatalogSeed.baselineListings)
            return@flow
        }
        val path = "listings"
        emitAll(
            firestore.collection(path)
                .whereEqualTo("status", "published")
                .snapshots()
                .map { snapshot ->
                    val now = System.currentTimeMillis()
                    val remote = snapshot.toObjects(
                        PropertyListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).filter { !it.isListingExpired(now) }
                    (remote + NamibiaCatalogSeed.baselineListings)
                        .distinctBy { it.id }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyListings(userId: String): Flow<List<PropertyListing>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "listings"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PropertyListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePublishedProjects(): Flow<List<ConstructionProject>> = flow {
        val uid = auth?.currentUser?.uid
        val firestore = db
        if (firestore == null || uid.isNullOrBlank()) {
            emit(NamibiaCatalogSeed.baselineProjects)
            return@flow
        }
        val path = "projects"
        emitAll(
            firestore.collection(path)
                .whereEqualTo("status", "published")
                .snapshots()
                .map { snapshot ->
                    val remote = snapshot.toObjects(
                        ConstructionProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    (remote + NamibiaCatalogSeed.baselineProjects)
                        .distinctBy { it.id }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyProjects(userId: String): Flow<List<ConstructionProject>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "projects"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ConstructionProject::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeFavourites(userId: String): Flow<List<FavouriteListing>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/favourites"
        emitAll(
            requireDb().collection("users").document(uid).collection("favourites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FavouriteListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeEnquiries(userId: String): Flow<List<EnquiryLead>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/enquiries"
        emitAll(
            requireDb().collection("users").document(uid).collection("enquiries")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        EnquiryLead::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            requireDb().collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllLikes(): Flow<List<ListingLike>> = flow {
        val uid = requireUserId()
        val path = "listing_likes"
        emitAll(
            requireDb().collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ListingLike::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCommentsForListing(listingId: String): Flow<List<ListingComment>> = flow {
        val uid = requireUserId()
        val path = "listing_comments"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("listingId", listingId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ListingComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAllCommentCounts(): Flow<Map<String, Int>> = flow {
        val uid = requireUserId()
        val path = "listing_comments"
        emitAll(
            requireDb().collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ListingComment::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).groupingBy { it.listingId }.eachCount()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeConversations(userId: String): Flow<List<Conversation>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "conversations"
        emitAll(
            requireDb().collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Conversation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMessages(conversationId: String, userId: String): Flow<List<DirectMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "conversations/$conversationId/messages"
        emitAll(
            requireDb().collection("conversations").document(conversationId)
                .collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        DirectMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth?.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleLike(listingId: String, currentlyLiked: Boolean): Result<Unit> {
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required."))
        val safeListing = listingId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(80)
        val safeDocId = "${safeListing}_${uid}".take(128)
        val docPath = "listing_likes/$safeDocId"
        return try {
            val docRef = requireDb().collection("listing_likes").document(safeDocId)
            if (currentlyLiked) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "listingId" to listingId.take(128),
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlyLiked) OperationType.DELETE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun addComment(listingId: String, authorName: String, text: String): Result<Unit> {
        var docPath = "listing_comments"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim()
            require(cleanText.length in 1..600) { "Comment must be 1 to 600 characters." }
            val cleanAuthor = authorName.trim().ifBlank { "NamBuild User" }.take(80)
            val docRef = requireDb().collection("listing_comments").document()
            docPath = docRef.path
            val payload = mapOf(
                "listingId" to listingId.take(128),
                "userId" to uid,
                "authorName" to cleanAuthor,
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(commentId: String): Result<Unit> {
        val docPath = "listing_comments/$commentId"
        return try {
            requireUserId()
            require(commentId.isNotBlank()) { "Comment ID required." }
            requireDb().collection("listing_comments").document(commentId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendMessageForListing(
        listing: PropertyListing,
        senderName: String,
        text: String
    ): Result<String> {
        var docPath = "conversations"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim()
            require(cleanText.length in 1..1000) { "Message must be 1 to 1000 characters." }
            val recipientUid = listing.userId.takeIf { it.isNotBlank() && it != "catalog_seed" }
                ?: "provider_${listing.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(32)}"
            require(recipientUid != uid) { "You cannot start a buyer chat on your own listing." }

            val participants = listOf(uid, recipientUid).sorted()
            val convId = deterministicConversationId(listing.id, participants[0], participants[1])
            val cleanSender = senderName.trim().ifBlank { "NamBuild User" }.take(80)
            val cleanRecipient = listing.providerName.trim().ifBlank { "Seller" }.take(80)

            val convRef = requireDb().collection("conversations").document(convId)
            docPath = convRef.path
            val existing = convRef.get().await()
            if (!existing.exists()) {
                convRef.set(
                    mapOf(
                        "listingId" to listing.id.take(128),
                        "listingTitle" to listing.title.take(120),
                        "listingCity" to listing.city.take(50),
                        "participantUids" to participants,
                        "participantNames" to mapOf(uid to cleanSender, recipientUid to cleanRecipient),
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                convRef.update(
                    mapOf(
                        "lastMessage" to cleanText,
                        "lastSenderId" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val msgRef = convRef.collection("messages").document()
            docPath = msgRef.path
            msgRef.set(
                mapOf(
                    "conversationId" to convId,
                    "senderId" to uid,
                    "senderName" to cleanSender,
                    "participantUids" to participants,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun replyInConversation(
        conversation: Conversation,
        senderName: String,
        text: String
    ): Result<Unit> {
        var docPath = "conversations/${conversation.id}"
        return try {
            val uid = requireUserId()
            require(uid in conversation.participantUids) { "Not a participant in this conversation." }
            val cleanText = text.trim()
            require(cleanText.length in 1..1000) { "Message must be 1 to 1000 characters." }
            val cleanSender = senderName.trim().ifBlank { "NamBuild User" }.take(80)

            val convRef = requireDb().collection("conversations").document(conversation.id)
            val msgRef = convRef.collection("messages").document()
            docPath = msgRef.path
            msgRef.set(
                mapOf(
                    "conversationId" to conversation.id,
                    "senderId" to uid,
                    "senderName" to cleanSender,
                    "participantUids" to conversation.participantUids,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            docPath = convRef.path
            convRef.update(
                mapOf(
                    "lastMessage" to cleanText,
                    "lastSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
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
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required."))
        val safeDocId = listing.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val docPath = "users/$uid/favourites/$safeDocId"
        return try {
            val docRef = requireDb().collection("users").document(uid).collection("favourites").document(safeDocId)
            if (currentlySaved) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "listingId" to listing.id,
                    "title" to listing.title.take(120),
                    "city" to listing.city.take(50),
                    "region" to listing.region.take(40),
                    "priceAmount" to listing.priceAmount.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlySaved) OperationType.DELETE else OperationType.CREATE,
                docPath
            )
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
        var docPath = "users/${auth?.currentUser?.uid ?: "unauthenticated"}/enquiries"
        return try {
            val uid = requireUserId()
            require(message.trim().length in 2..1500) { "Message must be between 2 and 1500 characters." }
            val docRef = requireDb().collection("users").document(uid).collection("enquiries").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "targetId" to targetId.take(128),
                "targetTitle" to targetTitle.take(120),
                "targetType" to targetType,
                "providerName" to providerName.take(100),
                "city" to city.take(50),
                "region" to region.take(40),
                "contactChannel" to contactChannel,
                "message" to message.trim().take(1500),
                "status" to "new",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createListing(listing: PropertyListing): Result<Unit> {
        var docPath = "listings"
        return try {
            val uid = requireUserId()
            require(listing.title.trim().length in 3..120) { "Title must be 3 to 120 characters." }
            require(listing.description.trim().length in 5..2000) { "Description must be 5 to 2000 characters." }
            require(listing.suburb.trim().isNotEmpty()) { "Suburb is required." }
            require(listing.durationDays in 1L..365L) { "Duration must be between 1 and 365 days." }
            val docRef = requireDb().collection("listings").document()
            docPath = docRef.path
            docRef.set(listing.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun extendListingDuration(listingId: String, durationDays: Long): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank." }
            val safeDays = durationDays.coerceIn(1L, 365L)
            val nextExpiry = Timestamp(Date(System.currentTimeMillis() + safeDays * 86_400_000L))
            requireDb().collection("listings").document(listingId)
                .update(
                    mapOf(
                        "durationDays" to safeDays,
                        "expiresAt" to nextExpiry,
                        "status" to "published",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateListingStatus(listingId: String, newStatus: String): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank." }
            require(newStatus in listOf("published", "draft", "archived", "sold")) { "Invalid status." }
            requireDb().collection("listings").document(listingId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank." }
            requireDb().collection("listings").document(listingId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createProject(project: ConstructionProject): Result<Unit> {
        var docPath = "projects"
        return try {
            val uid = requireUserId()
            require(project.title.trim().length in 3..120) { "Project title must be 3 to 120 characters." }
            require(project.description.trim().length in 5..2000) { "Description must be 5 to 2000 characters." }
            require(project.suburb.trim().isNotEmpty()) { "Suburb is required." }
            val docRef = requireDb().collection("projects").document()
            docPath = docRef.path
            docRef.set(project.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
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
        val uid = auth?.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in required."))
        val docPath = "users/$uid"
        return try {
            val cleanName = displayName.trim().ifBlank { "NamBuild Member" }.take(80)
            val cleanCompany = companyName?.trim()?.takeIf { it.isNotEmpty() }?.take(100)
            val docRef = requireDb().collection("users").document(uid)
            if (isExistingProfile) {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "accountRole" to accountRole,
                    "region" to region,
                    "city" to city,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                updates["companyName"] = cleanCompany ?: FieldValue.delete()
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "companyName" to cleanCompany,
                    "accountRole" to accountRole,
                    "region" to region,
                    "city" to city,
                    "verificationStatus" to "email_verified",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                @Suppress("UNCHECKED_CAST")
                docRef.set(payload.filterValues { it != null } as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isExistingProfile) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }
}
