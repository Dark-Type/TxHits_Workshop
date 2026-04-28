package com.example.txhits_workshop.viewModels

import AudioAnalyzer
import AudioPlayerService
import android.app.Application
import android.media.MediaPlayer
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.txhits_workshop.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatViewModelFinal(application: Application) : AndroidViewModel(application) {

    private val audioPlayer = AudioPlayerService(application)
    private val audioAnalyzer = AudioAnalyzer()
    private val _isManuallyOpen = MutableStateFlow(false)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _threshold = MutableStateFlow(34f)
    val threshold: StateFlow<Float> = _threshold.asStateFlow()

    private var currentUri: Uri? = null

    val isMouthOpen: StateFlow<Boolean> = combine(
        audioAnalyzer.isLoud,
        _isManuallyOpen
    ) { isLoud: Boolean, isManuallyOpen: Boolean ->
        isLoud || isManuallyOpen
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {

        audioAnalyzer.threshold = _threshold.value
    }

    fun updateThreshold(newThreshold: Float) {
        _threshold.value = newThreshold
        audioAnalyzer.threshold = newThreshold
    }

    fun loadMusic(uri: Uri) {
        currentUri = uri
        playMusic(uri)
    }

    fun toggleMusic() {
        if (_isPlaying.value) {
            stopMusic()
        } else {
            currentUri?.let { playMusic(it) }
        }
    }

    private fun playMusic(uri: Uri) {
        val sessionId = audioPlayer.loadAndPlay(uri) { stopMusic() }
        if (sessionId != null) {
            audioAnalyzer.attachToSession(sessionId)
            _isPlaying.value = true
        }
    }

    fun loadPreloadedMusic() {
        stopMusic()

        try {
            val context = getApplication<Application>()

            val player = MediaPlayer().apply {
                val afd = context.resources.openRawResourceFd(R.raw.careless_cat)
                if (afd != null) {
                    setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    afd.close()
                }
                setOnCompletionListener { stopMusic() }
                prepare()
                start()
            }

            audioPlayer.mediaPlayer = player

            // Attach visualizer safely
            val sessionId = player.audioSessionId
            if (sessionId != 0) {
                audioAnalyzer.attachToSession(sessionId)
            }

            _isPlaying.value = true
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun popCat() {
        try {
            val context = getApplication<Application>()
            val popPlayer = MediaPlayer.create(context, R.raw.pop)
            popPlayer?.apply {
                setOnCompletionListener { release() }
                start()
            }

            viewModelScope.launch {
                _isManuallyOpen.value = true
                delay(200)
                _isManuallyOpen.value = false
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private fun stopMusic() {
        audioPlayer.stop()
        audioAnalyzer.release()
        _isPlaying.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopMusic()
    }
}