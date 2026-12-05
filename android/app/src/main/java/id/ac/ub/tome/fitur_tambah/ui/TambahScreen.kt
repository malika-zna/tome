package id.ac.ub.tome.fitur_tambah.ui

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

// Palet warna sesuai tampilan UI
private val CreamBackground = Color(0xFFF3F2EC)
private val FieldSurface = Color(0xFFF7F6F1)
private val FieldBorder = Color(0xFFDCD9CE)
private val ForestGreen = Color(0xFF21372E)
private val TextPrimary = Color(0xFF1E2421)
private val TextSecondary = Color(0xFF7B7E79)
private val SwitchOffTrack = Color(0xFFE3E1D8)

data class BookFormState(
    val title: String = "",
    val author: String = "",
    val totalPages: String = "",
    val startPage: String = "0",
    val isFavorite: Boolean = true
)

@Composable
fun AddBookScreen(
    onBackClick: () -> Unit = {},
    onAddToCollection: (BookFormState) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("Seni Melambat") }
    var author by remember { mutableStateOf("Ayu Lestari") }
    var totalPages by remember { mutableStateOf("320") }
    var startPage by remember { mutableStateOf("0") }
    var isFavorite by remember { mutableStateOf(true) }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Tambah buku",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )
        }

        // Konten Form (scrollable untuk layar kecil)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(top = 8.dp)
        ) {
            Text(
                text = "Cerita baru dimulai\ndari koleksimu.",
                fontFamily = FontFamily.Serif,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                fontWeight = FontWeight.Normal,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Isi detail buku yang ingin kamu lacak.",
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Judul buku
            LabeledBookField(
                label = "Judul buku",
                value = title,
                onValueChange = { title = it },
                placeholder = "Masukkan judul buku",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Penulis
            LabeledBookField(
                label = "Penulis",
                value = author,
                onValueChange = { author = it },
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
                    value = totalPages,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) totalPages = input
                    },
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )

                LabeledBookField(
                    label = "Halaman awal",
                    value = startPage,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) startPage = input
                    },
                    placeholder = "0",
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Mulai dari 0 atau halaman yang sedang dibaca.",
                fontSize = 12.5.sp,
                color = TextSecondary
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
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Tambahkan ke favorit",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }

                Switch(
                    checked = isFavorite,
                    onCheckedChange = { isFavorite = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ForestGreen,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = SwitchOffTrack,
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        }

        // Tombol Aksi Bawah
        Button(
            onClick = {
                onAddToCollection(
                    BookFormState(
                        title = title.trim(),
                        author = author.trim(),
                        totalPages = totalPages.trim(),
                        startPage = startPage.trim(),
                        isFavorite = isFavorite
                    )
                )
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ForestGreen,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 24.dp)
                .height(56.dp)
        ) {
            Text(
                text = "Tambahkan ke koleksi",
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold
            )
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
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            placeholder = {
                Text(
                    text = placeholder,
                    color = TextSecondary,
                    fontSize = 15.sp
                )
            },
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = TextPrimary,
                fontSize = 15.5.sp
            ),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = fieldShape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldSurface,
                unfocusedContainerColor = FieldSurface,
                focusedBorderColor = ForestGreen,
                unfocusedBorderColor = FieldBorder,
                cursorColor = ForestGreen
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}