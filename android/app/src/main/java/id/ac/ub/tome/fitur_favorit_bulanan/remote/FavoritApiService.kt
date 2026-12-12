package id.ac.ub.tome.fitur_favorit_bulanan.remote

import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLogsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface FavoritApiService {

    @GET("books")
    suspend fun getBooks(): Response<List<Book>>

    @PUT("books/{id}")
    suspend fun updateBook(
        @Path("id") id: Int,
        @Body book: Book
    ): Response<Void>

    @GET("reading-logs")
    suspend fun getReadingLogs(
        @Query("period") period: String = "month"
    ): Response<ReadingLogsResponse>
}