package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.Formatters
import com.example.data.model.NamibiaGeography
import com.example.data.model.PropertyListing
import com.example.ui.state.UserGpsLocation
import com.example.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sinh
import kotlin.math.tan

enum class MapLayerType(val label: String) {
    STANDARD("Map"),
    SATELLITE("Satellite"),
    STREETS("Streets")
}

private const val DEFAULT_NAMIBIA_LAT = -22.25
private const val DEFAULT_NAMIBIA_LON = 17.15
private const val DEFAULT_NAMIBIA_ZOOM = 5.05f
private const val MIN_ZOOM = 4.2f
private const val MAX_ZOOM = 16.5f

private fun latToMercatorNormY(lat: Double): Double {
    val clamped = lat.coerceIn(-85.0511, 85.0511)
    val rad = Math.toRadians(clamped)
    return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0
}

private fun lonToMercatorNormX(lon: Double): Double = (lon + 180.0) / 360.0

private fun mercatorNormYToLat(normY: Double): Double {
    val y = normY.coerceIn(0.0, 1.0)
    return Math.toDegrees(atan(sinh(PI * (1.0 - 2.0 * y))))
}

private fun mercatorNormXToLon(normX: Double): Double {
    var lon = normX * 360.0 - 180.0
    while (lon > 180.0) lon -= 360.0
    while (lon < -180.0) lon += 360.0
    return lon
}

private fun tileUrlFor(layer: MapLayerType, isDark: Boolean, z: Int, x: Int, y: Int): String {
    return when (layer) {
        MapLayerType.STANDARD -> if (isDark) {
            "https://basemaps.cartocdn.com/dark_all/$z/$x/$y@2x.png"
        } else {
            "https://basemaps.cartocdn.com/rastertiles/voyager/$z/$x/$y@2x.png"
        }
        MapLayerType.SATELLITE ->
            "https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/$z/$y/$x"
        MapLayerType.STREETS ->
            "https://tile.openstreetmap.org/$z/$x/$y.png"
    }
}

private val NAMIBIA_BORDER_POINTS = listOf(
    -17.25 to 11.75,
    -17.40 to 13.80,
    -17.38 to 15.90,
    -17.45 to 17.90,
    -17.85 to 20.10,
    -18.00 to 21.60,
    -17.75 to 23.40,
    -17.45 to 24.55,
    -17.80 to 25.25,
    -18.35 to 23.50,
    -18.25 to 21.00,
    -21.95 to 21.00,
    -22.00 to 20.00,
    -24.75 to 20.00,
    -28.45 to 20.00,
    -28.95 to 18.40,
    -28.60 to 16.45,
    -26.65 to 15.10,
    -24.75 to 14.55,
    -22.95 to 14.45,
    -21.20 to 13.65,
    -19.25 to 12.65
)

private data class PositionedPin(
    val listing: PropertyListing,
    val screenX: Float,
    val screenY: Float
)

