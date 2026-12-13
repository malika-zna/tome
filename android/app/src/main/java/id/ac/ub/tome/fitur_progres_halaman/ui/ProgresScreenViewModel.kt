package id.ac.ub.tome.fitur_progres_halaman.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_buka_riwayat.remote.RiwayatApiService
import id.ac.ub.tome.fitur_progres_halaman.remote.ProgresApiService
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLog
import id.ac.ub.tome.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException

class ProgresScreenViewModel : ViewModel() {
    private val riwayatApi = RetrofitClient.createService(RiwayatApiService::class.java)
    private val progresApi = RetrofitClient.createService(ProgresApiService::class.java)

    private val _book = MutableStateFlow<Book?>(null)
    val book: StateFlow<Book?> = _book.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun pauseReading(bookId: Int, onSuccess: () -> Unit = {}) {
        if (_isSaving.value) return
        _isSaving.value = true
        _error.value = null

        // Data dummy, buat use case 3 ini hapus, ganti dengan logika yang bener
        val totalPages = 100
        val pageReached = 40
        val pagesRead = 10

        val log = ReadingLog(
            bookId = bookId,
            title = book.value?.title ?: "",
            author = book.value?.author ?: "",
            totalPages = totalPages,
            pageReached = pageReached,
            pagesRead = pagesRead,
            isCompleted = pageReached >= totalPages
        )

        viewModelScope.launch {
            try {
                val response = progresApi.addLog(log)
                if (response.isSuccessful) {
                    onSuccess()
                } else {
                    _error.value = "Gagal menyimpan log: HTTP ${response.code()}"
                }
            } catch (e: IOException) {
                _error.value = "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun loadBook(bookId: Int) {
        if (bookId <= 0) return
        viewModelScope.launch {
            try {
                val response = riwayatApi.getBooks()
                if (response.isSuccessful) {
                    _book.value = response.body()?.firstOrNull { it.id == bookId }
                }
            } catch (_: IOException) {
                // Sama seperti versi awal, diabaikan jika gagal memuat buku di sini
            }
        }
    }
}