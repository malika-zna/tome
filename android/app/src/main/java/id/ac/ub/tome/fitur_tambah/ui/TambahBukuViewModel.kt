package id.ac.ub.tome.fitur_tambah.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_tambah.model.BookFormState
import id.ac.ub.tome.fitur_tambah.remote.TambahApiService
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class TambahBukuViewModel : ViewModel() {

    private val api: TambahApiService =
        RetrofitClient.createService(TambahApiService::class.java)

    private val _formState = MutableStateFlow(BookFormState(isFavorite = false))
    val formState: StateFlow<BookFormState> = _formState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _savedBook = MutableStateFlow<Book?>(null)
    val savedBook: StateFlow<Book?> = _savedBook.asStateFlow()

    fun onTitleChange(value: String) {
        _formState.update { it.copy(title = value) }
        clearError()
    }

    fun onAuthorChange(value: String) {
        _formState.update { it.copy(author = value) }
        clearError()
    }

    fun onTotalPagesChange(value: String) {
        if (value.all { it.isDigit() }) {
            _formState.update { it.copy(totalPages = value) }
            clearError()
        }
    }

    fun onStartPageChange(value: String) {
        if (value.all { it.isDigit() }) {
            _formState.update { it.copy(startPage = value) }
            clearError()
        }
    }

    fun onFavoriteChange(isFavorite: Boolean) {
        _formState.update { it.copy(isFavorite = isFavorite) }
    }

    fun submitForm() {
        val state = _formState.value
        val trimmedTitle = state.title.trim()
        val trimmedAuthor = state.author.trim()
        val total = state.totalPages.toIntOrNull() ?: 0
        val start = state.startPage.toIntOrNull() ?: 0

        if (trimmedTitle.isEmpty()) {
            _error.value = "Judul buku tidak boleh kosong."
            return
        }
        if (trimmedAuthor.isEmpty()) {
            _error.value = "Nama penulis tidak boleh kosong."
            return
        }
        if (total <= 0) {
            _error.value = "Total halaman harus lebih dari 0."
            return
        }
        if (start < 0 || start > total) {
            _error.value = "Halaman awal harus berada di antara 0 dan $total."
            return
        }

        val book = Book(
            title = trimmedTitle,
            author = trimmedAuthor,
            totalPages = total,
            currentPage = start,
            isFavorite = state.isFavorite
        )
        addBook(book)
    }

    fun addBook(book: Book) {
        if (_isLoading.value) return

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val response = api.addBook(book)
                if (response.isSuccessful) {
                    _savedBook.value = response.body() ?: book
                } else {
                    _error.value = "Gagal menyimpan buku (kode: ${response.code()})."
                }
            } catch (_: IOException) {
                _error.value = "Tidak ada koneksi internet. Periksa jaringan kamu."
            } catch (e: HttpException) {
                _error.value = "Terjadi kesalahan server (${e.code()})."
            } catch (e: Exception) {
                _error.value = e.localizedMessage ?: "Terjadi kesalahan saat menyimpan buku."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun consumeSavedBook() {
        _savedBook.value = null
    }

    fun resetForm() {
        _formState.value = BookFormState(isFavorite = false)
        _error.value = null
        _savedBook.value = null
    }

    fun clearError() {
        _error.value = null
    }
}