package com.example.myapplication.ui.screens

import android.app.Activity
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.BookViewModel
import com.example.myapplication.R
import com.example.myapplication.models.NavBarButton
import com.example.myapplication.ui.navigation.AdaptNavigationBar
import com.example.myapplication.tts.TtsControls
import com.example.myapplication.tts.TtsViewModel
import com.example.myapplication.utility.ImmersiveController
import com.example.myapplication.utility.rememberImmersiveController

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun ReadingScreen(
    navController: NavController, viewModel: BookViewModel = hiltViewModel(), ttsViewModel: TtsViewModel = hiltViewModel(), navBar: List<NavBarButton>
) {
    val immersiveController = rememberImmersiveController()
    LaunchedEffect(Unit) {
        immersiveController.enterImmersive()
    }
    DisposableEffect(Unit) {
        onDispose {
            ttsViewModel.stop()
            immersiveController.exitImmersive()
        }
    }

    val context = LocalContext.current
    val windowSize = calculateWindowSizeClass(context as Activity)


    Scaffold(
        modifier = Modifier.testTag("Scaffold"), bottomBar = {

            if (!immersiveController.isImmersiveState) {

                Column {
                    AdaptNavigationBar(navController, navBar, windowSize.widthSizeClass)
                    TtsControls(
                        bookViewModel = viewModel,
                        ttsViewModel = ttsViewModel,
                        modifier = Modifier.fillMaxWidth()
                    )

                }
            }
        }) { padding ->
        HorizontalScroll(viewModel, immersiveController, padding)
    }
}

/***
 * @param viewModel
 * @param immersiveController
 * @param padding
 * Enables horizontal scroll which allows the user to scroll to another chapter by scrolling horizontally
 * https://medium.com/@domen.lanisnik/exploring-the-official-pager-in-compose-8c2698c49a98
 * https://developer.android.com/develop/ui/compose/layouts/pager
 */
@Composable
fun HorizontalScroll(
    viewModel: BookViewModel,
    immersiveController: ImmersiveController,
    padding: PaddingValues,
) {
    // Gets the list of chapters
    val chapterList = viewModel.allChaptersForBook.collectAsState()
    val currentChapter = viewModel.currentChapter
    val initialPage = remember(chapterList.value, currentChapter) {
        chapterList.value.indexOfFirst { it.chapterId == currentChapter?.chapterId }.coerceAtLeast(0)
    }

    val scrollPosition = viewModel.scrollPosition.collectAsState()
    val searchQuery = viewModel.searchQueryToHighlight.collectAsState()

    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { chapterList.value.size }
    )
    // Update current chapter when user swipes
    LaunchedEffect(pagerState.currentPage) {
        val chapter = chapterList.value.getOrNull(pagerState.currentPage)
        chapter?.let {
            viewModel.selectChapter(it)
            println("DEBUG: Switched to chapter: ${it.chapterName} at index ${pagerState.currentPage}")
        }
    }
    // If currentChapter changes externally, scroll to it
    LaunchedEffect(currentChapter) {
        val newIndex = chapterList.value.indexOfFirst { it.chapterId == currentChapter?.chapterId }
        if (newIndex >= 0 && newIndex != pagerState.currentPage) {
            pagerState.scrollToPage(0)
        }
    }

    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .padding(padding)
            .testTag("HorizontalPager")
    ) { page ->
        val chapter = chapterList.value[page]
        // https://medium.com/@shaurabhkumar2121/forcing-recomposition-in-jetpack-compose-using-key-the-right-way-39680a5b5a17
        key(chapter.chapterId) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { immersiveController.toggleImmersive() }
                    .padding(dimensionResource(R.dimen.medium))
                    .testTag("Column")
            ) {
                val filePath = chapter.chapterContent
                val savedScroll = viewModel.getLastUserPosition(chapter.chapterId)
                AndroidView(factory = { context ->
                    WebView(context).apply {
                        webViewClient = object: WebViewClient(){
                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)

                                // check if correct chapter
                                if (scrollPosition.value?.first == chapter.chapterId) {

                                    // If valid query, use javascript
                                    if (searchQuery.value != null) {
                                        val query = searchQuery.value!!.replace("'", "\\'")
                                        val occurrenceNumber = scrollPosition.value?.second ?: 0

                                        val js = """
                                        (function() {
                                            var searchText = '$query';
                                            var targetOccurrence = $occurrenceNumber;
                                            
                                            
                                            var walker = document.createTreeWalker(document.body, NodeFilter.SHOW_TEXT, null, false);
                                            var node;
                                            var occurrenceCount = 0;
                                            var found = false;
                                            
                                           
                                            while (node = walker.nextNode()) {
                                                var nodeText = node.textContent;
                                                var searchIndex = 0;
                                                
                                                
                                                while (searchIndex < nodeText.length) {
                                                    var matchIndex = nodeText.toLowerCase().indexOf(searchText.toLowerCase(), searchIndex);
                                                    if (matchIndex === -1) break;
                                                    
                                                    
                                                    if (occurrenceCount === targetOccurrence) {
                                                        var range = document.createRange();
                                                        range.setStart(node, matchIndex);
                                                        range.setEnd(node, Math.min(matchIndex + searchText.length, nodeText.length));        
                                                        
                                                        var span = document.createElement('span');
                                                        span.style.backgroundColor = 'yellow';
                                                        var fragment = range.extractContents();
                                                        span.appendChild(fragment);
                                                        range.insertNode(span);
                                                        
                                                       
                                                        var rect = span.getBoundingClientRect();
                                                        var scrollY = window.scrollY + rect.top - (window.innerHeight / 3);
                                                        window.scrollTo(0, Math.max(0, scrollY));
                                                        
                                                        setTimeout(function() {
                                                            var parent = span.parentNode;
                                                            while (span.firstChild) {
                                                                parent.insertBefore(span.firstChild, span);
                                                            }
                                                            parent.removeChild(span);
                                                        }, 3000);
                                                        
                                                        found = true;
                                                        break;
                                                    }
                                                   
                                                    occurrenceCount++;
                                                    searchIndex = matchIndex + 1;
                                                }
                                                if (found) {
                                                    break;
                                                }
                                            }
                                            return found;
                                        })();
                                    """.trimIndent()

                                        view?.evaluateJavascript(js, null)
                                    } else {
                                        // No search query, just scroll to position
                                        val scrollY = scrollPosition.value?.second ?: 0
                                        view?.scrollTo(0, scrollY)
                                    }

                                    // Clear values after using them
                                    viewModel.searchQueryToHighlight.value = null
                                    viewModel.scrollPosition.value = null
                                } else {
                                    // Normal scroll to saved position (not from search)
                                    view?.scrollTo(0, savedScroll)
                                }
                            }
                        }
                        settings.allowFileAccess = true
                        settings.domStorageEnabled = true
                        settings.javaScriptEnabled = true
                        loadUrl("file://$filePath")

                        // Automatically scrolls to where the user left of
                        //scrollTo(0, savedScroll)
                        setOnScrollChangeListener(){
                                _, _, scrollY, _, _ -> viewModel.scrollY.value = scrollY
                        }

                    }
                })
            }
        }

    }
}