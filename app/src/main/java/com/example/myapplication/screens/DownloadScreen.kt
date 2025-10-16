package com.example.myapplication.screens

import android.app.Activity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment



// very basic for now
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun DownloadScreen( bookViewModel: BookViewModel, navController: NavController, navBar: List<NavBarButton>){
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }

    val windowSize = calculateWindowSizeClass(context as Activity)

    Scaffold(
        bottomBar = {
                AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
            }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_small))
                .fillMaxHeight()

        ) {
            Text(text = stringResource(R.string.download_book))
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.padding_small))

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
                    .padding(dimensionResource(R.dimen.padding_small))
                    .fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.download_button))
            }
        }
    }

 }