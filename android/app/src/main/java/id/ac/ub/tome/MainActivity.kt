package id.ac.ub.tome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import id.ac.ub.tome.fitur_progres_halaman.ui.ProgresScreen
import id.ac.ub.tome.navigation.TomeNavGraph
import id.ac.ub.tome.ui.theme.TOMETheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TOMETheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TomeNavGraph()
                }
            }
        }
    }
}