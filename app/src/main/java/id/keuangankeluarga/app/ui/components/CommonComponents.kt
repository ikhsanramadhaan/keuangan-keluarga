package id.keuangankeluarga.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.keuangankeluarga.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

object FormatHelper {
    val MONTHS_ID = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    val PAYMENT_METHODS = listOf("Transfer Bank", "QRIS", "Tunai", "E-Wallet")

    private val nf = NumberFormat.getIntegerInstance(Locale("in", "ID"))

    fun rupiah(amount: Double): String {
        val rounded = amount.roundToLong()
        val body = nf.format(abs(rounded))
        return if (rounded < 0) "-Rp $body" else "Rp $body"
    }

    fun periodLabelFromDate(dateStr: String): String {
        val parts = dateStr.split("-")
        if (parts.size < 2) return ""
        val y = parts[0].toIntOrNull() ?: return ""
        val m = parts[1].toIntOrNull() ?: return ""
        if (m !in 1..12) return ""
        return "${MONTHS_ID[m - 1]} $y"
    }

    fun parseColor(hex: String): Color =
        runCatching { Color(android.graphics.Color.parseColor(hex)) }
            .getOrDefault(EmeraldPrimary)
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val s = status.lowercase()
    val (bg, fg) = when {
        s.contains("over") -> StatusOverBg to StatusOverText
        s.contains("mendekati") || s.contains("waspada") -> StatusWarnBg to StatusWarnText
        else -> StatusAmanBg to StatusAmanText
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = status,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    accentColor: Color,
    valueColor: Color = TextPrimary,
    progressPercent: Double? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(accentColor)
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = title.uppercase(),
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = value,
                    color = valueColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                if (progressPercent != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val barColor = when {
                        progressPercent >= 100.0 -> StatusOverText
                        progressPercent >= 80.0 -> StatusWarnText
                        else -> EmeraldPrimary
                    }
                    LinearProgressIndicator(
                        progress = { (progressPercent.toFloat() / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = barColor,
                        trackColor = EmeraldSoft
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
