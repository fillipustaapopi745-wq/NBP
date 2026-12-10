package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BuilderCompany
import com.example.data.model.ConstructionProject
import com.example.data.model.Conversation
import com.example.data.model.DirectMessage
import com.example.data.model.EnquiryLead
import com.example.data.model.FavouriteListing
import com.example.data.model.Formatters
import com.example.data.model.ListingComment
import com.example.data.model.ListingLike
import com.example.data.model.NamibiaGeography
import com.example.data.model.PropertyCategory
import com.example.data.model.PropertyListing
import com.example.data.model.UserProfile
import com.example.data.repository.MarketplaceRepository
import com.example.data.seed.NamibiaCatalogSeed
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainDestination(val route: String, val label: String) {
    EXPLORE("explore", "Explore"),
    MAP("map", "Map"),
    BUILDERS("builders", "Builders"),
    SAVED("saved", "Saved"),
    WORKSPACE("workspace", "Workspace")
}

enum class ListingViewMode {
    LIST,
    TILES
}

data class MarketplaceFilterState(
    val searchQuery: String = "",
    val selectedRegion: String? = null,
    val selectedCity: String? = null,
    val selectedCategory: PropertyCategory = PropertyCategory.ALL,
    val selectedListingType: String? = null,
    val radiusKm: Int? = null
)

data class UserGpsLocation(
    val latitude: Double,
    val longitude: Double,
    val nearestCityName: String,
    val distanceToNearestCityKm: Double
)

