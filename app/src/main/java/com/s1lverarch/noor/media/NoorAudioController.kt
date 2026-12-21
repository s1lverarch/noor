package com.s1lverarch.noor.media

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.s1lverarch.noor.domain.model.QuranReciter
import com.s1lverarch.noor.domain.model.SurahInfo
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AudioPlaybackState(
  val isVisible: Boolean = false,
  val isPlaying: Boolean = false,
  val isBuffering: Boolean = false,
  val title: String = "",
  val subtitle: String = "",
  val currentSurahNumber: Int? = null,
  val currentPositionMs: Long = 0L,
  val durationMs: Long = 0L,
  val playbackSpeed: Float = 1.0f,
)

object NoorAudioController {

  private val scope = CoroutineScope(Dispatchers.Main)
  private val _state = MutableStateFlow(AudioPlaybackState())
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var controller: MediaController? = null
  private var progressJob: Job? = null

  private fun ensureController(context: Context, onReady: (MediaController) -> Unit) {
    val existing = controller
    if (existing != null && existing.isConnected) {
      onReady(existing)
      return
    }
    val appCtx = context.applicationContext
    val token = SessionToken(appCtx, ComponentName(appCtx, NoorMediaService::class.java))
    val future = MediaController.Builder(appCtx, token).buildAsync()
    controllerFuture = future
    future.addListener(
      {
        try {
          val mc = future.get()
          controller = mc
          attachListener(mc)
          onReady(mc)
        } catch (_: Throwable) {
        }
      },
      MoreExecutors.directExecutor(),
    )
  }

  private fun attachListener(mc: MediaController) {
    mc.addListener(
      object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
          _state.value = _state.value.copy(isPlaying = isPlaying)
          if (isPlaying) startProgressLoop() else progressJob?.cancel()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
          _state.value =
            _state.value.copy(
              isBuffering = playbackState == Player.STATE_BUFFERING,
              durationMs = mc.duration.coerceAtLeast(0L),
            )
        }

        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
          _state.value =
            _state.value.copy(
              title = mediaMetadata.title?.toString() ?: _state.value.title,
              subtitle = mediaMetadata.artist?.toString() ?: _state.value.subtitle,
            )
        }
      }
    )
  }

  private fun startProgressLoop() {
    progressJob?.cancel()
    progressJob =
      scope.launch {
        while (true) {
          val mc = controller ?: break
          _state.value =
            _state.value.copy(
              currentPositionMs = mc.currentPosition.coerceAtLeast(0L),
              durationMs = mc.duration.coerceAtLeast(0L),
              isPlaying = mc.isPlaying,
            )
          delay(500L)
        }
      }
  }

  fun playSurah(context: Context, surah: SurahInfo, reciter: QuranReciter) {
    ensureController(context) { mc ->
      val item =
        MediaItem.Builder()
          .setMediaId("surah_${surah.number}")
          .setUri(Uri.parse(reciter.surahMp3Url(surah.number)))
          .setMediaMetadata(
            MediaMetadata.Builder()
              .setTitle("${surah.number}. ${surah.nameTranslit} (${surah.nameArabic})")
              .setArtist(reciter.name)
              .build()
          )
          .build()
      mc.setMediaItem(item)
      mc.prepare()
      mc.play()
      _state.value =
        _state.value.copy(
          isVisible = true,
          isPlaying = true,
          title = "${surah.number}. ${surah.nameTranslit}",
          subtitle = reciter.name,
          currentSurahNumber = surah.number,
        )
    }
  }

  fun playAyah(context: Context, surah: SurahInfo, ayahNumber: Int, reciter: QuranReciter) {
    ensureController(context) { mc ->
      val item =
        MediaItem.Builder()
          .setMediaId("ayah_${surah.number}_$ayahNumber")
          .setUri(Uri.parse(reciter.ayahMp3Url(surah.number, ayahNumber)))
          .setMediaMetadata(
            MediaMetadata.Builder()
              .setTitle("${surah.nameTranslit} : Ayah $ayahNumber")
              .setArtist(reciter.name)
              .build()
          )
          .build()
      mc.setMediaItem(item)
      mc.prepare()
      mc.play()
      _state.value =
        _state.value.copy(
          isVisible = true,
          isPlaying = true,
          title = "${surah.nameTranslit} • Ayah $ayahNumber",
          subtitle = reciter.name,
          currentSurahNumber = surah.number,
        )
    }
  }

  fun playAdhanUrl(context: Context, url: String, title: String) {
    ensureController(context) { mc ->
      val item =
        MediaItem.Builder()
          .setMediaId("adhan_${title.hashCode()}")
          .setUri(Uri.parse(url))
          .setMediaMetadata(
            MediaMetadata.Builder()
              .setTitle(title)
              .setArtist("Noor Adhan")
              .build()
          )
          .build()
      mc.setMediaItem(item)
      mc.prepare()
      mc.play()
      _state.value =
        _state.value.copy(
          isVisible = true,
          isPlaying = true,
          title = title,
          subtitle = "Noor Adhan",
          currentSurahNumber = null,
        )
    }
  }

  fun togglePlayPause() {
    val mc = controller ?: return
    if (mc.isPlaying) mc.pause() else mc.play()
  }

  fun seekTo(positionMs: Long) {
    controller?.seekTo(positionMs.coerceAtLeast(0L))
  }

  fun cycleSpeed() {
    val mc = controller ?: return
    val nextSpeed =
      when (_state.value.playbackSpeed) {
        1.0f -> 1.25f
        1.25f -> 1.5f
        1.5f -> 0.75f
        else -> 1.0f
      }
    mc.setPlaybackSpeed(nextSpeed)
    _state.value = _state.value.copy(playbackSpeed = nextSpeed)
  }

  fun stopAndHide() {
    controller?.stop()
    progressJob?.cancel()
    _state.value = AudioPlaybackState()
  }
}
