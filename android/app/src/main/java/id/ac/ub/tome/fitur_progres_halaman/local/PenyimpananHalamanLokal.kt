package id.ac.ub.tome.fitur_progres_halaman.local

import android.content.Context

/**
 * [UC3] Cadangan halaman terakhir di HP.
 *
 * Setiap kali halaman berubah, halaman disimpan di sini dulu. Setelah server
 * mengonfirmasi, cadangan dihapus. Jika aplikasi offline atau ditutup sebelum
 * sempat tersimpan, halaman ini dipakai dan dikirim ulang saat buku dibuka lagi.
 */
class PenyimpananHalamanLokal(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("uc3_progres_halaman", Context.MODE_PRIVATE)

    fun simpanTertunda(bookId: Int, page: Int) {
        prefs.edit().putInt(key(bookId), page).apply()
    }

    fun ambilTertunda(bookId: Int): Int? =
        if (prefs.contains(key(bookId))) prefs.getInt(key(bookId), 0) else null

    fun hapusTertunda(bookId: Int) {
        prefs.edit().remove(key(bookId)).apply()
    }

    private fun key(bookId: Int) = "halaman_tertunda_$bookId"
}
