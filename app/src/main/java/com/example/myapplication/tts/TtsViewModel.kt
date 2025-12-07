package com.example.myapplication.tts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class TtsViewModel @Inject constructor(
    private val ttsRepository: TtsRepository
) : ViewModel() {

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentSentence = MutableStateFlow<String?>(null)
    val currentSentence: StateFlow<String?> = _currentSentence.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _speechRate = MutableStateFlow(1.0f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _pitch = MutableStateFlow(1.0f)
    val pitch: StateFlow<Float> = _pitch.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    init {
        combine(
            ttsRepository.ttsState,
            ttsRepository.currentSentence,
            ttsRepository.progress
        ) { state, sentence, progress ->
            Triple(state, sentence, progress)
        }.onEach { (state, sentence, progress) ->
            _isPlaying.value = state is TtsState.Playing
            _isPaused.value = state is TtsState.Paused
            _currentSentence.value = sentence
            _progress.value = progress
            when (state) {
                is TtsState.Error -> _errorMessage.value = state.message
                else -> _errorMessage.value = null
            }
        }.launchIn(viewModelScope)
    }

    fun playChapterFromFile(filePath: String) {
        viewModelScope.launch {
            try {
                val file = File(filePath)
                if (file.exists()) {
                    ttsRepository.speakChapterFromFile(filePath)
                } else {
                    _errorMessage.value = "Chapter file not found"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error reading chapter: ${e.message}"
            }
        }
    }
    fun pause() {
        viewModelScope.launch {
            ttsRepository.pause()
        }
    }
    fun resume() {
        viewModelScope.launch {
            ttsRepository.resume()
        }
    }
    fun stop() {
        viewModelScope.launch {
            ttsRepository.stop()
        }
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate
        ttsRepository.setSpeechRate(rate)
    }

    fun setPitch(pitch: Float) {
        _pitch.value = pitch
        ttsRepository.setPitch(pitch)
    }

    fun setLanguage(locale: Locale): Boolean {
        return ttsRepository.setLanguage(locale)
    }

    fun getAvailableLanguages(): Set<Locale> {
        return ttsRepository.getAvailableLanguages()
    }

    public override fun onCleared() {
        super.onCleared()
        ttsRepository.release()
    }
}