package id.ac.ub.tome.navigation

import id.ac.ub.tome.model.Book
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object CollectionRoute
@Serializable
object AddRoute

@Serializable
object FavoriteRoute

@Serializable
object HistoryRoute

@Serializable
data class BookDetailRoute(val bookId: String)
@Serializable
data class ReadBookRoute(val bookId: String, val statusBadge: String)