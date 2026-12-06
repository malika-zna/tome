package id.ac.ub.tome.fitur_progres_halaman.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.tome.shared_ui.BookCover
import id.ac.ub.tome.shared_ui.BookSummaryInfoCard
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

@Composable
fun ProgresScreen(
    bookId: Int,
    statusBadge: String,
    vm: ProgresScreenViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onPauseReadingClick: () -> Unit = {}
) {
    val isSaving by vm.isSaving.collectAsState()
    val book by vm.book.collectAsState()

    LaunchedEffect(bookId) {
        vm.loadBook(bookId)
    }

    Scaffold(
        containerColor = BgCream,
        topBar = {
            TopBar(
                title = "Progres Membaca",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            BottomButton(
                title = "Jeda membaca",
                onClick = {
                    vm.pauseReading(bookId = bookId) {
                        onPauseReadingClick()
                    }
                }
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
            book?.let { currentBook ->
                BookSummaryInfoCard(
                    book = currentBook,
                    statusBadge = statusBadge
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Kartu Kontrol Halaman Saat Ini
            CurrentPageControlCard(
                currentPage = 0,
                totalPages = 100,
                completionPercentage = 40,
                progressFraction = 0.4f,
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
                        text = "Halaman 00 tersimpan otomatis",
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Kembali nanti? Lanjut dari halaman 00.",
                style = AppTextStyles.description,
                color = TextDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "xx November 2026  •  Sesi Membaca",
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
            BookCover()

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Judul Buku",
                    fontFamily = LoraFontFamily,
                    fontSize = 19.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Penulis",
                    style = AppTextStyles.description,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ForestGreenLight,
                ) {
                    Text(
                        text = "status buku",
                        fontFamily = InterFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = ForestGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "00 halaman",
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
                        .clickable(enabled = currentPage > 1, onClick = {}),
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
                        .clickable(enabled = currentPage < totalPages, onClick = { }),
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
                    .height(36.dp),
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
                        .clickable(onClick = {}),
                    shape = CircleShape,
                    color = ForestGreen
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Pause,
                            contentDescription = "Geser",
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
