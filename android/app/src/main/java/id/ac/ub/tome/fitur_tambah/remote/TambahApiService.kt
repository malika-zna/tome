package id.ac.ub.tome.fitur_tambah.remote

import id.ac.ub.tome.model.Book
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface TambahApiService {
    @POST("books")
    suspend fun addBook(@Body book: Book): Response<Book>
}