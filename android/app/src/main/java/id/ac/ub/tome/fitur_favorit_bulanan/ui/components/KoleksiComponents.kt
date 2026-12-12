package id.ac.ub.tome.fitur_favorit_bulanan.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.shared_ui.BookCover
import id.ac.ub.tome.ui.theme.ForestGreen
import id.ac.ub.tome.ui.theme.ForestGreenLight
import id.ac.ub.tome.ui.theme.InterFontFamily
import id.ac.ub.tome.ui.theme.LoraFontFamily
import id.ac.ub.tome.ui.theme.TextDark
import id.ac.ub.tome.ui.theme.TextMuted

/**
 * Grid Item on Koleksi Page matching Image 2
 */
@Composable
fun KoleksiBookItem(
    book: Book,
    onBookClick: (Book) -> Unit,
    onFavoriteToggle: (Book) -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = book.currentPage >= book.totalPages && book.totalPages > 0
    val progress = if (book.totalPages > 0) book.currentPage.toFloat() / book.totalPages.toFloat() else 0f
    val percentInt = (progress * 100).toInt()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onBookClick(book) }
            .padding(4.dp)
    ) {
        // Book Cover
        BookCover(
            title = book.title,
            author = book.author,
            isFavorite = book.isFavorite,
            showFavoriteBadge = true,
            onFavoriteClick = { onFavoriteToggle(book) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Title
        Text(
            text = book.title,
            fontFamily = LoraFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Author
        Text(
            text = book.author,
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isCompleted) {
            // Selesai dibaca badge matching Image 2
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ForestGreenLight
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = ForestGreen,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Selesai dibaca",
                            fontFamily = InterFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ForestGreen
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${book.totalPages}/${book.totalPages} hal.",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            // Progress Bar + stats matching Image 2
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = ForestGreen,
                trackColor = Color(0xFFE2E4DA),
                strokeCap = StrokeCap.Round
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${book.currentPage} / ${book.totalPages} hal.  •  $percentInt%",
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                color = TextMuted
            )
        }
    }
}
