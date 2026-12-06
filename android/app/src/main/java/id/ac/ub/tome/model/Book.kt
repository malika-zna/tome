package id.ac.ub.tome.model

data class Book(
    val id: Int = 0,
    val title: String = "",
    val author: String = "",
    val totalPages: Int = 0,
    val currentPage: Int = 0,
    val isFavorite: Boolean = false,
    val updatedAt: String? = null
)