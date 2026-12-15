package id.ac.ub.tome.fitur_progres_halaman.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.tome.fitur_progres_halaman.local.PenyimpananHalamanLokal
import id.ac.ub.tome.fitur_progres_halaman.model.ProgresHalaman
import id.ac.ub.tome.fitur_progres_halaman.model.StatusSimpan
import id.ac.ub.tome.fitur_progres_halaman.model.UpdateProgresRequest
import id.ac.ub.tome.fitur_progres_halaman.remote.ProgresApiService
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.model.ReadingLog
import id.ac.ub.tome.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.CancellationException
import kotlin.math.roundToInt

/**
 * [UC3] Mencatat halaman terakhir secara otomatis & melanjutkan membaca
 * dari halaman terakhir yang tercatat.
 *
 * Alur:
 * 1. loadBook()      -> sesi dimulai dari current_page tersimpan (atau halaman 1 jika belum pernah dibaca).
 * 2. ubahHalaman()   -> halaman disimpan otomatis ke server (PATCH /books/{id}/progress)
 *                       800 ms setelah pengguna berhenti menggeser.
 * 3. Gagal / offline -> halaman ditahan di HP dan dicoba ulang tiap 5 detik.
 * 4. selesaiSesi()   -> satu reading log dicatat untuk seluruh sesi (POST /reading-logs).
 */
class ProgresScreenViewModel(application: Application) : AndroidViewModel(application) {

    private val progresApi = RetrofitClient.createService(ProgresApiService::class.java)
    private val lokal = PenyimpananHalamanLokal(application)

    private val _book = MutableStateFlow<Book?>(null)
    val book: StateFlow<Book?> = _book.asStateFlow()

    private val _progres = MutableStateFlow(ProgresHalaman())
    val progres: StateFlow<ProgresHalaman> = _progres.asStateFlow()

    /** true ketika sesi sedang ditutup (menyimpan halaman terakhir + mencatat log). */
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var bookId: Int = 0
    private var saveJob: Job? = null
    private var retryJob: Job? = null
    private var sessionFinished = false

    // ---------------------------------------------------------------------
    // 1. Mulai sesi dari halaman terakhir yang tercatat
    // ---------------------------------------------------------------------
    fun loadBook(bookId: Int) {
        if (bookId <= 0) {
            _error.value = "ID buku tidak valid"
            return
        }
        if (this.bookId == bookId && _progres.value.isLoaded) return
        this.bookId = bookId
        _error.value = null

        viewModelScope.launch {
            try {
                val response = progresApi.getBooks()
                if (!response.isSuccessful) {
                    _error.value = "Gagal memuat buku: HTTP ${response.code()}"
                    return@launch
                }
                val found = response.body()?.firstOrNull { it.id == bookId }
                if (found == null) {
                    _error.value = "Buku tidak ditemukan"
                    return@launch
                }
                _book.value = found
                mulaiSesi(found)
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                _error.value = "Tidak dapat terhubung ke server: ${e.message}"
            }
        }
    }

    private fun mulaiSesi(book: Book) {
        val total = book.totalPages.coerceAtLeast(0)
        val savedPage = book.currentPage.coerceIn(0, total)
        val pending = lokal.ambilTertunda(book.id)?.coerceIn(0, total)

        // Halaman yang belum sempat tersimpan (offline) lebih baru dari data server.
        val lastPage = pending ?: savedPage
        // Kondisi A: belum ada penanda -> mulai dari halaman 1.
        val startAt = if (lastPage == 0 && total > 0) 1 else lastPage

        _progres.value = ProgresHalaman(
            isLoaded = true,
            currentPage = startAt,
            totalPages = total,
            startPage = savedPage,
            savedPage = savedPage,
            statusSimpan = StatusSimpan.BELUM_ADA,
            isFirstSession = savedPage == 0 && pending == null
        )

        // Kirim halaman tertunda dari sesi sebelumnya.
        if (pending != null) {
            if (pending != savedPage) jadwalkanSimpan(delayMs = 0) else lokal.hapusTertunda(book.id)
        }
    }

    // ---------------------------------------------------------------------
    // 2. Catat halaman secara otomatis setiap kali berubah
    // ---------------------------------------------------------------------
    fun ubahHalaman(page: Int) {
        val p = _progres.value
        if (!p.isLoaded || p.totalPages <= 0 || sessionFinished) return
        val newPage = page.coerceIn(1, p.totalPages)
        if (newPage == p.currentPage) return

        _progres.value = p.copy(currentPage = newPage, statusSimpan = StatusSimpan.MENYIMPAN)
        lokal.simpanTertunda(bookId, newPage)
        jadwalkanSimpan()
    }

