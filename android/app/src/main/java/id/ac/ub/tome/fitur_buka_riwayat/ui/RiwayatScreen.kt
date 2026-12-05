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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.ub.tome.navigation.BottomNav
import id.ac.ub.tome.navigation.BottomNavTab
import id.ac.ub.tome.ui.theme.AppTextStyles
import id.ac.ub.tome.ui.theme.InterFontFamily
import id.ac.ub.tome.ui.theme.LoraFontFamily


data class ReadingHistoryItem(
    val id: String,
    val title: String,
    val author: String,
    val imprint: String = "LEMBAR / PUSTAKA",
    val time: String,
    val progressText: String,
    val statusText: String,
    val isCompleted: Boolean = false,
    val coverBgColor: Color,
    val coverAccentColor: Color
)

data class ReadingSection(
    val dateHeader: String,
    val items: List<ReadingHistoryItem>
)

val sampleHistorySections = listOf(
    ReadingSection(
        dateHeader = "Hari ini, 23 November",
        items = listOf(
            ReadingHistoryItem(
                id = "1",
                title = "Seni Melambat",
                author = "AYU LESTARI",
                time = "20.42",
                progressText = "Progres 128 / 320 hal.",
                statusText = "Lihat buku",
                isCompleted = false,
                coverBgColor = Color(0xFFC8D5B9),
                coverAccentColor = Color(0xFF3E5238)
            )
        )
    ),
    ReadingSection(
        dateHeader = "Kemarin, 22 November",
        items = listOf(
            ReadingHistoryItem(
                id = "2",
                title = "Pulang ke Diri",
                author = "RAMA PUTRA",
                time = "19.15",
                progressText = "Progres 60 / 240 hal.",
                statusText = "Lihat buku",
                isCompleted = false,
                coverBgColor = Color(0xFFB3C0C7),
                coverAccentColor = Color(0xFF3A4A54)
            )
        )
    ),
    ReadingSection(
        dateHeader = "21 November",
        items = listOf(
            ReadingHistoryItem(
                id = "3",
                title = "Ruang Sunyi",
                author = "DIMAS WIJAYA",
                time = "21.08",
                progressText = "Halaman 216 dari 216",
                statusText = "Selesai dibaca",
                isCompleted = true,
                coverBgColor = Color(0xFFB56347),
                coverAccentColor = Color(0xFF632D1B)
            )
        )
    )
)



// Palet Warna Sesuai Desain
private val BgCream = Color(0xFFF4F3EE)
private val CardWhite = Color(0xFFFAF9F6)
private val ForestGreen = Color(0xFF284B39)
private val ForestGreenLight = Color(0xFFDCE4DC)
private val BorderSoft = Color(0xFFE5E2D9)
private val TextDark = Color(0xFF1E2421)
private val TextMuted = Color(0xFF6E7570)
private val AccentGreenText = Color(0xFF355E49)

@Composable
fun RiwayatScreen(
    booksCount: Int = 3,
    pagesCount: Int = 246,
    sections: List<ReadingSection> = sampleHistorySections,
    selectedFilter: String = "Bulan ini",
    onFilterClick: () -> Unit = {},
    onBookClick: (ReadingHistoryItem) -> Unit = {},
    selectedTab: BottomNavTab = BottomNavTab.HISTORY,
    onTabSelected: (BottomNavTab) -> Unit = {}
) {
    Scaffold(
        containerColor = BgCream,
        bottomBar = {
            BottomNav (
                selectedTab = selectedTab,
                onTabSelected = onTabSelected
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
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

            // Filter Dropdown Pill ("Bulan ini")
            item {
                FilterDropdownChip(
                    label = selectedFilter,
                    onClick = onFilterClick
                )
            }

            // Summary Card Hijau Tua
            item {
                ReadingSummaryCard(
                    booksCount = booksCount,
                    pagesCount = pagesCount
                )
            }

            // Section per Tanggal
            sections.forEach { section ->
                item(key = section.dateHeader) {
                    Text(
                        text = section.dateHeader,
                        style = AppTextStyles.descriptionSB,
                        color = TextDark,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(
                    items = section.items,
                    key = { it.id }
                ) { bookItem ->
                    ReadingHistoryCard(
                        item = bookItem,
                        onClick = { onBookClick(bookItem) }
                    )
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
    pagesCount: Int
) {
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
                    text = "dibaca bulan ini",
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
    item: ReadingHistoryItem,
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Cover Buku Bergaya Minimalis
            BookCoverPlaceholder(
                bgColor = item.coverBgColor,
                accentColor = item.coverAccentColor
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Informasi Buku & Progres
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = item.title,
                    fontFamily = LoraFontFamily,
                    fontSize = 16.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${item.time}  •  ${item.progressText}",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = item.statusText,
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (item.isCompleted) AccentGreenText else TextDark
                )
            }

            // Ikon Centang Jika Selesai Dibaca
            if (item.isCompleted) {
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

@Composable
private fun BookCoverPlaceholder(
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(56.dp)
            .height(78.dp),
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(2.dp)
                        .background(accentColor.copy(alpha = 0.55f))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(2.dp)
                        .background(accentColor.copy(alpha = 0.55f))
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.45f)
                    .height(2.dp)
                    .background(accentColor.copy(alpha = 0.35f))
            )
        }
    }
}