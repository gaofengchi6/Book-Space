package com.example.myapplication.tts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myapplication.BookViewModel
import com.example.myapplication.R

@Composable
fun TtsControls(
    bookViewModel: BookViewModel,
    ttsViewModel: TtsViewModel,
    modifier: Modifier = Modifier
) {
    val isPlaying by ttsViewModel.isPlaying.collectAsState()
    val currentSentence by ttsViewModel.currentSentence.collectAsState()
    val progress by ttsViewModel.progress.collectAsState()
    val speechRate by ttsViewModel.speechRate.collectAsState()
    val pitch by ttsViewModel.pitch.collectAsState()
    val isPaused by ttsViewModel.isPaused.collectAsState()

    var showSettings by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.small))
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.small))
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = stringResource(R.string.content_description_tts))
                    Text(
                        text = stringResource(R.string.label_text_to_speech),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                IconButton(onClick = { showSettings = !showSettings }) {
                    Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.content_description_tts_settings))
                }
            }

            // Settings panel
            if (showSettings) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.label_speech_rate, speechRate))
                    Slider(
                        value = speechRate,
                        onValueChange = { ttsViewModel.setSpeechRate(it) },
                        valueRange = 0.5f..2.0f,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(stringResource(R.string.label_pitch, pitch))
                    Slider(
                        value = pitch,
                        onValueChange = { ttsViewModel.setPitch(it) },
                        valueRange = 0.5f..2.0f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Current sentence
            currentSentence?.let { sentence ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp, max = 200.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.small))
                    ) {
                        item {
                            Text(
                                text = sentence,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Progress bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )

            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                if (isPlaying) {
                    IconButton(
                        onClick = { ttsViewModel.pause() },
                        modifier = Modifier.padding(dimensionResource(R.dimen.small))
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = stringResource(R.string.content_description_pause), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = { ttsViewModel.stop() },
                        modifier = Modifier.padding(dimensionResource(R.dimen.small))
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = stringResource(R.string.content_description_stop), tint = MaterialTheme.colorScheme.error)
                    }
                } else if (isPaused){
                    IconButton(
                        onClick = { ttsViewModel.resume() },
                        modifier = Modifier.padding(dimensionResource(R.dimen.small))
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = stringResource(R.string.resume), tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = { ttsViewModel.stop() },
                        modifier = Modifier.padding(dimensionResource(R.dimen.small))
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = stringResource(R.string.content_description_stop), tint = MaterialTheme.colorScheme.error)
                    }
                } else {
                    IconButton(
                        onClick = {
                            val filePath = bookViewModel.getCurrentChapterFilePath()
                            if (filePath != null) {
                                ttsViewModel.playChapterFromFile(filePath)
                            }
                        },
                        modifier = Modifier.padding(dimensionResource(R.dimen.small))
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = stringResource(R.string.content_description_play), tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}