package com.example.myapplication.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.navigation.AdaptNavigationBar
import com.example.myapplication.navigation.NavRoutes
import java.time.LocalDate
import androidx.compose.material3.Surface
import androidx.compose.ui.text.style.TextOverflow
import com.example.myapplication.models.Book

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun Home(navController: NavController, viewModel: BookViewModel, navBar: List<NavBarButton>) {
    val context = LocalContext.current
    val windowSize = calculateWindowSizeClass(context as Activity)
    val verticalScrollState = rememberScrollState()
    Scaffold(
        bottomBar = {
            AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(verticalScrollState),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookReadingAppLogo()
            DisplayBookshelf(viewModel, navController)
            NavigationButton(navController)
        }
    }
}

/***
 * @param modifier
 * Displays the logo at the center top of the page
 */
@Composable
fun BookReadingAppLogo() {

    Image(
        painter = painterResource(id = R.drawable.book_app_logo),
        contentDescription = "Book Store Logo",
        contentScale = ContentScale.Fit,
        alpha = 10F
    )

}

/***
 * @param navController
 * Redirects to the download page when the button is clicked
 */
@Composable
fun NavigationButton(navController: NavController) {
    Button(
        onClick = {
            navController.navigate(NavRoutes.Download.route)
        },
        modifier = Modifier
            .padding(dimensionResource(R.dimen.small))
            .fillMaxWidth()
    ) {
        Text(text = stringResource(R.string.download_book))
    }
}

/***
 * @param viewModel
 * @param navController
 * Displays the book title, along with the cover page and the last time a book was last accessed
 */
@Composable
fun DisplayBookshelf(viewModel: BookViewModel, navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.small))
            .border(
                dimensionResource(R.dimen.small),
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(dimensionResource(R.dimen.small))
            )
    ) {
        for (item in viewModel.books) {
            Surface(
                tonalElevation = dimensionResource(R.dimen.small)
            ) {
                Row(
                    modifier = Modifier
                        .padding(
                            top = dimensionResource(R.dimen.medium),
                            bottom = dimensionResource(R.dimen.small),
                            start = dimensionResource(R.dimen.medium),
                            end = dimensionResource(R.dimen.medium)
                        )
                        .background(
                            MaterialTheme.colorScheme.surfaceContainer,
                            MaterialTheme.shapes.medium
                        )
                        // https://developer.android.com/reference/kotlin/androidx/tv/material3/Border
                        .border(
                            dimensionResource(R.dimen.micro),
                            MaterialTheme.colorScheme.primary,
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(dimensionResource(R.dimen.medium)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BookCover(item)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = item.title,
                            modifier = Modifier
                                // Goes the table of content and changes the last accessed date
                                .clickable {
                                    navController.navigate(NavRoutes.TableOfContents.route)
                                    // https://www.baeldung.com/kotlin/dates
                                    item.lastAccessed = LocalDate.now().toString()
                                },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.lastAccessed,
                            style = MaterialTheme.typography.labelMedium,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                // https://www.geeksforgeeks.org/kotlin/spacer-in-android-jetpack-compose/
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.small)))
            }

        }
    }
}

@Composable
fun BookCover(item: Book) {
    Image(
        painter = painterResource(id = R.drawable.ic_launcher_foreground),
        contentDescription = item.title,
        modifier = Modifier
            .border(1.dp, Color.Black)
            .size(
                width = dimensionResource(R.dimen.image_width),
                height = dimensionResource(R.dimen.image_height)
            )
            .background(Color.LightGray)
    )
}