    fun halamanSebelumnya() = ubahHalaman(_progres.value.currentPage - 1)

    fun halamanBerikutnya() = ubahHalaman(_progres.value.currentPage + 1)

    /** Dipanggil slider; fraction 0f..1f dari lebar track. */
    fun geserKe(fraction: Float) {
        val total = _progres.value.totalPages
        if (total <= 0) return
        ubahHalaman((fraction.coerceIn(0f, 1f) * total).roundToInt().coerceAtLeast(1))
    }

    /** Tombol "Coba simpan sekarang" pada kondisi gagal. */
    fun cobaSimpanSekarang() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch { kirimHalaman() }
    }

    private fun jadwalkanSimpan(delayMs: Long = 800L) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(delayMs)
            kirimHalaman()
        }
    }

    /** @return true jika halaman yang sedang tampil sudah tersimpan di server. */
    private suspend fun kirimHalaman(): Boolean {
        val target = _progres.value.currentPage
        _progres.update { it.copy(statusSimpan = StatusSimpan.MENYIMPAN) }
        return try {
            val response = progresApi.updateProgress(bookId, UpdateProgresRequest(target))
            if (response.isSuccessful) {
                response.body()?.let { _book.value = it }
                val stillSame = _progres.value.currentPage == target
                _progres.update {
                    it.copy(
                        savedPage = target,
                        statusSimpan = if (stillSame) StatusSimpan.TERSIMPAN else it.statusSimpan
                    )
                }
                if (stillSame) lokal.hapusTertunda(bookId)
                stillSame
            } else {
                _error.value = "Gagal menyimpan halaman: HTTP ${response.code()}"
                tandaiGagal()
                false
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            tandaiGagal()
            false
        }
    }

    // ---------------------------------------------------------------------
    // 3. Gagal menyimpan -> coba ulang otomatis
    // ---------------------------------------------------------------------
    private fun tandaiGagal() {
        _progres.update { it.copy(statusSimpan = StatusSimpan.GAGAL) }
        if (retryJob?.isActive == true) return
        retryJob = viewModelScope.launch {
            while (_progres.value.statusSimpan == StatusSimpan.GAGAL && !sessionFinished) {
                delay(5_000L)
                if (_progres.value.statusSimpan == StatusSimpan.GAGAL && !sessionFinished) {
                    kirimHalaman()
                }
            }
        }
    }

    // ---------------------------------------------------------------------
    // 4. Akhiri sesi: simpan halaman terakhir + catat satu reading log
    // ---------------------------------------------------------------------
    /**
     * @param dariTombolJeda true jika dipanggil dari tombol "Jeda membaca".
     *   Jeda selalu dicatat ke riwayat; keluar lewat tombol kembali hanya dicatat
     *   jika halaman berubah.
     */
    fun selesaiSesi(dariTombolJeda: Boolean, onSelesai: () -> Unit) {
        if (_isSaving.value) return
        val p = _progres.value
        if (sessionFinished || !p.isLoaded) {
            onSelesai()
            return
        }
        _isSaving.value = true
        saveJob?.cancel()

        viewModelScope.launch {
            try {
                // Jika sedang offline, jangan membuat pengguna menunggu:
                // halaman tetap ada di HP dan dikirim saat buku dibuka lagi.
                if (p.statusSimpan != StatusSimpan.GAGAL) {
                    val tersimpan = if (p.currentPage != p.savedPage) {
                        withTimeoutOrNull(5_000L) { kirimHalaman() } ?: false
                    } else true

                    val now = _progres.value
                    val adaPerubahan = now.currentPage != now.startPage
                    if (tersimpan && (dariTombolJeda || adaPerubahan)) {
                        withTimeoutOrNull(5_000L) { catatLogSesi(now) }
                    }
                }
            } finally {
                sessionFinished = true
                retryJob?.cancel()
                _isSaving.value = false
                onSelesai()
            }
        }
    }

    private suspend fun catatLogSesi(p: ProgresHalaman) {
        val currentBook = _book.value
        val log = ReadingLog(
            bookId = bookId,
            title = currentBook?.title ?: "",
            author = currentBook?.author ?: "",
            totalPages = p.totalPages,
            pageReached = p.currentPage,
            pagesRead = p.pagesReadThisSession,
            isCompleted = p.isCompleted
        )
        try {
            val response = progresApi.addLog(log)
            if (!response.isSuccessful) {
                _error.value = "Gagal mencatat riwayat: HTTP ${response.code()}"
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            // Halaman terakhir sudah tersimpan; log sesi dilewati jika koneksi putus.
        }
    }
}
