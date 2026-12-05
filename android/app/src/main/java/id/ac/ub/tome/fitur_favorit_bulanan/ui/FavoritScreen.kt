package id.ac.ub.tome.fitur_favorit_bulanan.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onClickAdd: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 48.dp)
    ) {
        Text("Home")
        Button(onClick = onClickAdd) { Text("+") }
    }
}

@Composable
fun KoleksiScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 48.dp)
    ) {
        Text("Koleksi")
    }
}

@Composable
fun FavoritScreen() {
    Column(
        modifier = Modifier.fillMaxSize().padding(top = 48.dp)
    ) {
        Text("Favorit")
    }
}