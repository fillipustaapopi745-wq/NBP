package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.data.model.Formatters
import com.example.data.model.PropertyListing

@Composable
fun PropertyTileCard(
    listing: PropertyListing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLiked: Boolean = false,
    likeCount: Int = 0,
    onToggleLike: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val saveTint by animateColorAsState(
        targetValue = if (isSaved) colors.error else colors.onSurface,
        animationSpec = spring(),
        label = "tile_save_tint"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("property_card_${listing.id}"),
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .clip(RoundedCornerShape(13.dp))
            ) {
                PropertyPhoto(
                    propertyType = listing.propertyType,
                    city = listing.city,
                    seed = listing.id.hashCode(),
                    contentDescription = listing.title,
                    showTopBottomScrim = true,
                    modifier = Modifier.fillMaxSize()
                )

                val badge = listing.badgeLabel ?: if (listing.listingType == "rent") "Rent" else "Sale"
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface.copy(alpha = 0.92f))
                        .border(1.dp, colors.outline, RoundedCornerShape(50))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSave)
                        .testTag("save_button_${listing.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(colors.surface.copy(alpha = 0.92f))
                            .border(1.dp, colors.outline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        SvgIcon(
                            resId = if (isSaved) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline,
                            contentDescription = if (isSaved) "Remove from saved" else "Save property",
                            tint = saveTint,
                            size = 15.dp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.primary)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = Formatters.formatCompactNamb(listing.priceAmount, listing.pricePeriod),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = listing.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            Text(
                text = "${listing.suburb}, ${listing.city}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 2.dp)
            )

            Spacer(modifier = Modifier.weight(1f, fill = true))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (listing.bedrooms > 0) {
                        TileInlineSpec(iconRes = R.drawable.ic_bed, text = "${listing.bedrooms}")
                    }
                    if (listing.bathrooms > 0) {
                        TileInlineSpec(iconRes = R.drawable.ic_bath, text = "${listing.bathrooms}")
                    }
                    if (listing.bedrooms == 0L && listing.bathrooms == 0L) {
                        val areaText = when {
                            listing.floorAreaSqm > 0 -> "${listing.floorAreaSqm} m²"
                            listing.erfAreaSqm > 0 -> "${listing.erfAreaSqm} m²"
                            else -> null
                        }
                        if (areaText != null) {
                            TileInlineSpec(iconRes = R.drawable.ic_area, text = areaText)
                        }
                    }
                }

                if (onToggleLike != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (isLiked) colors.primaryContainer else colors.surfaceContainerHigh)
                            .border(
                                1.dp,
                                if (isLiked) colors.primary else colors.outline,
                                RoundedCornerShape(50)
                            )
                            .clickable(onClick = onToggleLike)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("like_button_${listing.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SvgIcon(
                            resId = if (isLiked) R.drawable.ic_thumb_up_filled else R.drawable.ic_thumb_up_outline,
                            contentDescription = if (isLiked) "Unlike property" else "Like property",
                            tint = if (isLiked) colors.onPrimaryContainer else colors.onSurfaceVariant,
                            size = 12.dp
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$likeCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLiked) colors.onPrimaryContainer else colors.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TileInlineSpec(
    iconRes: Int,
    text: String
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        SvgIcon(
            resId = iconRes,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            size = 12.dp
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
