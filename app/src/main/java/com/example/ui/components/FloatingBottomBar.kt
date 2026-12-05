package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
    val inactiveTint = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(16.dp, RoundedCornerShape(34.dp))
                .clip(RoundedCornerShape(34.dp))
                .background(barColor)
                .border(1.dp, barBorder, RoundedCornerShape(34.dp))
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainDestination.entries.forEach { destination ->
                val isSelected = destination == currentDestination
                val circleColor by animateColorAsState(
                    targetValue = if (isSelected) activeBg else Color.Transparent,
                    animationSpec = spring(),
                    label = "nav_pill_bg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) activeTint else inactiveTint,
                    animationSpec = spring(),
                    label = "nav_icon_tint"
                )
                val iconRes = when (destination) {
                    MainDestination.EXPLORE -> R.drawable.ic_home
                    MainDestination.MAP -> R.drawable.ic_search
                    MainDestination.BUILDERS -> R.drawable.ic_builders
                    MainDestination.SAVED -> R.drawable.ic_bookmark
                    MainDestination.WORKSPACE -> R.drawable.ic_workspace
                }

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(circleColor)
                        .clickable { onSelectDestination(destination) }
                        .testTag("nav_${destination.route}"),
                    contentAlignment = Alignment.Center
                ) {
                    SvgIcon(
                        resId = iconRes,
                        contentDescription = destination.label,
                        tint = iconTint,
                        size = 22.dp
                    )
                }
            }
        }
    }
}
