package com.example.myapplication.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.navigation.NavRoutes
import java.time.LocalDate

@Composable
fun Home(navController: NavController, viewModel: BookViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        BookReadingAppLogo(modifier = Modifier)
        DisplayBookshelf(viewModel, navController)
        NavigationButton(navController)
    }
}

/***
 * @param modifier
 * Displays the logo at the center top of the page
 */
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

/***
 * @param navController
 * Redirects to the download page when the button is clicked
 */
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

/***
 * @param viewModel
 * @param navController
 * Displays the book title, along with the cover page and the last time a book was last accessed
 */
@Composable
fun DisplayBookshelf(viewModel: BookViewModel, navController: NavController){
    Card(
        modifier = Modifier
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
        ){
            for(item in viewModel.books){
                Row(

                ) {
                    // Hard coded image
                    Image(
                        painter = painterResource(id = R.drawable.my_bookspace),
                        contentDescription = item.title,
                        modifier = Modifier
                            .border(1.dp, Color.Black)
                    )
                    Text(
                        text = item.title,
                        modifier = Modifier
                            // Goes the table of content and changes the last accessed date
                            .clickable {
                                navController.navigate(NavRoutes.TableOfContents.route)
                                // https://www.baeldung.com/kotlin/dates
                                item.lastAccessed = LocalDate.now().toString()
                            }
                    )
                    Text(
                        text = item.lastAccessed
                    )
                }
            }
        }
    }
}