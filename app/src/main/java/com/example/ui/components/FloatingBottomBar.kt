package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.state.MainDestination

@Composable
fun FloatingBottomBar(
    currentDestination: MainDestination,
    onSelectDestination: (MainDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.surface
    val barBorder = MaterialTheme.colorScheme.outline
    val activeBg = MaterialTheme.colorScheme.primary
    val activeTint = MaterialTheme.colorScheme.onPrimary
    val inactiveTint = MaterialTheme.colorScheme.onSurfaceVariant
    val destinations = MainDestination.entries
    val selectedIndex = destinations.indexOf(currentDestination).coerceAtLeast(0)
    val itemSpacing = 2.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("floating_bottom_bar"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(16.dp, RoundedCornerShape(33.dp))
                .clip(RoundedCornerShape(33.dp))
                .background(barColor.copy(alpha = 0.98f))
                .border(1.dp, barBorder, RoundedCornerShape(33.dp))
                // Consume stray background touches on the pill so taps never leak through to map/list
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val totalSpacing = itemSpacing * (destinations.size - 1)
                val slotWidth = ((maxWidth - totalSpacing) / destinations.size).coerceAtLeast(0.dp)
                val indicatorOffsetX by animateDpAsState(
                    targetValue = (slotWidth + itemSpacing) * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "nav_pill_slide"
                )

                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffsetX)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(28.dp))
                        .background(activeBg)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    destinations.forEach { destination ->
                        val isSelected = destination == currentDestination
                        val iconTint by animateColorAsState(
                            targetValue = if (isSelected) activeTint else inactiveTint,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium),
                            label = "nav_icon_tint"
                        )
                        val iconRes = when (destination) {
                            MainDestination.EXPLORE -> R.drawable.ic_home
                            MainDestination.MAP -> R.drawable.ic_search
                            MainDestination.BUILDERS -> R.drawable.ic_builders
                            MainDestination.SAVED -> R.drawable.ic_bookmark
                            MainDestination.WORKSPACE -> R.drawable.ic_workspace
                        }
                        val shortLabel = when (destination) {
                            MainDestination.EXPLORE -> "Home"
                            MainDestination.MAP -> "Search"
                            MainDestination.BUILDERS -> "Builders"
                            MainDestination.SAVED -> "Saved"
                            MainDestination.WORKSPACE -> "Work"
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(28.dp))
                                .clickable { onSelectDestination(destination) }
                                .testTag("nav_${destination.route}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                SvgIcon(
                                    resId = iconRes,
                                    contentDescription = destination.label,
                                    tint = iconTint,
                                    size = 20.dp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = shortLabel,
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = iconTint,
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
}
