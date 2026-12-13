package id.ac.ub.tome.fitur_buka_riwayat.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_buka_riwayat.remote.RiwayatApiService
import id.ac.ub.tome.model.ReadingLog
import id.ac.ub.tome.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone


class RiwayatViewModel : ViewModel() {

    private val api = RetrofitClient.createService(RiwayatApiService::class.java)

    private val _logs = MutableStateFlow<List<ReadingLog>>(emptyList())
    val logs: StateFlow<List<ReadingLog>> = _logs.asStateFlow()

    private val _booksCount = MutableStateFlow(0)
    val booksCount: StateFlow<Int> = _booksCount.asStateFlow()

    private val _totalPagesRead = MutableStateFlow(0)
    val totalPagesRead: StateFlow<Int> = _totalPagesRead.asStateFlow()

    private val _selectedFilter = MutableStateFlow("Bulan ini")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        fetchLogs()
    }

    fun selectFilter(filter: String) {
        _selectedFilter.value = filter
        val period = if (filter == "Semua") "all" else "month"
        fetchLogs(period)
    }

    // READ
    fun fetchLogs(period: String? = null) {
        val activePeriod = period ?: if (_selectedFilter.value == "Semua") "all" else "month"
        _isLoading.value = true
        _error.value = null

        viewModelScope.launch {
            try {
                val response = api.getLogs(activePeriod)
                if (response.isSuccessful) {
                    val body = response.body()
                    _logs.value = body?.logs ?: emptyList()
                    _booksCount.value = body?.summary?.booksCount ?: 0
                    _totalPagesRead.value = body?.summary?.totalPagesRead ?: 0
                    _error.value = null
                } else {
                    _error.value = "Server error: HTTP ${response.code()}"
                }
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
}

private val isoUtcTimeZone: TimeZone by lazy { TimeZone.getTimeZone("UTC") }

fun String.toFormattedTime(
    pattern: String = "HH.mm",
    locale: Locale = Locale.getDefault()
): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = isoUtcTimeZone
        }
        val date = parser.parse(this) ?: return this

        SimpleDateFormat(pattern, locale).apply {
            timeZone = TimeZone.getDefault()
        }.format(date)
    } catch (_: Exception) {
        this
    }
}

fun String.toUtcDateOrNull(): java.util.Date? {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = isoUtcTimeZone
        }
        parser.parse(this)
    } catch (_: Exception) {
        null
    }
}

fun String?.toHistorySectionHeader(): String {
    if (this.isNullOrBlank()) return "Tanggal tidak tercatat"
    val date = this.toUtcDateOrNull() ?: return this

    val localeId = Locale.Builder()
        .setLanguage("id")
        .setRegion("ID")
        .build()
    val datePart = SimpleDateFormat("d MMMM YYYY", localeId).format(date)

    val targetCal = Calendar.getInstance().apply { time = date }
    val todayCal = Calendar.getInstance()
    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

    fun isSameDay(a: Calendar, b: Calendar): Boolean =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    return when {
        isSameDay(targetCal, todayCal) -> "Hari ini, $datePart"
        isSameDay(targetCal, yesterdayCal) -> "Kemarin, $datePart"
        else -> datePart
    }
}