package com.srirudra.astrorudra.mantra

import android.app.Application
import android.media.MediaPlayer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "MantraVM"

data class MantraUiState(
    val loading: Boolean = false,
    val mantras: List<Mantra> = emptyList(),
    val query: String = "",
    val currentPlayingId: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val loopCount: Int = 1
)

class MantraViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = MantraRepository(app.applicationContext)

    private val _ui = MutableStateFlow(MantraUiState())
    val ui: StateFlow<MantraUiState> = _ui

    // single MediaPlayer managed here
    private var player: MediaPlayer? = null
    private val ctx = app.applicationContext

    // job for position updater
    private var posJob: Job? = null

    init {
        viewModelScope.launch {
            loadMantras()
        }
    }

    private suspend fun loadMantras() {
        _ui.value = _ui.value.copy(loading = true)
        try {
            val list = withContext(Dispatchers.IO) { repo.loadAll() }
            _ui.value = _ui.value.copy(loading = false, mantras = list)
        } catch (e: Exception) {
            Log.e(TAG, "load failed", e)
            _ui.value = _ui.value.copy(loading = false)
        }
    }

    fun setQuery(q: String) {
        _ui.value = _ui.value.copy(query = q)
    }

    // Playback controls
    fun play(mantra: Mantra) {
        try {
            stopPlayer()
            player = MediaPlayer()
            if (!mantra.rawAudioResource.isNullOrBlank()) {
                val resId = ctx.resources.getIdentifier(mantra.rawAudioResource, "raw", ctx.packageName)
                if (resId != 0) {
                    val afd = ctx.resources.openRawResourceFd(resId)
                    afd?.let {
                        player?.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        afd.close()
                    }
                } else {
                    // resource not found -> try audioUrl or bail
                    if (!mantra.audioUrl.isNullOrBlank()) player?.setDataSource(mantra.audioUrl)
                    else return
                }
            } else if (!mantra.audioUrl.isNullOrBlank()) {
                player?.setDataSource(mantra.audioUrl)
            } else {
                // nothing to play
                return
            }

            player?.prepareAsync()
            player?.setOnPreparedListener { mp ->
                mp.start()
                _ui.value = _ui.value.copy(currentPlayingId = mantra.id, isPlaying = true, durationMs = mp.duration)
                startPositionUpdater(mp)
            }

            player?.setOnCompletionListener { mp ->
                viewModelScope.launch {
                    val loops = _ui.value.loopCount
                    if (loops <= 1) {
                        _ui.value = _ui.value.copy(isPlaying = false, positionMs = 0)
                        stopPlayer()
                    } else {
                        _ui.value = _ui.value.copy(loopCount = _ui.value.loopCount - 1)
                        mp.seekTo(0)
                        mp.start()
                        startPositionUpdater(mp)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "play failed", e)
        }
    }

    private fun startPositionUpdater(mp: MediaPlayer) {
        posJob?.cancel()
        posJob = viewModelScope.launch(Dispatchers.Default) {
            try {
                while (isActive && mp.isPlaying) {
                    _ui.value = _ui.value.copy(positionMs = mp.currentPosition)
                    delay(300)
                }
            } catch (t: Throwable) {
                // ignore
            }
        }
    }

    fun pause() {
        player?.pause()
        posJob?.cancel()
        _ui.value = _ui.value.copy(isPlaying = false)
    }

    fun resume() {
        player?.start()
        startPositionUpdater(player ?: return)
        _ui.value = _ui.value.copy(isPlaying = true)
    }

    fun stopPlayer() {
        posJob?.cancel()
        player?.stop()
        player?.release()
        player = null
        _ui.value = _ui.value.copy(isPlaying = false, positionMs = 0, durationMs = 0, currentPlayingId = null)
    }

    fun seekTo(ms: Int) {
        player?.seekTo(ms)
        _ui.value = _ui.value.copy(positionMs = ms)
    }

    fun setLoopCount(count: Int) {
        _ui.value = _ui.value.copy(loopCount = count)
    }

    override fun onCleared() {
        super.onCleared()
        posJob?.cancel()
        stopPlayer()
    }
}