package id.ac.ub.tome.fitur_favorit_bulanan.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_favorit_bulanan.model.HomeUiState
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
import java.util.Calendar

class HomeViewModel : ViewModel() {

    private val api = RetrofitClient.createService(FavoritApiService::class.java)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, error = null, greeting = getGreetingText()) }
            try {
                val booksResponse = api.getBooks()
                val logsResponse = api.getReadingLogs("last30days")

                val booksFromApi = if (booksResponse.isSuccessful) booksResponse.body() ?: emptyList() else emptyList()
                val books = if (booksFromApi.isEmpty()) getFallbackBooks() else booksFromApi
                val summary = if (logsResponse.isSuccessful) logsResponse.body()?.summary else null

                // Temukan buku favorit yang aktif/baru saja dibaca (atau favorit pertama)
                val featuredFav = books.firstOrNull { it.isFavorite } ?: books.firstOrNull()

                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            featuredFavoriteBook = featuredFav,
                            booksCountMonth = summary?.booksCount ?: logsResponse.body()?.logs?.distinctBy { l -> l.bookId }?.size ?: books.count { b -> b.currentPage > 0 },
                            totalPagesReadMonth = summary?.totalPagesRead ?: logsResponse.body()?.logs?.sumOf { l -> l.pagesRead } ?: books.sumOf { b -> b.currentPage },
                            collectionBooks = books
                        )
                    }
                }
            } catch (e: IOException) {
                // Fallback mock data jika server offline / belum tersambung
                val fallbackBooks = getFallbackBooks()
                val featuredFav = fallbackBooks.firstOrNull { it.isFavorite }

                withContext(Dispatchers.Main) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            featuredFavoriteBook = featuredFav,
                            booksCountMonth = 3,
                            totalPagesReadMonth = 246,
                            collectionBooks = fallbackBooks,
                            error = null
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

    fun toggleFavorite(book: Book) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val updatedBook = book.copy(isFavorite = !book.isFavorite)
                api.updateBook(book.id, updatedBook)
                loadHomeData()
            } catch (_: Exception) {
                // Update local state fallback
                _uiState.update { state ->
                    val updatedList = state.collectionBooks.map {
                        if (it.id == book.id) it.copy(isFavorite = !it.isFavorite) else it
                    }
                    state.copy(
                        collectionBooks = updatedList,
                        featuredFavoriteBook = updatedList.firstOrNull { it.isFavorite }
                    )
                }
            }
        }
    }

    private fun getGreetingText(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Selamat pagi, Nara"
            in 12..14 -> "Selamat siang, Nara"
            in 15..18 -> "Selamat sore, Nara"
            else -> "Selamat malam, Nara"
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
                title = "Jejak Langkah",
                author = "Pramoedya A. Toer",
                totalPages = 450,
                currentPage = 180,
                isFavorite = false
            )
        )
    }
}
