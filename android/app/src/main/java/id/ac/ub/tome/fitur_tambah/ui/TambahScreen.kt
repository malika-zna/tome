package id.ac.ub.tome.fitur_tambah.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.tome.shared_ui.BottomButton
import id.ac.ub.tome.shared_ui.TopBar
import id.ac.ub.tome.ui.theme.AppTextStyles
import id.ac.ub.tome.ui.theme.BgCream
import id.ac.ub.tome.ui.theme.BorderSoft
import id.ac.ub.tome.ui.theme.CardWhite
import id.ac.ub.tome.ui.theme.ForestGreen
import id.ac.ub.tome.ui.theme.ForestGreenLight
import id.ac.ub.tome.ui.theme.TextDark
import id.ac.ub.tome.ui.theme.TextMuted

@Composable
fun TambahScreen(
    onBackClick: () -> Unit = {},
    onAddToCollection: () -> Unit = {},
    vm: TambahBukuViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val formState by vm.formState.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()
    val savedBook by vm.savedBook.collectAsState()

    val scrollState = rememberScrollState()
    val errorRed = Color(0xFFB3261E)
    val errorBg = Color(0xFFFDECEA)
    val errorBorder = Color(0xFFF2B8B5)

    Scaffold(
        containerColor = BgCream,
        topBar = {
            TopBar(
                title = "Tambah buku",
                onBackClick = onBackClick,
            )
        },
        bottomBar = {
            Surface(
                color = BgCream,
                modifier = Modifier.fillMaxWidth()
            ) {
                BottomButton(
                    title = if (isLoading) "Menyimpan..." else "Tambahkan ke koleksi",
                    onClick = {
                        if (!isLoading) vm.submitForm()
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Konten Form (scrollable untuk layar kecil)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(top = 8.dp, start = 20.dp, end = 20.dp)
            ) {
                Text(
                    text = "Cerita baru dimulai\ndari koleksimu.",
                    style = AppTextStyles.headline,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Isi detail buku yang ingin kamu lacak.",
                    style = AppTextStyles.description,
                    color = TextMuted
                )

                error?.let { errorMessage ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = errorBg,
                        border = BorderStroke(1.dp, errorBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = errorRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = errorMessage,
                                style = AppTextStyles.description,
                                color = errorRed,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Judul buku
                LabeledBookField(
                    label = "Judul buku",
                    value = formState.title,
                    onValueChange = { vm.onTitleChange(it) },
                    placeholder = "Masukkan judul buku",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Penulis
                LabeledBookField(
                    label = "Penulis",
                    value = formState.author,
                    onValueChange = { vm.onAuthorChange(it) },
                    placeholder = "Nama penulis",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Total halaman & Halaman awal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LabeledBookField(
                        label = "Total halaman",
                        value = formState.totalPages,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) vm.onTotalPagesChange(input)
                        },
                        placeholder = "0",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )

                    LabeledBookField(
                        label = "Halaman awal",
                        value = formState.startPage,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) vm.onStartPageChange(input)
                        },
                        placeholder = "0",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Mulai dari 0 atau halaman yang sedang dibaca.",
                    style = AppTextStyles.description,
                    color = TextMuted
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Toggle Tambahkan ke favorit
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (formState.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = TextDark,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Tambahkan ke favorit",
                            style = AppTextStyles.descriptionM,
                            color = TextDark
                        )
                    }

                    Switch(
                        checked = formState.isFavorite,
                        onCheckedChange = { vm.onFavoriteChange(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ForestGreen,
                            uncheckedThumbColor = ForestGreen,
                            uncheckedTrackColor = ForestGreenLight,
                            uncheckedBorderColor = ForestGreen
                        )
                    )
                }
            }

            savedBook?.let { book ->
                BukuBerhasilDicatatDialog(
                    judul = book.title,
                    author = book.author,
                    jumlahHalaman = book.totalPages,
                    onDismissRequest = { vm.consumeSavedBook() },
                    onKeBerandaClick = {
                        vm.consumeSavedBook()
                        onAddToCollection()
                    }
                )
            }
        }
    }
}

@Composable
private fun LabeledBookField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val fieldShape = RoundedCornerShape(14.dp)

    Column(modifier = modifier) {
        Text(
            text = label,
            style = AppTextStyles.descriptionM,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = TextMuted,
                    style = AppTextStyles.formText
                )
            },
            textStyle = AppTextStyles.formText.copy(
                color = TextDark,
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = fieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CardWhite,
                unfocusedContainerColor = CardWhite,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = BorderSoft,
                cursorColor = ForestGreen
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}