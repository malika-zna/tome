package id.ac.ub.tome.fitur_favorit_bulanan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_favorit_bulanan.model.FavoriteBookLog
import id.ac.ub.tome.fitur_favorit_bulanan.model.FavoritUiState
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

class FavoritViewModel : ViewModel() {

    private val api = RetrofitClient.createService(FavoritApiService::class.java)

    private val _uiState = MutableStateFlow(FavoritUiState())
    val uiState: StateFlow<FavoritUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val booksResponse = api.getBooks()
                val logsResponse = api.getReadingLogs("month")

                val books = if (booksResponse.isSuccessful) booksResponse.body() ?: emptyList() else emptyList()
                val logs = if (logsResponse.isSuccessful) logsResponse.body()?.logs ?: emptyList() else emptyList()

                val favBooks = books.filter { it.isFavorite }
                val favLogs = favBooks.map { book ->
                    val log = logs.firstOrNull { it.bookId == book.id }
                    FavoriteBookLog(
                        book = book,
                        latestLog = log,
                        recordedDateText = if (log != null) "Dicatat ${log.recordedAt?.take(10) ?: "hari ini"}" else "Dicatat hari ini"
                    )
                }

                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            favoriteLogs = favLogs,
                            totalFavoriteCount = favLogs.size
                        )
                    }
                }
            } catch (e: IOException) {
                val fallbackLogs = getFallbackFavoriteLogs()
                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            favoriteLogs = fallbackLogs,
                            totalFavoriteCount = fallbackLogs.size
                        )
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _uiState.update { it.copy(isLoading = false, error = e.message) }
                }
            }
        }
    }

    fun selectMonth(month: String) {
        val rangeText = when {
            month.contains("Nov") -> "1–30 Nov 2026"
            month.contains("Okt") -> "1–31 Okt 2026"
            else -> "1–30 Sep 2026"
        }
        _uiState.update {
            it.copy(
                selectedMonth = month,
                dateRangeText = rangeText
            )
        }
    }

    fun toggleFavorite(book: Book) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedBook = book.copy(isFavorite = !book.isFavorite)

            withContext(Dispatchers.Main) {
                _uiState.update { state ->
                    val updatedLogs = if (!updatedBook.isFavorite) {
                        state.favoriteLogs.filter { it.book.id != book.id }
                    } else {
                        state.favoriteLogs.map {
                            if (it.book.id == book.id) it.copy(book = updatedBook) else it
                        }
                    }
                    state.copy(
                        favoriteLogs = updatedLogs,
                        totalFavoriteCount = updatedLogs.size
                    )
                }
            }

            try {
                api.updateBook(book.id, updatedBook)
            } catch (_: Exception) {
                // Keep local UI state
            }
        }
    }

    private fun getFallbackFavoriteLogs(): List<FavoriteBookLog> {
        val book1 = Book(
            id = 1,
            title = "Seni Melambat",
            author = "Ayu Lestari",
            totalPages = 320,
            currentPage = 128,
            isFavorite = true
        )
        val book2 = Book(
            id = 2,
            title = "Pulang ke Diri",
            author = "Rana Putri",
            totalPages = 240,
            currentPage = 60,
            isFavorite = true
        )

        return listOf(
            FavoriteBookLog(
                book = book1,
                recordedDateText = "Dicatat hari ini"
            ),
            FavoriteBookLog(
                book = book2,
                recordedDateText = "Dicatat 22 Nov 2026"
            )
        )
    }
}
