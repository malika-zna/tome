package id.ac.ub.tome.model

import com.google.gson.annotations.SerializedName

data class Book(
    val id: Int = 0,
    val title: String = "",
    val author: String = "",
    @SerializedName("total_pages")
    val totalPages: Int = 0,
    @SerializedName("current_page")
    val currentPage: Int = 0,
    @SerializedName("is_favorite")
    val isFavorite: Boolean = false,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)