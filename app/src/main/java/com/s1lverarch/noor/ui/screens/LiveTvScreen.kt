package com.s1lverarch.noor.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.s1lverarch.noor.R
import com.s1lverarch.noor.data.local.QuranSeedData
import com.s1lverarch.noor.domain.model.LiveChannel
import com.s1lverarch.noor.ui.components.LiquidGlassCard
import com.s1lverarch.noor.ui.components.LiquidGlassPill
import com.s1lverarch.noor.ui.theme.LocalNoorGlass

private enum class LivePlaybackMode {
  HLS,
  YOUTUBE_WEB,
}

@OptIn(UnstableApi::class)
@Composable
fun LiveTvScreen(
  onOpenMosqueTv: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val glass = LocalNoorGlass.current
  var selectedChannel by remember { mutableStateOf(QuranSeedData.liveChannels.first()) }
  var mode by remember { mutableStateOf(LivePlaybackMode.HLS) }
  var hlsError by remember { mutableStateOf(false) }

  val exoPlayer =
    remember(context) {
      ExoPlayer.Builder(context).build()
    }

  DisposableEffect(exoPlayer) {
    val listener =
      object : Player.Listener {
        override fun onPlayerError(error: PlaybackException) {
          hlsError = true
        }
      }
    exoPlayer.addListener(listener)
    onDispose {
      exoPlayer.removeListener(listener)
      exoPlayer.release()
    }
  }

  LaunchedEffect(selectedChannel, mode) {
    hlsError = false
    if (mode == LivePlaybackMode.HLS) {
      val item =
        MediaItem.Builder()
          .setUri(selectedChannel.hlsStreamUrl)
          .setMimeType(MimeTypes.APPLICATION_M3U8)
          .build()
      exoPlayer.setMediaItem(item)
      exoPlayer.prepare()
      exoPlayer.playWhenReady = true
    } else {
      exoPlayer.pause()
    }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.live_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
          )
          LiquidGlassPill(
            text = stringResource(R.string.live_badge),
            accentColor = Color(0xFFE53935),
          )
        }
      }

      // Active Video Player Card
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth().testTag("live_video_card"),
          cornerRadius = 24.dp,
          elevated = true,
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .aspectRatio(16f / 9f)
                  .clip(RoundedCornerShape(16.dp))
                  .background(Color.Black)
            ) {
              if (mode == LivePlaybackMode.HLS && !hlsError) {
                AndroidView(
                  factory = { ctx ->
                    PlayerView(ctx).apply {
                      player = exoPlayer
                      useController = true
                      layoutParams =
                        ViewGroup.LayoutParams(
                          ViewGroup.LayoutParams.MATCH_PARENT,
                          ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    }
                  },
                  modifier = Modifier.fillMaxSize(),
                )
              } else {
                YouTubeLiveWebView(
                  url = selectedChannel.youtubeEmbedUrl,
                  modifier = Modifier.fillMaxSize(),
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
              text =
                if (selectedChannel.isMakkah) stringResource(R.string.saudi_quran_tv)
                else stringResource(R.string.saudi_sunnah_tv),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = selectedChannel.subtitle,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              FilterChip(
                selected = mode == LivePlaybackMode.HLS && !hlsError,
                onClick = {
                  hlsError = false
                  mode = LivePlaybackMode.HLS
                },
                label = { Text(stringResource(R.string.watch_hls)) },
              )
              FilterChip(
                selected = mode == LivePlaybackMode.YOUTUBE_WEB || hlsError,
                onClick = { mode = LivePlaybackMode.YOUTUBE_WEB },
                label = { Text(stringResource(R.string.watch_youtube_embed)) },
              )
              Spacer(modifier = Modifier.weight(1f))
              OutlinedButton(
                onClick = {
                  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(selectedChannel.youtubeWatchUrl))
                  context.startActivity(intent)
                },
                modifier = Modifier.testTag("open_youtube_live_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text(stringResource(R.string.open_youtube_app))
              }
            }
          }
        }
      }

      // Channel Switcher Cards
      items(QuranSeedData.liveChannels, key = { it.id }) { channel ->
        val isSelected = channel.id == selectedChannel.id
        LiveChannelCard(
          channel = channel,
          isSelected = isSelected,
          onSelect = { selectedChannel = channel },
        )
      }

      // Mosque TV Mode Launcher Card
      item {
        LiquidGlassCard(
          modifier = Modifier.fillMaxWidth().testTag("launch_mosque_tv_card"),
          cornerRadius = 22.dp,
          elevated = true,
          onClick = onOpenMosqueTv,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.Filled.Tv,
                contentDescription = null,
                tint = glass.goldAccent,
                modifier = Modifier.size(32.dp),
              )
              Column {
                Text(
                  text = stringResource(R.string.mosque_tv_mode),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Fullscreen MAWAQIT-style Iqamah & Adhan board for TVs & mosques",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Button(onClick = onOpenMosqueTv) { Text("Launch") }
          }
        }
      }
    }
  }
}

@Composable
private fun LiveChannelCard(
  channel: LiveChannel,
  isSelected: Boolean,
  onSelect: () -> Unit,
) {
  val glass = LocalNoorGlass.current
  LiquidGlassCard(
    modifier = Modifier.fillMaxWidth().testTag("channel_card_${channel.id}"),
    cornerRadius = 22.dp,
    elevated = isSelected,
    onClick = onSelect,
  ) {
    Box(modifier = Modifier.fillMaxWidth().height(128.dp)) {
      Image(
        painter =
          painterResource(
            id = if (channel.isMakkah) R.drawable.img_makkah_live else R.drawable.img_madinah_live
          ),
        contentDescription = channel.title,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(
              Brush.horizontalGradient(
                colors = listOf(Color.Black.copy(alpha = 0.80f), Color.Black.copy(alpha = 0.25f))
              )
            )
      )
      Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          LiquidGlassPill(
            text = if (isSelected) "WATCHING NOW" else stringResource(R.string.live_badge),
            accentColor = if (isSelected) glass.goldAccent else Color(0xFFE53935),
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text =
              if (channel.isMakkah) stringResource(R.string.saudi_quran_tv)
              else stringResource(R.string.saudi_sunnah_tv),
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = channel.city,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.8f),
          )
        }
        Icon(
          imageVector = if (isSelected) Icons.Filled.LiveTv else Icons.Filled.PlayArrow,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(32.dp),
        )
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun YouTubeLiveWebView(url: String, modifier: Modifier = Modifier) {
  AndroidView(
    factory = { ctx ->
      WebView(ctx).apply {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        webChromeClient = WebChromeClient()
        webViewClient = WebViewClient()
        loadUrl(url)
      }
    },
    update = { webView ->
      if (webView.url != url) {
        webView.loadUrl(url)
      }
    },
    modifier = modifier,
  )
}
