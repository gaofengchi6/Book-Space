# Mobile-Dev-Project


##  MY BOOKSPACE: Book Reading App


## Description 
We were tasked with creating a book reader app for android using android studio.
User would be able to download an html-formatted book by pasting the link and the app will add
the created book to the user's bookshelf, allowing them to read the book at anytime they want.

## Screen Description
The app possess currently 5 screens/activities: 
- a homescreen (home.kt) which is our homepage, displaying the books we can read
  - Displays the books in the user's bookshelf, which directs to the contents page when the title is clicked
  - Displays the download button, which directs to the download page 
- a download (DownloadScreen.kt) which allow us to paste a link to download a book
- a reading screen (ReadingScreen.kt) which allow us to read the book in immersive mode
  - An immersive screen that allows the user to horizontally scroll from one chapter to another
  - Allows for text to speach to happen on the chapter content
- a search screen (SearchScreen.kt) which allow us to look up a word and give all instance of it 
- a table of content (TableOfContent.kt) which let us select a chapter in our chosen book

In navigation folder, there are:
- a sealed class file (NavRoutes)
- a navigation file (NavigationHost.kt) that use NavRoutes to map the route of the activities
- an adaptative layout file (AdaptNav.kt) that creates a dynamic navigation bar that changes depending on screen size

The models folder contains the data class for the creation of a book (Book.kt) and a navigation button (NavBarButton)

## App Display
![img_6.png](img_6.png)
![img_7.png](img_7.png)
![img_8.png](img_8.png)
![img_9.png](img_9.png)
![img_10.png](img_10.png)
![img_11.png](img_11.png)
![img_12.png](img_12.png)

## Setup Instructions
- The application can be ran on an AVD device or on a physical Android device 

## Known Bugs
- When running on a physical Android device, the chapters may be empty at first; but after some time the content will start to display
- Horizontal Scroller does not work in two instances
  - When it's being scrolled from the last position
  - At any chapter, if you scroll back and forth you might end up having the content for the Gutenberg book

## Credits
- Using border with shape: https://developer.android.com/reference/kotlin/androidx/tv/material3/Border
- Current Date: https://www.baeldung.com/kotlin/dates
- Loop: https://www.programiz.com/kotlin-programming/for-loop
  Component Test Syntax: https://developer.android.com/develop/ui/compose/testing/apis
- Horizontal Scrolling: 
  - https://medium.com/@domen.lanisnik/exploring-the-official-pager-in-compose-8c2698c49a98
  - https://developer.android.com/develop/ui/compose/layouts/pager
- Tests: Lecture Notes
- Theming: https://developer.android.com/codelabs/basic-android-kotlin-compose-material-theming#0
- Database creation & manipulation: Week 12 Example Code 
- How to add a foreign key: https://stackoverflow.com/questions/47511750/how-to-use-foreign-key-in-room-persistence-library
- https://developer.mozilla.org/en-US/docs/Web/API/Element/scrollTo
- https://developer.android.com/reference/android/view/View.OnScrollChangeListener
- Read and update Room db: https://developer.android.com/codelabs/basic-android-kotlin-compose-update-data-room#4