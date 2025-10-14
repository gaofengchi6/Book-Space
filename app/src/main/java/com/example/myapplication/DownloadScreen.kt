package com.example.myapplication

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.TextFieldValue

// very basic for now
@Composable
fun DownloadScreen( bookViewModel: BookViewModel){
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }

    Column{
        Text(text = stringResource(R.string.download_book))
        TextField(
            value = inputText,
            onValueChange = { inputText = it },
        )
        Button(
            onClick = {
                try {
                    bookViewModel.downloadBook(context, inputText)
                } catch (e: Exception) {
                    // something for smooth handling
                }
            }
        ) {
            Text(text = stringResource(R.string.download_button))
        }
    }

}