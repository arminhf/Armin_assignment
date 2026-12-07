package com.example.armin_assignment

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class OpenLibraryResponse(
    val docs: List<OpenLibraryDoc>?
)

data class OpenLibraryDoc(
    val key: String?,
    val title: String?,
    val author_name: List<String>?,
    val cover_i: Int?,
    val number_of_pages_median: Int?
) {
    val coverUrl: String?
        get() = cover_i?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" }
}

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(@Query("q") query: String): OpenLibraryResponse

    companion object {
        private const val BASE_URL = "https://openlibrary.org/"

        fun create(): OpenLibraryApi {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(OpenLibraryApi::class.java)
        }
    }
}
