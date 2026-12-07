package com.example.armin_assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LibraryRepository.getInstance(application)

    val books: StateFlow<List<Book>> = repository.booksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateShelf(book: Book, newShelf: String) {
        viewModelScope.launch {
            repository.updateBook(book.copy(shelf = newShelf))
        }
    }

    fun updateProgress(book: Book, progress: Int) {
        viewModelScope.launch {
            val validProgress = progress.coerceIn(0, book.totalPages.coerceAtLeast(1))
            val diff = validProgress - book.progressPages
            repository.updateBook(book.copy(progressPages = validProgress))
            if (diff > 0) {
                repository.logSession(book.id, diff)
            }
        }
    }

    fun updateBookDetails(book: Book, totalPages: Int, rating: Float, notes: String) {
        viewModelScope.launch {
            val validTotal = totalPages.coerceAtLeast(1)
            val validProgress = book.progressPages.coerceAtMost(validTotal)
            repository.updateBook(
                book.copy(
                    totalPages = validTotal,
                    progressPages = validProgress,
                    rating = rating,
                    notes = notes
                )
            )
        }
    }

    fun deleteBook(bookId: Long) {
        viewModelScope.launch {
            repository.deleteBook(bookId)
        }
    }
}
