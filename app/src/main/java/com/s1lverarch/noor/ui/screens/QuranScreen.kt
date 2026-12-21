package com.s1lverarch.noor.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s1lverarch.noor.R
import com.s1lverarch.noor.data.local.BookmarkEntity
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.data.local.UserPreferencesState
import com.s1lverarch.noor.domain.model.AyahItem
import com.s1lverarch.noor.domain.model.SurahInfo
import com.s1lverarch.noor.ui.SurahContentState
import com.s1lverarch.noor.ui.components.LiquidGlassCard
import com.s1lverarch.noor.ui.components.LiquidGlassPill
import com.s1lverarch.noor.ui.theme.AmiriFontFamily
import com.s1lverarch.noor.ui.theme.LocalNoorGlass

@Composable
fun QuranScreen(
  prefs: UserPreferencesState,
  surahQuery: String,
  surahContentState: SurahContentState,
  bookmarks: List<BookmarkEntity>,
  onQueryChange: (String) -> Unit,
  onOpenSurah: (SurahInfo) -> Unit,
  onCloseSurah: () -> Unit,
  onPlaySurahMp3: (SurahInfo) -> Unit,
  onPlayAyahMp3: (SurahInfo, Int) -> Unit,
  onToggleBookmark: (SurahInfo, AyahItem, Boolean) -> Unit,
  onSelectReciter: (String) -> Unit,
  onFontScaleChange: (Float) -> Unit,
  onToggleTranslation: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showBookmarksOnly by remember { mutableStateOf(false) }
  var showReciterDialog by remember { mutableStateOf(false) }
  val glass = LocalNoorGlass.current
  val currentReciter =
    QuranSeedData.reciters.find { it.id == prefs.reciterId } ?: QuranSeedData.reciters.first()

  if (surahContentState !is SurahContentState.Idle) {
    BackHandler { onCloseSurah() }
    SurahReaderView(
      state = surahContentState,
      prefs = prefs,
      bookmarks = bookmarks,
      onBack = onCloseSurah,
      onRetry = { surah -> onOpenSurah(surah) },
      onPlaySurahMp3 = onPlaySurahMp3,
      onPlayAyahMp3 = onPlayAyahMp3,
      onToggleBookmark = onToggleBookmark,
      onFontScaleChange = onFontScaleChange,
      onToggleTranslation = onToggleTranslation,
      modifier = modifier,
    )
    return
  }

  val bookmarkedSurahs = remember(bookmarks) { bookmarks.map { it.surahNumber }.toSet() }
  val filteredSurahs =
    remember(surahQuery, showBookmarksOnly, bookmarkedSurahs) {
      QuranSeedData.allSurahs.filter { surah ->
        val matchesQuery =
          surahQuery.isBlank() ||
            surah.nameTranslit.contains(surahQuery, ignoreCase = true) ||
            surah.nameEnglish.contains(surahQuery, ignoreCase = true) ||
            surah.nameArabic.contains(surahQuery) ||
            surah.number.toString() == surahQuery.trim()
        val matchesBookmark = !showBookmarksOnly || surah.number in bookmarkedSurahs
        matchesQuery && matchesBookmark
      }
    }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.quran_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
          )
          Surface(
            onClick = { showReciterDialog = true },
            shape = RoundedCornerShape(50),
            color = glass.glassFillElevated,
            modifier = Modifier.testTag("select_reciter_button"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.RecordVoiceOver,
                contentDescription = stringResource(R.string.reciter_label),
                tint = glass.goldAccent,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = currentReciter.name.substringBefore(" "),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
              )
            }
          }
        }
      }

      item {
        OutlinedTextField(
          value = surahQuery,
          onValueChange = onQueryChange,
          placeholder = { Text(stringResource(R.string.search_surah)) },
          leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
          singleLine = true,
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.fillMaxWidth().testTag("surah_search_input"),
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          FilterChip(
            selected = showBookmarksOnly,
            onClick = { showBookmarksOnly = !showBookmarksOnly },
            label = { Text("${stringResource(R.string.bookmarks_filter)} (${bookmarks.size})") },
            leadingIcon = {
              Icon(
                imageVector = if (showBookmarksOnly) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            modifier = Modifier.testTag("quran_bookmarks_chip"),
          )
          LiquidGlassPill(
            text = "${stringResource(R.string.translation_label)}: ${prefs.language.nativeName}",
            accentColor = MaterialTheme.colorScheme.primary,
          )
        }
      }

      items(filteredSurahs, key = { it.number }) { surah ->
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth().testTag("surah_card_${surah.number}"),
          cornerRadius = 20.dp,
          onClick = { onOpenSurah(surah) },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier =
                Modifier.size(42.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = surah.number.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }

            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = surah.nameTranslit,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text =
                  "${surah.nameEnglish} • ${if (surah.isMeccan) stringResource(R.string.meccan) else stringResource(R.string.medinan)} • ${stringResource(R.string.ayahs_count, surah.ayahsCount)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Text(
              text = surah.nameArabic,
              fontFamily = AmiriFontFamily,
              fontSize = 22.sp,
              color = glass.goldAccent,
            )

            IconButton(
              onClick = { onPlaySurahMp3(surah) },
              modifier = Modifier.minimumInteractiveComponentSize().testTag("play_surah_${surah.number}"),
            ) {
              Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = stringResource(R.string.play_surah),
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }
      }
    }
  }

  if (showReciterDialog) {
    AlertDialog(
      onDismissRequest = { showReciterDialog = false },
      title = { Text(stringResource(R.string.reciter_label)) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          QuranSeedData.reciters.forEach { reciter ->
            Surface(
              onClick = {
                onSelectReciter(reciter.id)
                showReciterDialog = false
              },
              shape = RoundedCornerShape(12.dp),
              color =
                if (reciter.id == prefs.reciterId) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  Color.Transparent
                },
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(text = reciter.name, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = reciter.nameArabic,
                  fontFamily = AmiriFontFamily,
                  fontSize = 18.sp,
                  color = glass.goldAccent,
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showReciterDialog = false }) { Text("Done") }
      },
    )
  }
}

