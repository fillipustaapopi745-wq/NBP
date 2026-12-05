package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import kotlin.math.abs

@DrawableRes
fun resolvePropertyPhotoRes(
    propertyType: String,
    city: String = "",
    seed: Int = 0
): Int {
    val normalizedType = propertyType.lowercase()
    val normalizedCity = city.lowercase()
    val isCoastal = normalizedCity.contains("swakopmund") ||
        normalizedCity.contains("walvis") ||
        normalizedCity.contains("luderitz") ||
        normalizedCity.contains("lüderitz")

    return when {
        normalizedType == "erf_land" -> R.drawable.img_erf_land_1796323221630
        normalizedType == "apartment" || normalizedType == "commercial" ->
            R.drawable.img_apartment_modern_1796323220559
        normalizedType == "project" || normalizedType == "development" ->
            R.drawable.img_construction_project_1796323221794
        normalizedType == "townhouse" || isCoastal ->
            R.drawable.img_coastal_townhouse_1796323221998
        else -> {
            val housePool = listOf(
                R.drawable.img_house_villa_1796323221060,
                R.drawable.img_coastal_townhouse_1796323221998,
                R.drawable.img_construction_project_1796323221794
            )
            housePool[abs(seed) % housePool.size]
        }
    }
}

@Composable
fun PropertyPhoto(
    propertyType: String,
    city: String = "",
    seed: Int = 0,
    contentDescription: String? = null,
    showTopBottomScrim: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageRes = resolvePropertyPhotoRes(
        propertyType = propertyType,
        city = city,
        seed = seed
    )
    val request = remember(imageRes, context) {
        ImageRequest.Builder(context)
            .data(imageRes)
            .crossfade(120)
            .build()
    }
    Box(modifier = modifier) {
        AsyncImage(
            model = request,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (showTopBottomScrim) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.28f),
                            0.35f to Color.Transparent,
                            0.65f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.42f)
                        )
                    )
            )
        }
    }
}
