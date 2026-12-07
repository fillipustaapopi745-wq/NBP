package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AccountRole
import com.example.data.model.ConstructionProject
import com.example.data.model.Formatters
import com.example.data.model.NamibiaGeography
import com.example.data.model.PropertyCategory
import com.example.data.model.PropertyListing
import com.example.data.model.UserProfile
import com.example.ui.components.FilterPill
import com.example.ui.components.SvgIcon
import com.example.ui.state.UiState

private val DURATION_OPTIONS_DAYS = listOf(7L, 14L, 30L, 60L, 90L)

@Composable
fun WorkspaceScreen(
    isSignedIn: Boolean,
    userEmail: String,
    defaultDisplayName: String,
    userProfile: UserProfile?,
    myListingsState: UiState<List<PropertyListing>>,
    myProjectsState: UiState<List<ConstructionProject>>,
    enquiryCount: Int,
    expiringOrExpiredCount: Int,
    onRequestSignIn: () -> Unit,
    onRequireAccount: (String) -> Unit,
    onCreateListing: (PropertyListing) -> Unit,
    onExtendListingDuration: (listingId: String, durationDays: Long) -> Unit,
    onToggleListingStatus: (listingId: String, nextStatus: String) -> Unit,
    onDeleteListing: (listingId: String) -> Unit,
    onCreateProject: (ConstructionProject) -> Unit,
    onSaveProfile: (displayName: String, companyName: String?, role: String, region: String, city: String, isExisting: Boolean) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateListingSheet by remember { mutableStateOf(false) }
    var showCreateProjectSheet by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var listingToExtend by remember { mutableStateOf<PropertyListing?>(null) }

    val myListings = (myListingsState as? UiState.Success)?.data ?: emptyList()
    val myProjects = (myProjectsState as? UiState.Success)?.data ?: emptyList()
    val resolvedName = if (isSignedIn) {
        userProfile?.displayName?.ifBlank { defaultDisplayName } ?: defaultDisplayName
    } else {
        "Guest Visitor"
    }
    val resolvedRole = AccountRole.fromKey(userProfile?.accountRole)
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("workspace_list"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Provider & Account",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "Business Workspace",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.onBackground
                    )
                }

                if (isSignedIn) {
                    CircleActionButton(
                        iconRes = R.drawable.ic_sign_out,
                        contentDescription = "Sign out",
                        onClick = onSignOut,
                        testTag = "workspace_sign_out_button"
                    )
                }
            }
        }

        if (!isSignedIn) {
            item {
                Surface(
                    color = colors.surfaceContainer,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.outline, RoundedCornerShape(24.dp))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Account Required to List or Upload",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Browsing properties and contacting builders is open to everyone. Create an account to use Publish Property Listing, Publish Construction Project, Workspace Profile, and Manage Listing Duration.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onRequestSignIn,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("workspace_sign_in_cta"),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Text("Sign In / Create Account", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (isSignedIn && expiringOrExpiredCount > 0) {
            item {
                Surface(
                    color = colors.error.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.error.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colors.error.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            SvgIcon(
                                resId = R.drawable.ic_clock,
                                contentDescription = null,
                                tint = colors.error,
                                size = 20.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$expiringOrExpiredCount listing(s) expiring or expired",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = "No buyer yet? Extend your listing duration below so buyers across Namibia can still find it, or mark it Sold.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item {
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(colors.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            SvgIcon(
                                resId = R.drawable.ic_person,
                                contentDescription = null,
                                tint = colors.onPrimary,
                                size = 24.dp
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = resolvedName,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface
                            )
                            Text(
                                text = if (isSignedIn) {
                                    userProfile?.companyName ?: userEmail
                                } else {
                                    "Sign in to publish & manage listings"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                            if (isSignedIn) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${resolvedRole.label} • ${userProfile?.city ?: "Windhoek"}, ${userProfile?.region ?: "Khomas"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedButton(
                        onClick = {
                            if (!isSignedIn) onRequireAccount("Workspace Profile")
                            else showProfileSheet = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_profile_button"),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("Edit Workspace Profile", color = colors.onSurface)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WorkspaceStatTile(
                    label = "My Listings",
                    value = myListings.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                WorkspaceStatTile(
                    label = "Projects",
                    value = myProjects.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                WorkspaceStatTile(
                    label = "Enquiries",
                    value = enquiryCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (!isSignedIn) onRequireAccount("Publish Property Listing")
                        else showCreateListingSheet = true
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("publish_listing_cta"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    SvgIcon(resId = R.drawable.ic_add, contentDescription = null, tint = colors.onPrimary, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Listing", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (!isSignedIn) onRequireAccount("Publish Construction Project")
                        else showCreateProjectSheet = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .border(1.dp, colors.outline, RoundedCornerShape(50))
                        .testTag("publish_project_cta"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurface
                    )
                ) {
                    SvgIcon(resId = R.drawable.ic_builders, contentDescription = null, tint = colors.onPrimaryContainer, size = 18.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Project")
                }
            }
        }

        item {
            Text(
                text = "Your Listings & Expiry",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onBackground
            )
        }

        if (myListings.isEmpty()) {
            item {
                Surface(
                    color = colors.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                ) {
                    Text(
                        text = "No listings published from your workspace yet. Tap New Listing to advertise a property in any major Namibian city with configurable expiry.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(
                items = myListings,
                key = { it.id },
                contentType = { "workspace_listing_card" }
            ) { item ->
                val isUrgent = item.isListingExpired() || item.isListingExpiringSoon()
                val statusLabel = Formatters.formatExpiryStatus(item)

                Surface(
                    color = colors.surfaceContainer,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .border(
                            1.dp,
                            if (isUrgent) colors.error.copy(alpha = 0.6f) else colors.outline,
                            RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "${item.suburb}, ${item.city} • ${Formatters.formatCompactNamb(item.priceAmount, item.pricePeriod)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        when {
                                            isUrgent -> colors.error.copy(alpha = 0.16f)
                                            item.status == "published" -> colors.secondary.copy(alpha = 0.16f)
                                            else -> colors.surfaceContainerHigh
                                        }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isUrgent -> colors.error
                                        item.status == "published" -> colors.secondary
                                        else -> colors.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        if (isUrgent) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (item.isListingExpired()) {
                                    "Expired listings are hidden from public feeds. Extend duration to re-publish."
                                } else {
                                    "Expiring soon. Extend duration if no buyer has finalized yet."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { listingToExtend = item },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("extend_listing_${item.id}"),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isUrgent) colors.primary else colors.surfaceContainerHigh,
                                    contentColor = if (isUrgent) colors.onPrimary else colors.onSurface
                                )
                            ) {
                                SvgIcon(
                                    resId = R.drawable.ic_clock,
                                    contentDescription = null,
                                    tint = if (isUrgent) colors.onPrimary else colors.onPrimaryContainer,
                                    size = 16.dp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (item.isListingExpired()) "Renew Duration" else "Extend",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (item.status != "sold") {
                                OutlinedButton(
                                    onClick = { onToggleListingStatus(item.id, "sold") },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(text = "Mark Sold", color = colors.onSurface)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onExtendListingDuration(item.id, 30L) },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(text = "Re-List (30d)", color = colors.onSurface)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val nextStatus = if (item.status == "published") "draft" else "published"
                            OutlinedButton(
                                onClick = { onToggleListingStatus(item.id, nextStatus) },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (nextStatus == "published") "Publish" else "Move to Draft",
                                    color = colors.onSurface
                                )
                            }
                            OutlinedButton(
                                onClick = { onDeleteListing(item.id) },
                                modifier = Modifier.height(44.dp),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(text = "Delete", color = colors.error)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileSheet) {
        EditProfileSheet(
            initialName = resolvedName,
            initialCompany = userProfile?.companyName ?: "",
            initialRole = userProfile?.accountRole ?: "builder",
            initialRegion = userProfile?.region ?: "Khomas",
            initialCity = userProfile?.city ?: "Windhoek",
            onSave = { name, company, role, region, city ->
                onSaveProfile(name, company.ifBlank { null }, role, region, city, userProfile != null)
                showProfileSheet = false
            },
            onDismiss = { showProfileSheet = false }
        )
    }

    if (showCreateListingSheet) {
        CreateListingSheet(
            defaultProviderName = userProfile?.companyName?.ifBlank { resolvedName } ?: resolvedName,
            defaultProviderRole = resolvedRole.label,
            defaultRegion = userProfile?.region ?: "Khomas",
            defaultCity = userProfile?.city ?: "Windhoek",
            onCreate = { listing ->
                onCreateListing(listing)
                showCreateListingSheet = false
            },
            onDismiss = { showCreateListingSheet = false }
        )
    }

    if (showCreateProjectSheet) {
        CreateProjectSheet(
            defaultBuilderName = userProfile?.companyName?.ifBlank { resolvedName } ?: resolvedName,
            defaultRegion = userProfile?.region ?: "Khomas",
            defaultCity = userProfile?.city ?: "Windhoek",
            onCreate = { project ->
                onCreateProject(project)
                showCreateProjectSheet = false
            },
            onDismiss = { showCreateProjectSheet = false }
        )
    }

    listingToExtend?.let { target ->
        ExtendDurationSheet(
            listing = target,
            onConfirmExtend = { days ->
                onExtendListingDuration(target.id, days)
                listingToExtend = null
            },
            onDismiss = { listingToExtend = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ExtendDurationSheet(
    listing: PropertyListing,
    onConfirmExtend: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedDays by remember { mutableLongStateOf(30L) }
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
            Text(text = "Extend Listing Duration", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${listing.title} (${Formatters.formatExpiryStatus(listing)})",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "Set new active period from today", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DURATION_OPTIONS_DAYS.forEach { days ->
                    FilterPill(
                        label = "$days days",
                        selected = selectedDays == days,
                        onClick = { selectedDays = days }
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { onConfirmExtend(selectedDays) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("confirm_extend_duration_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                Text("Extend & Publish for $selectedDays Days", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorkspaceStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.border(1.dp, colors.outline, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onPrimaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditProfileSheet(
    initialName: String,
    initialCompany: String,
    initialRole: String,
    initialRegion: String,
    initialCity: String,
    onSave: (name: String, company: String, role: String, region: String, city: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf(initialName) }
    var company by remember { mutableStateOf(initialCompany) }
    var role by remember { mutableStateOf(initialRole) }
    var region by remember { mutableStateOf(initialRegion) }
    var city by remember { mutableStateOf(initialCity) }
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
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(text = "Workspace Profile", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(14.dp))

            WorkspaceInputField(value = name, onValueChange = { name = it }, label = "Full Name")
            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceInputField(value = company, onValueChange = { company = it }, label = "Company / Agency Name (Optional)")

            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "Account Role", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AccountRole.entries.forEach { entry ->
                    FilterPill(
                        label = entry.label,
                        selected = role == entry.key,
                        onClick = { role = entry.key }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(text = "Primary Region & Major City", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NamibiaGeography.regions.forEach { reg ->
                    FilterPill(
                        label = reg.name,
                        selected = region == reg.name,
                        onClick = {
                            region = reg.name
                            city = reg.majorCities.firstOrNull()?.name ?: city
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NamibiaGeography.citiesForRegion(region).forEach { majorCity ->
                    FilterPill(
                        label = majorCity.name,
                        selected = city == majorCity.name,
                        onClick = { city = majorCity.name }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = { onSave(name, company, role, region, city) },
                enabled = name.trim().isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Save Profile", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateListingSheet(
    defaultProviderName: String,
    defaultProviderRole: String,
    defaultRegion: String,
    defaultCity: String,
    onCreate: (PropertyListing) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var suburb by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var bedroomsText by remember { mutableStateOf("3") }
    var bathroomsText by remember { mutableStateOf("2") }
    var floorAreaText by remember { mutableStateOf("180") }
    var listingType by remember { mutableStateOf("sale") }
    var propertyType by remember { mutableStateOf("house") }
    var region by remember { mutableStateOf(defaultRegion) }
    var city by remember { mutableStateOf(defaultCity) }
    var durationDays by remember { mutableLongStateOf(30L) }
    val colors = MaterialTheme.colorScheme

    val canSubmit = title.trim().length >= 3 &&
        suburb.trim().isNotEmpty() &&
        description.trim().length >= 5 &&
        (priceText.toLongOrNull() ?: -1L) >= 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(text = "Publish Property Listing", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            WorkspaceInputField(value = title, onValueChange = { if (it.length <= 120) title = it }, label = "Property Title")
            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Transaction & Category", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("sale" to "For Sale", "rent" to "To Rent", "development" to "New Build").forEach { (key, label) ->
                    FilterPill(label = label, selected = listingType == key, onClick = { listingType = key })
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PropertyCategory.entries.filter { it != PropertyCategory.ALL }.forEach { cat ->
                    FilterPill(label = cat.label, selected = propertyType == cat.key, onClick = { propertyType = cat.key })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Listing Active Duration", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DURATION_OPTIONS_DAYS.forEach { days ->
                    FilterPill(
                        label = "$days days",
                        selected = durationDays == days,
                        onClick = { durationDays = days }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Major City", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NamibiaGeography.allMajorCities.forEach { majorCity ->
                    FilterPill(
                        label = majorCity.name,
                        selected = city == majorCity.name,
                        onClick = {
                            city = majorCity.name
                            region = majorCity.region
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceInputField(value = suburb, onValueChange = { if (it.length <= 60) suburb = it }, label = "Suburb / Extension")
            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceInputField(
                value = priceText,
                onValueChange = { priceText = it.filter(Char::isDigit) },
                label = if (listingType == "rent") "Monthly Rent (N$)" else "Asking Price (N$)",
                keyboardType = KeyboardType.Number
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkspaceInputField(
                    value = bedroomsText,
                    onValueChange = { bedroomsText = it.filter(Char::isDigit) },
                    label = "Beds",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                WorkspaceInputField(
                    value = bathroomsText,
                    onValueChange = { bathroomsText = it.filter(Char::isDigit) },
                    label = "Baths",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                WorkspaceInputField(
                    value = floorAreaText,
                    onValueChange = { floorAreaText = it.filter(Char::isDigit) },
                    label = "Area m2",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceInputField(
                value = description,
                onValueChange = { if (it.length <= 2000) description = it },
                label = "Property Description",
                minLines = 3
            )

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    val cityObj = NamibiaGeography.findCity(city)
                    val safeProviderName = defaultProviderName.trim().let {
                        if (it.length >= 2) it.take(100) else "NamBuild Member"
                    }
                    val safeProviderRole = defaultProviderRole.trim().let {
                        if (it.length >= 2) it.take(60) else "Member"
                    }
                    onCreate(
                        PropertyListing(
                            title = title.trim(),
                            description = description.trim(),
                            listingType = listingType,
                            propertyType = propertyType,
                            region = region,
                            city = city,
                            suburb = suburb.trim(),
                            priceAmount = (priceText.toLongOrNull() ?: 0L).coerceIn(0L, 500_000_000L),
                            pricePeriod = if (listingType == "rent") "monthly" else "total",
                            bedrooms = (bedroomsText.toLongOrNull() ?: 0L).coerceIn(0L, 50L),
                            bathrooms = (bathroomsText.toLongOrNull() ?: 0L).coerceIn(0L, 50L),
                            parkingSpaces = 2L,
                            floorAreaSqm = (floorAreaText.toLongOrNull() ?: 0L).coerceIn(0L, 100_000L),
                            erfAreaSqm = 500L,
                            furnished = false,
                            providerName = safeProviderName,
                            providerRole = safeProviderRole,
                            verificationLabel = "Email verified",
                            badgeLabel = if (listingType == "development") "New Build" else "Listed",
                            latitude = cityObj?.latitude ?: -22.5609,
                            longitude = cityObj?.longitude ?: 17.0658,
                            durationDays = durationDays,
                            status = "published"
                        )
                    )
                },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_listing_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Publish Listing ($durationDays Days)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateProjectSheet(
    defaultBuilderName: String,
    defaultRegion: String,
    defaultCity: String,
    onCreate: (ConstructionProject) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var suburb by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var unitsText by remember { mutableStateOf("8") }
    var startPriceText by remember { mutableStateOf("1450000") }
    var completionText by remember { mutableStateOf("Q4 2027") }
    var stage by remember { mutableStateOf("under_construction") }
    var region by remember { mutableStateOf(defaultRegion) }
    var city by remember { mutableStateOf(defaultCity) }
    val colors = MaterialTheme.colorScheme

    val canSubmit = title.trim().length >= 3 && suburb.trim().isNotEmpty() && description.trim().length >= 5

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        contentColor = colors.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(text = "Publish Construction Project", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(12.dp))

            WorkspaceInputField(value = title, onValueChange = { if (it.length <= 120) title = it }, label = "Project Name")
            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Project Stage", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "concept" to "Concept",
                    "planning" to "Planning",
                    "under_construction" to "Under Construction",
                    "completed" to "Completed"
                ).forEach { (key, label) ->
                    FilterPill(label = label, selected = stage == key, onClick = { stage = key })
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Major City", style = MaterialTheme.typography.labelLarge)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                NamibiaGeography.allMajorCities.forEach { majorCity ->
                    FilterPill(
                        label = majorCity.name,
                        selected = city == majorCity.name,
                        onClick = {
                            city = majorCity.name
                            region = majorCity.region
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceInputField(value = suburb, onValueChange = { if (it.length <= 60) suburb = it }, label = "Suburb / Estate")
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkspaceInputField(
                    value = unitsText,
                    onValueChange = { unitsText = it.filter(Char::isDigit) },
                    label = "Units",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                WorkspaceInputField(
                    value = startPriceText,
                    onValueChange = { startPriceText = it.filter(Char::isDigit) },
                    label = "From Price (N$)",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1.5f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceInputField(value = completionText, onValueChange = { if (it.length <= 40) completionText = it }, label = "Estimated Completion")
            Spacer(modifier = Modifier.height(10.dp))
            WorkspaceInputField(
                value = description,
                onValueChange = { if (it.length <= 2000) description = it },
                label = "Scope & Specifications",
                minLines = 3
            )

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = {
                    val safeBuilder = defaultBuilderName.trim().let {
                        if (it.length >= 2) it.take(100) else "NamBuild Builder"
                    }
                    val safeCompletion = completionText.trim().let {
                        if (it.length >= 2) it.take(40) else "TBD 2027"
                    }
                    onCreate(
                        ConstructionProject(
                            title = title.trim(),
                            description = description.trim(),
                            builderName = safeBuilder,
                            projectType = "Residential Development",
                            stage = stage,
                            region = region,
                            city = city,
                            suburb = suburb.trim(),
                            unitsAvailable = (unitsText.toLongOrNull() ?: 1L).coerceIn(1L, 5000L),
                            startingPriceAmount = (startPriceText.toLongOrNull() ?: 0L).coerceIn(0L, 500_000_000L),
                            estimatedCompletion = safeCompletion,
                            areaSqm = 165L,
                            status = "published"
                        )
                    )
                },
                enabled = canSubmit,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("submit_project_button"),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Publish Project", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun WorkspaceInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    minLines: Int = 1
) {
    val colors = MaterialTheme.colorScheme
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        minLines = minLines,
        singleLine = minLines == 1,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth(),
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
}
