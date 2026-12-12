package id.ac.ub.tome.fitur_favorit_bulanan.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.FavoritBookItemRow
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.MonthSelectorDropdown
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.PermissionBanner
import id.ac.ub.tome.fitur_favorit_bulanan.ui.components.SensorStatusWidget
import id.ac.ub.tome.sensor.rememberSensorState
import id.ac.ub.tome.ui.theme.BgCream
import id.ac.ub.tome.ui.theme.ForestGreen
import id.ac.ub.tome.ui.theme.ForestGreenLight
import id.ac.ub.tome.ui.theme.InterFontFamily
import id.ac.ub.tome.ui.theme.LoraFontFamily
import id.ac.ub.tome.ui.theme.TextDark
import id.ac.ub.tome.ui.theme.TextMuted

@Composable
fun FavoritScreen(
    onBookClick: (Int) -> Unit = {},
    viewModel: FavoritViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    val lightLux by rememberSensorState(
        onShake = {
            viewModel.loadFavorites()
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
            Spacer(modifier = Modifier.height(16.dp))

            // Header Top Bar matching Image 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CERITA YANG KAMU SUKA",
                        fontFamily = InterFontFamily,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Dekat di hati.",
                        fontFamily = LoraFontFamily,
                        fontSize = 28.sp,
                        color = TextDark
                    )
                }

                // Heart Circle Button matching Image 1
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = ForestGreenLight
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Favorit",
                            tint = ForestGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Month Filter Dropdown Card matching Image 1
            MonthSelectorDropdown(
                selectedMonth = uiState.selectedMonth,
                availableMonths = uiState.availableMonths,
                onMonthSelected = { viewModel.selectMonth(it) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Subtext row: Date range | Total favorite books matching Image 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = uiState.dateRangeText,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Text(
                    text = "${uiState.totalFavoriteCount} buku",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            SensorStatusWidget(lightLux = lightLux)

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ForestGreen)
                }
            } else {
                // LazyColumn with State Handling
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.favoriteLogs, key = { it.book.id }) { item ->
                        FavoritBookItemRow(
                            item = item,
                            onCatatProgresClick = { book -> onBookClick(book.id) },
                            onFavoriteToggle = { book -> viewModel.toggleFavorite(book) }
                        )
                    }
                }
            }
        }
    }
}