@Composable
fun RealNamibiaMap(
    listings: List<PropertyListing>,
    selectedCityName: String?,
    radiusKm: Int?,
    userLocation: UserGpsLocation?,
    isMapExpanded: Boolean,
    onToggleExpandMap: () -> Unit,
    onSelectCity: (String?) -> Unit,
    onSelectListing: (PropertyListing) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var activeLayer by remember { mutableStateOf(MapLayerType.STANDARD) }
    var showLayerMenu by remember { mutableStateOf(false) }
    var selectedPinListing by remember { mutableStateOf<PropertyListing?>(null) }

    val centerLatAnim = remember { Animatable(DEFAULT_NAMIBIA_LAT.toFloat()) }
    val centerLonAnim = remember { Animatable(DEFAULT_NAMIBIA_LON.toFloat()) }
    val zoomAnim = remember { Animatable(DEFAULT_NAMIBIA_ZOOM) }

    // Keep selectedPinListing in sync if filter removes it
    LaunchedEffect(listings) {
        val current = selectedPinListing
        if (current != null && listings.none { it.id == current.id }) {
            selectedPinListing = null
        }
    }

    // Smooth camera fly-to when city or GPS changes
    LaunchedEffect(selectedCityName) {
        val targetCity = NamibiaGeography.findCity(selectedCityName)
        if (targetCity != null) {
            launch {
                centerLatAnim.animateTo(
                    targetCity.latitude.toFloat(),
                    tween(600, easing = FastOutSlowInEasing)
                )
            }
            launch {
                centerLonAnim.animateTo(
                    targetCity.longitude.toFloat(),
                    tween(600, easing = FastOutSlowInEasing)
                )
            }
            launch {
                zoomAnim.animateTo(
                    11.4f,
                    tween(650, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    LaunchedEffect(userLocation) {
        if (userLocation != null) {
            launch {
                centerLatAnim.animateTo(
                    userLocation.latitude.toFloat(),
                    tween(600, easing = FastOutSlowInEasing)
                )
            }
            launch {
                centerLonAnim.animateTo(
                    userLocation.longitude.toFloat(),
                    tween(600, easing = FastOutSlowInEasing)
                )
            }
            launch {
                zoomAnim.animateTo(
                    12.2f,
                    tween(650, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    val tileBaseSizePx = with(density) { 256.dp.toPx() }
    val googleOceanColor = when {
        activeLayer == MapLayerType.SATELLITE -> Color(0xFF0E2338)
        isDark -> Color(0xFF17263C)
        else -> Color(0xFFAAD3DF)
    }
    val googleLandColor = when {
        activeLayer == MapLayerType.SATELLITE -> Color(0xFF28342A)
        isDark -> Color(0xFF242930)
        else -> Color(0xFFF3EFE6)
    }
    val googleBorderColor = if (isDark || activeLayer == MapLayerType.SATELLITE) {
        Color(0xFF8AB4F8).copy(alpha = 0.55f)
    } else {
        Color(0xFF70757A).copy(alpha = 0.45f)
    }
    val googleRoadColor = if (isDark) {
        Color(0xFF474E57)
    } else {
        Color(0xFFF7D674)
    }

    BoxWithConstraints(
        modifier = modifier
            .clipToBounds()
            .background(googleOceanColor)
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    scope.launch {
                        val currentZoom = zoomAnim.value
                        val newZoom = (currentZoom + (ln(gestureZoom.toDouble()) / ln(2.0)).toFloat())
                            .coerceIn(MIN_ZOOM, MAX_ZOOM)
                        val worldSizePx = tileBaseSizePx * 2.0.pow(newZoom.toDouble())
                        val currNormX = lonToMercatorNormX(centerLonAnim.value.toDouble())
                        val currNormY = latToMercatorNormY(centerLatAnim.value.toDouble())
                        val nextNormX = (currNormX - pan.x / worldSizePx).coerceIn(0.48, 0.62)
                        val nextNormY = (currNormY - pan.y / worldSizePx).coerceIn(0.51, 0.63)

                        zoomAnim.snapTo(newZoom)
                        centerLonAnim.snapTo(mercatorNormXToLon(nextNormX).toFloat())
                        centerLatAnim.snapTo(mercatorNormYToLat(nextNormY).toFloat())
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        selectedPinListing = null
                        showLayerMenu = false
                    },
                    onDoubleTap = { tapOffset ->
                        scope.launch {
                            val currentZoom = zoomAnim.value
                            val nextZoom = (currentZoom + 1.4f).coerceAtMost(MAX_ZOOM)
                            val w = size.width.toFloat()
                            val h = size.height.toFloat()
                            val worldSize = tileBaseSizePx * 2.0.pow(currentZoom.toDouble())
                            val tappedNormX = lonToMercatorNormX(centerLonAnim.value.toDouble()) +
                                (tapOffset.x - w / 2f) / worldSize
                            val tappedNormY = latToMercatorNormY(centerLatAnim.value.toDouble()) +
                                (tapOffset.y - h / 2f) / worldSize
                            launch {
                                centerLonAnim.animateTo(
                                    mercatorNormXToLon(tappedNormX).toFloat(),
                                    tween(260)
                                )
                            }
                            launch {
                                centerLatAnim.animateTo(
                                    mercatorNormYToLat(tappedNormY).toFloat(),
                                    tween(260)
                                )
                            }
                            launch {
                                zoomAnim.animateTo(nextZoom, tween(260))
                            }
                        }
                    }
                )
            }
            .testTag("interactive_namibia_map")
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val currentZoom = zoomAnim.value
        val centerLat = centerLatAnim.value.toDouble()
        val centerLon = centerLonAnim.value.toDouble()
        val worldSizePx = tileBaseSizePx * 2.0.pow(currentZoom.toDouble())
        val centerWorldX = lonToMercatorNormX(centerLon) * worldSizePx
        val centerWorldY = latToMercatorNormY(centerLat) * worldSizePx

        fun projectToScreen(lat: Double, lon: Double): Offset {
            val wx = lonToMercatorNormX(lon) * worldSizePx
            val wy = latToMercatorNormY(lat) * worldSizePx
            return Offset(
                x = (wx - centerWorldX + widthPx / 2f).toFloat(),
                y = (wy - centerWorldY + heightPx / 2f).toFloat()
            )
        }

        // 1. Accurate Web-Mercator vector underlay (instant display before tiles finish loading)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val borderPath = Path().apply {
                NAMIBIA_BORDER_POINTS.forEachIndexed { idx, (lat, lon) ->
                    val pt = projectToScreen(lat, lon)
                    if (idx == 0) moveTo(pt.x, pt.y) else lineTo(pt.x, pt.y)
                }
                close()
            }
            drawPath(borderPath, color = googleLandColor)
            drawPath(
                borderPath,
                color = googleBorderColor,
                style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Main Namibian highways (B1, B2, B4, B6, B8)
            val whk = projectToScreen(-22.5609, 17.0658)
            val swk = projectToScreen(-22.6792, 14.5272)
            val osh = projectToScreen(-17.7883, 15.7044)
            val rnd = projectToScreen(-17.9333, 19.7667)
            val ktm = projectToScreen(-26.5833, 18.1333)
            val kmp = projectToScreen(-17.5000, 24.2667)
            val gbs = projectToScreen(-22.4500, 18.9667)
            val lud = projectToScreen(-26.6481, 15.1594)
            val okh = projectToScreen(-21.9833, 16.9167)
            val otj = projectToScreen(-20.4637, 16.6477)

            drawLine(googleRoadColor, whk, okh, strokeWidth = 2.dp.toPx())
            drawLine(googleRoadColor, okh, otj, strokeWidth = 2.dp.toPx())
            drawLine(googleRoadColor, otj, osh, strokeWidth = 2.dp.toPx())
            drawLine(googleRoadColor, okh, swk, strokeWidth = 2.dp.toPx())
            drawLine(googleRoadColor, otj, rnd, strokeWidth = 1.8.dp.toPx())
            drawLine(googleRoadColor, rnd, kmp, strokeWidth = 1.8.dp.toPx())
            drawLine(googleRoadColor, whk, ktm, strokeWidth = 2.dp.toPx())
            drawLine(googleRoadColor, ktm, lud, strokeWidth = 1.6.dp.toPx())
            drawLine(googleRoadColor, whk, gbs, strokeWidth = 1.8.dp.toPx())
        }

        // 2. Real Slippy Map Tiles via Coil (Carto Voyager / Dark / Esri Satellite / OSM)
        val tileZoom = floor(currentZoom.toDouble()).toInt().coerceIn(4, 17)
        val tileCount = 1 shl tileZoom
        val scaleFactor = 2.0.pow((currentZoom - tileZoom).toDouble()).toFloat()
        val renderedTileSizePx = tileBaseSizePx * scaleFactor
        val totalGridPx = tileCount * renderedTileSizePx
        val topLeftGridX = (lonToMercatorNormX(centerLon) * totalGridPx - widthPx / 2f).toFloat()
        val topLeftGridY = (latToMercatorNormY(centerLat) * totalGridPx - heightPx / 2f).toFloat()

        val minTileX = floor(topLeftGridX / renderedTileSizePx).toInt()
        val maxTileX = floor((topLeftGridX + widthPx) / renderedTileSizePx).toInt()
        val minTileY = floor(topLeftGridY / renderedTileSizePx).toInt().coerceIn(0, tileCount - 1)
        val maxTileY = floor((topLeftGridY + heightPx) / renderedTileSizePx).toInt().coerceIn(0, tileCount - 1)

        val tileSizeDpWithOverlap = with(density) { (ceil(renderedTileSizePx) + 1.5f).toDp() }

        Box(modifier = Modifier.fillMaxSize()) {
            for (ty in minTileY..maxTileY) {
                for (tx in minTileX..maxTileX) {
                    val wrappedTx = ((tx % tileCount) + tileCount) % tileCount
                    val screenX = (tx * renderedTileSizePx - topLeftGridX).roundToInt()
                    val screenY = (ty * renderedTileSizePx - topLeftGridY).roundToInt()
                    val tileUrl = tileUrlFor(activeLayer, isDark, tileZoom, wrappedTx, ty)
                    val tileKey = "${activeLayer.name}_${isDark}_${tileZoom}_${wrappedTx}_$ty"

                    key(tileKey) {
                        val request = remember(tileUrl, context) {
                            ImageRequest.Builder(context)
                                .data(tileUrl)
                                .addHeader("User-Agent", "NamBuild-Android/1.0")
                                .crossfade(false)
                                .build()
                        }
                        AsyncImage(
                            model = request,
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = Modifier
                                .offset { IntOffset(screenX, screenY) }
                                .size(tileSizeDpWithOverlap)
                        )
                    }
                }
            }
        }

        // 3. Google-Maps Radius Ring & Live GPS Blue Dot Overlay
        Canvas(modifier = Modifier.fillMaxSize()) {
            val selectedCity = NamibiaGeography.findCity(selectedCityName)
            if (selectedCity != null && radiusKm != null) {
                val pt = projectToScreen(selectedCity.latitude, selectedCity.longitude)
                val metersPerPixel = (156543.03392 * cos(Math.toRadians(selectedCity.latitude))) /
                    2.0.pow(currentZoom.toDouble()) * (tileBaseSizePx / 256.0)
                val radiusPx = ((radiusKm * 1000.0) / metersPerPixel).toFloat().coerceAtLeast(18.dp.toPx())

                drawCircle(
                    color = Color(0xFF4285F4).copy(alpha = 0.16f),
                    radius = radiusPx,
                    center = pt
                )
                drawCircle(
                    color = Color(0xFF4285F4).copy(alpha = 0.72f),
                    radius = radiusPx,
                    center = pt,
                    style = Stroke(width = 2.dp.toPx())
                )
            }

            if (userLocation != null) {
                val gpsPt = projectToScreen(userLocation.latitude, userLocation.longitude)
                drawCircle(
                    color = Color(0xFF4285F4).copy(alpha = 0.22f),
                    radius = 18.dp.toPx(),
                    center = gpsPt
                )
                drawCircle(
                    color = Color.White,
                    radius = 8.dp.toPx(),
                    center = gpsPt
                )
                drawCircle(
                    color = Color(0xFF1A73E8),
                    radius = 5.5.dp.toPx(),
                    center = gpsPt
                )
            }
        }

        // 4. Interactive City Chips when zoomed out (zoom < 9.5)
        if (currentZoom < 9.5f) {
            val keyCityNames = remember {
                setOf(
                    "Windhoek", "Swakopmund", "Walvis Bay", "Oshakati",
                    "Rundu", "Katima Mulilo", "Keetmanshoop", "Otjiwarongo",
                    "Gobabis", "Opuwo", "Tsumeb", "Mariental"
                )
            }
            NamibiaGeography.allMajorCities
                .filter { it.name in keyCityNames }
                .forEach { city ->
                    val pt = projectToScreen(city.latitude, city.longitude)
                    val isSelected = city.name == selectedCityName
                    if (pt.x in 12f..(widthPx - 64f) && pt.y in 12f..(heightPx - 28f)) {
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        x = (pt.x - 20f).roundToInt(),
                                        y = (pt.y - 12f).roundToInt()
                                    )
                                }
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isSelected) Color(0xFF1A73E8)
                                    else colors.surface.copy(alpha = 0.90f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Color.White else colors.outline,
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable {
                                    selectedPinListing = null
                                    onSelectCity(if (isSelected) null else city.name)
                                }
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = city.name,
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) Color.White else colors.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
        }

        // 5. Google-Maps-Style Price Callout Pins with Smart De-clustering
        val positionedPins = remember(listings, centerLat, centerLon, currentZoom, widthPx, heightPx) {
            val result = mutableListOf<PositionedPin>()
            val spreadRadiusPx = with(density) { 26.dp.toPx() }
            listings.take(20).forEach { item ->
                val raw = projectToScreen(item.latitude, item.longitude)
                if (raw.x in -40f..(widthPx + 40f) && raw.y in -40f..(heightPx + 40f)) {
                    var px = raw.x
                    var py = raw.y
                    val clusterCount = result.count { existing ->
                        hypot((existing.screenX - px).toDouble(), (existing.screenY - py).toDouble()) < spreadRadiusPx
                    }
                    if (clusterCount > 0) {
                        val angle = clusterCount * 1.35
                        px += (cos(angle) * spreadRadiusPx).toFloat()
                        py += (sin(angle) * spreadRadiusPx).toFloat()
                    }
                    result += PositionedPin(item, px, py)
                }
            }
            result
        }

        positionedPins.forEach { pin ->
            val isPinSelected = selectedPinListing?.id == pin.listing.id
            val pinBg = if (isPinSelected) colors.primary else colors.surface
            val pinFg = if (isPinSelected) colors.onPrimary else colors.onSurface
            val pinBorder = if (isPinSelected) colors.onPrimary else colors.outline

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (pin.screenX - 38f).roundToInt().coerceIn(6, (widthPx - 96f).roundToInt().coerceAtLeast(6)),
                            y = (pin.screenY - 30f).roundToInt().coerceIn(6, (heightPx - 46f).roundToInt().coerceAtLeast(6))
                        )
                    }
                    .clickable { selectedPinListing = pin.listing }
                    .testTag("map_pin_${pin.listing.id}")
            ) {
                Surface(
                    color = pinBg,
                    shape = RoundedCornerShape(50),
                    shadowElevation = if (isPinSelected) 10.dp else 4.dp,
                    modifier = Modifier.border(
                        width = if (isPinSelected) 1.5.dp else 1.dp,
                        color = pinBorder,
                        shape = RoundedCornerShape(50)
                    )
                ) {
                    Text(
                        text = Formatters.formatCompactNamb(pin.listing.priceAmount, pin.listing.pricePeriod),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = pinFg,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                // Classic Google-Maps teardrop pointer stem
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isPinSelected) colors.primary else Color(0xFFEA4335))
                        .border(1.5.dp, Color.White, CircleShape)
                )
            }
        }

        // 6. Top-Left Google-Maps Layers Selector
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = colors.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(50),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .border(1.dp, colors.outline, RoundedCornerShape(50))
                    .clickable { showLayerMenu = !showLayerMenu }
                    .testTag("map_layers_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    SvgIcon(
                        resId = R.drawable.ic_layers,
                        contentDescription = "Map layers",
                        tint = colors.onSurface,
                        size = 15.dp
                    )
                    Text(
                        text = activeLayer.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )
                }
            }

            AnimatedVisibility(
                visible = showLayerMenu,
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 }
            ) {
                Surface(
                    color = colors.surface.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.border(1.dp, colors.outline, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        MapLayerType.entries.forEach { layer ->
                            val selected = activeLayer == layer
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) colors.primary else Color.Transparent)
                                    .clickable {
                                        activeLayer = layer
                                        showLayerMenu = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = layer.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) colors.onPrimary else colors.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Top-Right Google-Maps Zoom & Reset Controls
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = colors.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(20.dp),
                shadowElevation = 4.dp,
                modifier = Modifier.border(1.dp, colors.outline, RoundedCornerShape(20.dp))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable {
                                scope.launch {
                                    zoomAnim.animateTo(
                                        (zoomAnim.value + 1.2f).coerceAtMost(MAX_ZOOM),
                                        tween(220)
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(1.dp)
                            .background(colors.outline)
                    )
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable {
                                scope.launch {
                                    zoomAnim.animateTo(
                                        (zoomAnim.value - 1.2f).coerceAtLeast(MIN_ZOOM),
                                        tween(220)
                                    )
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "−",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface
                        )
                    }
                }
            }

            if (currentZoom > 5.4f || selectedCityName != null) {
                Surface(
                    color = colors.surface.copy(alpha = 0.94f),
                    shape = CircleShape,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .size(36.dp)
                        .border(1.dp, colors.outline, CircleShape)
                        .clickable {
                            selectedPinListing = null
                            onSelectCity(null)
                            scope.launch {
                                launch { centerLatAnim.animateTo(DEFAULT_NAMIBIA_LAT.toFloat(), tween(500)) }
                                launch { centerLonAnim.animateTo(DEFAULT_NAMIBIA_LON.toFloat(), tween(500)) }
                                launch { zoomAnim.animateTo(DEFAULT_NAMIBIA_ZOOM, tween(500)) }
                            }
                        }
                        .testTag("map_reset_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "NA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // 8. Bottom-Right Expand/Collapse Map Toggle
        Surface(
            color = colors.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(50),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .border(1.dp, colors.outline, RoundedCornerShape(50))
                .clickable(onClick = onToggleExpandMap)
                .testTag("map_expand_toggle")
        ) {
            Text(
                text = if (isMapExpanded) "Show List" else "Expand Map",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        // 9. Bottom-Left Status Pill + Attribution
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (selectedCityName != null || userLocation != null) {
                val statusText = buildString {
                    if (selectedCityName != null) {
                        append(selectedCityName)
                        if (radiusKm != null) append(" • +$radiusKm km")
                    } else if (userLocation != null) {
                        append("Near ${userLocation.nearestCityName}")
                    }
                }
                Surface(
                    color = colors.surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .border(1.dp, colors.outline, RoundedCornerShape(50))
                        .clickable {
                            selectedPinListing = null
                            onSelectCity(null)
                            scope.launch {
                                launch { centerLatAnim.animateTo(DEFAULT_NAMIBIA_LAT.toFloat(), tween(500)) }
                                launch { centerLonAnim.animateTo(DEFAULT_NAMIBIA_LON.toFloat(), tween(500)) }
                                launch { zoomAnim.animateTo(DEFAULT_NAMIBIA_ZOOM, tween(500)) }
                            }
                        }
                ) {
                    Text(
                        text = "$statusText • Clear",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = when (activeLayer) {
                    MapLayerType.SATELLITE -> "Imagery © Esri"
                    MapLayerType.STREETS -> "© OpenStreetMap"
                    MapLayerType.STANDARD -> "© Carto • © OSM"
                },
                fontSize = 9.sp,
                color = if (activeLayer == MapLayerType.SATELLITE || isDark) {
                    Color.White.copy(alpha = 0.78f)
                } else {
                    Color.Black.copy(alpha = 0.58f)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (activeLayer == MapLayerType.SATELLITE || isDark) {
                            Color.Black.copy(alpha = 0.35f)
                        } else {
                            Color.White.copy(alpha = 0.65f)
                        }
                    )
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }

        // 10. Floating Google-Maps Selected Pin Preview Card
        AnimatedVisibility(
            visible = selectedPinListing != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            selectedPinListing?.let { item ->
                Surface(
                    color = colors.surface,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
                        .clickable { onSelectListing(item) }
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PropertyPhoto(
                            propertyType = item.propertyType,
                            city = item.city,
                            seed = item.id.hashCode(),
                            contentDescription = item.title,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.suburb}, ${item.city}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = Formatters.formatCompactNamb(item.priceAmount, item.pricePeriod),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimaryContainer
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.primary)
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "View",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
