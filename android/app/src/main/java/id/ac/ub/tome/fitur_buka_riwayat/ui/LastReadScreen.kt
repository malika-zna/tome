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

data class BookmarkDetailUiState(
    val bookTitle: String = "Seni Melambat",
    val author: String = "Ayu Lestari",
    val imprint: String = "LEMBAR / PUSTAKA",
    val statusBadge: String = "Sedang dibaca",
    val totalPages: Int = 320,
    val collectionLabel: String = "Koleksi pribadi",
    val lastPage: Int = 128,
    val lastSessionDate: String = "23 November 2026 · Sesi membaca",
    val isFavorite: Boolean = true,
    val coverBgColor: Color = Color(0xFFC8D5B9),
    val coverAccentColor: Color = Color(0xFF3E5238)
) {
    val completionPercentage: Int
        get() = if (totalPages > 0) ((lastPage.toFloat() / totalPages) * 100).toInt() else 0
}

// Palet Warna Sesuai Desain
private val BgCream = Color(0xFFF4F3EE)
private val CardWhite = Color(0xFFFAF9F6)
private val ForestGreen = Color(0xFF284B39)
private val BadgeSage = Color(0xFFDCE2D5)
private val ButtonDarkGreen = Color(0xFF21382D)
private val BorderSoft = Color(0xFFE5E2D9)
private val TextDark = Color(0xFF1E2421)
private val TextMuted = Color(0xFF6E7570)
private val MintAccent = Color(0xFFA7D7B8)

@Composable
fun LastBookmarkScreen(
    state: BookmarkDetailUiState = BookmarkDetailUiState(),
    onBackClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onContinueReadingClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = BgCream,
        topBar = {
            LastBookmarkTopBar(
                isFavorite = state.isFavorite,
                onBackClick = onBackClick,
                onFavoriteClick = onFavoriteClick
            )
        },
        bottomBar = {
            BottomContinueButton(
                onClick = onContinueReadingClick
            )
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
                fontFamily = FontFamily.Serif,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Normal,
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Lanjutkan tepat dari halaman yang sama.",
                fontSize = 13.5.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = state.lastSessionDate,
                fontSize = 12.sp,
                color = TextMuted.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun LastBookmarkTopBar(
    isFavorite: Boolean,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Kembali",
                    tint = TextDark,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Penanda terakhir",
                fontSize = 16.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
        }

        IconButton(onClick = onFavoriteClick) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Favorit",
                tint = if (isFavorite) ForestGreen else TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun BookSummaryInfoCard(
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverThumbnail(
                title = state.bookTitle,
                author = state.author.uppercase(),
                imprint = state.imprint,
                bgColor = state.coverBgColor,
                accentColor = state.coverAccentColor
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = state.bookTitle,
                    fontFamily = FontFamily.Serif,
                    fontSize = 21.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = state.author,
                    fontSize = 13.5.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = BadgeSage,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = state.statusBadge,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "${state.totalPages} halaman · ${state.collectionLabel}",
                    fontSize = 11.5.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(top = 2.dp)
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
        color = ForestGreen
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "HALAMAN TERAKHIR",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.4.sp,
                color = Color.White.copy(alpha = 0.72f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = lastPage.toString(),
                fontFamily = FontFamily.Serif,
                fontSize = 60.sp,
                lineHeight = 64.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "dari $totalPages halaman",
                fontSize = 13.5.sp,
                color = Color.White.copy(alpha = 0.78f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$completionPercentage% selesai",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MintAccent
            )
        }
    }
}

@Composable
private fun BottomContinueButton(
    onClick: () -> Unit
) {
    Surface(
        color = BgCream,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonDarkGreen,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Lanjutkan membaca",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BookCoverThumbnail(
    title: String,
    author: String,
    imprint: String,
    bgColor: Color,
    accentColor: Color
) {
    Surface(
        modifier = Modifier
            .width(68.dp)
            .height(94.dp),
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(7.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = imprint,
                fontSize = 5.5.sp,
                lineHeight = 6.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor.copy(alpha = 0.8f),
                maxLines = 1
            )

            Text(
                text = title,
                fontFamily = FontFamily.Serif,
                fontSize = 10.5.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(1.dp)
                        .background(accentColor.copy(alpha = 0.6f))
                )
                Text(
                    text = author,
                    fontSize = 5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
