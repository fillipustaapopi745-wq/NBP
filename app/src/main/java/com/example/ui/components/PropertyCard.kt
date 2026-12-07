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
fun PropertyCard(
    listing: PropertyListing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    isLiked: Boolean = false,
    likeCount: Int = 0,
    commentCount: Int = 0,
    onToggleLike: (() -> Unit)? = null
) {
    if (compact) {
        CompactPropertyRowCard(
            listing = listing,
            isSaved = isSaved,
            onToggleSave = onToggleSave,
            onClick = onClick,
            isLiked = isLiked,
            likeCount = likeCount,
            onToggleLike = onToggleLike,
            modifier = modifier
        )
    } else {
        FeedPropertyCard(
            listing = listing,
            isSaved = isSaved,
            onToggleSave = onToggleSave,
            onClick = onClick,
            isLiked = isLiked,
            likeCount = likeCount,
            commentCount = commentCount,
            onToggleLike = onToggleLike,
            modifier = modifier
        )
    }
}

@Composable
private fun CompactPropertyRowCard(
    listing: PropertyListing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    isLiked: Boolean,
    likeCount: Int,
    onToggleLike: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val saveTint by animateColorAsState(
        targetValue = if (isSaved) colors.error else colors.onSurfaceVariant,
        animationSpec = spring(),
        label = "compact_save_tint"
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                PropertyPhoto(
                    propertyType = listing.propertyType,
                    city = listing.city,
                    seed = listing.id.hashCode(),
                    contentDescription = listing.title,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = Formatters.formatCompactNamb(listing.priceAmount, listing.pricePeriod),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimaryContainer,
                        maxLines = 1
                    )
                    val badge = listing.badgeLabel ?: if (listing.listingType == "rent") "Rent" else "Sale"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.surfaceContainerHigh)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = listing.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${listing.suburb}, ${listing.city}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (listing.bedrooms > 0) {
                        InlineSpec(iconRes = R.drawable.ic_bed, text = "${listing.bedrooms}")
                    }
                    if (listing.bathrooms > 0) {
                        InlineSpec(iconRes = R.drawable.ic_bath, text = "${listing.bathrooms}")
                    }
                    val areaText = when {
                        listing.floorAreaSqm > 0 -> "${listing.floorAreaSqm} m²"
                        listing.erfAreaSqm > 0 -> "${listing.erfAreaSqm} m²"
                        else -> null
                    }
                    if (areaText != null) {
                        InlineSpec(iconRes = R.drawable.ic_area, text = areaText)
                    }
                    if (onToggleLike != null && likeCount > 0) {
                        InlineSpec(
                            iconRes = if (isLiked) R.drawable.ic_thumb_up_filled else R.drawable.ic_thumb_up_outline,
                            text = "$likeCount"
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onToggleSave)
                    .testTag("save_button_${listing.id}"),
                contentAlignment = Alignment.Center
            ) {
                SvgIcon(
                    resId = if (isSaved) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline,
                    contentDescription = if (isSaved) "Remove from saved" else "Save property",
                    tint = saveTint,
                    size = 19.dp
                )
            }
        }
    }
}

@Composable
private fun FeedPropertyCard(
    listing: PropertyListing,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onClick: () -> Unit,
    isLiked: Boolean,
    likeCount: Int,
    commentCount: Int,
    onToggleLike: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val saveTint by animateColorAsState(
        targetValue = if (isSaved) colors.error else colors.onSurface,
        animationSpec = spring(),
        label = "feed_save_tint"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("property_card_${listing.id}"),
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                PropertyPhoto(
                    propertyType = listing.propertyType,
                    city = listing.city,
                    seed = listing.id.hashCode(),
                    contentDescription = listing.title,
                    showTopBottomScrim = true,
                    modifier = Modifier.fillMaxSize()
                )

                val badge = listing.badgeLabel ?: if (listing.listingType == "rent") "To Rent" else "Verified"
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface.copy(alpha = 0.92f))
                        .border(1.dp, colors.outline, RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.primary)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = Formatters.formatCompactNamb(listing.priceAmount, listing.pricePeriod),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(colors.surface.copy(alpha = 0.92f))
                        .border(1.dp, colors.outline, CircleShape)
                        .clickable(onClick = onToggleSave)
                        .testTag("save_button_${listing.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    SvgIcon(
                        resId = if (isSaved) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline,
                        contentDescription = if (isSaved) "Remove from saved" else "Save property",
                        tint = saveTint,
                        size = 18.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${listing.suburb}, ${listing.city}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (listing.bedrooms > 0) {
                        InlineSpec(iconRes = R.drawable.ic_bed, text = "${listing.bedrooms}")
                    }
                    if (listing.bathrooms > 0) {
                        InlineSpec(iconRes = R.drawable.ic_bath, text = "${listing.bathrooms}")
                    }
                    val areaLabel = if (listing.floorAreaSqm > 0) {
                        "${listing.floorAreaSqm} m²"
                    } else if (listing.erfAreaSqm > 0) {
                        "${listing.erfAreaSqm} m²"
                    } else {
                        null
                    }
                    if (areaLabel != null) {
                        InlineSpec(iconRes = R.drawable.ic_area, text = areaLabel)
                    }
                }
            }

            if (onToggleLike != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("like_button_${listing.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SvgIcon(
                                resId = if (isLiked) R.drawable.ic_thumb_up_filled else R.drawable.ic_thumb_up_outline,
                                contentDescription = if (isLiked) "Unlike property" else "Like property",
                                tint = if (isLiked) colors.onPrimaryContainer else colors.onSurfaceVariant,
                                size = 14.dp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$likeCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLiked) colors.onPrimaryContainer else colors.onSurface
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(colors.surfaceContainerHigh)
                                .border(1.dp, colors.outline, RoundedCornerShape(50))
                                .clickable(onClick = onClick)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SvgIcon(
                                resId = R.drawable.ic_comment,
                                contentDescription = "Comments",
                                tint = colors.onSurfaceVariant,
                                size = 14.dp
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$commentCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurface
                            )
                        }
                    }

                    val expiryText = listing.remainingDays()?.let { days ->
                        if (days <= 3) "${days}d left" else null
                    }
                    if (expiryText != null) {
                        Text(
                            text = expiryText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineSpec(
    iconRes: Int,
    text: String
) {
    val colors = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        SvgIcon(
            resId = iconRes,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            size = 13.dp
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun SpecChip(
    iconRes: Int,
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(colors.surfaceContainerHigh)
            .border(1.dp, colors.outline, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SvgIcon(
            resId = iconRes,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            size = 14.dp
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
