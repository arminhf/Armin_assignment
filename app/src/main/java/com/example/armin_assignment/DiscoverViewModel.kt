package com.example.armin_assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DiscoverViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LibraryRepository.getInstance(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<OpenLibraryDoc>>(emptyList())
    val searchResults: StateFlow<List<OpenLibraryDoc>> = _searchResults.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun onQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun search() {
        val q = _searchQuery.value.trim()
        if (q.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val results = repository.searchBooks(q)
                _searchResults.value = results
            } catch (e: Exception) {
                _searchResults.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addBookToLibrary(doc: OpenLibraryDoc, shelf: String) {
        viewModelScope.launch {
            val title = doc.title ?: "Unknown Title"
            val author = doc.author_name?.firstOrNull() ?: "Unknown Author"
            val coverUrl = doc.coverUrl
            val key = doc.key
            val totalPages = doc.number_of_pages_median ?: 250

            val book = Book(
                title = title,
                author = author,
                coverUrl = coverUrl,
                openLibraryKey = key,
                shelf = shelf,
                progressPages = if (shelf == "FINISHED") totalPages else 0,
                totalPages = totalPages,
                rating = 0f,
                notes = ""
            )
            repository.addBook(book)
        }
    }
}
