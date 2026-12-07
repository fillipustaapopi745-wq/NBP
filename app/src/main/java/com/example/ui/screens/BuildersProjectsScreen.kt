package com.example.ui.screens

import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.R
import com.example.data.model.BuilderCompany
import com.example.data.model.ConstructionProject
import com.example.data.model.Formatters
import com.example.data.model.ProjectStage
import com.example.ui.components.EnquirySheet
import com.example.ui.components.PropertyPhoto
import com.example.ui.components.SpecChip
import com.example.ui.components.SvgIcon
import com.example.ui.state.MarketplaceFilterState
import com.example.ui.state.UiState

@Composable
fun BuildersProjectsScreen(
    isSignedIn: Boolean,
    projectsState: UiState<List<ConstructionProject>>,
    builders: List<BuilderCompany>,
    filterState: MarketplaceFilterState,
    onOpenFilterSheet: () -> Unit,
    onRequireAccount: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    onSubmitQuoteRequest: (
        targetId: String,
        targetTitle: String,
        targetType: String,
        providerName: String,
        city: String,
        region: String,
        channel: String,
        message: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var quoteTarget by rememberSaveable { mutableStateOf<QuoteTarget?>(null) }
    val colors = MaterialTheme.colorScheme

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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Build & Develop",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = "Projects & Builders",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
            }

            CircleActionButton(
                iconRes = R.drawable.ic_filter,
                contentDescription = "Filter by region and major city",
                onClick = onOpenFilterSheet,
                testTag = "builders_filter_button"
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
            listOf("Projects", "Builders").forEachIndexed { index, title ->
                val selected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.primary else Color.Transparent)
                        .clickable { selectedTab = index }
                        .testTag("builders_tab_${title.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) colors.onPrimary else colors.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (selectedTab == 0) {
            when (projectsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.onPrimaryContainer)
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = projectsState.message, color = colors.onSurfaceVariant)
                    }
                }
                is UiState.Success -> {
                    val filteredProjects = projectsState.data.filter { project ->
                        val matchesRegion = filterState.selectedRegion == null ||
                            project.region.equals(filterState.selectedRegion, ignoreCase = true)
                        val matchesCity = filterState.selectedCity == null ||
                            project.city.equals(filterState.selectedCity, ignoreCase = true)
                        matchesRegion && matchesCity
                    }
                    if (filteredProjects.isEmpty()) {
                        EmptyBuildersFilterCard(
                            title = "No construction projects in this filter",
                            subtitle = "Try switching to All Regions or clearing your city filter.",
                            onOpenFilterSheet = onOpenFilterSheet
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(filteredProjects, key = { it.id }) { project ->
                                ConstructionProjectCard(
                                    project = project,
                                    onRequestInfo = {
                                        if (!isSignedIn) {
                                            onRequireAccount("Request Project Plans & Quote")
                                        } else {
                                            quoteTarget = QuoteTarget(
                                                id = project.id,
                                                title = project.title,
                                                type = "project",
                                                provider = project.builderName,
                                                city = project.city,
                                                region = project.region,
                                                defaultMessage = "Requesting unit availability, floor plans, and build timeline for ${project.title}."
                                            )
                                        }
                                    },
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
        } else {
            val filteredBuilders = builders.filter { builder ->
                val matchesRegion = filterState.selectedRegion == null ||
                    builder.region.equals(filterState.selectedRegion, ignoreCase = true)
                val matchesCity = filterState.selectedCity == null ||
                    builder.primaryCity.equals(filterState.selectedCity, ignoreCase = true) ||
                    builder.serviceCities.any { it.equals(filterState.selectedCity, ignoreCase = true) }
                matchesRegion && matchesCity
            }
            if (filteredBuilders.isEmpty()) {
                EmptyBuildersFilterCard(
                    title = "No builders in this city filter",
                    subtitle = "Tap Filter to choose another Namibian city or view all builders.",
                    onOpenFilterSheet = onOpenFilterSheet
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredBuilders, key = { it.id }) { builder ->
                        BuilderCompanyCard(
                            builder = builder,
                            onShowMessage = onShowMessage,
                            onRequestQuote = {
                                if (!isSignedIn) {
                                    onRequireAccount("Request Build Quote")
                                } else {
                                    quoteTarget = QuoteTarget(
                                        id = builder.id,
                                        title = "Custom Build Quotation",
                                        type = "builder",
                                        provider = builder.name,
                                        city = builder.primaryCity,
                                        region = builder.region,
                                        defaultMessage = "Hello ${builder.name}, I would like a construction quotation for a project in ${builder.primaryCity}."
                                    )
                                }
                            },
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

    quoteTarget?.let { target ->
        EnquirySheet(
            targetTitle = target.title,
            providerName = target.provider,
            defaultMessage = target.defaultMessage,
            onSubmit = { channel, message ->
                onSubmitQuoteRequest(
                    target.id,
                    target.title,
                    target.type,
                    target.provider,
                    target.city,
                    target.region,
                    channel,
                    message
                )
            },
            onDismiss = { quoteTarget = null }
        )
    }
}

@Composable
private fun EmptyBuildersFilterCard(
    title: String,
    subtitle: String,
    onOpenFilterSheet: () -> Unit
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
                SvgIcon(
                    resId = R.drawable.ic_builders,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    size = 32.dp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onOpenFilterSheet,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text("Change Location Filter", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@android.annotation.SuppressLint("ParcelCreator")
private data class QuoteTarget(
    val id: String,
    val title: String,
    val type: String,
    val provider: String,
    val city: String,
    val region: String,
    val defaultMessage: String
) : java.io.Serializable

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConstructionProjectCard(
    project: ConstructionProject,
    onRequestInfo: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                PropertyPhoto(
                    propertyType = "development",
                    city = project.city,
                    seed = project.id.hashCode(),
                    contentDescription = project.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.surface.copy(alpha = 0.92f))
                        .border(1.dp, colors.outline, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = ProjectStage.fromKey(project.stage).label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(colors.primary)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "From ${Formatters.formatCompactNamb(project.startingPriceAmount)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = project.title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface
            )
            Text(
                text = "${project.builderName} • ${project.suburb}, ${project.city}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = project.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecChip(iconRes = R.drawable.ic_layers, text = "${project.unitsAvailable} Units")
                SpecChip(iconRes = R.drawable.ic_area, text = "${project.areaSqm} m²")
                SpecChip(iconRes = R.drawable.ic_builders, text = project.estimatedCompletion)
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = onRequestInfo,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface
                )
            ) {
                Text(
                    text = "Request Project Plans & Quote",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuilderCompanyCard(
    builder: BuilderCompany,
    onShowMessage: (String) -> Unit,
    onRequestQuote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.primary),
                    contentAlignment = Alignment.Center
                ) {
                    SvgIcon(
                        resId = R.drawable.ic_builders,
                        contentDescription = null,
                        tint = colors.onPrimary,
                        size = 22.dp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = builder.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    Text(
                        text = builder.specialty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.secondary.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = builder.verificationLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = builder.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpecChip(iconRes = R.drawable.ic_map_pin, text = builder.serviceCities.joinToString(", "))
                SpecChip(iconRes = R.drawable.ic_verified, text = "${builder.completedProjects} Completed")
            }

            Spacer(modifier = Modifier.height(14.dp))

            val dialContext = LocalContext.current
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRequestQuote,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text(
                        text = "Request Build Quote",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainerHigh)
                        .border(1.dp, colors.outline, CircleShape)
                        .clickable {
                            val dialIntent = android.content.Intent(
                                android.content.Intent.ACTION_DIAL,
                                "tel:${builder.phoneNumber}".toUri()
                            )
                            try {
                                dialContext.startActivity(dialIntent)
                            } catch (_: Exception) {
                                onShowMessage("Call ${builder.name} at ${builder.phoneNumber}")
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SvgIcon(
                        resId = R.drawable.ic_phone,
                        contentDescription = "Call ${builder.name}",
                        tint = colors.onPrimaryContainer,
                        size = 20.dp
                    )
                }
            }
        }
    }
}
