/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Floating pill bottom bar: icon and label per tab, with a glass pill behind the selected tab.
 */
package com.s1lverarch.noor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    val pill = RoundedCornerShape(50)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .clip(pill)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = glass.fillAlpha))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), pill)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { tab ->
            val selected = tab.route == selectedRoute
            val tint = if (selected) glass.accent else MaterialTheme.colorScheme.onSurfaceVariant
            val label = stringResource(tab.labelRes)
            Box(
                modifier =
                    Modifier.weight(1f)
                        .clip(pill)
                        .background(if (selected) glass.accent.copy(alpha = 0.22f) else Color.Transparent)
                        .clickable { onSelect(tab) }
                        .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
                }
            }
        }
    }
}
