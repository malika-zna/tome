package id.ac.ub.tome.fitur_progres_halaman.remote

import id.ac.ub.tome.model.ReadingLog
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ProgresApiService {
    @POST("reading-logs")
    suspend fun addLog(@Body log: ReadingLog): Response<ReadingLog>
}