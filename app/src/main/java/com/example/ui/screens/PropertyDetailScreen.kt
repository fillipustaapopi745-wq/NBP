package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.R
import com.example.data.model.Formatters
import com.example.data.model.ListingComment
import com.example.data.model.ListingType
import com.example.data.model.PropertyCategory
import com.example.data.model.PropertyListing
import com.example.ui.components.EnquirySheet
import com.example.ui.components.PropertyPhoto
import com.example.ui.components.SpecChip
import com.example.ui.components.SvgIcon

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyDetailScreen(
    listing: PropertyListing,
    isSignedIn: Boolean,
    currentUserId: String,
    isSaved: Boolean,
    isLiked: Boolean,
    likeCount: Int,
    comments: List<ListingComment>,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleLike: () -> Unit,
    onAddComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    onOpenOnMap: () -> Unit,
    onSendDirectMessage: (String) -> Unit,
    onSubmitEnquiry: (channel: String, message: String) -> Unit,
    onRequireAccount: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var showEnquirySheet by remember { mutableStateOf(false) }
    var showMessageSheet by remember { mutableStateOf(false) }
    var selectedSpecTab by remember { mutableIntStateOf(0) }
    var commentDraft by remember { mutableStateOf("") }
    val specTabs = listOf("Overview", "Plot & Area", "Provider")
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val isOwner = isSignedIn && listing.userId == currentUserId

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Surface(
            color = colors.surfaceContainer,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.outline, RoundedCornerShape(28.dp))
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(290.dp)
                ) {
                    PropertyPhoto(
                        propertyType = listing.propertyType,
                        city = listing.city,
                        seed = listing.id.hashCode(),
                        contentDescription = listing.title,
                        showTopBottomScrim = true,
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(colors.surface.copy(alpha = 0.92f))
                                .border(1.dp, colors.outline, CircleShape)
                                .clickable(onClick = onBack)
                                .testTag("detail_back_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            SvgIcon(
                                resId = R.drawable.ic_arrow_back,
                                contentDescription = "Back",
                                tint = colors.onSurface,
                                size = 20.dp
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.surface.copy(alpha = 0.90f))
                                .border(1.dp, colors.outline, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = listing.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = "${listing.suburb}, ${listing.city}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPrimaryContainer,
                                maxLines = 1
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(colors.surface.copy(alpha = 0.92f))
                                .border(1.dp, colors.outline, CircleShape)
                                .clickable {
                                    if (!isSignedIn) onRequireAccount("Save Property")
                                    else onToggleSave()
                                }
                                .testTag("detail_save_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            SvgIcon(
                                resId = if (isSaved) R.drawable.ic_heart_filled else R.drawable.ic_heart_outline,
                                contentDescription = if (isSaved) "Remove saved" else "Save property",
                                tint = if (isSaved) colors.error else colors.onSurface,
                                size = 20.dp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(colors.surface.copy(alpha = 0.94f))
                                .border(1.dp, colors.outline, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                SvgIcon(
                                    resId = R.drawable.ic_verified,
                                    contentDescription = null,
                                    tint = colors.onPrimary,
                                    size = 16.dp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = listing.providerName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "${listing.providerRole} • ${listing.verificationLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }

                        val metricValue = if (listing.floorAreaSqm > 0) {
                            "${listing.floorAreaSqm}\nm2"
                        } else {
                            "${listing.erfAreaSqm}\nm2"
                        }
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(colors.primary)
                                .border(1.dp, colors.surface, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = metricValue,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.surfaceContainer)
                    .border(1.dp, colors.outline, RoundedCornerShape(50))
                    .clickable { selectedSpecTab = (selectedSpecTab + 1) % specTabs.size }
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = specTabs[selectedSpecTab],
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
                SvgIcon(
                    resId = R.drawable.ic_chevron_down,
                    contentDescription = "Cycle detail view",
                    tint = colors.onSurfaceVariant,
                    size = 18.dp
                )
            }

            Row(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isLiked) colors.primary else colors.surfaceContainer)
                    .border(
                        1.dp,
                        if (isLiked) colors.primary else colors.outline,
                        RoundedCornerShape(50)
                    )
                    .clickable {
                        if (!isSignedIn) onRequireAccount("Like Listing")
                        else onToggleLike()
                    }
                    .padding(horizontal = 14.dp)
                    .testTag("detail_like_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SvgIcon(
                    resId = if (isLiked) R.drawable.ic_thumb_up_filled else R.drawable.ic_thumb_up_outline,
                    contentDescription = if (isLiked) "Unlike property" else "Like property",
                    tint = if (isLiked) colors.onPrimary else colors.onSurface,
                    size = 18.dp
                )
                Text(
                    text = likeCount.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isLiked) colors.onPrimary else colors.onSurface
                )
            }

            CircleActionButton(
                iconRes = R.drawable.ic_map_pin,
                contentDescription = "View city on interactive map",
                onClick = onOpenOnMap,
                testTag = "detail_map_button"
            )

            CircleActionButton(
                iconRes = R.drawable.ic_directions,
                contentDescription = "Open directions in maps app",
                onClick = {
                    val uri = "geo:${listing.latitude},${listing.longitude}?q=${listing.latitude},${listing.longitude}(${Uri.encode(listing.title)})".toUri()
                    val intent = Intent(Intent.ACTION_VIEW, uri)
                    try {
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        Toast.makeText(context, "Opening location on in-app Namibia map", Toast.LENGTH_SHORT).show()
                        onOpenOnMap()
                    }
                },
                testTag = "detail_directions_button"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            color = colors.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.outline, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${ListingType.fromKey(listing.listingType).label} • ${PropertyCategory.fromKey(listing.propertyType).label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = Formatters.formatCurrencyNamb(listing.priceAmount, listing.pricePeriod),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.onSurface
                        )
                    }

                    val expiryText = Formatters.formatExpiryStatus(listing)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.surfaceContainerHigh)
                            .border(1.dp, colors.outline, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = expiryText,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (listing.isListingExpiringSoon() || listing.isListingExpired()) colors.error else colors.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (listing.bedrooms > 0) {
                        SpecChip(iconRes = R.drawable.ic_bed, text = "${listing.bedrooms} Bedrooms")
                    }
                    if (listing.bathrooms > 0) {
                        SpecChip(iconRes = R.drawable.ic_bath, text = "${listing.bathrooms} Bathrooms")
                    }
                    if (listing.parkingSpaces > 0) {
                        SpecChip(iconRes = R.drawable.ic_parking, text = "${listing.parkingSpaces} Parking")
                    }
                    if (listing.floorAreaSqm > 0) {
                        SpecChip(iconRes = R.drawable.ic_area, text = "${listing.floorAreaSqm} m2 Floor")
                    }
                    if (listing.erfAreaSqm > 0) {
                        SpecChip(iconRes = R.drawable.ic_layers, text = "${listing.erfAreaSqm} m2 Erf")
                    }
                    if (listing.furnished) {
                        SpecChip(iconRes = R.drawable.ic_home, text = "Furnished")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val tabText = when (selectedSpecTab) {
                    0 -> listing.description
                    1 -> "Located in ${listing.suburb}, ${listing.city} (${listing.region} Region). Floor area ${listing.floorAreaSqm} m², Erf size ${listing.erfAreaSqm} m²."
                    else -> "Listed by ${listing.providerName} (${listing.providerRole}). Verification: ${listing.verificationLabel}."
                }
                androidx.compose.animation.AnimatedContent(
                    targetState = tabText,
                    label = "detail_spec_tab_content"
                ) { contentText ->
                    Text(
                        text = contentText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    if (!isSignedIn) onRequireAccount("Message Seller")
                    else showMessageSheet = true
                },
                enabled = !isOwner,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("detail_message_seller_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                SvgIcon(
                    resId = R.drawable.ic_chat,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    size = 18.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isOwner) "Your Listing" else "Message Seller",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = {
                    if (!isSignedIn) onRequireAccount("Book Viewing")
                    else showEnquirySheet = true
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("detail_enquire_button"),
                shape = RoundedCornerShape(50)
            ) {
                SvgIcon(
                    resId = R.drawable.ic_arrow_outward,
                    contentDescription = null,
                    tint = colors.onSurface,
                    size = 16.dp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Book Viewing",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceContainerHigh)
                    .border(1.dp, colors.outline, CircleShape)
                    .clickable {
                        if (!isSignedIn) {
                            onRequireAccount("Request Callback")
                        } else {
                            onSubmitEnquiry(
                                "phone",
                                "Callback requested for ${listing.title} in ${listing.city}."
                            )
                        }
                    }
                    .testTag("detail_call_log_button"),
                contentAlignment = Alignment.Center
            ) {
                SvgIcon(
                    resId = R.drawable.ic_phone,
                    contentDescription = "Request callback",
                    tint = colors.onPrimaryContainer,
                    size = 20.dp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            color = colors.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, colors.outline, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SvgIcon(
                            resId = R.drawable.ic_comment,
                            contentDescription = null,
                            tint = colors.onPrimaryContainer,
                            size = 20.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Comments (${comments.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                    }
                    Text(
                        text = "Public Q&A",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!isSignedIn) {
                    OutlinedButton(
                        onClick = { onRequireAccount("Post Comment") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("detail_guest_comment_button"),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Create an account to use Post Comment",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { if (it.length <= 600) commentDraft = it },
                            placeholder = { Text("Ask a question or leave feedback...") },
                            maxLines = 3,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detail_comment_input"),
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.surfaceContainerHigh,
                                unfocusedContainerColor = colors.surfaceContainerHigh,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.outline,
                                focusedTextColor = colors.onSurface,
                                unfocusedTextColor = colors.onSurface
                            )
                        )

                        val canPostComment = commentDraft.trim().isNotEmpty()
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(if (canPostComment) colors.primary else colors.surfaceContainerHigh)
                                .border(1.dp, colors.outline, CircleShape)
                                .clickable(enabled = canPostComment) {
                                    val text = commentDraft.trim()
                                    commentDraft = ""
                                    onAddComment(text)
                                }
                                .testTag("detail_post_comment_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            SvgIcon(
                                resId = R.drawable.ic_send,
                                contentDescription = "Post comment",
                                tint = if (canPostComment) colors.onPrimary else colors.onSurfaceVariant,
                                size = 18.dp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (comments.isEmpty()) {
                    Text(
                        text = if (!isSignedIn) {
                            "Sign in to view or post public comments on this listing."
                        } else {
                            "No comments yet. Ask about erf levies, construction stage, or viewing availability."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        comments.forEach { comment ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.surfaceContainerHigh)
                                    .border(1.dp, colors.outline, RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = comment.authorName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.onSurface
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = Formatters.formatShortTimestamp(comment.createdAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant
                                            )
                                            if (comment.userId == currentUserId) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.surfaceContainer)
                                                        .clickable { onDeleteComment(comment.id) }
                                                        .testTag("delete_comment_${comment.id}"),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    SvgIcon(
                                                        resId = R.drawable.ic_close,
                                                        contentDescription = "Delete comment",
                                                        tint = colors.error,
                                                        size = 14.dp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = comment.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }

    if (showEnquirySheet) {
        EnquirySheet(
            targetTitle = listing.title,
            providerName = listing.providerName,
            defaultMessage = "Hello ${listing.providerName}, I would like more details on ${listing.title} in ${listing.city}.",
            onSubmit = onSubmitEnquiry,
            onDismiss = { showEnquirySheet = false }
        )
    }

    if (showMessageSheet) {
        DirectMessageSheet(
            listingTitle = listing.title,
            recipientName = listing.providerName,
            defaultText = "Hi ${listing.providerName}, is ${listing.title} in ${listing.city} still available?",
            onSend = { text ->
                onSendDirectMessage(text)
                showMessageSheet = false
            },
            onDismiss = { showMessageSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DirectMessageSheet(
    listingTitle: String,
    recipientName: String,
    defaultText: String,
    onSend: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var message by remember(defaultText) { mutableStateOf(defaultText) }
    val colors = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = "Message $recipientName",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = listingTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            OutlinedTextField(
                value = message,
                onValueChange = { if (it.length <= 1000) message = it },
                label = { Text("Direct Message") },
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("direct_message_input"),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHigh,
                    unfocusedContainerColor = colors.surfaceContainerHigh,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onSend(message.trim()) },
                enabled = message.trim().isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("send_direct_message_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                SvgIcon(
                    resId = R.drawable.ic_send,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    size = 18.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Message", fontWeight = FontWeight.Bold)
            }
        }
    }
}
