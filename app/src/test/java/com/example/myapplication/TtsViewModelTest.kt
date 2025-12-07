package com.example.myapplication

import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File
import java.util.Locale
import com.example.myapplication.tts.*

@OptIn(ExperimentalCoroutinesApi::class)
class TtsViewModelTest {
    private lateinit var viewModel: TtsViewModel
    private lateinit var mockTtsRepository: TtsRepository
    private val testDispatcher = StandardTestDispatcher()
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        mockTtsRepository = mockk(relaxed = true)
        every { mockTtsRepository.ttsState } returns MutableStateFlow(TtsState.Idle)
        every { mockTtsRepository.currentSentence } returns MutableStateFlow(null)
        every { mockTtsRepository.progress } returns MutableStateFlow(0f)
        every { mockTtsRepository.getAvailableLanguages() } returns setOf(Locale.US, Locale.UK)

        viewModel = TtsViewModel(mockTtsRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        unmockkAll()
    }

    @Test
    fun `init combines repository flows correctly`() = runTest {
        val mockState = MutableStateFlow<TtsState>(TtsState.Playing)
        val mockSentence = MutableStateFlow<String?>("Current word")
        val mockProgress = MutableStateFlow(0.5f)
        every { mockTtsRepository.ttsState } returns mockState
        every { mockTtsRepository.currentSentence } returns mockSentence
        every { mockTtsRepository.progress } returns mockProgress
        val newViewModel = TtsViewModel(mockTtsRepository)
        advanceUntilIdle()

        assertTrue(newViewModel.isPlaying.first())
        assertEquals("Current word", newViewModel.currentSentence.first())
        assertEquals(0.5f, newViewModel.progress.first())
        assertNull(newViewModel.errorMessage.first())
    }

    @Test
    fun `init maps error state correctly`() = runTest {
        val errorMessage = "Test error"
        val mockState = MutableStateFlow<TtsState>(TtsState.Error(errorMessage))
        every { mockTtsRepository.ttsState } returns mockState
        every { mockTtsRepository.currentSentence } returns MutableStateFlow(null)
        every { mockTtsRepository.progress } returns MutableStateFlow(0f)
        val newViewModel = TtsViewModel(mockTtsRepository)
        advanceUntilIdle()
        assertEquals(errorMessage, newViewModel.errorMessage.first())
    }

    @Test
    fun `playChapterFromFile with existing file calls repository`() = runTest {
        val tempFile = File.createTempFile("test_chapter", ".html")
        tempFile.writeText("<p>Content</p>")
        coEvery { mockTtsRepository.speakChapterFromFile(any(), any()) } just runs
        viewModel.playChapterFromFile(tempFile.absolutePath)
        advanceUntilIdle()
        coVerify { mockTtsRepository.speakChapterFromFile(tempFile.absolutePath, any()) }
        tempFile.delete()
    }


    @Test
    fun `pause calls repository pause`() = runTest {
        viewModel.pause()
        advanceUntilIdle()
        coVerify { mockTtsRepository.pause() }
    }

    @Test
    fun `resume calls repository resume`() = runTest {
        viewModel.resume()
        advanceUntilIdle()
        coVerify { mockTtsRepository.resume() }
    }

    @Test
    fun `stop calls repository stop`() = runTest {
        viewModel.stop()
        advanceUntilIdle()
        coVerify { mockTtsRepository.stop() }
    }

    @Test
    fun `setSpeechRate updates repository and state`() = runTest {
        val newRate = 1.5f
        every { mockTtsRepository.setSpeechRate(newRate) } just runs
        viewModel.setSpeechRate(newRate)
        advanceUntilIdle()
        assertEquals(newRate, viewModel.speechRate.first())
        verify { mockTtsRepository.setSpeechRate(newRate) }
    }

    @Test
    fun `setPitch updates repository and state`() = runTest {
        val newPitch = 0.8f
        every { mockTtsRepository.setPitch(newPitch) } just runs
        viewModel.setPitch(newPitch)
        advanceUntilIdle()
        assertEquals(newPitch, viewModel.pitch.first())
        verify { mockTtsRepository.setPitch(newPitch) }
    }

