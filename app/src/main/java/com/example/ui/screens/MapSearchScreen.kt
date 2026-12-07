package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.PropertyListing
import com.example.ui.components.PropertyCard
import com.example.ui.components.RealNamibiaMap
import com.example.ui.components.SvgIcon
import com.example.ui.state.MarketplaceFilterState
import com.example.ui.state.UiState
import com.example.ui.state.UserGpsLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

@SuppressLint("MissingPermission")
private fun requestCurrentDeviceLocation(
    context: android.content.Context,
    onResult: (Double, Double) -> Unit,
    onUnavailable: (String) -> Unit
) {
    try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    onResult(location.latitude, location.longitude)
                } else {
                    client.lastLocation.addOnSuccessListener { last ->
                        if (last != null) {
                            onResult(last.latitude, last.longitude)
                        } else {
                            onUnavailable("Turn on device GPS to detect nearest city.")
                        }
                    }.addOnFailureListener {
                        onUnavailable("Unable to read location right now.")
                    }
                }
            }
            .addOnFailureListener {
                onUnavailable("Unable to access GPS location.")
            }
    } catch (_: Exception) {
        onUnavailable("Location services unavailable on this device. Tap any city on the map to filter.")
    }
}

@Composable
fun MapSearchScreen(
    listingsState: UiState<List<PropertyListing>>,
    filterState: MarketplaceFilterState,
    savedListingIds: Set<String>,
    likedListingIds: Set<String>,
    likeCounts: Map<String, Int>,
    commentCounts: Map<String, Int>,
    userLocation: UserGpsLocation?,
    onSearchQueryChange: (String) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onSelectMajorCity: (String?) -> Unit,
    onClearLocationFilter: () -> Unit,
    onClearAllFilters: () -> Unit,
    onGpsLocationFound: (Double, Double) -> Unit,
    onShowMessage: (String) -> Unit,
    onSelectListing: (PropertyListing) -> Unit,
    onToggleSave: (PropertyListing, Boolean) -> Unit,
    onToggleLike: (PropertyListing, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleListings = (listingsState as? UiState.Success)?.data ?: emptyList()
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    var isMapExpanded by rememberSaveable { mutableStateOf(false) }

    val mapWeight by animateFloatAsState(
        targetValue = if (isMapExpanded) 0.72f else 0.48f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "map_weight"
    )

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            requestCurrentDeviceLocation(
                context = context,
                onResult = onGpsLocationFound,
                onUnavailable = onShowMessage
            )
        } else {
            onShowMessage("Location permission denied. Tap any city on the map to filter.")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = filterState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search Namibia cities or suburbs",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    SvgIcon(
                        resId = R.drawable.ic_search,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        size = 18.dp
                    )
                },
                trailingIcon = {
                    if (filterState.searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { onSearchQueryChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            SvgIcon(
                                resId = R.drawable.ic_close,
                                contentDescription = "Clear search",
                                tint = colors.onSurfaceVariant,
                                size = 16.dp
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("map_search_input"),
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface
                )
            )

            CircleActionButton(
                iconRes = R.drawable.ic_my_location,
                contentDescription = "Find properties near my GPS location",
                onClick = {
                    val hasFine = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val hasCoarse = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasFine || hasCoarse) {
                        requestCurrentDeviceLocation(
                            context = context,
                            onResult = onGpsLocationFound,
                            onUnavailable = onShowMessage
                        )
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                testTag = "map_gps_button"
            )

            CircleActionButton(
                iconRes = R.drawable.ic_filter,
                contentDescription = "Open region and major-city filter",
                onClick = onOpenFilterSheet,
                testTag = "map_filter_button"
            )
        }

        RealNamibiaMap(
            listings = visibleListings,
            selectedCityName = filterState.selectedCity,
            radiusKm = filterState.radiusKm,
            userLocation = userLocation,
            isMapExpanded = isMapExpanded,
            onToggleExpandMap = { isMapExpanded = !isMapExpanded },
            onSelectCity = { city ->
                if (city == null) onClearLocationFilter() else onSelectMajorCity(city)
            },
            onSelectListing = onSelectListing,
            modifier = Modifier
                .fillMaxWidth()
                .weight(mapWeight)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, colors.outline, RoundedCornerShape(24.dp))
        )

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f - mapWeight),
            color = colors.surface,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isMapExpanded = !isMapExpanded }
                        .padding(top = 8.dp, bottom = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(colors.outline)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (filterState.selectedCity != null) {
                            "Properties in ${filterState.selectedCity}"
                        } else {
                            "Namibia Listings"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                    Text(
                        text = "${visibleListings.size} found",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onPrimaryContainer
                    )
                }

                if (visibleListings.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No matching properties on map",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Try clearing the search query or widening city filters.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(colors.primary)
                                    .clickable(onClick = onClearAllFilters)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Show All Namibia",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.onPrimary
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 112.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = visibleListings,
                            key = { it.id },
                            contentType = { "map_property_card" }
                        ) { listing ->
                            val isSaved = listing.id in savedListingIds
                            val isLiked = listing.id in likedListingIds
                            PropertyCard(
                                listing = listing,
                                isSaved = isSaved,
                                onToggleSave = { onToggleSave(listing, isSaved) },
                                onClick = { onSelectListing(listing) },
                                compact = true,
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
