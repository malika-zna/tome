package id.ac.ub.tome.fitur_buka_riwayat.remote

import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLogsResponse
import retrofit2.Response
import retrofit2.http.*

interface RiwayatApiService {
    @GET("books")
    suspend fun getBooks(): Response<List<Book>>
    @GET("reading-logs")
    suspend fun getLogs(@Query("period") period: String? = null): Response<ReadingLogsResponse>
}
