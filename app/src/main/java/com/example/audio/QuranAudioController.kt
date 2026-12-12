package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.data.model.QuranCatalog
import com.example.data.remote.QuranApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AudioRepeatMode(val labelAr: String) {
    NONE("بدون تكرار"),
    REPEAT_SURAH("تكرار السورة"),
    CONTINUE_NEXT("متابعة تلقائية")
}

data class AudioPlayerState(
    val isVisible: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSurahNumber: Int = 1,
    val currentSurahName: String = "الفاتحة",
    val reciterId: String = "ar.alafasy",
    val reciterName: String = "مشاري راشد العفاسي",
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val repeatMode: AudioRepeatMode = AudioRepeatMode.CONTINUE_NEXT,
    val isPlayingOffline: Boolean = false,
    val errorMessage: String? = null
)

class QuranAudioController(
    private val context: Context,
    private val apiService: QuranApiService
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    fun playSurah(surahNumber: Int, reciterId: String = _state.value.reciterId) {
        val clampedSurah = surahNumber.coerceIn(1, 114)
        val surahMeta = QuranCatalog.surahByNumber(clampedSurah)
        val reciter = QuranCatalog.reciters.find { it.id == reciterId } ?: QuranCatalog.reciters.first()
        val localFile = apiService.getLocalAudioFile(reciter.id, clampedSurah)
        val isOffline = localFile.exists() && localFile.length() > 1024
        val sourceUrl = if (isOffline) localFile.absolutePath else "${reciter.audioBaseUrl}/$clampedSurah.mp3"

        releasePlayer()

        _state.update {
            it.copy(
                isVisible = true,
                isPlaying = false,
                isBuffering = true,
                currentSurahNumber = clampedSurah,
                currentSurahName = surahMeta.nameAr,
                reciterId = reciter.id,
                reciterName = reciter.nameAr,
                positionMs = 0L,
                durationMs = 0L,
                isPlayingOffline = isOffline,
                errorMessage = null
            )
        }

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(sourceUrl)
                setOnPreparedListener { player ->
                    player.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = player.duration.toLong().coerceAtLeast(0L)
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    handlePlaybackCompletion()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "تعذر تشغيل التلاوة. تأكد من الاتصال بالإنترنت أو حمل السورة أولاً."
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "تعذر بدء المشغل الصوتي: ${e.localizedMessage ?: ""}"
                )
            }
        }
    }

    private fun handlePlaybackCompletion() {
        val current = _state.value
        when (current.repeatMode) {
            AudioRepeatMode.REPEAT_SURAH -> playSurah(current.currentSurahNumber, current.reciterId)
            AudioRepeatMode.CONTINUE_NEXT -> {
                val nextSurah = if (current.currentSurahNumber < 114) current.currentSurahNumber + 1 else 1
                playSurah(nextSurah, current.reciterId)
            }
            AudioRepeatMode.NONE -> {
                _state.update { it.copy(isPlaying = false, positionMs = it.durationMs) }
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp == null) {
            playSurah(_state.value.currentSurahNumber, _state.value.reciterId)
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startProgressTicker()
            }
        } catch (_: Exception) {
            playSurah(_state.value.currentSurahNumber, _state.value.reciterId)
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        try {
            val target = positionMs.coerceIn(0L, _state.value.durationMs.coerceAtLeast(0L)).toInt()
            mp.seekTo(target)
            _state.update { it.copy(positionMs = target.toLong()) }
        } catch (_: Exception) {
        }
    }

    fun skipBy(deltaMs: Long) {
        val currentPos = _state.value.positionMs
        seekTo(currentPos + deltaMs)
    }

    fun playNextSurah() {
        val next = (_state.value.currentSurahNumber + 1).let { if (it > 114) 1 else it }
        playSurah(next, _state.value.reciterId)
    }

    fun playPreviousSurah() {
        val prev = (_state.value.currentSurahNumber - 1).let { if (it < 1) 114 else it }
        playSurah(prev, _state.value.reciterId)
    }

    fun cycleRepeatMode() {
        val nextMode = when (_state.value.repeatMode) {
            AudioRepeatMode.NONE -> AudioRepeatMode.REPEAT_SURAH
            AudioRepeatMode.REPEAT_SURAH -> AudioRepeatMode.CONTINUE_NEXT
            AudioRepeatMode.CONTINUE_NEXT -> AudioRepeatMode.NONE
        }
        _state.update { it.copy(repeatMode = nextMode) }
    }

    fun setReciter(reciterId: String) {
        val reciter = QuranCatalog.reciters.find { it.id == reciterId } ?: return
        val wasActive = _state.value.isPlaying || _state.value.isBuffering
        _state.update { it.copy(reciterId = reciter.id, reciterName = reciter.nameAr) }
        if (wasActive) {
            playSurah(_state.value.currentSurahNumber, reciter.id)
        }
    }

    fun dismissPlayer() {
        releasePlayer()
        _state.update { it.copy(isVisible = false, isPlaying = false, isBuffering = false) }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    try {
                        _state.update {
                            it.copy(
                                positionMs = mp.currentPosition.toLong(),
                                durationMs = mp.duration.toLong().coerceAtLeast(it.durationMs)
                            )
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(450L)
            }
        }
    }

    fun releasePlayer() {
        progressJob?.cancel()
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
