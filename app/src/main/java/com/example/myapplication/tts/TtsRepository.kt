package com.example.myapplication.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import org.jsoup.Jsoup
import java.io.File

@Singleton
class TtsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false

    internal val _ttsState = MutableStateFlow<TtsState>(TtsState.Idle)
    val ttsState: StateFlow<TtsState> = _ttsState.asStateFlow()

    private val _currentSentence = MutableStateFlow<String?>(null)
    val currentSentence: StateFlow<String?> = _currentSentence.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private var currentText: String = ""
    private var utteranceId: String = ""

    // Stores sentences
    internal var sentences: List<String> = emptyList()
    // Points to the index of the spoken sentence
    internal var currentSentenceIndex: Int = 0

    private var currentChapterContent: String = ""

    // for testing
    internal fun setTextToSpeechForTesting(tts: TextToSpeech) {
        this.textToSpeech = tts
        this.isInitialized = true
    }

    init {
        initializeTts()
    }

    private fun initializeTts() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                setLanguage(Locale.getDefault())
                setupUtteranceListener()
                _ttsState.value = TtsState.Ready
            } else {
                _ttsState.value = TtsState.Error("TTS initialization failed")
            }
        }
    }

    private fun setupUtteranceListener() {
        textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {

            override fun onStart(utteranceId: String?) {
                _ttsState.value = TtsState.Playing
            }

            // Moves to the next sentence
            override fun onDone(utteranceId: String?) {
                // Increments index to go to the following sentence
                currentSentenceIndex++
                // If there are more sentences; speak the next one
                if(currentSentenceIndex < sentences.size){
                    val params = HashMap<String, String>()
                    params[TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID] = "$utteranceId"
                    speakNextSentence(params)
                }
                // Otherwise; set TTS to complete
                else {
                    _ttsState.value = TtsState.Completed
                    _currentSentence.value = null
                    _progress.value = 1f
                }
            }

            override fun onError(utteranceId: String?) {
                _ttsState.value = TtsState.Error("Playback error")
            }

            override fun onRangeStart(
                utteranceId: String?,
                start: Int,
                end: Int,
                frame: Int
            ) {
                val word = currentText.substring(start, end)
                _currentSentence.value = word
                // Calculate progress
                if (currentText.isNotEmpty()) {
                    _progress.value = (start.toFloat() / currentText.length)
                }
            }
        })
    }

    fun extractTextFromHtml(htmlContent: String): String {
        return try {
            val doc = Jsoup.parse(htmlContent)
            // Remove unwanted elements
            doc.select("script, style, nav, header, footer").remove()
            // Extract text from main content elements
            val textElements = doc.select("p, h1, h2, h3, h4, h5, h6, div, span")
            val textContent = StringBuilder()
            textElements.forEach { element ->
                val text = element.text().trim()
                if (text.isNotBlank()) {
                    textContent.append(text).append(". ")
                }
            }

            // Fallback to body text if no structured content found
            if (textContent.isEmpty()) {
                doc.body().text().trim()
            } else {
                textContent.toString().trim()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // simple HTML tag removal
            htmlContent.replace(Regex("<[^>]*>"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }
    }

    fun speakChapter(htmlContent: String, utteranceId: String = "chapter_tts") {
        if (!isInitialized) return

        val extractedText = extractTextFromHtml(htmlContent)
        currentText = extractedText
        this.utteranceId = utteranceId

        if (extractedText.isBlank()) {
            _ttsState.value = TtsState.Error("No text content found in chapter")
            return
        }

        val params = HashMap<String, String>()
        params[TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID] = utteranceId

        // Always split text into chunks [sentences]
        speakInChunks(extractedText, params)
    }

    /***
     * @param text
     * @param params
     * TTS cannot speak long texts; so you chunk it into sentences when you start reading a chapter
     */
    private fun speakInChunks(text: String, params: HashMap<String, String>) {
        // Splits the chapter into sentences
        val regex = Regex("(?<=[.!?])\\s+")
        sentences = text.split(regex).filter { it.isNotBlank() }
        // Resets the sentence index to 0; since we are splitting a new chapter
        currentSentenceIndex = 0

        if(sentences.isEmpty()){
            _ttsState.value = TtsState.Error("No sentences stored to speak")
            return
        }

        // Starts speaking the first sentence
        speakNextSentence(params)
    }

    /***
     * @param params
     * Speaks one sentence at a time; what is being used by the TTS engine
     */
    private fun speakNextSentence(params: HashMap<String, String>){
        // Checks if you reached the end [last sentence]; finishes
        if(currentSentenceIndex >= sentences.size){
            _ttsState.value = TtsState.Completed
            _currentSentence.value = null
            _progress.value = 1f
            return
        }

        // Builds unique utterance ID
        val sentence = sentences[currentSentenceIndex]
        val sentenceParams = HashMap(params)
        sentenceParams[TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID] = "${utteranceId}_$currentSentenceIndex"

        // Calls speak
        if (currentSentenceIndex == 0) {
            textToSpeech?.speak("$sentence.", TextToSpeech.QUEUE_FLUSH, sentenceParams)
        } else {
            textToSpeech?.speak("$sentence.", TextToSpeech.QUEUE_ADD, sentenceParams)
        }
    }

    fun pause() {
        if (textToSpeech?.isSpeaking == true) {
            textToSpeech?.stop()
            _ttsState.value = TtsState.Paused
        }
    }

    /***
     * Restarts from the current sentence; start again from the sentence the user paused on
     */
    fun resume() {
        if (isInitialized && _ttsState.value is TtsState.Paused) {
            val params = HashMap<String, String>()
            params[TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID] = "${utteranceId}_$currentSentenceIndex"
            speakNextSentence(params)
        }
    }

    fun stop() {
        textToSpeech?.stop()
        _ttsState.value = TtsState.Idle
        _currentSentence.value = null
        _progress.value = 0f
    }

    fun setLanguage(locale: Locale): Boolean {
        return textToSpeech?.setLanguage(locale) == TextToSpeech.LANG_AVAILABLE
    }

    fun setSpeechRate(rate: Float) {
        textToSpeech?.setSpeechRate(rate.coerceIn(0.1f, 2.0f))
    }

    fun setPitch(pitch: Float) {
        textToSpeech?.setPitch(pitch.coerceIn(0.1f, 2.0f))
    }
    fun getAvailableLanguages(): Set<Locale> {
        return textToSpeech?.availableLanguages ?: emptySet()
    }
    fun release() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isInitialized = false
        _ttsState.value = TtsState.Idle
    }
    fun speakChapterFromFile(filePath: String, utteranceId: String = "chapter_tts") {
        if (!isInitialized) return
        try {
            val file = File(filePath)
            if (file.exists()) {
                val htmlContent = file.readText()
                speakChapter(htmlContent, utteranceId)
            } else {
                _ttsState.value = TtsState.Error("Chapter file not found")
            }
        } catch (e: Exception) {
            _ttsState.value = TtsState.Error("Error reading chapter: ${e.message}")
        }
    }
}

sealed class TtsState {
    data object Idle : TtsState()
    data object Ready : TtsState()
    data object Playing : TtsState()
    data object Paused : TtsState()
    data object Completed : TtsState()
    data class Error(val message: String) : TtsState()
}