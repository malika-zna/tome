package id.ac.ub.tome.fitur_favorit_bulanan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_favorit_bulanan.model.KoleksiUiState
import id.ac.ub.tome.fitur_favorit_bulanan.remote.FavoritApiService
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

class KoleksiViewModel : ViewModel() {

    private val api = RetrofitClient.createService(FavoritApiService::class.java)

    private val _uiState = MutableStateFlow(KoleksiUiState())
    val uiState: StateFlow<KoleksiUiState> = _uiState.asStateFlow()

    init {
        loadCollection()
    }

    fun loadCollection() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val response = api.getBooks()
                if (response.isSuccessful) {
                    val apiBooks = response.body() ?: emptyList()
                    val books = if (apiBooks.isEmpty()) getFallbackBooks() else apiBooks
                    withContext(Dispatchers.Main) {
                        _uiState.update { it.copy(isLoading = false, books = books) }
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _uiState.update { it.copy(isLoading = false, books = getFallbackBooks()) }
                    }
                }
            } catch (e: IOException) {
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(isLoading = false, books = getFallbackBooks()) }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    fun toggleFavorite(book: Book) {
        viewModelScope.launch(Dispatchers.IO) {
            // Optimistic UI update
            val updatedBook = book.copy(isFavorite = !book.isFavorite)
            withContext(Dispatchers.Main) {
                _uiState.update { state ->
                    state.copy(
                        books = state.books.map { if (it.id == book.id) updatedBook else it }
                    )
                }
            }
            try {
                api.updateBook(book.id, updatedBook)
            } catch (_: Exception) {
                // Ignore error as state is updated locally
            }
        }
    }

    private fun getFallbackBooks(): List<Book> {
        return listOf(
            Book(
                id = 1,
                title = "Seni Melambat",
                author = "Ayu Lestari",
                totalPages = 320,
                currentPage = 128,
                isFavorite = true
            ),
            Book(
                id = 2,
                title = "Pulang ke Diri",
                author = "Rana Putri",
                totalPages = 240,
                currentPage = 240,
                isFavorite = true
            ),
            Book(
                id = 3,
                title = "Pulang ke Diri",
                author = "Ayu Lestari",
                totalPages = 240,
                currentPage = 0,
                isFavorite = true
            ),
            Book(
                id = 4,
                title = "Filosofi Teras",
                author = "Henry Manampiring",
                totalPages = 346,
                currentPage = 120,
                isFavorite = false
            ),
            Book(
                id = 5,
                title = "Atomic Habits",
                author = "James Clear",
                totalPages = 320,
                currentPage = 320,
                isFavorite = true
            ),
            Book(
                id = 6,
                title = "Sebuah Seni untuk Bersikap Bodo Amat",
                author = "Mark Manson",
                totalPages = 256,
                currentPage = 98,
                isFavorite = false
            ),
            Book(
                id = 7,
                title = "Bumi",
                author = "Tere Liye",
                totalPages = 440,
                currentPage = 440,
                isFavorite = false
            ),
            Book(
                id = 8,
                title = "Laskar Pelangi",
                author = "Andrea Hirata",
                totalPages = 529,
                currentPage = 300,
                isFavorite = true
            )
        )
    }
}
