package id.ac.ub.tome.fitur_buka_riwayat.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.tome.shared_ui.BookCover
import id.ac.ub.tome.shared_ui.BottomButton
import id.ac.ub.tome.shared_ui.TopBar
import id.ac.ub.tome.ui.theme.AppTextStyles
import id.ac.ub.tome.ui.theme.BgCream
import id.ac.ub.tome.ui.theme.BorderSoft
import id.ac.ub.tome.ui.theme.CardWhite
import id.ac.ub.tome.ui.theme.ForestGreen
import id.ac.ub.tome.ui.theme.ForestGreenLight
import id.ac.ub.tome.ui.theme.InterFontFamily
import id.ac.ub.tome.ui.theme.LoraFontFamily
import id.ac.ub.tome.ui.theme.TextDark
import id.ac.ub.tome.ui.theme.TextMuted

data class BookmarkDetailUiState(
    val bookTitle: String = "Seni Melambat",
    val author: String = "Ayu Lestari",
    val imprint: String = "LEMBAR / PUSTAKA",
    val statusBadge: String = "Sedang dibaca",
    val totalPages: Int = 320,
    val collectionLabel: String = "Koleksi pribadi",
    val lastPage: Int = 128,
    val lastSessionDate: String = "Sesi membaca terakhir • 23 November 2026",
    val isFavorite: Boolean = true,
    val coverBgColor: Color = Color(0xFFC8D5B9),
    val coverAccentColor: Color = Color(0xFF3E5238)
) {
    val completionPercentage: Int
        get() = if (totalPages > 0) ((lastPage.toFloat() / totalPages) * 100).toInt() else 0
}

@Composable
fun LastReadScreen(
    state: BookmarkDetailUiState = BookmarkDetailUiState(),
    onBackClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onContinueReadingClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = BgCream,
        topBar = {
            TopBar(
                isFavorite = state.isFavorite,
                onBackClick = onBackClick,
                title = "Penanda Terakhir",
                adaFavorite = true,
                onFavoriteClick = { },
            )
        },
        bottomBar = {
            Surface(
                color = BgCream,
                modifier = Modifier.fillMaxWidth()
            ) {
                BottomButton(
                    title = "Lanjutkan membaca",
                    onClick = onContinueReadingClick
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Kartu Info Buku Atas
            BookSummaryInfoCard(state = state)

            Spacer(modifier = Modifier.height(26.dp))

            // Headline Editorial
            Text(
                text = "Jeda sejenak,\nceritamu tetap di sini.",
                style = AppTextStyles.headline,
                color = TextDark,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Kartu Utama Halaman Terakhir
            LastPageHighlightCard(
                lastPage = state.lastPage,
                totalPages = state.totalPages,
                completionPercentage = state.completionPercentage
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Status Auto-Save & Timestamp Sesi
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = TextDark,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Progres tersimpan otomatis",
                    style = AppTextStyles.descriptionSB,
                    color = TextDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Lanjutkan tepat dari halaman yang sama.",
                style = AppTextStyles.description,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.lastSessionDate,
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun BookSummaryInfoCard(
    state: BookmarkDetailUiState
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, BorderSoft)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCover(
                bgColor = state.coverBgColor,
                accentColor = state.coverAccentColor
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = state.bookTitle,
                    fontFamily = LoraFontFamily,
                    fontSize = 19.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = state.author,
                    style = AppTextStyles.description,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ForestGreenLight,
//                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = state.statusBadge,
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "${state.totalPages} halaman",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun LastPageHighlightCard(
    lastPage: Int,
    totalPages: Int,
    completionPercentage: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 32.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "HALAMAN TERAKHIR",
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.45.sp,
                color = ForestGreen
            )

            Text(
                text = lastPage.toString(),
                fontFamily = LoraFontFamily,
                fontSize = 64.sp,
                lineHeight = 1.45.sp,
                fontWeight = FontWeight.Normal,
                color = ForestGreen
            )

            Text(
                text = "dari $totalPages halaman",
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = ForestGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$completionPercentage% selesai",
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ForestGreen
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .fillMaxWidth()
                        .background(ForestGreenLight)
                )
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .fillMaxWidth(fraction = (completionPercentage / 100f).coerceIn(0f, 1f))
                        .background(ForestGreen)
                )
            }
        }
    }
}
