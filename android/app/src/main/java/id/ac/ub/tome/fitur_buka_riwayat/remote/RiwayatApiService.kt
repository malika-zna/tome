package id.ac.ub.tome.fitur_buka_riwayat.remote

import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLogsResponse
import retrofit2.Response
import retrofit2.http.*

interface RiwayatApiService {
    @GET("books")
    suspend fun getBooks(): Response<List<Book>>

//    @POST("books")
//    suspend fun addBook(@Body book: Book): Response<Book>
//
//    @PUT("books/{id}")
//    suspend fun updateBook(@Path("id") id: Int, @Body book: Book): Response<Void>
//
//    @DELETE("books/{id}")
//    suspend fun deleteBook(@Path("id") id: Int): Response<Void>

    @GET("reading-logs")
    suspend fun getLogs(@Query("period") period: String? = null): Response<ReadingLogsResponse>
}
