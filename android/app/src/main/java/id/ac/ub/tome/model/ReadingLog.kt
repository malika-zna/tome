package id.ac.ub.tome.model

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
    val bookId: Int = 0,
    val title: String = "",
    val author: String = "",
    val totalPages: Int = 0,
    val pageReached: Int = 0,
    val pagesRead: Int = 0,
    val isCompleted: Boolean = false,
    val recordedAt: String? = null
)