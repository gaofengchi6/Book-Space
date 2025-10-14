package com.example.myapplication.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R


@Composable
fun Home(navController: NavController, viewModel: BookViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
    ){
        BookReadingAppLogo(modifier = Modifier)
        DisplayBookshelf(viewModel)
        NavigationButton(navController)
    }
}

@Composable
fun BookReadingAppLogo(modifier: Modifier = Modifier){
    Image(
        painter = painterResource(id = R.drawable.my_bookspace),
        contentDescription = "Book Store Logo",
        modifier = modifier,
        contentScale = ContentScale.Fit,
        alpha = 10F
    )
}

@Composable
fun NavigationButton(navController: NavController){
    Column(){
        Button(
            onClick = {
                navController.navigate(NavRoutes.Download.route)
            }
        ){
            Text(text = stringResource(R.string.download_book))
        }
    }
}

@Composable
fun DisplayBookshelf(viewModel: BookViewModel){
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ){
        for(item in viewModel.books){
            Text(
                text = item.title
            )
        }
    }
}