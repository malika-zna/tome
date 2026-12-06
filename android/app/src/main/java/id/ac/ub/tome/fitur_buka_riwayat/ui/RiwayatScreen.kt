package id.ac.ub.tome.fitur_buka_riwayat.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.tome.model.ReadingLog
import id.ac.ub.tome.shared_ui.BookCover
import id.ac.ub.tome.shared_ui.BottomNav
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

@Composable
fun RiwayatScreen(
    vm: RiwayatViewModel = viewModel(),
    onLogClick: (ReadingLog) -> Unit = {},
) {
    val logs by vm.logs.collectAsState()
    val booksCount by vm.booksCount.collectAsState()
    val totalPagesRead by vm.totalPagesRead.collectAsState()
    val selectedFilter by vm.selectedFilter.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    val filterOptions = listOf("Bulan ini", "Semua")
    var isDropdownExpanded by remember { mutableStateOf(false) }

    val groupedLogs = remember(logs) {
        logs.groupBy { it.recordedAt.toHistorySectionHeader() }
    }

    LifecycleResumeEffect(Unit) {
        vm.fetchLogs()
        onPauseOrDispose { }
    }

    Scaffold(
        containerColor = BgCream,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 0.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Eyebrow, Title & Subtitle
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "JEJAK HALAMANMU",
                        style = AppTextStyles.subtitle,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Setiap progres, tercatat.",
                        style = AppTextStyles.headline,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Riwayat bertambah saat kamu menyimpan progres.",
                        style = AppTextStyles.description,
                        color = TextMuted
                    )
                }
            }

            // Filter Dropdown Pill
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    FilterDropdownChip(
                        label = selectedFilter,
                        onClick = { isDropdownExpanded = true }
                    )
                    DropdownMenu(
                        expanded = isDropdownExpanded,
                        onDismissRequest = { isDropdownExpanded = false }
                    ) {
                        filterOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        style = AppTextStyles.descriptionSB,
                                        color = TextDark
                                    )
                                },
                                onClick = {
                                    vm.selectFilter(option)
                                    isDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Summary Card Hijau Tua
            item {
                ReadingSummaryCard(
                    booksCount = booksCount,
                    pagesCount = totalPagesRead,
                    filterLabel = selectedFilter
                )
            }

            // Section per Tanggal
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ForestGreen)
                    }
                }
            } else if (error != null) {
                item {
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
                                    vm.fetchLogs()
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
                }
            } else if (groupedLogs.isEmpty()) {
                item {
                    Text(
                        text = "Belum ada riwayat yang tercatat.",
                        style = AppTextStyles.description,
                        color = TextMuted,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                // Section per Tanggal (recordedAt)
                groupedLogs.forEach { (dateHeader, itemsInDate) ->
                    item(key = dateHeader) {
                        Text(
                            text = dateHeader,
                            style = AppTextStyles.descriptionSB,
                            color = TextDark,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(
                        items = itemsInDate,
                        key = { it.id }
                    ) { logItem ->
                        ReadingHistoryCard(
                            log = logItem,
                            onClick = { onLogClick(logItem) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterDropdownChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, BorderSoft)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = TextDark,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    style = AppTextStyles.descriptionSB,
                    color = TextDark
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Pilih rentang waktu",
                tint = TextMuted,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun ReadingSummaryCard(
    booksCount: Int,
    pagesCount: Int,
    filterLabel: String
) {
    val periodSubtitle = if (filterLabel == "Semua") "dibaca keseluruhan" else "dibaca bulan ini"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = ForestGreen
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Kolom Kiri: Jumlah Buku
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "$booksCount buku",
                    fontFamily = LoraFontFamily,
                    fontSize = 24.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = periodSubtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }

            // Garis Pemisah Vertikal
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(44.dp)
                    .background(Color.White.copy(alpha = 0.2f))
            )

            Spacer(modifier = Modifier.width(20.dp))

            // Kolom Kanan: Jumlah Halaman
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "$pagesCount",
                    fontFamily = LoraFontFamily,
                    fontSize = 26.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "halaman tercatat",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }
}

@Composable
private fun ReadingHistoryCard(
    log: ReadingLog,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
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
                bgColor = ForestGreenLight,
                accentColor = AccentGreenText
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Informasi Buku & Progres
            Column(
                modifier = Modifier.weight(1f),
            ) {

                Text(
                    text = log.title,
                    fontFamily = LoraFontFamily,
                    fontSize = 16.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${log.recordedAt?.toFormattedTime() ?: "--.--"}  •  Progres ${log.pageReached} / ${log.totalPages} hal.",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = if (log.isCompleted) "Selesai dibaca" else "Sedang dibaca",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (log.isCompleted) AccentGreenText else TextDark
                )
            }

            // Ikon Centang Jika Selesai Dibaca
            if (log.isCompleted) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selesai dibaca",
                    tint = AccentGreenText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}