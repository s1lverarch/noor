package com.s1lverarch.noor.ui.screens

import com.s1lverarch.noor.updates.UpdateResult
import com.s1lverarch.noor.updates.UpdateInstaller
import com.s1lverarch.noor.updates.UpdateChecker
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.s1lverarch.noor.R
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.model.AdhanSoundOption
import com.s1lverarch.noor.domain.model.AppLanguage
import com.s1lverarch.noor.domain.model.AsrMadhab
import com.s1lverarch.noor.domain.model.CalculationMethod
import com.s1lverarch.noor.domain.model.PrayerType
import com.s1lverarch.noor.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
  prefs: UserPreferencesState,
  onDismiss: () -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onSelectMethod: (CalculationMethod) -> Unit,
  onSelectMadhab: (AsrMadhab) -> Unit,
  onSelectAdhanSound: (AdhanSoundOption) -> Unit,
  onSelectReminderOffset: (Int) -> Unit,
  onSetIqamahOffset: (PrayerType, Int) -> Unit,
  onSetMosqueName: (String) -> Unit,
  onSetThemeMode: (ThemeMode) -> Unit,
  onSetDynamicColor: (Boolean) -> Unit,
  onSetUiScale: (Float) -> Unit,
  onSetTextScale: (Float) -> Unit,
  onSetFontChoice: (String) -> Unit,
  onTestAdhan: () -> Unit,
) {
  var mosqueInput by remember(prefs.mosqueName) { mutableStateOf(prefs.mosqueName) }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )

      Text(
        text = stringResource(R.string.ad_free_badge) + " • " + stringResource(R.string.android_auto_ready),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
      )

      HorizontalDivider()

      // Multilingual Support
      Text(
        text = stringResource(R.string.language_label),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AppLanguage.entries.forEach { lang ->
          FilterChip(
            selected = prefs.language == lang,
            onClick = { onSelectLanguage(lang) },
            label = { Text(lang.nativeName) },
            modifier = Modifier.testTag("lang_chip_${lang.code}"),
          )
        }
      }

      HorizontalDivider()

      // Calculation Method
      Text(
        text = stringResource(R.string.calculation_method),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        CalculationMethod.entries.forEach { method ->
          FilterChip(
            selected = prefs.calculationMethod == method,
            onClick = { onSelectMethod(method) },
            label = { Text(method.displayName) },
          )
        }
      }

      // Asr Madhab
      Text(
        text = stringResource(R.string.madhab_label),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AsrMadhab.entries.forEach { madhab ->
          FilterChip(
            selected = prefs.madhab == madhab,
            onClick = { onSelectMadhab(madhab) },
            label = { Text(madhab.displayName) },
          )
        }
      }

      HorizontalDivider()

      // Customizable Adhan Notifications
      Text(
        text = stringResource(R.string.adhan_sound_label),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        AdhanSoundOption.entries.forEach { sound ->
          FilterChip(
            selected = prefs.adhanSound == sound,
            onClick = { onSelectAdhanSound(sound) },
            label = { Text(sound.displayName) },
          )
        }
      }

      Text(
        text = stringResource(R.string.reminder_offset_label),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0, 5, 10, 15, 30).forEach { mins ->
          FilterChip(
            selected = prefs.reminderOffsetMinutes == mins,
            onClick = { onSelectReminderOffset(mins) },
            label = { Text(if (mins == 0) "Off" else "-${mins}m") },
          )
        }
      }

      Button(
        onClick = onTestAdhan,
        modifier = Modifier.fillMaxWidth().testTag("test_adhan_button"),
      ) {
        Text(stringResource(R.string.test_adhan_notif))
      }

      HorizontalDivider()

      // Mosque TV Name & Iqamah Offsets
      Text(
        text = stringResource(R.string.mosque_name_label),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = mosqueInput,
          onValueChange = { mosqueInput = it },
          singleLine = true,
          modifier = Modifier.weight(1f),
        )
        Button(onClick = { onSetMosqueName(mosqueInput) }) { Text("Save") }
      }

      PrayerType.entries.filter { it.isObligatory }.forEach { prayer ->
        val offset = prefs.iqamahOffset(prayer)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = "${prayerDisplayName(prayer)} ${stringResource(R.string.iqamah_header)}",
            style = MaterialTheme.typography.bodyLarge,
          )
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { onSetIqamahOffset(prayer, (offset - 5).coerceAtLeast(0)) }) {
              Text("-", fontWeight = FontWeight.Bold)
            }
            Text(text = "+$offset min", style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = { onSetIqamahOffset(prayer, (offset + 5).coerceAtMost(60)) }) {
              Text("+", fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      HorizontalDivider()

      // Liquid Glass & Material You
      Text(
        text = stringResource(R.string.liquid_glass_theme),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeMode.entries.forEach { mode ->
          FilterChip(
            selected = prefs.themeMode == mode,
            onClick = { onSetThemeMode(mode) },
            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Material You Dynamic Color (Android 12+)")
        Switch(checked = prefs.dynamicColor, onCheckedChange = onSetDynamicColor)
      }

      HorizontalDivider()
      Text("Display size", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text("Interface size: ${(prefs.uiScale * 100).toInt()}%")
      Slider(value = prefs.uiScale, onValueChange = onSetUiScale, valueRange = 0.7f..1.3f)
      Text("Text size: ${(prefs.textScale * 100).toInt()}%")
      Slider(value = prefs.textScale, onValueChange = onSetTextScale, valueRange = 0.7f..1.4f)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = prefs.fontChoice == "comfortaa",
          onClick = { onSetFontChoice("comfortaa") },
          label = { Text("Comfortaa") },
        )
        FilterChip(
          selected = prefs.fontChoice == "plex",
          onClick = { onSetFontChoice("plex") },
          label = { Text("Baloo Bhaijaan 2 (Arabic)") },
        )
      }

      HorizontalDivider()
      val context = LocalContext.current
      val scope = rememberCoroutineScope()
      val currentVersion = remember { UpdateInstaller.versionName(context) }
      var updateStatus by remember { mutableStateOf("") }
      var pendingApk by remember { mutableStateOf<String?>(null) }
      Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Image(
          painter = painterResource(id = R.drawable.avatar_silverarch),
          contentDescription = "Silvercore",
          modifier = Modifier.size(84.dp).clip(CircleShape),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Silvercore", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text("S.L.P | SilverArch Linux Project", style = MaterialTheme.typography.bodySmall)
        Text("Version $currentVersion", style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(12.dp))
        if (UpdateInstaller.isInstalledFromFdroid(context)) {
          Text("Updates are delivered by F-Droid.", style = MaterialTheme.typography.bodySmall)
        } else Button(onClick = {
          updateStatus = "Checking for updates…"
          scope.launch {
            when (val result = withContext(Dispatchers.IO) { UpdateChecker.check(currentVersion) }) {
              is UpdateResult.UpToDate -> {
                updateStatus = "You're up to date ($currentVersion)"
                pendingApk = null
              }
              is UpdateResult.Failed -> {
                updateStatus = "Couldn't check for updates: ${result.reason}"
                pendingApk = null
              }
              is UpdateResult.Available -> {
                updateStatus = "Version ${result.info.version} is available"
                pendingApk = result.info.apkUrl
                withContext(Dispatchers.IO) { UpdateInstaller.notifyUpdate(context, result.info) }
              }
            }
          }
        }) { Text("Check for updates") }
        pendingApk?.let { url ->
          Spacer(modifier = Modifier.height(8.dp))
          Button(onClick = {
            scope.launch(Dispatchers.IO) {
              UpdateInstaller.downloadAndInstall(context, url) { err -> updateStatus = "Update failed: $err" }
            }
          }) { Text("Update now") }
        }
        if (updateStatus.isNotEmpty()) {
          Spacer(modifier = Modifier.height(6.dp))
          Text(updateStatus, style = MaterialTheme.typography.bodySmall)
        }
      }

      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
