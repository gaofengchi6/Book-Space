package com.example.myapplication

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Chapter
import com.example.myapplication.models.SearchData
import com.example.myapplication.utility.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchRepository: SearchRepository
): ViewModel()  {
    val searchResults = MutableStateFlow<List<SearchData>>(emptyList())
    val selectedResult = MutableStateFlow<SearchData?>(null)

    // search in our chapters all instance of the query word
    fun search(query: String, chapters: List<Chapter>) {
        if (query.isBlank()) {
            searchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            searchResults.value = searchRepository.searchQuery(chapters, query)
        }
    }


    // to select the result we want to jump to
    fun selectResult(result: SearchData) {
        selectedResult.value = result

    }


}