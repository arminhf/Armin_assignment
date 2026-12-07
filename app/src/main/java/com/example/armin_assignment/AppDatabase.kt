package com.example.armin_assignment

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class Book(
    val id: Long = 0,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val openLibraryKey: String?,
    val shelf: String, // "WANT_TO_READ", "READING", "FINISHED"
    val progressPages: Int,
    val totalPages: Int,
    val rating: Float,
    val notes: String
)

data class ReadingSession(
    val id: Long = 0,
    val bookId: Long,
    val pagesRead: Int,
    val date: Long
)

class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "reading_tracker.db", null, 1) {

    private val _booksFlow = MutableStateFlow<List<Book>>(emptyList())
    val booksFlow: Flow<List<Book>> = _booksFlow.asStateFlow()

    private val _sessionsFlow = MutableStateFlow<List<ReadingSession>>(emptyList())
    val sessionsFlow: Flow<List<ReadingSession>> = _sessionsFlow.asStateFlow()

    init {
        refreshFlows()
    }

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE books (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                author TEXT NOT NULL,
                coverUrl TEXT,
                openLibraryKey TEXT,
                shelf TEXT NOT NULL,
                progressPages INTEGER NOT NULL,
                totalPages INTEGER NOT NULL,
                rating REAL NOT NULL,
                notes TEXT NOT NULL
            )
        """
        )
        db.execSQL(
            """
            CREATE TABLE reading_sessions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                bookId INTEGER NOT NULL,
                pagesRead INTEGER NOT NULL,
                date INTEGER NOT NULL
            )
        """
        )
        db.execSQL(
            """
            CREATE TABLE cached_searches (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                query TEXT NOT NULL,
                jsonResponse TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
        """
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS books")
        db.execSQL("DROP TABLE IF EXISTS reading_sessions")
        db.execSQL("DROP TABLE IF EXISTS cached_searches")
        onCreate(db)
    }

    fun refreshFlows() {
        _booksFlow.value = getAllBooks()
        _sessionsFlow.value = getAllSessions()
    }

    private fun getAllBooks(): List<Book> {
        val list = mutableListOf<Book>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM books", null)
        while (cursor.moveToNext()) {
            list.add(
                Book(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    author = cursor.getString(cursor.getColumnIndexOrThrow("author")),
                    coverUrl = cursor.getString(cursor.getColumnIndexOrThrow("coverUrl")),
                    openLibraryKey = cursor.getString(cursor.getColumnIndexOrThrow("openLibraryKey")),
                    shelf = cursor.getString(cursor.getColumnIndexOrThrow("shelf")),
                    progressPages = cursor.getInt(cursor.getColumnIndexOrThrow("progressPages")),
                    totalPages = cursor.getInt(cursor.getColumnIndexOrThrow("totalPages")),
                    rating = cursor.getFloat(cursor.getColumnIndexOrThrow("rating")),
                    notes = cursor.getString(cursor.getColumnIndexOrThrow("notes"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun insertBook(book: Book): Long {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("title", book.title)
            put("author", book.author)
            put("coverUrl", book.coverUrl)
            put("openLibraryKey", book.openLibraryKey)
            put("shelf", book.shelf)
            put("progressPages", book.progressPages)
            put("totalPages", book.totalPages)
            put("rating", book.rating)
            put("notes", book.notes)
        }
        val id = db.insert("books", null, cv)
        refreshFlows()
        return id
    }

    fun updateBook(book: Book) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("title", book.title)
            put("author", book.author)
            put("coverUrl", book.coverUrl)
            put("openLibraryKey", book.openLibraryKey)
            put("shelf", book.shelf)
            put("progressPages", book.progressPages)
            put("totalPages", book.totalPages)
            put("rating", book.rating)
            put("notes", book.notes)
        }
        db.update("books", cv, "id = ?", arrayOf(book.id.toString()))
        refreshFlows()
    }

    fun deleteBook(bookId: Long) {
        val db = writableDatabase
        db.delete("books", "id = ?", arrayOf(bookId.toString()))
        refreshFlows()
    }

    fun insertSession(session: ReadingSession) {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("bookId", session.bookId)
            put("pagesRead", session.pagesRead)
            put("date", session.date)
        }
        db.insert("reading_sessions", null, cv)
        refreshFlows()
    }

    private fun getAllSessions(): List<ReadingSession> {
        val list = mutableListOf<ReadingSession>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM reading_sessions", null)
        while (cursor.moveToNext()) {
            list.add(
                ReadingSession(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    bookId = cursor.getLong(cursor.getColumnIndexOrThrow("bookId")),
                    pagesRead = cursor.getInt(cursor.getColumnIndexOrThrow("pagesRead")),
                    date = cursor.getLong(cursor.getColumnIndexOrThrow("date"))
                )
            )
        }
        cursor.close()
        return list
    }

    fun cacheSearch(query: String, json: String) {
        val db = writableDatabase
        db.delete("cached_searches", "query = ?", arrayOf(query))
        val cv = ContentValues().apply {
            put("query", query)
            put("jsonResponse", json)
            put("timestamp", System.currentTimeMillis())
        }
        db.insert("cached_searches", null, cv)
    }

    fun getCachedSearch(query: String): String? {
        val db = readableDatabase
        val cursor =
            db.rawQuery("SELECT jsonResponse FROM cached_searches WHERE query = ?", arrayOf(query))
        var json: String? = null
        if (cursor.moveToFirst()) {
            json = cursor.getString(0)
        }
        cursor.close()
        return json
    }
}
