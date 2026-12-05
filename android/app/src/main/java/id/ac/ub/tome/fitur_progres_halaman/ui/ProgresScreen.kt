package id.ac.ub.tome.fitur_progres_halaman.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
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
import id.ac.ub.tome.ui.theme.AccentGreenText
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
import kotlin.math.roundToInt

//data class ini hapus/ganti dengan data sungguhan. hanya dipakai untuk membuat UI
data class ReadingProgressUiState(
    val bookTitle: String = "Seni Melambat",
    val author: String = "Ayu Lestari",
    val imprint: String = "LEMBAR / PUSTAKA",
    val statusBadge: String = "Sedang dibaca",
    val totalPages: Int = 320,
    val collectionLabel: String = "Koleksi pribadi",
    val currentPage: Int = 128,
    val isPaused: Boolean = true,
    val lastSessionDate: String = "23 November 2026 • Sesi membaca",
    val isFavorite: Boolean = true,
    val coverBgColor: Color = Color(0xFFC8D5B9),
    val coverAccentColor: Color = Color(0xFF3E5238)
) {
    val completionPercentage: Int
        get() = if (totalPages > 0) ((currentPage.toFloat() / totalPages) * 100).toInt() else 0

    val progressFraction: Float
        get() = if (totalPages > 1) {
            ((currentPage - 1).toFloat() / (totalPages - 1)).coerceIn(0f, 1f)
        } else 0f
}

@Composable
fun ProgresScreen(
    state: ReadingProgressUiState = ReadingProgressUiState(),
    onBackClick: () -> Unit = {},
    onFavoriteClick: () -> Unit = {},
    onPageChange: (Int) -> Unit = {},
    onTogglePauseClick: () -> Unit = {},
    onPauseReadingClick: () -> Unit = {}
) {
    Scaffold(
        containerColor = BgCream,
        topBar = {
            TopBar(
                title = "Progres Membaca",
                adaFavorite = true,
                isFavorite = state.isFavorite,
                onBackClick = onBackClick,
                onFavoriteClick = onFavoriteClick
            )
        },
        bottomBar = {
            BottomButton(
                title = if (state.isPaused) "Jeda membaca" else "Lanjutkan membaca",
                onClick = onPauseReadingClick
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
            Spacer(modifier = Modifier.height(6.dp))

            // Kartu Info Buku
            BookHeaderCard(state = state)

            Spacer(modifier = Modifier.height(18.dp))

            // Kartu Kontrol Halaman Saat Ini
            CurrentPageControlCard(
                currentPage = state.currentPage,
                totalPages = state.totalPages,
                completionPercentage = state.completionPercentage,
                progressFraction = state.progressFraction,
                isPaused = state.isPaused,
                onDecrement = {
                    if (state.currentPage > 1) onPageChange(state.currentPage - 1)
                },
                onIncrement = {
                    if (state.currentPage < state.totalPages) onPageChange(state.currentPage + 1)
                },
                onScrubFraction = { fraction ->
                    val targetPage = (1 + fraction * (state.totalPages - 1))
                        .roundToInt()
                        .coerceIn(1, state.totalPages)
                    onPageChange(targetPage)
                },
                onMarkerClick = onTogglePauseClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Pill Auto-Save
            Surface(
                shape = CircleShape,
                color = ForestGreenLight
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = TextDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Halaman ${state.currentPage} tersimpan otomatis",
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Kembali nanti? Lanjut dari halaman ${state.currentPage}.",
                style = AppTextStyles.description,
                color = TextDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = state.lastSessionDate,
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BookHeaderCard(
    state: ReadingProgressUiState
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
private fun CurrentPageControlCard(
    currentPage: Int,
    totalPages: Int,
    completionPercentage: Int,
    progressFraction: Float,
    isPaused: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onScrubFraction: (Float) -> Unit,
    onMarkerClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, BorderSoft)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "HALAMAN SAAT INI",
                fontFamily = InterFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.45.sp,
                color = ForestGreen
            )

            // Baris Tombol <- , Angka Halaman Besar, dan Tombol ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = currentPage > 1, onClick = onDecrement),
                    shape = CircleShape,
                    color = ForestGreenLight
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Halaman sebelumnya",
                            tint = if (currentPage > 1) TextMuted else TextMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = currentPage.toString(),
                    fontFamily = LoraFontFamily,
                    fontSize = 64.sp,
                    lineHeight = 1.45.sp,
                    fontWeight = FontWeight.Normal,
                    color = ForestGreen
                )

                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = currentPage < totalPages, onClick = onIncrement),
                    shape = CircleShape,
                    color = ForestGreenLight
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Halaman berikutnya",
                            tint = if (currentPage < totalPages) TextDark else TextMuted.copy(alpha = 0.4f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Text(
                text = "dari $totalPages halaman",
                fontFamily = InterFontFamily,
                fontSize = 12.sp,
                color = ForestGreen
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Badge Persentase Selesai
            Surface(
                shape = CircleShape,
                color = ForestGreenLight
            ) {
                Text(
                    text = "$completionPercentage% selesai",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ForestGreen,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Track Progres dengan Penanda Lingkaran Jeda/Lanjut
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onScrubFraction(fraction)
                        }
                    }
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onScrubFraction(fraction)
                        }
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                val markerSize = 32.dp
                val usableWidth = maxWidth - markerSize
                val markerOffsetX = usableWidth * progressFraction

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .padding(horizontal = markerSize / 2)
                ) {
                    val activeWidth = size.width * progressFraction
                    drawRoundRect(
                        color = ForestGreenLight,
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                    )
                    drawRoundRect(
                        color = ForestGreen,
                        topLeft = Offset.Zero,
                        size = Size(activeWidth, size.height),
                        cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                    )
                }

                // Penanda Bulat Hijau Tua
                Surface(
                    modifier = Modifier
                        .offset(x = markerOffsetX)
                        .size(markerSize)
                        .clip(CircleShape)
                        .clickable(onClick = onMarkerClick),
                    shape = CircleShape,
                    color = ForestGreen
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPaused) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPaused) "Jeda" else "Putar",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Label Batas Bawah & Kanan Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "1",
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = TextMuted
                )
                Text(
                    text = totalPages.toString(),
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Geser penanda mengikuti bacaanmu",
                fontFamily = InterFontFamily,
                fontSize = 11.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
