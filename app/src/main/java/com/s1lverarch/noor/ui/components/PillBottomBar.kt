/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Floating pill bottom bar: icons only with smooth animated highlight and spring scale.
 */
package com.s1lverarch.noor.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.ui.theme.LocalGlassSettings

data class PillTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun PillBottomBar(
    items: List<PillTab>,
    selectedRoute: String?,
    onSelect: (PillTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlassSettings.current
    val pill = RoundedCornerShape(999.dp)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .clip(pill)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = glass.fillAlpha.coerceAtLeast(0.82f)))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), pill)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { tab ->
            val selected = tab.route == selectedRoute
            val tint by animateColorAsState(
                targetValue = if (selected) glass.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 300f),
                label = "tabTint",
            )
            val bgColor by animateColorAsState(
                targetValue = if (selected) glass.accent.copy(alpha = 0.22f) else Color.Transparent,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
                label = "tabBg",
            )
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.12f else 1f,
                animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
                label = "tabScale",
            )
            val label = stringResource(tab.labelRes)
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier =
                    Modifier.size(46.dp)
                        .clip(CircleShape)
                        .background(bgColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                        ) { onSelect(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = label,
                    tint = tint,
                    modifier =
                        Modifier.size(23.dp).graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
                )
            }
        }
    }
}
