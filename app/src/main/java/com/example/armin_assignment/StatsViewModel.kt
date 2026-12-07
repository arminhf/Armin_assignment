package com.example.armin_assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsState(
    val finishedCount: Int = 0,
    val readingCount: Int = 0,
    val wantToReadCount: Int = 0,
    val totalPagesRead: Int = 0
)

class StatsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LibraryRepository.getInstance(application)

    val stats: StateFlow<StatsState> = combine(
        repository.booksFlow,
        repository.sessionsFlow
    ) { books, sessions ->
        val finished = books.count { it.shelf == "FINISHED" }
        val reading = books.count { it.shelf == "READING" }
        val wantToRead = books.count { it.shelf == "WANT_TO_READ" }
        val pages = sessions.sumOf { it.pagesRead } + books.filter { it.shelf == "FINISHED" }.sumOf { it.totalPages }

        StatsState(
            finishedCount = finished,
            readingCount = reading,
            wantToReadCount = wantToRead,
            totalPagesRead = pages
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsState())
}