@OptIn(ExperimentalCoroutinesApi::class)
class MarketplaceViewModel(
    private val repository: MarketplaceRepository,
    val currentUserId: String?
) : ViewModel() {

    private val isSignedIn: Boolean = !currentUserId.isNullOrBlank()
    private val signedInUid: String = currentUserId.orEmpty()

    private val _filterState = MutableStateFlow(MarketplaceFilterState())
    val filterState: StateFlow<MarketplaceFilterState> = _filterState.asStateFlow()

    private val _listingViewMode = MutableStateFlow(ListingViewMode.LIST)
    val listingViewMode: StateFlow<ListingViewMode> = _listingViewMode.asStateFlow()

    private val _userLocation = MutableStateFlow<UserGpsLocation?>(null)
    val userLocation: StateFlow<UserGpsLocation?> = _userLocation.asStateFlow()

    private val _selectedDetailListingId = MutableStateFlow<String?>(null)
    private val _selectedConversationId = MutableStateFlow<String?>(null)
    val selectedConversationId: StateFlow<String?> = _selectedConversationId.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    val listingsState: StateFlow<UiState<List<PropertyListing>>> = repository.observePublishedListings()
        .map<List<PropertyListing>, UiState<List<PropertyListing>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing listings", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load properties"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val filteredListings: StateFlow<UiState<List<PropertyListing>>> = combine(
        listingsState,
        filterState
    ) { state, filter ->
        when (state) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> state
            is UiState.Success -> {
                val filtered = applyFilters(state.data, filter)
                UiState.Success(filtered)
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val projectsState: StateFlow<UiState<List<ConstructionProject>>> = repository.observePublishedProjects()
        .map<List<ConstructionProject>, UiState<List<ConstructionProject>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing projects", rootError)
            emit(UiState.Error(rootError.message ?: "Unable to load projects"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val myListingsState: StateFlow<UiState<List<PropertyListing>>> = (
        if (!isSignedIn) {
            flowOf<UiState<List<PropertyListing>>>(UiState.Success(emptyList()))
        } else {
            repository.observeMyListings(signedInUid)
                .map<List<PropertyListing>, UiState<List<PropertyListing>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing user listings", rootError)
                    emit(UiState.Error(rootError.message ?: "Unable to load workspace listings"))
                }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (isSignedIn) UiState.Loading else UiState.Success(emptyList())
    )

    val expiringOrExpiredListings: StateFlow<List<PropertyListing>> = myListingsState
        .map { state ->
            if (!isSignedIn) return@map emptyList()
            val now = System.currentTimeMillis()
            val list = (state as? UiState.Success)?.data ?: emptyList()
            list.filter { it.isListingExpired(now) || it.isListingExpiringSoon(now) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val myProjectsState: StateFlow<UiState<List<ConstructionProject>>> = (
        if (!isSignedIn) {
            flowOf<UiState<List<ConstructionProject>>>(UiState.Success(emptyList()))
        } else {
            repository.observeMyProjects(signedInUid)
                .map<List<ConstructionProject>, UiState<List<ConstructionProject>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing user projects", rootError)
                    emit(UiState.Error(rootError.message ?: "Unable to load workspace projects"))
                }
        }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = if (isSignedIn) UiState.Loading else UiState.Success(emptyList())
    )

    val favouritesState: StateFlow<List<FavouriteListing>> = (
        if (!isSignedIn) flowOf(emptyList())
        else repository.observeFavourites(signedInUid)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing favourites", firestoreError ?: error)
                emit(emptyList())
            }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val enquiriesState: StateFlow<List<EnquiryLead>> = (
        if (!isSignedIn) flowOf(emptyList())
        else repository.observeEnquiries(signedInUid)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing enquiries", firestoreError ?: error)
                emit(emptyList())
            }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val userProfileState: StateFlow<UserProfile?> = (
        if (!isSignedIn) flowOf(null)
        else repository.observeUserProfile(signedInUid)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing user profile", firestoreError ?: error)
                emit(null)
            }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = null
    )

    private val allLikesFlow: StateFlow<List<ListingLike>> = (
        if (!isSignedIn) flowOf(emptyList())
        else repository.observeAllLikes()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing likes", firestoreError ?: error)
                emit(emptyList())
            }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val likeCountsByListing: StateFlow<Map<String, Int>> = allLikesFlow
        .map { likes -> likes.groupingBy { it.listingId }.eachCount() }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyMap()
        )

    val likedListingIds: StateFlow<Set<String>> = allLikesFlow
        .map { likes ->
            if (!isSignedIn) emptySet()
            else likes.filter { it.userId == signedInUid }.map { it.listingId }.toSet()
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val commentCountsByListing: StateFlow<Map<String, Int>> = (
        if (!isSignedIn) flowOf(emptyMap())
        else repository.observeAllCommentCounts()
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing comment counts", firestoreError ?: error)
                emit(emptyMap())
            }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyMap()
    )

    val activeListingComments: StateFlow<List<ListingComment>> = _selectedDetailListingId
        .flatMapLatest { listingId ->
            if (!isSignedIn || listingId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeCommentsForListing(listingId)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing listing comments", firestoreError ?: error)
                        emit(emptyList())
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val conversationsState: StateFlow<List<Conversation>> = (
        if (!isSignedIn) flowOf(emptyList())
        else repository.observeConversations(signedInUid)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing conversations", firestoreError ?: error)
                emit(emptyList())
            }
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    val activeMessagesState: StateFlow<List<DirectMessage>> = _selectedConversationId
        .flatMapLatest { convId ->
            if (!isSignedIn || convId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeMessages(convId, signedInUid)
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        Log.w(TAG, "Error observing messages", firestoreError ?: error)
                        emit(emptyList())
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val builders: List<BuilderCompany> = NamibiaCatalogSeed.baselineBuilders

    private fun applyFilters(
        listings: List<PropertyListing>,
        filter: MarketplaceFilterState
    ): List<PropertyListing> {
        val anchorCity = NamibiaGeography.findCity(filter.selectedCity)
        return listings.filter { item ->
            val matchesQuery = filter.searchQuery.isBlank() ||
                item.title.contains(filter.searchQuery, ignoreCase = true) ||
                item.city.contains(filter.searchQuery, ignoreCase = true) ||
                item.suburb.contains(filter.searchQuery, ignoreCase = true) ||
                item.region.contains(filter.searchQuery, ignoreCase = true) ||
                item.providerName.contains(filter.searchQuery, ignoreCase = true)

            val matchesRegion = filter.selectedRegion == null ||
                item.region.equals(filter.selectedRegion, ignoreCase = true)

            val matchesLocation = when {
                anchorCity != null && filter.radiusKm != null -> {
                    val distance = Formatters.straightLineDistanceKm(
                        anchorCity.latitude,
                        anchorCity.longitude,
                        item.latitude,
                        item.longitude
                    )
                    distance <= filter.radiusKm.toDouble()
                }
                filter.selectedCity != null -> item.city.equals(filter.selectedCity, ignoreCase = true)
                else -> true
            }

            val matchesCategory = filter.selectedCategory == PropertyCategory.ALL ||
                item.propertyType == filter.selectedCategory.key

            val matchesListingType = filter.selectedListingType == null ||
                item.listingType == filter.selectedListingType

            matchesQuery && matchesRegion && matchesLocation && matchesCategory && matchesListingType
        }
    }

    fun selectDetailListing(listingId: String?) {
        _selectedDetailListingId.value = listingId
    }

    fun selectConversation(conversationId: String?) {
        _selectedConversationId.value = conversationId
    }

    fun updateUserGpsLocation(latitude: Double, longitude: Double) {
        val nearest = NamibiaGeography.allMajorCities.minByOrNull { city ->
            Formatters.straightLineDistanceKm(latitude, longitude, city.latitude, city.longitude)
        } ?: return
        val dist = Formatters.straightLineDistanceKm(latitude, longitude, nearest.latitude, nearest.longitude)
        _userLocation.value = UserGpsLocation(
            latitude = latitude,
            longitude = longitude,
            nearestCityName = nearest.name,
            distanceToNearestCityKm = dist
        )
        _filterState.value = _filterState.value.copy(
            selectedRegion = nearest.region,
            selectedCity = nearest.name,
            radiusKm = 50
        )
        _actionMessage.value = "Centered near ${nearest.name} (${dist.toInt()} km away)"
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun selectRegion(region: String?) {
        val currentCity = _filterState.value.selectedCity
        val validCity = if (region == null) {
            currentCity
        } else {
            val regionCities = NamibiaGeography.citiesForRegion(region).map { it.name }
            if (currentCity in regionCities) currentCity else null
        }
        _filterState.value = _filterState.value.copy(
            selectedRegion = region,
            selectedCity = validCity
        )
    }

    fun selectMajorCity(city: String?) {
        val matchedCity = NamibiaGeography.findCity(city)
        _filterState.value = _filterState.value.copy(
            selectedCity = matchedCity?.name,
            selectedRegion = matchedCity?.region ?: _filterState.value.selectedRegion
        )
    }

    fun clearLocationFilter() {
        _filterState.value = _filterState.value.copy(
            selectedRegion = null,
            selectedCity = null,
            radiusKm = null
        )
    }

    fun selectCategory(category: PropertyCategory) {
        _filterState.value = _filterState.value.copy(selectedCategory = category)
    }

    fun selectListingType(listingType: String?) {
        _filterState.value = _filterState.value.copy(selectedListingType = listingType)
    }

    fun selectRadiusKm(radius: Int?) {
        _filterState.value = _filterState.value.copy(radiusKm = radius)
    }

    fun clearFilters() {
        _filterState.value = MarketplaceFilterState()
    }

    fun setListingViewMode(mode: ListingViewMode) {
        _listingViewMode.value = mode
    }

    fun toggleFavourite(listing: PropertyListing, isCurrentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleFavourite(listing, isCurrentlySaved)
                .onSuccess {
                    _actionMessage.value = if (isCurrentlySaved) {
                        "Removed from saved properties"
                    } else {
                        "Saved ${listing.title}"
                    }
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to update saved status"
                }
        }
    }

    fun toggleLike(listing: PropertyListing, isCurrentlyLiked: Boolean) {
        viewModelScope.launch {
            repository.toggleLike(listing.id, isCurrentlyLiked)
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to update like"
                }
        }
    }

    fun addComment(listingId: String, authorName: String, text: String) {
        viewModelScope.launch {
            repository.addComment(listingId, authorName, text)
                .onSuccess {
                    _actionMessage.value = "Comment posted"
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to post comment"
                }
        }
    }

    fun deleteComment(commentId: String) {
        viewModelScope.launch {
            repository.deleteComment(commentId)
                .onSuccess {
                    _actionMessage.value = "Comment deleted"
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to delete comment"
                }
        }
    }

    fun sendMessageToListing(
        listing: PropertyListing,
        senderName: String,
        text: String,
        onConversationReady: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.sendMessageForListing(listing, senderName, text)
                .onSuccess { convId ->
                    _selectedConversationId.value = convId
                    _actionMessage.value = "Message sent to ${listing.providerName}"
                    onConversationReady(convId)
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Unable to send message"
                }
        }
    }

    fun replyToConversation(
        conversation: Conversation,
        senderName: String,
        text: String
    ) {
        viewModelScope.launch {
            repository.replyInConversation(conversation, senderName, text)
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Unable to send reply"
                }
        }
    }

    fun submitEnquiry(
        targetId: String,
        targetTitle: String,
        targetType: String,
        providerName: String,
        city: String,
        region: String,
        contactChannel: String,
        message: String
    ) {
        viewModelScope.launch {
            repository.submitEnquiry(
                targetId = targetId,
                targetTitle = targetTitle,
                targetType = targetType,
                providerName = providerName,
                city = city,
                region = region,
                contactChannel = contactChannel,
                message = message
            ).onSuccess {
                _actionMessage.value = "Enquiry recorded for $providerName"
            }.onFailure { error ->
                _actionMessage.value = error.localizedMessage ?: "Unable to submit enquiry"
            }
        }
    }

    fun createListing(listing: PropertyListing) {
        viewModelScope.launch {
            repository.createListing(listing)
                .onSuccess {
                    _actionMessage.value = "Published ${listing.title} for ${listing.durationDays} days"
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to publish listing"
                }
        }
    }

    fun extendListingDuration(listingId: String, durationDays: Long) {
        viewModelScope.launch {
            repository.extendListingDuration(listingId, durationDays)
                .onSuccess {
                    _actionMessage.value = "Listing extended for $durationDays more days"
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to extend duration"
                }
        }
    }

    fun updateListingStatus(listingId: String, status: String) {
        viewModelScope.launch {
            repository.updateListingStatus(listingId, status)
                .onSuccess {
                    val label = when (status) {
                        "sold" -> "Marked as Sold"
                        else -> "Listing updated to $status"
                    }
                    _actionMessage.value = label
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to update listing"
                }
        }
    }

    fun deleteListing(listingId: String) {
        viewModelScope.launch {
            repository.deleteListing(listingId)
                .onSuccess {
                    _actionMessage.value = "Listing removed"
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to delete listing"
                }
        }
    }

    fun createProject(project: ConstructionProject) {
        viewModelScope.launch {
            repository.createProject(project)
                .onSuccess {
                    _actionMessage.value = "Project ${project.title} published"
                }
                .onFailure { error ->
                    _actionMessage.value = error.localizedMessage ?: "Failed to publish project"
                }
        }
    }

    fun saveUserProfile(
        displayName: String,
        companyName: String?,
        accountRole: String,
        region: String,
        city: String,
        isExisting: Boolean
    ) {
        viewModelScope.launch {
            repository.saveUserProfile(
                displayName = displayName,
                companyName = companyName,
                accountRole = accountRole,
                region = region,
                city = city,
                isExistingProfile = isExisting
            ).onSuccess {
                _actionMessage.value = "Workspace profile saved"
            }.onFailure { error ->
                _actionMessage.value = error.localizedMessage ?: "Failed to save profile"
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    private companion object {
        const val TAG = "MarketplaceVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
