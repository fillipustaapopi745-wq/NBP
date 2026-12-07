package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Conversation
import com.example.data.model.DirectMessage
import com.example.data.model.EnquiryLead
import com.example.data.model.FavouriteListing
import com.example.data.model.Formatters
import com.example.data.model.PropertyListing
import com.example.ui.components.PropertyPhoto
import com.example.ui.components.SvgIcon

@Composable
fun SavedEnquiriesScreen(
    isSignedIn: Boolean,
    currentUserId: String,
    favourites: List<FavouriteListing>,
    enquiries: List<EnquiryLead>,
    conversations: List<Conversation>,
    selectedConversationId: String?,
    activeMessages: List<DirectMessage>,
    allListings: List<PropertyListing>,
    initialTab: Int = 0,
    tabRequestNonce: Int = 0,
    onRequestSignIn: () -> Unit,
    onSelectListing: (PropertyListing) -> Unit,
    onRemoveFavourite: (PropertyListing) -> Unit,
    onSelectConversation: (String?) -> Unit,
    onSendReply: (Conversation, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by androidx.compose.runtime.saveable.rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(tabRequestNonce, selectedConversationId) {
        if (selectedConversationId != null) {
            selectedTab = 1
        } else if (tabRequestNonce > 0 && initialTab in 0..2) {
            selectedTab = initialTab
        }
    }

    val activeConversation = remember(conversations, selectedConversationId) {
        if (selectedConversationId == null) null
        else conversations.firstOrNull { it.id == selectedConversationId }
    }

    if (isSignedIn && selectedTab == 1 && activeConversation != null) {
        ChatThreadView(
            currentUserId = currentUserId,
            conversation = activeConversation,
            messages = activeMessages,
            onBack = { onSelectConversation(null) },
            onSendReply = { text -> onSendReply(activeConversation, text) },
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(
                text = "Your Shortlist & Inbox",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "Saved & Messages",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onBackground
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(50))
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outline, RoundedCornerShape(50))
                .padding(4.dp)
        ) {
            val tabs = listOf(
                "Saved (${favourites.size})",
                "Messages (${conversations.size})",
                "Enquiries (${enquiries.size})"
            )
            tabs.forEachIndexed { index, label ->
                val selected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.primary else Color.Transparent)
                        .clickable {
                            if (index != 1) onSelectConversation(null)
                            selectedTab = index
                        }
                        .testTag("saved_tab_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (selected) colors.onPrimary else colors.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!isSignedIn) {
            val gatedName = when (selectedTab) {
                0 -> "Save Property"
                1 -> "Message Seller"
                else -> "Book Viewing & Enquiries"
            }
            GuestAccountCard(
                iconRes = if (selectedTab == 0) R.drawable.ic_bookmark else R.drawable.ic_chat,
                featureName = gatedName,
                subtitle = "Create an account to use $gatedName and keep your shortlisted properties, seller chats, and enquiries synced.",
                onRequestSignIn = onRequestSignIn
            )
            return
        }

        when (selectedTab) {
            0 -> {
                if (favourites.isEmpty()) {
                    EmptyShortlistState(
                        iconRes = R.drawable.ic_bookmark,
                        title = "No saved properties yet",
                        subtitle = "Tap the heart button on any listing across Namibia to compare options here."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = favourites,
                            key = { it.id.ifBlank { it.listingId } },
                            contentType = { "favourite_row" }
                        ) { fav ->
                            val matchedListing = allListings.firstOrNull { it.id == fav.listingId }
                            val fallbackListing = matchedListing ?: PropertyListing(
                                id = fav.listingId,
                                title = fav.title,
                                city = fav.city,
                                region = fav.region,
                                priceAmount = fav.priceAmount
                            )
                            Surface(
                                color = colors.surfaceContainer,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
                                    .clickable { onSelectListing(fallbackListing) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PropertyPhoto(
                                        propertyType = matchedListing?.propertyType ?: "house",
                                        city = fav.city,
                                        seed = fav.listingId.hashCode(),
                                        contentDescription = fav.title,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = fav.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.onSurface
                                        )
                                        Text(
                                            text = "${fav.city}, ${fav.region}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = Formatters.formatCurrencyNamb(fav.priceAmount),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.onPrimaryContainer
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .background(colors.surfaceContainerHigh)
                                            .clickable {
                                                val fallback = matchedListing ?: PropertyListing(
                                                    id = fav.listingId,
                                                    title = fav.title,
                                                    city = fav.city,
                                                    region = fav.region,
                                                    priceAmount = fav.priceAmount
                                                )
                                                onRemoveFavourite(fallback)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SvgIcon(
                                            resId = R.drawable.ic_heart_filled,
                                            contentDescription = "Remove saved property",
                                            tint = colors.error,
                                            size = 18.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (conversations.isEmpty()) {
                    EmptyShortlistState(
                        iconRes = R.drawable.ic_chat,
                        title = "No messages yet",
                        subtitle = "Open any property listing and tap Message Seller to start a real-time chat."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = conversations,
                            key = { it.id },
                            contentType = { "conversation_row" }
                        ) { conv ->
                            val partnerName = conv.participantNames.entries
                                .firstOrNull { it.key != currentUserId }
                                ?.value
                                ?.ifBlank { "Marketplace Member" }
                                ?: "Marketplace Member"

                            Surface(
                                color = colors.surfaceContainer,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                                    .clickable { onSelectConversation(conv.id) }
                                    .testTag("conversation_card_${conv.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(colors.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        SvgIcon(
                                            resId = R.drawable.ic_chat,
                                            contentDescription = null,
                                            tint = colors.onPrimaryContainer,
                                            size = 20.dp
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
                                                text = partnerName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = Formatters.formatShortTimestamp(conv.updatedAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = "${conv.listingTitle} • ${conv.listingCity}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.onPrimaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = conv.lastMessage,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                if (enquiries.isEmpty()) {
                    EmptyShortlistState(
                        iconRes = R.drawable.ic_chat,
                        title = "No enquiries sent yet",
                        subtitle = "Submit a viewing request or builder quotation to track replies here."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = enquiries,
                            key = { it.id },
                            contentType = { "enquiry_row" }
                        ) { lead ->
                            Surface(
                                color = colors.surfaceContainer,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem()
                                    .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = lead.targetTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(colors.secondary.copy(alpha = 0.14f))
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = lead.status.replaceFirstChar { it.uppercase() },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.secondary
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${lead.providerName} • ${lead.city} • via ${lead.contactChannel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = lead.message,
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
    }
}

@Composable
private fun ChatThreadView(
    currentUserId: String,
    conversation: Conversation,
    messages: List<DirectMessage>,
    onBack: () -> Unit,
    onSendReply: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = MaterialTheme.colorScheme
    var replyDraft by remember { mutableStateOf("") }
    val partnerName = conversation.participantNames.entries
        .firstOrNull { it.key != currentUserId }
        ?.value
        ?.ifBlank { "Marketplace Member" }
        ?: "Marketplace Member"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outline)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleActionButton(
                iconRes = R.drawable.ic_arrow_back,
                contentDescription = "Back to messages",
                onClick = onBack,
                testTag = "chat_back_button"
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = partnerName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${conversation.listingTitle} • ${conversation.listingCity}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        val chatListState = androidx.compose.foundation.lazy.rememberLazyListState()
        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) {
                chatListState.animateScrollToItem(messages.lastIndex)
            }
        }

        LazyColumn(
            state = chatListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = messages,
                key = { it.id },
                contentType = { "chat_bubble" }
            ) { msg ->
                val isMine = msg.senderId == currentUserId
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Column(
                        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 18.dp,
                                        topEnd = 18.dp,
                                        bottomStart = if (isMine) 18.dp else 4.dp,
                                        bottomEnd = if (isMine) 4.dp else 18.dp
                                    )
                                )
                                .background(if (isMine) colors.primary else colors.surfaceContainer)
                                .border(
                                    1.dp,
                                    if (isMine) colors.primary else colors.outline,
                                    RoundedCornerShape(
                                        topStart = 18.dp,
                                        topEnd = 18.dp,
                                        bottomStart = if (isMine) 18.dp else 4.dp,
                                        bottomEnd = if (isMine) 4.dp else 18.dp
                                    )
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isMine) colors.onPrimary else colors.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = Formatters.formatShortTimestamp(msg.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceContainer)
                .border(1.dp, colors.outline)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = replyDraft,
                onValueChange = { if (it.length <= 1000) replyDraft = it },
                placeholder = { Text("Write a message...") },
                maxLines = 3,
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_reply_input"),
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHigh,
                    unfocusedContainerColor = colors.surfaceContainerHigh,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface
                )
            )

            val canSend = replyDraft.trim().isNotEmpty()
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .background(if (canSend) colors.primary else colors.surfaceContainerHigh)
                    .border(1.dp, colors.outline, CircleShape)
                    .clickable(enabled = canSend) {
                        val trimmed = replyDraft.trim()
                        replyDraft = ""
                        onSendReply(trimmed)
                    }
                    .testTag("chat_send_button"),
                contentAlignment = Alignment.Center
            ) {
                SvgIcon(
                    resId = R.drawable.ic_send,
                    contentDescription = "Send reply",
                    tint = if (canSend) colors.onPrimary else colors.onSurfaceVariant,
                    size = 18.dp
                )
            }
        }
    }
}

@Composable
private fun EmptyShortlistState(
    iconRes: Int,
    title: String,
    subtitle: String
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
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
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    SvgIcon(
                        resId = iconRes,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        size = 24.dp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun GuestAccountCard(
    iconRes: Int,
    featureName: String,
    subtitle: String,
    onRequestSignIn: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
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
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    SvgIcon(
                        resId = iconRes,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        size = 24.dp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Create an account to use $featureName",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(18.dp))
                androidx.compose.material3.Button(
                    onClick = onRequestSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(50),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text(
                        text = "Sign In / Create Account",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
