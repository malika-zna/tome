package id.ac.ub.tome.model

import com.google.gson.annotations.SerializedName

data class ReadingLogsResponse(
    val period: String = "month",
    val summary: ReadingSummary = ReadingSummary(),
    val logs: List<ReadingLog> = emptyList()
)

data class ReadingSummary(
    val booksCount: Int = 0,
    val totalPagesRead: Int = 0
)

data class ReadingLog(
    val id: Int = 0,
//    @SerializedName("book_id")
    val bookId: Int = 0,
    val title: String = "",
    val author: String = "",
    val totalPages: Int = 0,
//    @SerializedName("page_reached")
    val pageReached: Int = 0,
//    @SerializedName("pages_read")
    val pagesRead: Int = 0,
//    @SerializedName("is_completed")
    val isCompleted: Boolean = false,
//    @SerializedName("recorded_at")
    val recordedAt: String? = null
)