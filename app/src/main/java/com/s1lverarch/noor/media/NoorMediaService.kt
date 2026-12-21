package com.s1lverarch.noor.media

import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import com.s1lverarch.noor.MainActivity
import com.s1lverarch.noor.data.local.QuranSeedData
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

class NoorMediaService : MediaLibraryService() {

  private var mediaLibrarySession: MediaLibrarySession? = null
  private lateinit var player: ExoPlayer

  @OptIn(UnstableApi::class)
  override fun onCreate() {
    super.onCreate()
    player =
      ExoPlayer.Builder(this)
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build(),
          true,
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    val sessionActivityPendingIntent =
      PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
      )

    mediaLibrarySession =
      MediaLibrarySession.Builder(this, player, NoorLibraryCallback())
        .setSessionActivity(sessionActivityPendingIntent)
        .build()
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? =
    mediaLibrarySession

  override fun onDestroy() {
    mediaLibrarySession?.run {
      player.release()
      release()
      mediaLibrarySession = null
    }
    super.onDestroy()
  }

  private inner class NoorLibraryCallback : MediaLibrarySession.Callback {

    override fun onGetLibraryRoot(
      session: MediaLibrarySession,
      browser: MediaSession.ControllerInfo,
      params: LibraryParams?,
    ): ListenableFuture<LibraryResult<MediaItem>> {
      val rootItem =
        MediaItem.Builder()
          .setMediaId("root")
          .setMediaMetadata(
            MediaMetadata.Builder()
              .setTitle("Noor Quran")
              .setIsBrowsable(true)
              .setIsPlayable(false)
              .build()
          )
          .build()
      return Futures.immediateFuture(LibraryResult.ofItem(rootItem, params))
    }

    override fun onGetChildren(
      session: MediaLibrarySession,
      browser: MediaSession.ControllerInfo,
      parentId: String,
      page: Int,
      pageSize: Int,
      params: LibraryParams?,
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
      val reciter = QuranSeedData.reciters.first()
      val items =
        QuranSeedData.allSurahs.map { surah ->
          MediaItem.Builder()
            .setMediaId("surah_${surah.number}")
            .setUri(Uri.parse(reciter.surahMp3Url(surah.number)))
            .setMediaMetadata(
              MediaMetadata.Builder()
                .setTitle("${surah.number}. ${surah.nameTranslit}")
                .setArtist(reciter.name)
                .setSubtitle("${surah.nameArabic} • ${surah.ayahsCount} Ayahs")
                .setIsBrowsable(false)
                .setIsPlayable(true)
                .build()
            )
            .build()
        }
      val start = (page * pageSize).coerceAtMost(items.size)
      val end = ((page + 1) * pageSize).coerceAtMost(items.size)
      val slice = if (start < end) items.subList(start, end) else emptyList()
      return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.copyOf(slice), params))
    }

    override fun onAddMediaItems(
      mediaSession: MediaSession,
      controller: MediaSession.ControllerInfo,
      mediaItems: MutableList<MediaItem>,
    ): ListenableFuture<MutableList<MediaItem>> {
      val reciter = QuranSeedData.reciters.first()
      val resolved =
        mediaItems.map { item ->
          if (item.localConfiguration != null) {
            item
          } else {
            val surahNum =
              item.mediaId.removePrefix("surah_").toIntOrNull()?.coerceIn(1, 114) ?: 1
            val surah = QuranSeedData.allSurahs.getOrNull(surahNum - 1)
            item
              .buildUpon()
              .setUri(reciter.surahMp3Url(surahNum))
              .setMediaMetadata(
                MediaMetadata.Builder()
                  .setTitle(surah?.let { "${it.number}. ${it.nameTranslit}" } ?: "Surah $surahNum")
                  .setArtist(reciter.name)
                  .build()
              )
              .build()
          }
        }.toMutableList()
      return Futures.immediateFuture(resolved)
    }
  }
}
