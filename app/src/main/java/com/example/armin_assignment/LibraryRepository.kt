package com.example.armin_assignment

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow

class LibraryRepository private constructor(context: Context) {
    private val db = AppDatabase.getInstance(context.applicationContext)
    private val api = OpenLibraryApi.create()
    private val gson = Gson()

    val booksFlow: Flow<List<Book>> = db.booksFlow
    val sessionsFlow: Flow<List<ReadingSession>> = db.sessionsFlow

    companion object {
        @Volatile
        private var INSTANCE: LibraryRepository? = null

        fun getInstance(context: Context): LibraryRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: LibraryRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    suspend fun addBook(book: Book): Long {
        return db.insertBook(book)
    }

    suspend fun updateBook(book: Book) {
        db.updateBook(book)
    }

    suspend fun deleteBook(bookId: Long) {
        db.deleteBook(bookId)
    }

    suspend fun logSession(bookId: Long, pagesRead: Int) {
        if (pagesRead > 0) {
            db.insertSession(
                ReadingSession(
                    bookId = bookId,
                    pagesRead = pagesRead,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun searchBooks(query: String): List<OpenLibraryDoc> {
        if (query.isBlank()) return emptyList()
        return try {
            val response = api.searchBooks(query)
            val docs = response.docs ?: emptyList()
            try {
                db.cacheSearch(query, gson.toJson(docs))
            } catch (e: Exception) {
                Log.e("LibraryRepository", "Error caching search", e)
            }
            docs
        } catch (e: Exception) {
            Log.e("LibraryRepository", "Error searching Open Library", e)
            val cachedJson = db.getCachedSearch(query)
            if (cachedJson != null) {
                try {
                    val type = object : TypeToken<List<OpenLibraryDoc>>() {}.type
                    gson.fromJson<List<OpenLibraryDoc>>(cachedJson, type) ?: emptyList()
                } catch (ex: Exception) {
                    emptyList()
                }
            } else {
                emptyList()
            }
        }
    }
}
