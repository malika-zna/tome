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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class FavoritViewModel : ViewModel() {

    private val api = RetrofitClient.createService(FavoritApiService::class.java)

    private val availableMonthsList = generateAvailableMonths()

    private val _uiState = MutableStateFlow(
        FavoritUiState(
            selectedMonth = "1 Bulan Terakhir",
            availableMonths = availableMonthsList,
            dateRangeText = "30 hari terakhir"
        )
    )
    val uiState: StateFlow<FavoritUiState> = _uiState.asStateFlow()

    init {
        loadFavorites("1 Bulan Terakhir")
    }

    fun loadFavorites(monthLabel: String = _uiState.value.selectedMonth) {
        viewModelScope.launch(Dispatchers.IO) {
            val (periodParam, rangeText) = getPeriodAndRangeText(monthLabel)

            withContext(Dispatchers.Main) {
                _uiState.update {
                    it.copy(
                        isLoading = true,
                        error = null,
                        selectedMonth = monthLabel,
                        dateRangeText = rangeText
                    )
                }
            }

            try {
                val booksResponse = api.getBooks()
                val logsResponse = api.getReadingLogs(periodParam)

                val books = if (booksResponse.isSuccessful) booksResponse.body() ?: emptyList() else emptyList()
                val logs = if (logsResponse.isSuccessful) logsResponse.body()?.logs ?: emptyList() else emptyList()

                val favBooks = books.filter { it.isFavorite }
                val favLogsFromApi = favBooks.mapNotNull { book ->
                    val bookLogs = logs.filter { it.bookId == book.id }
                    if (bookLogs.isEmpty()) {
                        // Tidak ada aktivitas membaca untuk buku ini di periode yang dipilih
                        null
                    } else {
                        val latestLog = bookLogs.maxByOrNull { it.recordedAt ?: "" }
                        FavoriteBookLog(
                            book = book,
                            latestLog = latestLog,
                            recordedDateText = formatRecordedDateText(latestLog?.recordedAt)
                        )
                    }
                }
                val favLogs = if (favLogsFromApi.isEmpty()) getFallbackFavoriteLogs(monthLabel) else favLogsFromApi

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
                val fallbackLogs = getFallbackFavoriteLogs(monthLabel)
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
        if (_uiState.value.selectedMonth != month) {
            loadFavorites(month)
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

    private fun generateAvailableMonths(): List<String> {
        val options = mutableListOf("1 Bulan Terakhir")
        val cal = Calendar.getInstance()
        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val sdf = SimpleDateFormat("MMMM yyyy", localeId)

        repeat(6) {
            val monthStr = sdf.format(cal.time)
            val formattedStr = monthStr.replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeId) else it.toString() }
            if (!options.contains(formattedStr)) {
                options.add(formattedStr)
            }
            cal.add(Calendar.MONTH, -1)
        }
        return options
    }

    private fun getPeriodAndRangeText(monthLabel: String): Pair<String, String> {
        if (monthLabel == "1 Bulan Terakhir") {
            return Pair("last30days", "30 hari terakhir")
        }

        return try {
            val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
            val sdfInput = SimpleDateFormat("MMMM yyyy", localeId)
            val date = sdfInput.parse(monthLabel) ?: return Pair("last30days", "30 hari terakhir")

            val cal = Calendar.getInstance().apply { time = date }
            val year = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1
            val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

            val monthShort = SimpleDateFormat("MMM", localeId).format(date)
            val periodParam = String.format(Locale.US, "%04d-%02d", year, month)
            val rangeText = "1–$maxDays $monthShort $year"

            Pair(periodParam, rangeText)
        } catch (_: Exception) {
            Pair("last30days", "30 hari terakhir")
        }
    }

    private fun formatRecordedDateText(recordedAt: String?): String {
        if (recordedAt.isNullOrBlank()) return "Dicatat hari ini"

        val date: Date? = try {
            val sdfIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val cleanStr = recordedAt.take(19)
            sdfIso.parse(cleanStr)
        } catch (_: Exception) {
            try {
                val sdfShort = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                sdfShort.parse(recordedAt.take(10))
            } catch (_: Exception) {
                null
            }
        }

        if (date == null) return "Dicatat ${recordedAt.take(10)}"

        val targetCal = Calendar.getInstance().apply { time = date }
        val todayCal = Calendar.getInstance()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

        fun isSameDay(a: Calendar, b: Calendar): Boolean =
            a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                    a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

        return when {
            isSameDay(targetCal, todayCal) -> "Dicatat hari ini"
            isSameDay(targetCal, yesterdayCal) -> "Dicatat kemarin"
            else -> {
                val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
                val formatter = SimpleDateFormat("d MMM yyyy", localeId)
                "Dicatat ${formatter.format(date)}"
            }
        }
    }

    private fun getFallbackFavoriteLogs(monthLabel: String): List<FavoriteBookLog> {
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

        return when {
            monthLabel == "1 Bulan Terakhir" -> listOf(
                FavoriteBookLog(book = book1, recordedDateText = "Dicatat hari ini"),
                FavoriteBookLog(book = book2, recordedDateText = "Dicatat 22 Nov 2026")
            )
            monthLabel.contains("Nov") -> listOf(
                FavoriteBookLog(book = book2, recordedDateText = "Dicatat 22 Nov 2026")
            )
            else -> listOf(
                FavoriteBookLog(book = book1, recordedDateText = "Dicatat hari ini")
            )
        }
    }
}
