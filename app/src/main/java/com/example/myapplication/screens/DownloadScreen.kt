package com.example.myapplication.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.myapplication.BookViewModel
import com.example.myapplication.R


// very basic for now
@Composable
fun DownloadScreen( bookViewModel: BookViewModel){
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .padding(dimensionResource(R.dimen.small))
            .fillMaxHeight()
    ){
        Text(
            text = stringResource(R.string.download_book),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary)
        TextField(
            value = inputText,
            onValueChange = { inputText = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.small))
        )
        Button(
            onClick = {
                try {
                    bookViewModel.downloadBook(context, inputText)
                } catch (e: Exception) {
                    // something for smooth handling
                }
            },
            modifier = Modifier
                .padding(dimensionResource(R.dimen.small))
                .fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.download_button))
        }
    }

}