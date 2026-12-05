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

enum class BottomNavTab(val label: String) {
    HOME("Beranda"),
    COLLECTION("Koleksi"),
    FAVORITE("Favorit"),
    HISTORY("Riwayat")
}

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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.2.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Setiap progres, tercatat.",
                        fontFamily = FontFamily.Serif,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Riwayat bertambah saat kamu menyimpan progres.",
                        fontSize = 14.sp,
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
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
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
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = label,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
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
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "dibaca bulan ini",
                    fontSize = 12.sp,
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
                    fontFamily = FontFamily.Serif,
                    fontSize = 26.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "halaman tercatat",
                    fontSize = 12.sp,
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
                title = item.title,
                author = item.author,
                imprint = item.imprint,
                bgColor = item.coverBgColor,
                accentColor = item.coverAccentColor
            )

            Spacer(modifier = Modifier.width(14.dp))

            // Informasi Buku & Progres
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    fontFamily = FontFamily.Serif,
                    fontSize = 19.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${item.time}  ·  ${item.progressText}",
                    fontSize = 12.sp,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = item.statusText,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (item.isCompleted) AccentGreenText else TextDark
                )
            }

            // Ikon Centang Jika Selesai Dibaca
            if (item.isCompleted) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selesai dibaca",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun BookCoverPlaceholder(
    title: String,
    author: String,
    imprint: String,
    bgColor: Color,
    accentColor: Color
) {
    Surface(
        modifier = Modifier
            .width(56.dp)
            .height(78.dp),
        shape = RoundedCornerShape(6.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = imprint,
                fontSize = 5.sp,
                lineHeight = 6.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor.copy(alpha = 0.8f),
                maxLines = 1
            )

            Text(
                text = title,
                fontFamily = FontFamily.Serif,
                fontSize = 9.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Medium,
                color = accentColor,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(1.dp)
                        .background(accentColor.copy(alpha = 0.6f))
                )
                Text(
                    text = author,
                    fontSize = 4.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
