package id.ac.ub.tome.fitur_tambah.model

data class BookFormState(
    val title: String = "",
    val author: String = "",
    val totalPages: String = "",
    val startPage: String = "0",
    val isFavorite: Boolean = false
)