    @Test
    fun `setLanguage delegates to repository`() {
        val locale = Locale.US
        every { mockTtsRepository.setLanguage(locale) } returns true
        val result = viewModel.setLanguage(locale)
        assertTrue(result)
        verify { mockTtsRepository.setLanguage(locale) }
    }

    @Test
    fun `getAvailableLanguages delegates to repository`() {
        val expectedLocales = setOf(Locale.US, Locale.UK)
        every { mockTtsRepository.getAvailableLanguages() } returns expectedLocales
        val result = viewModel.getAvailableLanguages()
        assertEquals(expectedLocales, result)
        verify { mockTtsRepository.getAvailableLanguages() }
    }

    @Test
    fun `onCleared releases repository`() = runTest {
        viewModel.onCleared()
        verify { mockTtsRepository.release() }
    }

    @Test
    fun `state transitions update isPlaying correctly`() = runTest {
        val mockState = MutableStateFlow<TtsState>(TtsState.Idle)
        every { mockTtsRepository.ttsState } returns mockState
        val newViewModel = TtsViewModel(mockTtsRepository)
        advanceUntilIdle()
        assertFalse(newViewModel.isPlaying.first())
        mockState.value = TtsState.Playing
        advanceUntilIdle()
        assertTrue(newViewModel.isPlaying.first())
        mockState.value = TtsState.Paused
        advanceUntilIdle()
        assertFalse(newViewModel.isPlaying.first())
        mockState.value = TtsState.Completed
        advanceUntilIdle()
        assertFalse(newViewModel.isPlaying.first())
    }

    @Test
    fun `error state resets on successful transition`() = runTest {
        val mockState = MutableStateFlow<TtsState>(TtsState.Error("Initial error"))
        every { mockTtsRepository.ttsState } returns mockState
        val newViewModel = TtsViewModel(mockTtsRepository)
        advanceUntilIdle()
        assertEquals("Initial error", newViewModel.errorMessage.first())
        mockState.value = TtsState.Ready
        advanceUntilIdle()
        assertNull(newViewModel.errorMessage.first())
    }

    @Test
    fun `viewModel properties initialize with correct defaults`() = runTest {
        assertFalse(viewModel.isPlaying.first())
        assertNull(viewModel.currentSentence.first())
        assertEquals(0f, viewModel.progress.first())
        assertNull(viewModel.errorMessage.first())
        assertEquals(1.0f, viewModel.speechRate.first())
        assertEquals(1.0f, viewModel.pitch.first())
    }

    @Test
    fun `coroutines are launched in viewModelScope`() = runTest {
        val tempFile = File.createTempFile("test", ".html")
        tempFile.writeText("<p>Content</p>")
        coEvery { mockTtsRepository.speakChapterFromFile(any(), any()) } just runs
        viewModel.playChapterFromFile(tempFile.absolutePath)
        advanceUntilIdle()
        coVerify { mockTtsRepository.speakChapterFromFile(tempFile.absolutePath, any()) }
        tempFile.delete()
    }

    @Test
    fun `multiple state updates are handled`() = runTest {
        val mockState = MutableStateFlow<TtsState>(TtsState.Idle)
        val mockSentence = MutableStateFlow<String?>(null)
        val mockProgress = MutableStateFlow(0f)
        every { mockTtsRepository.ttsState } returns mockState
        every { mockTtsRepository.currentSentence } returns mockSentence
        every { mockTtsRepository.progress } returns mockProgress

        val newViewModel = TtsViewModel(mockTtsRepository)
        advanceUntilIdle()
        mockState.value = TtsState.Playing
        mockSentence.value = "Word1"
        mockProgress.value = 0.1f

        mockState.value = TtsState.Paused
        mockSentence.value = "Word2"
        mockProgress.value = 0.2f

        mockState.value = TtsState.Playing
        mockSentence.value = "Word3"
        mockProgress.value = 0.3f

        advanceUntilIdle()

        //should end in last state
        assertTrue(newViewModel.isPlaying.first())
        assertEquals("Word3", newViewModel.currentSentence.first())
        assertEquals(0.3f, newViewModel.progress.first())
    }
}