package com.example.myapplication

import android.speech.tts.TextToSpeech
import io.mockk.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.Locale
import com.example.myapplication.tts.*

class TtsRepositoryTest {
    private lateinit var repository: TtsRepository
    private lateinit var mockTextToSpeech: TextToSpeech

    @Before
    fun setUp() {
        val mockContext = mockk<android.content.Context>(relaxed = true)
        repository = TtsRepository(mockContext)
        mockTextToSpeech = mockk(relaxed = true)
        repository.setTextToSpeechForTesting(mockTextToSpeech)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `extractTextFromHtml removes HTML tags and extracts text`() {
        val htmlContent = "<html><body><h1>Title</h1><p>Paragraph one</p><p>Paragraph two</p></body></html>"
        val expectedText = "Title. Paragraph one. Paragraph two."
        val result = repository.extractTextFromHtml(htmlContent)
        assertEquals(expectedText, result)
    }

    @Test
    fun `extractTextFromHtml handles empty HTML`() {
        val htmlContent = ""
        val result = repository.extractTextFromHtml(htmlContent)
        assertEquals("", result)
    }

    @Test
    fun `extractTextFromHtml handles bad HTML`() {
        val htmlContent = "<div>Some text <unclosed tag>more text"
        val result = repository.extractTextFromHtml(htmlContent)
        assertTrue(result.contains("Some text"))
        assertTrue(result.contains("more text"))
    }

    @Test
    fun `speakChapter with empty content sets error state`() = runBlocking {
        val htmlContent = ""
        repository.speakChapter(htmlContent, "test_chapter")
        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Error)
        assertEquals("No text content found in chapter", (state as TtsState.Error).message)
    }

    @Test
    fun `speakInChunks splits text into chunks`() = runBlocking {
        val htmlContent = "Mobile Development. Final Project"
        repository.speakChapter(htmlContent, "test_chapter")
        assertEquals(2, repository.sentences.size)
        assertEquals("Mobile Development.", repository.sentences[0])
        assertEquals("Final Project", repository.sentences[1])
    }

    @Test
    fun `speakNextSentence speaks one sentence at a time`() = runBlocking {
        val htmlContent = "Mobile Development. Final Project"
        every { mockTextToSpeech.isSpeaking }
        repository.speakChapter(htmlContent, "test_chapter")
        verify { mockTextToSpeech.speak(match {it.startsWith("Mobile Development") }, TextToSpeech.QUEUE_FLUSH, any()) }
    }

    @Test
    fun `resume continues where the user left off`() = runBlocking {
        repository._ttsState.value = TtsState.Paused
        repository.currentSentenceIndex = 1
        val htmlContent = "Mobile Development. Final Project"
        repository.sentences = htmlContent.split(". ")
        repository.resume()
        verify { mockTextToSpeech.speak(match {it.startsWith("Final Project") }, any(), any()) }
    }

    @Test
    fun `pause stops speech when speaking`() {
        every { mockTextToSpeech.isSpeaking } returns true
        repository.pause()
        verify { mockTextToSpeech.stop() }
    }

    @Test
    fun `pause does nothing when not speaking`() {
        every { mockTextToSpeech.isSpeaking } returns false
        repository.pause()
        verify(exactly = 0) { mockTextToSpeech.stop() }
    }

    @Test
    fun `stop stops speech and resets state`() = runBlocking {
        repository.stop()
        verify { mockTextToSpeech.stop() }
        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Idle)
    }

    @Test
    fun `setLanguage returns true when language is available`() {
        val locale = Locale.US
        every { mockTextToSpeech.setLanguage(locale) } returns TextToSpeech.LANG_AVAILABLE
        val result = repository.setLanguage(locale)
        assertTrue(result)
    }

    @Test
    fun `setLanguage returns false when language is not available`() {
        val locale = Locale("xx")
        every { mockTextToSpeech.setLanguage(locale) } returns TextToSpeech.LANG_NOT_SUPPORTED
        val result = repository.setLanguage(locale)
        assertFalse(result)
    }

    @Test
    fun `setSpeechRate adjusts rate within bounds`() {
        repository.setSpeechRate(0.05f)
        verify { mockTextToSpeech.setSpeechRate(0.1f) }

        repository.setSpeechRate(3.0f)
        verify { mockTextToSpeech.setSpeechRate(2.0f) }

        repository.setSpeechRate(1.5f)
        verify { mockTextToSpeech.setSpeechRate(1.5f) }
    }

    @Test
    fun `setPitch adjusts pitch within bounds`() {
        repository.setPitch(0.05f)
        verify { mockTextToSpeech.setPitch(0.1f) }

        repository.setPitch(3.0f)
        verify { mockTextToSpeech.setPitch(2.0f) }

        repository.setPitch(1.2f)
        verify { mockTextToSpeech.setPitch(1.2f) }
    }

    @Test
    fun `getAvailableLanguages returns available locales`() {
        val expectedLocales = setOf(Locale.US, Locale.UK)
        every { mockTextToSpeech.availableLanguages } returns expectedLocales
        val result = repository.getAvailableLanguages()
        assertEquals(expectedLocales, result)
    }

    @Test
    fun `release shuts down TTS`() {
        repository.release()
        verify { mockTextToSpeech.stop() }
        verify { mockTextToSpeech.shutdown() }
    }

    @Test
    fun `speakChapterFromFile sets error state when file not found`() = runBlocking {
        val nonExistentPath = "/nonexistent/file.html"
        repository.speakChapterFromFile(nonExistentPath, "nonexistent")
        val state = repository.ttsState.first()
        assertTrue(state is TtsState.Error)
        assertEquals("Chapter file not found", (state as TtsState.Error).message)
    }

    @Test
    fun `currentSentence flow starts as null`() = runBlocking {
        val initialSentence = repository.currentSentence.first()
        assertNull(initialSentence)
    }

    @Test
    fun `progress flow starts at 0`() = runBlocking {
        val initialProgress = repository.progress.first()
        assertEquals(0f, initialProgress)
    }

    @Test
    fun `extractTextFromHtml handles script and style tags removal`() {
        val htmlContent = """
            <html>
                <head>
                    <style>body { color: red; }</style>
                    <script>alert('test');</script>
                </head>
                <body>
                    <h1>Title</h1>
                    <p>Content without scripts.</p>
                </body>
            </html>
        """.trimIndent()
        val result = repository.extractTextFromHtml(htmlContent)
        assertTrue(result.contains("Title"))
        assertTrue(result.contains("Content without scripts"))
        assertFalse(result.contains("alert"))
        assertFalse(result.contains("color: red"))
    }


    @Test
    fun `resume does nothing when not paused`() = runBlocking {
        repository.resume()
        verify(exactly = 0) { mockTextToSpeech.speak(any(), any(), any()) }
    }
}