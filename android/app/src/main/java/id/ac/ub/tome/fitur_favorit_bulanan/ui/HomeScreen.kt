package id.ac.ub.tome.fitur_favorit_bulanan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.HomeFeaturedBookCard
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.PermissionBanner
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.ReadingActivityCard
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.SensorStatusWidget
import id.ac.ub.tome.model.Book
import id.ac.ub.tome.sensor.rememberSensorState
import id.ac.ub.tome.ui.theme.BgCream
import id.ac.ub.tome.ui.theme.ForestGreen
import id.ac.ub.tome.ui.theme.InterFontFamily
import id.ac.ub.tome.ui.theme.LoraFontFamily
import id.ac.ub.tome.ui.theme.TextDark
import id.ac.ub.tome.ui.theme.TextMuted

@Composable
fun HomeScreen(
    onClickAdd: () -> Unit = {},
    onBookClick: (Int) -> Unit = {},
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Sensor handling: light level & shake to refresh
    val lightLux by rememberSensorState(
        onShake = {
            viewModel.loadHomeData()
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // Header Top Bar
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Tome.",
                        fontFamily = LoraFontFamily,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextDark
                    )
                    Text(
                        text = "JURNAL BACA PRIBADIMU",
                        fontFamily = InterFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.sp
                    )
                }

                // Plus button matching Image 3
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onClickAdd() },
                    shape = CircleShape,
                    color = ForestGreen
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Tambah Buku",
                            tint = BgCream,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // LazyColumn with State Handling
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Item 1: Sensor & Permission
                item {
                    SensorStatusWidget(lightLux = lightLux)
                }

                item {
                    PermissionBanner()
                }

                // Item 2: Greeting & Headline
                item {
                    Column {
                        Text(
                            text = uiState.greeting,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Buku favorit,\ncerita yang melekat.",
                            fontFamily = LoraFontFamily,
                            fontSize = 28.sp,
                            lineHeight = 36.sp,
                            color = TextDark
                        )
                    }
                }

                // Item 3: Featured Card Header
                item {
                    Text(
                        text = "FAVORIT · 1 BULAN TERAKHIR",
                        fontFamily = InterFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.sp
                    )
                }

                // Item 4: Featured Dark Green Card matching Image 3
                item {
                    if (uiState.isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ForestGreen)
                        }
                    } else {
                        val featuredBook = uiState.featuredFavoriteBook ?: Book(
                            id = 1,
                            title = "Seni Melambat",
                            author = "Ayu Lestari",
                            totalPages = 320,
                            currentPage = 128,
                            isFavorite = true
                        )
                        HomeFeaturedBookCard(
                            book = featuredBook,
                            onCatatProgresClick = { book ->
                                onBookClick(book.id)
                            }
                        )
                    }
                }

                // Item 5: Aktivitas baca bulan ini matching Image 3
                item {
                    ReadingActivityCard(
                        booksCount = uiState.booksCountMonth,
                        totalPagesRead = uiState.totalPagesReadMonth
                    )
                }

                // Item 6: Koleksimu, ceritamu section matching Image 3
                item {
                    Column(modifier = Modifier.padding(bottom = 24.dp)) {
                        Text(
                            text = "Koleksimu, ceritamu.",
                            fontFamily = LoraFontFamily,
                            fontSize = 20.sp,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Semua buku berasal dari koleksi pribadimu. Tambahkan buku baru untuk mulai mencatat.",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}
