package id.ac.ub.tome.fitur_favorit_bulanan.model

import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLog

data class FavoritBulanan(
    val selectedMonthYear: String = "November 2026",
    val favoriteBooks: List<FavoriteBookLog> = emptyList(),
    val totalBooks: Int = 0
)

data class FavoriteBookLog(
    val book: Book,
    val latestLog: ReadingLog? = null,
    val recordedDateText: String = "Dicatat hari ini"
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val greeting: String = "Selamat malam, Nara",
    val featuredFavoriteBook: Book? = null,
    val booksCountMonth: Int = 0,
    val totalPagesReadMonth: Int = 0,
    val collectionBooks: List<Book> = emptyList(),
    val error: String? = null
)

data class KoleksiUiState(
    val isLoading: Boolean = false,
    val books: List<Book> = emptyList(),
    val error: String? = null
)

data class FavoritUiState(
    val isLoading: Boolean = false,
    val selectedMonth: String = "November 2026",
    val availableMonths: List<String> = listOf("November 2026", "Oktober 2026", "September 2026"),
    val favoriteLogs: List<FavoriteBookLog> = emptyList(),
    val totalFavoriteCount: Int = 0,
    val dateRangeText: String = "1–30 Nov 2026",
    val error: String? = null
)
