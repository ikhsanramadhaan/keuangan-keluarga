package id.keuangankeluarga.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.keuangankeluarga.app.ui.navigation.AppNavigation
import id.keuangankeluarga.app.ui.theme.KeuanganKeluargaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KeuanganKeluargaTheme {
                AppNavigation()
            }
        }
    }
}
