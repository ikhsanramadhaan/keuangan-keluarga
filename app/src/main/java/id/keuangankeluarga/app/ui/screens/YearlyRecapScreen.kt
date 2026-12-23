package id.keuangankeluarga.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.keuangankeluarga.app.ui.components.FormatHelper
import id.keuangankeluarga.app.ui.state.MainUiState
import id.keuangankeluarga.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearlyRecapScreen(
    uiState: MainUiState,
    onBack: () -> Unit
) {
    val recap = uiState.yearlyRecap

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Rekap Tahunan ${uiState.selectedYear}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        recap?.let {
                            Text("Profil: ${it.profileName}", color = EmeraldSoft, fontSize = 12.sp)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EmeraldPrimary)
            )
        },
        containerColor = AppBackground
    ) { padding ->
        if (recap == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                CircularProgressIndicator(color = EmeraldPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, EmeraldSoftBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = EmeraldSoft),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("RINGKASAN TAHUN ${recap.year}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Pemasukan", fontSize = 12.sp, color = EmeraldDark)
                                Text(FormatHelper.rupiah(recap.totalIncome), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = StatusAmanText)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Pengeluaran", fontSize = 12.sp, color = EmeraldDark)
                                Text(FormatHelper.rupiah(recap.totalExpense), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = StatusOverText)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Surplus / Defisit", fontSize = 12.sp, color = EmeraldDark)
                                Text(
                                    FormatHelper.rupiah(recap.totalSurplus),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (recap.totalSurplus >= 0) EmeraldDark else StatusOverText
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Rasio Pengeluaran", fontSize = 12.sp, color = EmeraldDark)
                                Text("${String.format("%.1f", recap.expenseRatioPercent)}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmeraldPrimary, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text("Bulan", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.1f))
                        Text("Masuk", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text("Keluar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text("Saldo", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    }
                }

                items(recap.months) { m ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (m.month % 2 == 0) Color(0xFFF8FAFC) else CardWhite)
                            .border(0.5.dp, BorderLight)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(m.monthName, fontSize = 12.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.1f))
                        Text(FormatHelper.rupiah(m.income).removePrefix("Rp "), fontSize = 11.sp, color = StatusAmanText, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text(FormatHelper.rupiah(m.expense).removePrefix("Rp "), fontSize = 11.sp, color = StatusOverText, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text(
                            FormatHelper.rupiah(m.surplus).removePrefix("Rp "),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (m.surplus >= 0) EmeraldDark else StatusOverText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
