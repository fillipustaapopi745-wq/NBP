package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PropertyCategory
import com.example.data.model.PropertyListing
import com.example.ui.components.PropertyCard
import com.example.ui.components.SvgIcon
import com.example.ui.state.MarketplaceFilterState
import com.example.ui.state.UiState

@Composable
fun ExploreScreen(
    isSignedIn: Boolean,
    listingsState: UiState<List<PropertyListing>>,
    filterState: MarketplaceFilterState,
    savedListingIds: Set<String>,
    likedListingIds: Set<String>,
    likeCounts: Map<String, Int>,
    commentCounts: Map<String, Int>,
    expiringOrExpiredCount: Int,
    userInitials: String,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onRequestSignIn: () -> Unit,
    onSelectCategory: (PropertyCategory) -> Unit,
    onOpenLocationFilter: () -> Unit,
    onOpenMapSearch: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenWorkspace: () -> Unit,
    onClearFilters: () -> Unit,
    onSelectListing: (PropertyListing) -> Unit,
    onToggleSave: (PropertyListing, Boolean) -> Unit,
    onToggleLike: (PropertyListing, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleActionButton(
                iconRes = R.drawable.ic_menu,
                contentDescription = "Filter regions and major cities",
                onClick = onOpenLocationFilter,
                testTag = "explore_menu_filter_button"
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    CircleActionButton(
                        iconRes = R.drawable.ic_bell,
                        contentDescription = "Saved properties, messages, and alerts",
                        onClick = onOpenSaved,
                        testTag = "explore_saved_button"
                    )
                    if (isSignedIn && (savedListingIds.isNotEmpty() || expiringOrExpiredCount > 0)) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (expiringOrExpiredCount > 0) colors.error else colors.primary)
                                .border(1.dp, colors.surface, CircleShape)
                        )
                    }
                }

                CircleActionButton(
                    iconRes = if (isDarkTheme) R.drawable.ic_sun else R.drawable.ic_moon,
                    contentDescription = if (isDarkTheme) "Switch to white theme" else "Switch to dark theme",
                    onClick = onToggleTheme,
                    testTag = "theme_toggle_button"
                )

                if (isSignedIn) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(colors.primary)
                            .clickable(onClick = onOpenWorkspace)
                            .testTag("explore_avatar_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitials,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.primary)
                            .clickable(onClick = onRequestSignIn)
                            .padding(horizontal = 14.dp)
                            .testTag("explore_sign_in_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SvgIcon(
                            resId = R.drawable.ic_person,
                            contentDescription = "Sign in or create account",
                            tint = colors.onPrimary,
                            size = 16.dp
                        )
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Made for Namibia",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "Explore Properties",
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onBackground
                )
            }

            CircleActionButton(
                iconRes = R.drawable.ic_search,
                contentDescription = "Search major cities and map",
                onClick = onOpenMapSearch,
                testTag = "explore_search_button"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outline, RoundedCornerShape(50))
                .clickable(onClick = onOpenLocationFilter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("explore_location_chip"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                SvgIcon(
                    resId = R.drawable.ic_map_pin,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    size = 18.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                val locationSummary = when {
                    filterState.selectedCity != null && filterState.radiusKm != null ->
                        "${filterState.selectedCity} (+${filterState.radiusKm} km)"
                    filterState.selectedCity != null ->
                        "${filterState.selectedCity}, ${filterState.selectedRegion ?: ""}"
                    filterState.selectedRegion != null ->
                        "${filterState.selectedRegion} Region • Major Cities"
                    else -> "All 14 Regions • Major Cities"
                }
                Text(
                    text = locationSummary,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
            }
            SvgIcon(
                resId = R.drawable.ic_chevron_down,
                contentDescription = "Select region or major city",
                tint = colors.onSurfaceVariant,
                size = 18.dp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PropertyCategory.entries.forEach { category ->
                val selected = filterState.selectedCategory == category
                val iconRes = when (category) {
                    PropertyCategory.ALL -> R.drawable.ic_category_all
                    PropertyCategory.HOUSE -> R.drawable.ic_home
                    PropertyCategory.APARTMENT -> R.drawable.ic_category_apartment
                    PropertyCategory.ERF_LAND -> R.drawable.ic_category_land
                    PropertyCategory.TOWNHOUSE -> R.drawable.ic_builders
                    PropertyCategory.COMMERCIAL -> R.drawable.ic_workspace
                }

                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.primary else colors.surfaceContainer)
                        .border(1.dp, if (selected) colors.primary else colors.outline, RoundedCornerShape(50))
                        .clickable { onSelectCategory(category) }
                        .padding(start = 8.dp, end = 16.dp)
                        .testTag("category_chip_${category.key}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) colors.onPrimary.copy(alpha = 0.12f)
                                else colors.surfaceContainerHigh
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        SvgIcon(
                            resId = iconRes,
                            contentDescription = null,
                            tint = if (selected) colors.onPrimary else colors.onSurface,
                            size = 18.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colors.onPrimary else colors.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (listingsState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colors.onPrimaryContainer)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = colors.surfaceContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.border(1.dp, colors.error.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Could not load properties",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = listingsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            is UiState.Success -> {
                val items = listingsState.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (expiringOrExpiredCount > 0) {
                        item(contentType = "expiry_alert") {
                            Surface(
                                color = colors.error.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .border(1.dp, colors.error.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                                    .clickable(onClick = onOpenWorkspace)
                                    .testTag("explore_expiry_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(colors.error.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SvgIcon(
                                            resId = R.drawable.ic_clock,
                                            contentDescription = null,
                                            tint = colors.error,
                                            size = 18.dp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "$expiringOrExpiredCount listing(s) expiring or expired",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.onSurface
                                        )
                                        Text(
                                            text = "No buyer yet? Tap to extend duration or mark sold.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                    SvgIcon(
                                        resId = R.drawable.ic_arrow_outward,
                                        contentDescription = "Manage duration",
                                        tint = colors.error,
                                        size = 18.dp
                                    )
                                }
                            }
                        }
                    }

                    item(contentType = "section_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recommended for You",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onBackground
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "${items.size} listed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onSurfaceVariant
                                )
                                if (filterState.selectedRegion != null ||
                                    filterState.selectedCity != null ||
                                    filterState.selectedCategory != PropertyCategory.ALL ||
                                    filterState.selectedListingType != null
                                ) {
                                    Text(
                                        text = "Reset",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onPrimaryContainer,
                                        modifier = Modifier
                                            .clickable(onClick = onClearFilters)
                                            .padding(4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (items.isEmpty()) {
                        item(contentType = "empty_state") {
                            Surface(
                                color = colors.surfaceContainer,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, colors.outline, RoundedCornerShape(24.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    SvgIcon(
                                        resId = R.drawable.ic_search,
                                        contentDescription = null,
                                        tint = colors.onPrimaryContainer,
                                        size = 32.dp
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No matching properties in this city",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Try widening the straight-line radius or switching to all major cities.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            items = items,
                            key = { it.id },
                            contentType = { "property_card" }
                        ) { listing ->
                            val isSaved = listing.id in savedListingIds
                            val isLiked = listing.id in likedListingIds
                            PropertyCard(
                                listing = listing,
                                isSaved = isSaved,
                                onToggleSave = { onToggleSave(listing, isSaved) },
                                onClick = { onSelectListing(listing) },
                                isLiked = isLiked,
                                likeCount = likeCounts[listing.id] ?: 0,
                                commentCount = commentCounts[listing.id] ?: 0,
                                onToggleLike = { onToggleLike(listing, isLiked) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CircleActionButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(48.dp)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(colors.surface)
            .border(1.dp, colors.outline, CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        SvgIcon(
            resId = iconRes,
            contentDescription = contentDescription,
            tint = colors.onSurface,
            size = 20.dp
        )
    }
}