@Composable
private fun SurahReaderView(
  state: SurahContentState,
  prefs: UserPreferencesState,
  bookmarks: List<BookmarkEntity>,
  onBack: () -> Unit,
  onRetry: (SurahInfo) -> Unit,
  onPlaySurahMp3: (SurahInfo) -> Unit,
  onPlayAyahMp3: (SurahInfo, Int) -> Unit,
  onToggleBookmark: (SurahInfo, AyahItem, Boolean) -> Unit,
  onFontScaleChange: (Float) -> Unit,
  onToggleTranslation: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val glass = LocalNoorGlass.current
  val bookmarkIds = remember(bookmarks) { bookmarks.map { it.id }.toSet() }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    when (state) {
      is SurahContentState.Loading -> {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      }
      is SurahContentState.Error -> {
        Column(
          modifier = Modifier.fillMaxSize().padding(24.dp),
          verticalArrangement = Arrangement.Center,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = state.message,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(12.dp))
          TextButton(onClick = onBack) { Text("Back to Surahs") }
        }
      }
      is SurahContentState.Loaded -> {
        val surah = state.surah
        LazyColumn(
          modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            LiquidGlassCard(cornerRadius = 22.dp, elevated = true) {
              Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("surah_back_button"),
                  ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                  }
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = surah.nameArabic,
                      fontFamily = AmiriFontFamily,
                      fontSize = 26.sp,
                      color = glass.goldAccent,
                    )
                    Text(
                      text = "${surah.number}. ${surah.nameTranslit} — ${surah.nameEnglish}",
                      style = MaterialTheme.typography.titleMedium,
                    )
                  }
                  IconButton(
                    onClick = { onPlaySurahMp3(surah) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("reader_play_surah"),
                  ) {
                    Icon(
                      imageVector = Icons.Filled.PlayArrow,
                      contentDescription = stringResource(R.string.play_surah),
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceEvenly,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                      onClick = { onFontScaleChange(prefs.arabicFontScale - 0.1f) },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Text("A-", fontWeight = FontWeight.Bold)
                    }
                    Icon(
                      imageVector = Icons.Filled.FormatSize,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                    )
                    IconButton(
                      onClick = { onFontScaleChange(prefs.arabicFontScale + 0.1f) },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Text("A+", fontWeight = FontWeight.Bold)
                    }
                  }

                  FilterChip(
                    selected = prefs.showTranslation,
                    onClick = { onToggleTranslation(!prefs.showTranslation) },
                    label = { Text(stringResource(R.string.show_translation)) },
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                  )
                }
              }
            }
          }

          if (surah.number != 1 && surah.number != 9) {
            item {
              Text(
                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                fontFamily = AmiriFontFamily,
                fontSize = (26f * prefs.arabicFontScale).sp,
                textAlign = TextAlign.Center,
                color = glass.goldAccent,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
              )
            }
          }

          items(state.ayahs, key = { "${it.surahNumber}_${it.ayahNumber}" }) { ayah ->
            val isBookmarked = "${ayah.surahNumber}_${ayah.ayahNumber}" in bookmarkIds
            LiquidGlassCard(cornerRadius = 20.dp) {
              Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  LiquidGlassPill(
                    text = "${ayah.surahNumber}:${ayah.ayahNumber}",
                    accentColor = glass.goldAccent,
                  )
                  Row {
                    IconButton(
                      onClick = { onPlayAyahMp3(surah, ayah.ayahNumber) },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Play Ayah ${ayah.ayahNumber}",
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    }
                    IconButton(
                      onClick = { onToggleBookmark(surah, ayah, isBookmarked) },
                      modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                      Icon(
                        imageVector =
                          if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint =
                          if (isBookmarked) glass.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = ayah.arabicText,
                  fontFamily = AmiriFontFamily,
                  fontSize = (26f * prefs.arabicFontScale).sp,
                  lineHeight = (44f * prefs.arabicFontScale).sp,
                  textAlign = TextAlign.End,
                  modifier = Modifier.fillMaxWidth(),
                )
                if (prefs.showTranslation && ayah.translatedText.isNotBlank()) {
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = ayah.translatedText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
      SurahContentState.Idle -> Unit
    }
  }
}
