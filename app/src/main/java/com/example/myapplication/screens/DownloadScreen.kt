package com.example.myapplication.screens

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

// very basic for now
/***
 * This is the screen for the download screen of our app
 * @param bookViewModel An instance of our bookviewmodel to manage the download
 * @param navController Our navigation controller to handle destinations navigation
 * @param navBar List that represent the items inside of the adapt navbar
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun DownloadScreen(
    bookViewModel: BookViewModel,
    navController: NavController,
    navBar: List<NavBarButton>
) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val windowSize = calculateWindowSizeClass(context as Activity)
    Scaffold(
        bottomBar = {
            AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
        }
    ) { innerPadding ->
        DownloadContent(
            inputText = inputText,
            onInputChange = { inputText = it },
            onDownloadClick = {
                try {
                    bookViewModel.initBookRepository(context)

                    //name of boom
                    val bookName = inputText
                        .substringAfterLast("/")
                        .substringBeforeLast(".")

                    bookViewModel.downloadBook(inputText, bookName)
                } catch (e: Exception) {
                    // something for smooth handling
                }
            },
            statusMessage = bookViewModel.statusForDownload,
            modifier = Modifier.padding(innerPadding)
        )
    }

}

@Composable
fun DownloadContent(
    inputText: String,
    onInputChange: (String) -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier,
    statusMessage: String = ""
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .padding(dimensionResource(R.dimen.small))
            .fillMaxHeight()
    ) {
        Text(
            text = stringResource(R.string.download_book),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        DownloadInputField(
            value = inputText,
            onValueChange = onInputChange
        )

        DownloadButton(onClick = onDownloadClick)

        // status message
        if (statusMessage.isNotEmpty()) {
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.small))
            )
        }
    }
}

@Composable
fun DownloadInputField(value: String, onValueChange: (String) -> Unit) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.small))
            .testTag("downloadTextField")
    )
}

@Composable
fun DownloadButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .padding(dimensionResource(R.dimen.small))
            .fillMaxWidth()
            .testTag("downloadButton")
    ) {
        Text(text = stringResource(R.string.download_button))
    }
}