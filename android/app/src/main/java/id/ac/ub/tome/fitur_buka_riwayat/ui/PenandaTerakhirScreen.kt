package id.ac.ub.tome.fitur_buka_riwayat.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.tome.model.Book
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
fun PenandaTerakhirScreen(
    bookId: Int,
    vm: PenandaTerakhirViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onContinueReadingClick: (statusBadge: String) -> Unit = {}
) {
    val book by vm.book.collectAsState()
    val latestLog by vm.latestLog.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    val totalPages = book?.totalPages ?: 0
    val lastPage = latestLog?.pageReached?.takeIf { it > 0 } ?: (book?.currentPage ?: 0)
    val completionPercentage = if (totalPages > 0) {
        ((lastPage.toFloat() / totalPages) * 100).toInt().coerceIn(0, 100)
    } else 0

    val isCompleted = totalPages > 0 && lastPage >= totalPages
    val statusBadge = if (isCompleted) "Selesai dibaca" else "Sedang dibaca"

    val sessionDateText = latestLog?.recordedAt?.let { raw ->
        val section = raw.toHistorySectionHeader()
        val time = raw.toFormattedTime()
        if (time.isNotBlank() && time != raw) "$section • $time" else section
    } ?: ""

    LaunchedEffect(bookId) {
        vm.loadBookDetail(bookId)
    }

    Scaffold(
        containerColor = BgCream,
        topBar = {
            TopBar(
                onBackClick = onBackClick,
                title = "Penanda Terakhir",
            )
        },
        bottomBar = {
            Surface(
                color = BgCream,
                modifier = Modifier.fillMaxWidth()
            ) {
                BottomButton(
                    title = "Lanjutkan membaca",
                    onClick = { onContinueReadingClick(statusBadge) }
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
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ForestGreen)
                }
            } else if (error != null || book == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, BorderSoft)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = error ?: "Terjadi kesalahan",
                            style = AppTextStyles.description,
                            color = TextDark
                        )
                        TextButton(
                            onClick = {
                                vm.clearError()
                                vm.loadBookDetail(bookId)
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "Coba lagi",
                                style = AppTextStyles.descriptionSB,
                                color = ForestGreen
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))

                // Kartu Info Buku Atas
                BookSummaryInfoCard(
                    book = book ?: Book(),
                    statusBadge = statusBadge
                )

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
                    lastPage = lastPage,
                    totalPages = totalPages,
                    completionPercentage = completionPercentage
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
                    text = sessionDateText,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))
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
