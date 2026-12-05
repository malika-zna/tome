package id.ac.ub.tome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import id.ac.ub.tome.fitur_buka_riwayat.ui.LastReadScreen
import id.ac.ub.tome.fitur_buka_riwayat.ui.RiwayatScreen
import id.ac.ub.tome.fitur_progres_halaman.ui.ReadingProgressScreen
import id.ac.ub.tome.fitur_tambah.ui.TambahScreen
import id.ac.ub.tome.ui.theme.TOMETheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TOMETheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TambahScreen (

                    )
                }
            }
        }
    }
}