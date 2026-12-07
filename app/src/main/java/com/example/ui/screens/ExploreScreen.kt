package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    listState: LazyListState = rememberLazyListState(),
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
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
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "Explore Properties",
                    style = MaterialTheme.typography.headlineMedium,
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outline, RoundedCornerShape(50))
                .clickable(onClick = onOpenLocationFilter)
                .padding(horizontal = 14.dp, vertical = 10.dp)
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
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                val locationSummary = when {
                    filterState.selectedCity != null && filterState.radiusKm != null ->
                        "${filterState.selectedCity} (+${filterState.radiusKm} km)"
                    filterState.selectedCity != null ->
                        "${filterState.selectedCity}, ${filterState.selectedRegion ?: ""}"
                    filterState.selectedRegion != null ->
                        "${filterState.selectedRegion} • Major Cities"
                    else -> "All 14 Regions • Major Cities"
                }
                Text(
                    text = locationSummary,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SvgIcon(
                resId = R.drawable.ic_chevron_down,
                contentDescription = "Select region or major city",
                tint = colors.onSurfaceVariant,
                size = 16.dp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(PropertyCategory.entries, key = { it.key }) { category ->
                val selected = filterState.selectedCategory == category
                val iconRes = when (category) {
                    PropertyCategory.ALL -> R.drawable.ic_category_all
                    PropertyCategory.HOUSE -> R.drawable.ic_home
                    PropertyCategory.APARTMENT -> R.drawable.ic_category_apartment
                    PropertyCategory.ERF_LAND -> R.drawable.ic_category_land
                    PropertyCategory.TOWNHOUSE -> R.drawable.ic_category_townhouse
                    PropertyCategory.COMMERCIAL -> R.drawable.ic_category_commercial
                }

                val pillBg by animateColorAsState(
                    targetValue = if (selected) colors.primary else colors.surfaceContainer,
                    animationSpec = spring(),
                    label = "cat_pill_bg"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (selected) colors.primary else colors.outline,
                    animationSpec = spring(),
                    label = "cat_pill_border"
                )
                val pillContent by animateColorAsState(
                    targetValue = if (selected) colors.onPrimary else colors.onSurface,
                    animationSpec = spring(),
                    label = "cat_pill_content"
                )

                Row(
                    modifier = Modifier
                        .height(38.dp)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(pillBg)
                        .border(1.dp, pillBorder, RoundedCornerShape(50))
                        .clickable { onSelectCategory(category) }
                        .padding(horizontal = 12.dp)
                        .testTag("category_chip_${category.key}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SvgIcon(
                        resId = iconRes,
                        contentDescription = null,
                        tint = pillContent,
                        size = 15.dp
                    )
                    Text(
                        text = category.shortLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = pillContent,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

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
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("explore_listings_column"),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (expiringOrExpiredCount > 0) {
                        item(key = "expiry_alert", contentType = "expiry_alert") {
                            Surface(
                                color = colors.error.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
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

                    item(key = "section_header", contentType = "section_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recommended for You",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onBackground
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(colors.primaryContainer)
                                            .clickable(onClick = onClearFilters)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                            .testTag("explore_reset_filters_button")
                                    ) {
                                        Text(
                                            text = "Reset",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (items.isEmpty()) {
                        item(key = "empty_state", contentType = "empty_state") {
                            Surface(
                                color = colors.surfaceContainer,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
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
                                        text = "No matching properties",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Try another category or reset your Namibia city filter.",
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
                                onToggleLike = { onToggleLike(listing, isLiked) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = spring(),
                                    fadeOutSpec = spring(),
                                    placementSpec = spring()
                                )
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
