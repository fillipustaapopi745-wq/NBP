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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.NamibiaGeography
import com.example.ui.state.MarketplaceFilterState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegionCityFilterSheet(
    filterState: MarketplaceFilterState,
    onSelectRegion: (String?) -> Unit,
    onSelectMajorCity: (String?) -> Unit,
    onSelectListingType: (String?) -> Unit,
    onSelectRadiusKm: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val availableCities = NamibiaGeography.citiesForRegion(filterState.selectedRegion)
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filter Namibia Locations",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.onSurface
                )
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onClearFilters() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("reset_filters_button")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Select any of the 14 regions and filter by its major city.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Listing Type",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val types = listOf(
                    null to "All",
                    "sale" to "For Sale",
                    "rent" to "To Rent",
                    "development" to "New Build"
                )
                types.forEach { (key, label) ->
                    FilterPill(
                        label = label,
                        selected = filterState.selectedListingType == key,
                        onClick = { onSelectListingType(key) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Region (14 Regions)",
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPill(
                    label = "All Regions",
                    selected = filterState.selectedRegion == null,
                    onClick = { onSelectRegion(null) }
                )
                NamibiaGeography.regions.forEach { region ->
                    FilterPill(
                        label = region.name,
                        selected = filterState.selectedRegion == region.name,
                        onClick = { onSelectRegion(region.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = if (filterState.selectedRegion != null) {
                    "Major Cities in ${filterState.selectedRegion}"
                } else {
                    "Major Cities"
                },
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterPill(
                    label = "All Major Cities",
                    selected = filterState.selectedCity == null,
                    onClick = { onSelectMajorCity(null) }
                )
                availableCities.forEach { city ->
                    FilterPill(
                        label = city.name,
                        selected = filterState.selectedCity == city.name,
                        onClick = { onSelectMajorCity(city.name) }
                    )
                }
            }

            if (filterState.selectedCity != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "Straight-Line Radius from ${filterState.selectedCity}",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(null, 10, 25, 50, 100).forEach { km ->
                        FilterPill(
                            label = if (km == null) "City Only" else "Within $km km",
                            selected = filterState.radiusKm == km,
                            onClick = { onSelectRadiusKm(km) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onClearFilters()
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Clear", color = colors.onSurface)
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("apply_filters_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text("Apply Filters")
                }
            }
        }
    }
}

@Composable
fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) colors.primary else colors.surfaceContainerHigh)
            .border(1.dp, if (selected) colors.primary else colors.outline, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onPrimary else colors.onSurface
        )
    }
}
