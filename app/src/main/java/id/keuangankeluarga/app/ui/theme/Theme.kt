package id.keuangankeluarga.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF00695C)
val EmeraldDark = Color(0xFF004D40)
val EmeraldMedium = Color(0xFF00897B)
val EmeraldSoft = Color(0xFFE0F2F1)
val EmeraldSoftBorder = Color(0xFFB2DFDB)
val AppBackground = Color(0xFFF4F7F6)
val CardWhite = Color(0xFFFFFFFF)
val TextPrimary = Color(0xFF1E293B)
val TextSecondary = Color(0xFF64748B)
val BorderLight = Color(0xFFE2E8F0)

val StatusAmanBg = Color(0xFFE8F5E9)
val StatusAmanText = Color(0xFF1B5E20)
val StatusWarnBg = Color(0xFFFFF8E1)
val StatusWarnText = Color(0xFFE65100)
val StatusOverBg = Color(0xFFFFEBEE)
val StatusOverText = Color(0xFFB71C1C)

private val AppColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDark,
    secondary = EmeraldMedium,
    onSecondary = Color.White,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = CardWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFECEFF1),
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    error = Color(0xFFC62828),
    onError = Color.White
)

@Composable
fun KeuanganKeluargaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        content = content
    )
}
