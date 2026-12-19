/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Changed from the original: "More" hub for Qibla, Live TV and Mosque TV.
 */
package com.s1lverarch.noor.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MoreScreen(
  onOpenQibla: () -> Unit,
  onOpenLive: () -> Unit,
  onOpenMosqueTv: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    com.s1lverarch.noor.ui.components.HijriCard()
    Button(onClick = onOpenQibla) { Text("Qibla Compass") }
    Button(onClick = onOpenLive) { Text("Haramain Live") }
    Button(onClick = onOpenMosqueTv) { Text("Mosque TV Mode") }
  }
}
