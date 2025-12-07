package com.example.myapplication.ui.screens

//import com.example.myapplication.models.Book
import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.data.Book
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.navigation.AdaptNavigationBar
import com.example.myapplication.ui.navigation.NavRoutes
import java.time.LocalDate
import androidx.compose.foundation.layout.Spacer

/***
 * @param navController
 * @param viewModel
 * @paran navBar
 * Displays the app logo, bookshelf and nav bar
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun Home(navController: NavController, viewModel: BookViewModel, navBar: List<NavBarButton>) {
    val context = LocalContext.current
    val windowSize = calculateWindowSizeClass(context as Activity)
    val verticalScrollState = rememberScrollState()
    Scaffold(
        bottomBar = {
            AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
        },
        modifier = Modifier.testTag("Scaffold")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(verticalScrollState)
                .testTag("HomeColumn"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookReadingAppLogo()
            DisplayBookshelf(viewModel, navController)
            NavigationButton(navController)
        }
    }
}

/***
 * @param
 * Displays the logo at the center top of the page
 */
@Composable
fun BookReadingAppLogo() {
    Image(
        painter = painterResource(id = R.drawable.book_app_logo),
        contentDescription = "Book Store Logo",
        contentScale = ContentScale.Fit,
        alpha = 10F,
        modifier = Modifier
            .testTag("LogoImage")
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
            .testTag("Button")
    ) {
        Text(
            modifier = Modifier.testTag("ButtonText"), text = stringResource(R.string.download_book))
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
            .testTag("BookshelfColumn")
    ) {
        for (item in viewModel.allBooks.collectAsState().value) {
            Surface(
                tonalElevation = dimensionResource(R.dimen.small),
                modifier = Modifier
                    .testTag("Surface")
            ) {
                Row(
                    modifier = Modifier
                        .padding(top = dimensionResource(R.dimen.medium),
                            bottom = dimensionResource(R.dimen.medium),
                            start = dimensionResource(R.dimen.medium),
                            end = dimensionResource(R.dimen.medium)
                        )
                        .background(
                            MaterialTheme.colorScheme.surfaceContainer,
                            MaterialTheme.shapes.medium
                        )
                        .border(
                            dimensionResource(R.dimen.micro),
                            MaterialTheme.colorScheme.primary,
                            shape = MaterialTheme.shapes.medium
                        )
                        .padding(dimensionResource(R.dimen.medium))
                        .testTag("BookshelfRow"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BookCover(item)
                    BookInformation(item, navController, viewModel)
                }
            }
        }
    }
}

/***
 * @param item
 * Gets the book cover [hard coded for the current moment]
 */
@Composable
fun BookCover(item: Book) {
    val coverPath = item.bookCover
    println("Cover path: ${item.bookCover}")
    AsyncImage(
        model = coverPath,
        contentDescription = item.title,
        modifier = Modifier
            .size(
                width = dimensionResource(R.dimen.image_width),
                height = dimensionResource(R.dimen.image_height)
            )
            .testTag("BookCoverImage")
    )
}

/***
 * @param item
 * @param navController
 * Displays the book title and the last time the book was last read
 * REMOVED FOR NOW: When clicking on the title, the lastAccessed variable should change and hold the value of the current date
 */
@Composable
fun BookInformation(item: Book, navController: NavController, viewModel: BookViewModel){
    Column(
        modifier = Modifier.fillMaxWidth().testTag("BookColumn")
    ) {
        Text(
            text = item.title,
            modifier = Modifier
                // Goes the table of content and changes the last accessed date
                .clickable {
                    viewModel.selectBook(item)
                    navController.navigate(NavRoutes.TableOfContents.route)
                    // https://www.baeldung.com/kotlin/dates
                    viewModel.updateLastViewedDate(item)
                }
                .testTag("BookText"),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.padding(top = dimensionResource(R.dimen.small)))
        Text(
            text = item.lastAccessed,
            style = MaterialTheme.typography.labelMedium,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("DateText")
        )
    }
}