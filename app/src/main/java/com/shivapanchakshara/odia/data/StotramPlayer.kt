package com.shivapanchakshara.odia.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaybackState(
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val ready: Boolean = false,
    /** False when the recording is not bundled, e.g. a build made without it. */
    val available: Boolean = false,
)

/**
 * Plays the bundled recording. MediaPlayer is enough here: one local track, no
 * streaming, no playlist. Audio focus is handled so the stotram pauses when
 * something else starts playing.
 */
class StotramPlayer(
    private val context: Context,
    private val audio: StotramAudio,
) {
    /** Own scope, so playback keeps ticking across configuration changes. */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var player: MediaPlayer? = null
    private var ticker: Job? = null
    private var focusRequest: AudioFocusRequest? = null

    private val _state = MutableStateFlow(
        PlaybackState(
            durationMs = audio.durationMs,
            available = assetPresent(),
        )
    )
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private companion object {
        const val TICK_MS = 60L
    }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pause()
            AudioManager.AUDIOFOCUS_GAIN -> Unit
        }
    }

    fun toggle() {
        if (_state.value.isPlaying) pause() else play()
    }

    fun play() {
        val mp = prepare() ?: return
        if (!requestFocus()) return
        runCatching { mp.start() }
        _state.value = _state.value.copy(isPlaying = true, ready = true)
        startTicker()
    }

    fun pause() {
        val mp = player
        if (mp != null && _state.value.isPlaying) {
            runCatching { mp.pause() }
        }
        stopTicker()
        _state.value = _state.value.copy(isPlaying = false)
        abandonFocus()
    }

    /**
     * The player's own position, read straight from MediaPlayer. Used when marking a
     * verse, so the value never depends on whether the position flow is being
     * collected at that moment.
     */
    fun positionNow(): Long {
        val mp = prepare() ?: return _state.value.positionMs
        return runCatching { mp.currentPosition.toLong() }.getOrDefault(_state.value.positionMs)
    }

    fun seekTo(positionMs: Long) {
        val mp = player ?: prepare() ?: return
        val target = positionMs.coerceIn(0L, _state.value.durationMs)
        runCatching { mp.seekTo(target.toInt()) }
        _state.value = _state.value.copy(positionMs = target)
    }

    /** Seeks to a verse and starts playing from there. */
    fun playFrom(positionMs: Long) {
        seekTo(positionMs)
        if (!_state.value.isPlaying) play()
    }

    fun release() {
        stopTicker()
        abandonFocus()
        runCatching { player?.release() }
        player = null
        scope.cancel()
        _state.value = _state.value.copy(isPlaying = false, ready = false)
    }

    private fun prepare(): MediaPlayer? {
        player?.let { return it }
        val mp = MediaPlayer()
        return try {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            context.assets.openFd(audio.assetPath).use { afd ->
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            mp.prepare()
            mp.setOnCompletionListener {
                stopTicker()
                runCatching { it.seekTo(0) }
                _state.value = _state.value.copy(isPlaying = false, positionMs = 0L)
                abandonFocus()
            }
            player = mp
            _state.value = _state.value.copy(
                ready = true,
                available = true,
                durationMs = if (mp.duration > 0) mp.duration.toLong() else audio.durationMs,
            )
            mp
        } catch (t: Throwable) {
            runCatching { mp.release() }
            _state.value = _state.value.copy(ready = false)
            null
        }
    }

    /** The recording is optional: the app is a complete reader without it. */
    private fun assetPresent(): Boolean = runCatching {
        context.assets.openFd(audio.assetPath).use { true }
    }.getOrDefault(false)

    private fun startTicker() {
        ticker?.cancel()
        ticker = scope.launch {
            while (true) {
                val mp = player ?: break
                val position = runCatching { mp.currentPosition.toLong() }.getOrDefault(0L)
                _state.value = _state.value.copy(positionMs = position)
                // 60 ms keeps the highlight within a frame or two of the voice
                // without hammering MediaPlayer.
                delay(TICK_MS)
            }
        }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    private fun requestFocus(): Boolean {
        val request = focusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setOnAudioFocusChangeListener(focusListener)
            .setWillPauseWhenDucked(true)
            .build()
            .also { focusRequest = it }
        return audioManager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    private fun abandonFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
    }
}
