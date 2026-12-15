package id.ac.ub.tome.fitur_progres_halaman.remote

import id.ac.ub.tome.fitur_progres_halaman.model.UpdateProgresRequest
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLog
import retrofit2.Response
import retrofit2.http.*

interface ProgresApiService {
    @GET("books")
    suspend fun getBooks(): Response<List<Book>>

    /**
     * [UC3] Simpan halaman terakhir secara otomatis.
     * Hanya mengubah current_page, tidak membuat reading log.
     */
    @PATCH("books/{id}/progress")
    suspend fun updateProgress(
        @Path("id") id: Int,
        @Body body: UpdateProgresRequest
    ): Response<Book>

    /** [UC3] Catat satu log ketika sesi membaca berakhir. */
    @POST("reading-logs")
    suspend fun addLog(@Body log: ReadingLog): Response<ReadingLog>
}
