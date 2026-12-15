package id.ac.ub.tome.fitur_progres_halaman.model

/**
 * [UC3] Status penyimpanan halaman terakhir selama sesi membaca.
 */
enum class StatusSimpan {
    /** Belum ada perubahan halaman di sesi ini. */
    BELUM_ADA,

    /** Halaman sedang dikirim ke server. */
    MENYIMPAN,

    /** Halaman sudah tersimpan di server. */
    TERSIMPAN,

    /** Gagal tersimpan (mis. offline); halaman ditahan di HP dan dicoba ulang otomatis. */
    GAGAL
}

/**
 * [UC3] Keadaan layar Sesi Membaca.
 *
 * @param currentPage halaman yang sedang ditampilkan (1..totalPages)
 * @param startPage   halaman tersimpan saat sesi dimulai (dipakai untuk menghitung pages_read)
 * @param savedPage   halaman terakhir yang sudah dikonfirmasi server
 * @param isFirstSession true jika buku belum pernah dibaca (current_page = 0)
 */
data class ProgresHalaman(
    val isLoaded: Boolean = false,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val startPage: Int = 0,
    val savedPage: Int = 0,
    val statusSimpan: StatusSimpan = StatusSimpan.BELUM_ADA,
    val isFirstSession: Boolean = false
) {
    val isCompleted: Boolean
        get() = totalPages > 0 && currentPage >= totalPages

    /** Persentase dibulatkan ke bawah, sama seperti layar Penanda Terakhir (UC1). */
    val percentage: Int
        get() = if (totalPages > 0) {
            ((currentPage.toFloat() / totalPages) * 100).toInt().coerceIn(0, 100)
        } else 0

    val fraction: Float
        get() = if (totalPages > 0) (currentPage.toFloat() / totalPages).coerceIn(0f, 1f) else 0f

    val pagesReadThisSession: Int
        get() = (currentPage - startPage).coerceAtLeast(0)
}

/** Body untuk PATCH /api/books/{id}/progress */
data class UpdateProgresRequest(
    val currentPage: Int
)
