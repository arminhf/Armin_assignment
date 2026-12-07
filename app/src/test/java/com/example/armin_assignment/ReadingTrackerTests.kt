package com.example.armin_assignment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ReadingTrackerTests {

    @Test
    fun testBookModelCreation() {
        // Test 1: Verify Book entity default values and properties
        val book = Book(
            title = "The Hobbit",
            author = "J.R.R. Tolkien",
            coverUrl = "https://example.com/cover.jpg",
            openLibraryKey = "OL123M",
            shelf = "WANT_TO_READ",
            progressPages = 0,
            totalPages = 310,
            rating = 0f,
            notes = ""
        )
        assertEquals("The Hobbit", book.title)
        assertEquals("J.R.R. Tolkien", book.author)
        assertEquals("WANT_TO_READ", book.shelf)
        assertEquals(310, book.totalPages)
    }

    @Test
    fun testStatsCalculationLogic() {
        // Test 2: Verify stats aggregation rules for shelves and pages
        val books = listOf(
            Book(
                id = 1,
                title = "Book 1",
                author = "Author A",
                coverUrl = null,
                openLibraryKey = null,
                shelf = "FINISHED",
                progressPages = 200,
                totalPages = 200,
                rating = 5f,
                notes = ""
            ),
            Book(
                id = 2,
                title = "Book 2",
                author = "Author B",
                coverUrl = null,
                openLibraryKey = null,
                shelf = "READING",
                progressPages = 50,
                totalPages = 300,
                rating = 0f,
                notes = ""
            ),
            Book(
                id = 3,
                title = "Book 3",
                author = "Author C",
                coverUrl = null,
                openLibraryKey = null,
                shelf = "WANT_TO_READ",
                progressPages = 0,
                totalPages = 150,
                rating = 0f,
                notes = ""
            )
        )

        val finishedCount = books.count { it.shelf == "FINISHED" }
        val readingCount = books.count { it.shelf == "READING" }
        val wantCount = books.count { it.shelf == "WANT_TO_READ" }
        val totalPagesRead = books.filter { it.shelf == "FINISHED" }.sumOf { it.totalPages }

        assertEquals(1, finishedCount)
        assertEquals(1, readingCount)
        assertEquals(1, wantCount)
        assertEquals(200, totalPagesRead)
    }

    @Test
    fun testOpenLibraryDocCoverUrl() {
        // Test 3: Verify Open Library cover URL generation from cover ID
        val doc = OpenLibraryDoc(
            key = "OL123W",
            title = "Test Book",
            author_name = listOf("Test Author"),
            cover_i = 12345,
            number_of_pages_median = 200
        )
        assertNotNull(doc.coverUrl)
        assertEquals("https://covers.openlibrary.org/b/id/12345-M.jpg", doc.coverUrl)
    }
}
