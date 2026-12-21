/*
 * Noor — FOSS Muslim prayer app. GPL-3.0.
 * Settings as a full tab: grouped pill rows with icons, glass and colour controls, and About.
 */
package com.s1lverarch.noor.ui.screens

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.R

private val ACCENTS = listOf(
    0xFF8839EF.toInt(), // purple
    0xFFF865FF.toInt(), // pink-lilac
    0xFFC26BFF.toInt(), // lilac
    0xFF9D8FAE.toInt(), // silver
)

@Composable
fun SettingsScreen(
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    languageName: String,
    languages: List<com.s1lverarch.noor.domain.model.AppLanguage> = emptyList(),
    selectedLanguage: com.s1lverarch.noor.domain.model.AppLanguage? = null,
    onLanguageChange: (com.s1lverarch.noor.domain.model.AppLanguage) -> Unit = {},
    onOpenMethod: () -> Unit,
    onOpenLocation: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAbout: () -> Unit,
    blurLevel: String = "medium",
    onBlurChange: (String) -> Unit = {},
    glassOpacity: Float = 0.6f,
    onOpacityChange: (Float) -> Unit = {},
    accentArgb: Int = 0xFF8839EF.toInt(),
    onAccentChange: (Int) -> Unit = {},
    materialYou: Boolean = false,
    onMaterialYouChange: (Boolean) -> Unit = {},
) {
    val accent = Color(accentArgb)
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)

        PillGroup("Glass and colours") {
            PillRow(R.drawable.ic_lucide_sun, "Blur power", "Medium is the default")
            PillChoice(
                options = listOf("low" to "Low", "medium" to "Medium", "high" to "High"),
                selected = blurLevel,
                onSelect = onBlurChange,
                accent = accent,
            )
            PillRow(R.drawable.ic_lucide_sun, "Opacity", "${(glassOpacity * 100).toInt()}%  ·  default 60%")
            Slider(value = glassOpacity, onValueChange = onOpacityChange, valueRange = 0.2f..1f)
            PillRow(R.drawable.ic_lucide_star, "Accent colour", "Used by the bar and selected tabs")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            ) {
                ACCENTS.forEach { argb ->
                    Box(
                        modifier =
                            Modifier.size(40.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .clickable { onAccentChange(argb) },
                    )
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PillRow(
                    R.drawable.ic_lucide_package,
                    "Material You",
                    "Colours from your wallpaper (Android 12 and later)",
                    trailing = { Switch(checked = materialYou, onCheckedChange = onMaterialYouChange) },
                )
            }
        }

        PillGroup("Language and appearance") {
            var languageOpen by rememberSaveable { mutableStateOf(false) }
            PillRow(R.drawable.ic_lucide_globe, "Language", languageName, onClick = { languageOpen = !languageOpen })
            if (languageOpen) {
                languages.forEach { lang ->
                    PillRow(
                        R.drawable.ic_lucide_globe,
                        lang.nativeName,
                        trailing = {
                            if (lang == selectedLanguage) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_lucide_check),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                        onClick = { onLanguageChange(lang) },
                    )
                }
            }
            PillRow(
                R.drawable.ic_lucide_moon,
                "Dark mode",
                if (darkMode) "On" else "Off",
                trailing = { Switch(checked = darkMode, onCheckedChange = onDarkModeChange) },
            )
        }

        PillGroup("Prayer") {
            PillRow(R.drawable.ic_lucide_clock, "Calculation method", "Prayer times")
            PillRow(R.drawable.ic_lucide_bell, "Notifications and Adhan", "Alerts before each prayer")
        }

        PillGroup("Location") {
            PillRow(R.drawable.ic_lucide_map_pin, "Location", "GPS or a city from the library")
        }

        PillGroup("About") {
            PillRow(R.drawable.ic_lucide_info, "About this app", "Version, links, updates, license", onClick = onOpenAbout)
        }
        Spacer(Modifier.height(24.dp))
    }
}
