package id.ac.ub.tome.fitur_progres_halaman.remote

import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLog
import retrofit2.Response
import retrofit2.http.*

interface ProgresApiService {
    @PUT("books/{id}")
    suspend fun updateBook(
        @Path("id") id: Int,
        @Body book: Book
    ): Response<Unit>
    @POST("reading-logs")
    suspend fun addLog(@Body log: ReadingLog): Response<ReadingLog>
}