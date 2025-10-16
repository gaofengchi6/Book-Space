# Mobile-Dev-Project


##  Booking Reading App for Android


## Description 
We were tasked with creating a book reader app for android using android studio.
User would be able to download an html-formatted book by pasting the link and the app will add
the created book to the user's bookshelf, allowing them to read the book at anytime they want.


## Installation

## Usage
The app possess currently 5 screens/activities: 
- a homescreen (home.kt) which is our homepage, displaying the books we can read
- a download (DownloadScreen.kt) which allow us to paste a link to download a book
- a reading screen (ReadingScreen.kt) which allow us to read the book in immersive mode
- a search screen (SearchScreen.kt) which allow us to look up a word and give all instance of it 
- a table of content (TableOfContent.kt) which let us select a chapter in our chosen book

In navigation folder, there are:
- a sealed class file (NavRoutes)
- a navigation file (NavigationHost.kt) that use NavRoutes to map the route of the activities
- an adaptative layout file (AdaptNav.kt) that creates a dynamic navigation bar that changes depending on screen size

The models folder contains the data class for the creation of a book (Book.kt) and a navigation button (NavBarButton)

Currently, we have a viewmodel called BookViewModel which will handle books in the future.

While not fully utilized yet, we also have a working MainActivity.

## Contributing

## Authors and acknowledgment

## License

