package id.ac.ub.tome.model

import com.google.gson.annotations.SerializedName

data class ReadingLog(
    val id: Int = 0,
    @SerializedName("book_id")
    val bookId: Int = 0,
    @SerializedName("page_reached")
    val pageReached: Int = 0,
    @SerializedName("pages_read")
    val pagesRead: Int = 0,
    @SerializedName("is_completed")
    val isCompleted: Boolean = false,
    @SerializedName("recorded_at")
    val recordedAt: String? = null
)