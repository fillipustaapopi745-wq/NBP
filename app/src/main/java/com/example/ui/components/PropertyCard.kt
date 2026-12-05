package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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

@OptIn(ExperimentalLayoutApi::class)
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
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, colors.outline, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("property_card_${listing.id}"),
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 144.dp else 178.dp)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                PropertyPhoto(
                    propertyType = listing.propertyType,
                    city = listing.city,
                    seed = listing.id.hashCode(),
                    contentDescription = listing.title,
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
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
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
                        tint = if (isSaved) colors.error else colors.onSurface,
                        size = 18.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.primary)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = Formatters.formatCompactNamb(listing.priceAmount, listing.pricePeriod),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecChip(
                    iconRes = R.drawable.ic_map_pin,
                    text = listing.city
                )
                if (listing.bedrooms > 0) {
                    SpecChip(
                        iconRes = R.drawable.ic_bed,
                        text = "${listing.bedrooms} Beds"
                    )
                }
                if (listing.bathrooms > 0) {
                    SpecChip(
                        iconRes = R.drawable.ic_bath,
                        text = "${listing.bathrooms} Baths"
                    )
                }
                val areaLabel = if (listing.floorAreaSqm > 0) {
                    "${listing.floorAreaSqm} m2"
                } else if (listing.erfAreaSqm > 0) {
                    "${listing.erfAreaSqm} m2 Erf"
                } else {
                    listing.verificationLabel
                }
                SpecChip(
                    iconRes = R.drawable.ic_area,
                    text = areaLabel
                )
            }

            if (onToggleLike != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                                .padding(horizontal = 10.dp, vertical = 6.dp)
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
                                .padding(horizontal = 10.dp, vertical = 6.dp),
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
