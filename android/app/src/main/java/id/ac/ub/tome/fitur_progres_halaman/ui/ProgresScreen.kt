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
import kotlin.math.roundToInt

data class ReadingProgressUiState(
    val bookTitle: String = "Seni Melambat",
    val author: String = "Ayu Lestari",
    val imprint: String = "LEMBAR / PUSTAKA",
    val statusBadge: String = "Sedang dibaca",
    val totalPages: Int = 320,
    val collectionLabel: String = "Koleksi pribadi",
    val currentPage: Int = 128,
    val isPaused: Boolean = true,
    val lastSessionDate: String = "23 November 2026 · Sesi membaca",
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

// Palet Warna Sesuai Desain
private val BgCream = Color(0xFFF4F3EE)
private val CardWhite = Color(0xFFFAF9F6)
private val ForestGreen = Color(0xFF284B39)
private val OliveBarActive = Color(0xFF6B8E4E)
private val TrackGray = Color(0xFFE3E1D8)
private val CircleStepBg = Color(0xFFEBEAE3)
private val BadgeSage = Color(0xFFDCE2D5)
private val ButtonDarkGreen = Color(0xFF21382D)
private val BorderSoft = Color(0xFFE5E2D9)
private val TextDark = Color(0xFF1E2421)
private val TextMuted = Color(0xFF6E7570)

@Composable
fun ReadingProgressScreen(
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
            ReadingProgressTopBar(
                isFavorite = state.isFavorite,
                onBackClick = onBackClick,
                onFavoriteClick = onFavoriteClick
            )
        },
        bottomBar = {
            BottomPauseButton(
                text = if (state.isPaused) "Jeda membaca" else "Lanjutkan membaca",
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
                color = BadgeSage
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
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Kembali nanti? Lanjut dari halaman ${state.currentPage}.",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = state.lastSessionDate,
                fontSize = 12.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ReadingProgressTopBar(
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
                text = "Progres membaca",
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BookCoverSmall(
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
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.3.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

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
                    color = CircleStepBg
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
                    fontFamily = FontFamily.Serif,
                    fontSize = 58.sp,
                    lineHeight = 62.sp,
                    color = ForestGreen
                )

                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable(enabled = currentPage < totalPages, onClick = onIncrement),
                    shape = CircleShape,
                    color = CircleStepBg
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

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "dari $totalPages halaman",
                fontSize = 13.5.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Badge Persentase Selesai
            Surface(
                shape = CircleShape,
                color = BadgeSage
            ) {
                Text(
                    text = "$completionPercentage% selesai",
                    fontSize = 12.sp,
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
                        color = TrackGray,
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(size.height / 2, size.height / 2)
                    )
                    drawRoundRect(
                        color = OliveBarActive,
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

            Spacer(modifier = Modifier.height(6.dp))

            // Label Batas Bawah & Kanan Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "1",
                    fontSize = 11.5.sp,
                    color = TextMuted
                )
                Text(
                    text = totalPages.toString(),
                    fontSize = 11.5.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Geser penanda mengikuti bacaanmu",
                fontSize = 12.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BottomPauseButton(
    text: String,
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
                    text = text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BookCoverSmall(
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
