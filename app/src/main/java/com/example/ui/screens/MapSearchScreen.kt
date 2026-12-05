package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.Formatters
import com.example.data.model.NamibiaGeography
import com.example.data.model.PropertyListing
import com.example.ui.components.PropertyCard
import com.example.ui.components.PropertyPhoto
import com.example.ui.components.SvgIcon
import com.example.ui.state.MarketplaceFilterState
import com.example.ui.state.UiState
import com.example.ui.state.UserGpsLocation
import com.example.ui.theme.LocalIsDarkTheme
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = filterState.searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "Search cities or suburbs",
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

        NamibiaVectorMapCanvas(
            listings = visibleListings,
            selectedCityName = filterState.selectedCity,
            radiusKm = filterState.radiusKm,
            userLocation = userLocation,
            onSelectCity = onSelectMajorCity,
            onSelectListing = onSelectListing,
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, colors.outline, RoundedCornerShape(26.dp))
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .align(Alignment.CenterHorizontally)
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colors.outline)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (filterState.selectedCity != null) {
                            "Properties in ${filterState.selectedCity}"
                        } else {
                            "Major Cities Overview"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface
                    )
                    Text(
                        text = "${visibleListings.size} found",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onPrimaryContainer
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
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
                            onToggleLike = { onToggleLike(listing, isLiked) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NamibiaVectorMapCanvas(
    listings: List<PropertyListing>,
    selectedCityName: String?,
    radiusKm: Int?,
    userLocation: UserGpsLocation?,
    onSelectCity: (String?) -> Unit,
    onSelectListing: (PropertyListing) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme

    var zoom by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }

    val mapSeaColor = if (isDark) Color(0xFF13171C) else Color(0xFFD6EDE1)
    val mapLandColor = if (isDark) Color(0xFF1E2228) else Color(0xFFE7F5EC)
    val mapBorderColor = if (isDark) Color(0xFF2E343D) else Color(0xFF9AC9AE)
    val mapGridColor = if (isDark) Color.White.copy(alpha = 0.04f) else Color(0xFF5FA681).copy(alpha = 0.14f)
    val mapRoadColor = if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF7CB897).copy(alpha = 0.55f)
    val cityDotMuted = if (isDark) Color(0xFF9AA3AE).copy(alpha = 0.72f) else Color(0xFF2B5B42).copy(alpha = 0.75f)

    val minLat = -28.9
    val maxLat = -16.8
    val minLon = 11.7
    val maxLon = 25.3

    fun project(lat: Double, lon: Double, widthPx: Float, heightPx: Float): Offset {
        val baseX = ((lon - minLon) / (maxLon - minLon)).toFloat().coerceIn(0.06f, 0.94f) * widthPx
        val baseY = (1.0 - ((lat - minLat) / (maxLat - minLat))).toFloat().coerceIn(0.08f, 0.92f) * heightPx
        val cx = widthPx / 2f
        val cy = heightPx / 2f
        return Offset(
            x = (baseX - cx) * zoom + cx + panX,
            y = (baseY - cy) * zoom + cy + panY
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .clipToBounds()
            .background(mapSeaColor)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    val newZoom = (zoom * gestureZoom).coerceIn(1f, 4.0f)
                    val maxOffsetX = (size.width * (newZoom - 1f)) * 0.55f
                    val maxOffsetY = (size.height * (newZoom - 1f)) * 0.55f
                    zoom = newZoom
                    panX = (panX + pan.x).coerceIn(-maxOffsetX, maxOffsetX)
                    panY = (panY + pan.y).coerceIn(-maxOffsetY, maxOffsetY)
                }
            }
            .testTag("interactive_namibia_map")
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val gridStep = 32.dp.toPx() * zoom.coerceAtMost(2f)
            var gx = (panX % gridStep)
            while (gx < w) {
                drawLine(mapGridColor, Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = (panY % gridStep)
            while (gy < h) {
                drawLine(mapGridColor, Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += gridStep
            }

            val outline = Path().apply {
                val p1 = project(-17.4, 12.1, w, h)
                val p2 = project(-17.5, 24.8, w, h)
                val p3 = project(-22.0, 21.0, w, h)
                val p4 = project(-28.4, 20.0, w, h)
                val p5 = project(-28.5, 16.4, w, h)
                val p6 = project(-22.8, 14.4, w, h)
                moveTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                lineTo(p3.x, p3.y)
                lineTo(p4.x, p4.y)
                lineTo(p5.x, p5.y)
                lineTo(p6.x, p6.y)
                close()
            }
            drawPath(outline, color = mapLandColor)
            drawPath(outline, color = mapBorderColor, style = Stroke(width = 2.dp.toPx()))

            val whk = project(-22.5609, 17.0658, w, h)
            val swk = project(-22.6792, 14.5272, w, h)
            val osh = project(-17.7883, 15.7044, w, h)
            val rnd = project(-17.9333, 19.7667, w, h)
            val ktm = project(-26.5833, 18.1333, w, h)
            val ktm2 = project(-17.5000, 24.2667, w, h)

            drawLine(mapRoadColor, whk, swk, strokeWidth = 1.5.dp.toPx())
            drawLine(mapRoadColor, whk, osh, strokeWidth = 1.5.dp.toPx())
            drawLine(mapRoadColor, whk, rnd, strokeWidth = 1.5.dp.toPx())
            drawLine(mapRoadColor, rnd, ktm2, strokeWidth = 1.5.dp.toPx())
            drawLine(mapRoadColor, whk, ktm, strokeWidth = 1.5.dp.toPx())

            NamibiaGeography.allMajorCities.forEach { city ->
                val pt = project(city.latitude, city.longitude, w, h)
                val isSelected = city.name == selectedCityName
                if (isSelected && radiusKm != null) {
                    val radiusPx = ((radiusKm / 120.0f).coerceIn(0.15f, 1.0f) * minOf(w, h) * 0.35f) * zoom
                    drawCircle(
                        color = colors.primary.copy(alpha = 0.22f),
                        radius = radiusPx,
                        center = pt
                    )
                    drawCircle(
                        color = colors.onPrimaryContainer.copy(alpha = 0.7f),
                        radius = radiusPx,
                        center = pt,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                drawCircle(
                    color = if (isSelected) colors.primary else cityDotMuted,
                    radius = if (isSelected) 6.dp.toPx() else 3.5.dp.toPx(),
                    center = pt
                )
            }

            if (userLocation != null &&
                userLocation.latitude in -30.5..-15.0 &&
                userLocation.longitude in 10.5..26.5
            ) {
                val gpsPt = project(userLocation.latitude, userLocation.longitude, w, h)
                drawCircle(
                    color = colors.tertiary.copy(alpha = 0.24f),
                    radius = 16.dp.toPx(),
                    center = gpsPt
                )
                drawCircle(
                    color = colors.tertiary,
                    radius = 6.dp.toPx(),
                    center = gpsPt
                )
            }
        }

        val labeledCityNames = remember {
            setOf(
                "Windhoek", "Swakopmund", "Walvis Bay", "Oshakati",
                "Rundu", "Katima Mulilo", "Keetmanshoop", "Otjiwarongo",
                "Gobabis", "Opuwo", "Mariental"
            )
        }
        NamibiaGeography.allMajorCities.filter { it.name in labeledCityNames }.forEach { city ->
            val pt = project(city.latitude, city.longitude, widthPx, heightPx)
            val isSelected = city.name == selectedCityName
            if (pt.x in 16f..(widthPx - 40f) && pt.y in 16f..(heightPx - 24f)) {
                Text(
                    text = city.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) colors.onPrimaryContainer else colors.onSurface.copy(alpha = 0.80f),
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (pt.x + 8).roundToInt(),
                                y = (pt.y - 10).roundToInt()
                            )
                        }
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectCity(if (isSelected) null else city.name) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }
        }

        val featuredMarkers = listings.take(6)
        featuredMarkers.forEachIndexed { idx, item ->
            val pt = project(item.latitude, item.longitude, widthPx, heightPx)
            val angle = idx * 1.15f
            val jitterDist = if (idx == 0) 0f else (18f + (idx % 3) * 14f)
            val jitterX = (cos(angle) * jitterDist).roundToInt()
            val jitterY = (sin(angle) * jitterDist).roundToInt()
            val isFeatured = idx == 0
            Surface(
                color = if (isFeatured) colors.primary else colors.surface,
                shape = RoundedCornerShape(50),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (pt.x - 86 + jitterX).roundToInt().coerceIn(8, (widthPx - 260).roundToInt().coerceAtLeast(8)),
                            y = (pt.y - 36 + jitterY).roundToInt().coerceIn(8, (heightPx - 80).roundToInt().coerceAtLeast(8))
                        )
                    }
                    .border(1.dp, if (isFeatured) colors.primary else colors.outline, RoundedCornerShape(50))
                    .clickable { onSelectListing(item) }
            ) {
                Row(
                    modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PropertyPhoto(
                        propertyType = item.propertyType,
                        city = item.city,
                        seed = item.id.hashCode(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${item.city} • ${Formatters.formatCompactNamb(item.priceAmount, item.pricePeriod)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isFeatured) colors.onPrimary else colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MapZoomButton(label = "+", onClick = {
                zoom = (zoom * 1.35f).coerceAtMost(4.0f)
            })
            MapZoomButton(label = "-", onClick = {
                val next = (zoom / 1.35f).coerceAtLeast(1.0f)
                zoom = next
                if (next <= 1.01f) {
                    panX = 0f
                    panY = 0f
                }
            })
            if (zoom > 1.05f || selectedCityName != null) {
                MapZoomButton(label = "R", onClick = {
                    zoom = 1f
                    panX = 0f
                    panY = 0f
                    onSelectCity(null)
                })
            }
        }

        if (selectedCityName != null || userLocation != null) {
            val statusText = buildString {
                if (selectedCityName != null) {
                    append("$selectedCityName")
                    if (radiusKm != null) append(" • +$radiusKm km")
                } else if (userLocation != null) {
                    append("Near ${userLocation.nearestCityName}")
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.surface.copy(alpha = 0.94f))
                    .border(1.dp, colors.outline, RoundedCornerShape(50))
                    .clickable { onSelectCity(null) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$statusText • Tap to show all",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun MapZoomButton(
    label: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(colors.surface.copy(alpha = 0.92f))
            .border(1.dp, colors.outline, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface
        )
    }
}
