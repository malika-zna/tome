package id.ac.ub.tome.fitur_buka_riwayat.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_buka_riwayat.remote.RiwayatApiService
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLog
import id.ac.ub.tome.model.ReadingLogsResponse
import id.ac.ub.tome.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.IOException


class PenandaTerakhirViewModel : ViewModel() {
    private val api = RetrofitClient.createService(RiwayatApiService::class.java)

    private val _book = MutableStateFlow<Book?>(null)
    val book: StateFlow<Book?> = _book.asStateFlow()

    private val _latestLog = MutableStateFlow<ReadingLog?>(null)
    val latestLog: StateFlow<ReadingLog?> = _latestLog.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // READ
    fun loadBookDetail(bookId: Int) {
        if(bookId <= 0) {
            _error.value="ID buku tidak valid"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = api.getBooks()
                if (!response.isSuccessful) {
                    _error.value = "Server error: HTTP ${response.code()}"
                    return@launch
                }

                val found = response.body()?.firstOrNull { it.id == bookId }
                if (found == null) {
                    _error.value = "Buku tidak ditemukan"
                    return@launch
                }

                _book.value = found
                fetchLatestLog(bookId)
            } catch (e: IOException) {
                _error.value = "Tidak dapat terhubung ke server: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    private suspend fun fetchLatestLog(bookId: Int) {
        try {
            val response = api.getLogs("all")
            if (response.isSuccessful) {
                _latestLog.value = response.body()?.logs?.firstOrNull { it.bookId == bookId }
            }
        } catch (_: IOException) {
            // Abaikan jika log gagal dimuat; data Book tetap tampil
        }
    }
}
