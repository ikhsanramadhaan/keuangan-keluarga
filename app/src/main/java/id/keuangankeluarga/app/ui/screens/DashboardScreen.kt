package id.keuangankeluarga.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.keuangankeluarga.app.data.model.DashboardResponseDto
import id.keuangankeluarga.app.ui.components.FormatHelper
import id.keuangankeluarga.app.ui.components.KpiCard
import id.keuangankeluarga.app.ui.components.StatusBadge
import id.keuangankeluarga.app.ui.state.MainUiState
import id.keuangankeluarga.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    uiState: MainUiState,
    onSelectPeriod: (year: Int, month: Int) -> Unit,
    onSelectProfile: (profileId: String) -> Unit,
    onAddTransaction: () -> Unit,
    onOpenYearlyRecap: () -> Unit,
    onOpenMaster: () -> Unit,
    onRefresh: () -> Unit
) {
    val dashboard: DashboardResponseDto? = uiState.dashboard
    var monthExpanded by remember { mutableStateOf(false) }
    var profileExpanded by remember { mutableStateOf(false) }

    val selectedProfileName = if (uiState.selectedProfileId == "ALL") {
        "Gabungan"
    } else {
        uiState.profiles.firstOrNull { it.id == uiState.selectedProfileId }?.name ?: "Gabungan"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Emerald Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EmeraldPrimary)
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Dashboard Budgeting Bulanan",
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${FormatHelper.MONTHS_ID.getOrElse(uiState.selectedMonth - 1) { "November" }} ${uiState.selectedYear}  •  Profil: $selectedProfileName",
                                color = EmeraldSoft,
                                fontSize = 12.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (uiState.isSyncConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                                contentDescription = "Status Sync",
                                tint = if (uiState.isSyncConnected) Color(0xFFA7F3D0) else Color(0xFFE0F2F1).copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                            IconButton(onClick = onRefresh) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Filter Dropdowns: Pilih Bulan & Pilih Profil
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = monthExpanded,
                            onExpandedChange = { monthExpanded = !monthExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = "${FormatHelper.MONTHS_ID[uiState.selectedMonth - 1]} ${uiState.selectedYear}",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pilih Bulan", fontSize = 11.sp, color = EmeraldSoft) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = EmeraldSoftBorder.copy(alpha = 0.6f),
                                    focusedTrailingIconColor = Color.White,
                                    unfocusedTrailingIconColor = EmeraldSoft
                                ),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = monthExpanded,
                                onDismissRequest = { monthExpanded = false }
                            ) {
                                FormatHelper.MONTHS_ID.forEachIndexed { idx, name ->
                                    DropdownMenuItem(
                                        text = { Text("$name ${uiState.selectedYear}") },
                                        onClick = {
                                            monthExpanded = false
                                            onSelectPeriod(uiState.selectedYear, idx + 1)
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = profileExpanded,
                            onExpandedChange = { profileExpanded = !profileExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedProfileName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pilih Profil", fontSize = 11.sp, color = EmeraldSoft) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = profileExpanded) },
                                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.SemiBold),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = EmeraldSoftBorder.copy(alpha = 0.6f),
                                    focusedTrailingIconColor = Color.White,
                                    unfocusedTrailingIconColor = EmeraldSoft
                                ),
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = profileExpanded,
                                onDismissRequest = { profileExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Gabungan (Semua)") },
                                    onClick = {
                                        profileExpanded = false
                                        onSelectProfile("ALL")
                                    }
                                )
                                uiState.profiles.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text("${p.name} (${p.roleLabel})") },
                                        onClick = {
                                            profileExpanded = false
                                            onSelectProfile(p.id)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Quick Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onAddTransaction,
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = EmeraldDark
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Input Transaksi", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onOpenYearlyRecap,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = EmeraldDark,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text("Rekap Tahunan", fontSize = 11.sp, maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onOpenMaster,
                            modifier = Modifier.weight(0.75f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = EmeraldMedium,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text("Master", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Loading / Error States
        if (uiState.isLoading && dashboard == null) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            }
        } else if (uiState.errorMessage != null && dashboard == null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusOverBg)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        color = StatusOverText,
                        modifier = Modifier.padding(16.dp),
                        fontSize = 13.sp
                    )
                }
            }
        }

        if (dashboard != null) {
            val kpi = dashboard.kpi
            // 4 KPI Cards (2 x 2 Grid)
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiCard(
                            title = "Total Pemasukan",
                            value = FormatHelper.rupiah(kpi.totalIncomeActual),
                            subtitle = "Target: ${FormatHelper.rupiah(kpi.totalIncomeTarget)}",
                            accentColor = EmeraldPrimary,
                            valueColor = EmeraldDark,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = "Total Pengeluaran",
                            value = FormatHelper.rupiah(kpi.totalExpenseActual),
                            subtitle = "Anggaran: ${FormatHelper.rupiah(kpi.totalExpenseBudget)}",
                            accentColor = Color(0xFFE11D48),
                            valueColor = Color(0xFFBE123C),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val surplus = kpi.balance >= 0.0
                        KpiCard(
                            title = "Sisa Saldo",
                            value = FormatHelper.rupiah(kpi.balance),
                            subtitle = kpi.balanceStatus,
                            accentColor = if (surplus) Color(0xFF16A34A) else StatusOverText,
                            valueColor = if (surplus) EmeraldDark else StatusOverText,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            title = "Rasio Pengeluaran",
                            value = "${String.format("%.1f", kpi.expenseRatioPercent)}%",
                            subtitle = "Status: ${kpi.footerStatus}",
                            accentColor = if (kpi.expenseRatioPercent >= 100) StatusOverText else if (kpi.expenseRatioPercent >= 80) StatusWarnText else EmeraldPrimary,
                            progressPercent = kpi.expenseRatioPercent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Section 1: Sumber Pemasukan
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmeraldSoft)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "1. Sumber Pemasukan (${dashboard.profileName})",
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        // Header row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmeraldPrimary)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text("Sumber", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.4f))
                            Text("Target", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                            Text("Aktual", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                            Text("Selisih", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        }

                        dashboard.incomeSources.forEachIndexed { idx, row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (idx % 2 == 1) Color(0xFFF8FAFC) else CardWhite)
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = row.categoryName,
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1.4f)
                                )
                                Text(
                                    text = FormatHelper.rupiah(row.target).removePrefix("Rp "),
                                    fontSize = 11.sp,
                                    color = TextSecondary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = FormatHelper.rupiah(row.actual).removePrefix("Rp "),
                                    fontSize = 11.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = FormatHelper.rupiah(row.difference).removePrefix("Rp "),
                                    fontSize = 11.sp,
                                    color = if (row.difference >= 0) StatusAmanText else StatusWarnText,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                        }

                        // Total Pemasukan Footer
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmeraldSoft)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TOTAL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldDark, modifier = Modifier.weight(1.4f))
                            Text(FormatHelper.rupiah(kpi.totalIncomeTarget).removePrefix("Rp "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldDark, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                            Text(FormatHelper.rupiah(kpi.totalIncomeActual).removePrefix("Rp "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldDark, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                            Text(FormatHelper.rupiah(kpi.totalIncomeActual - kpi.totalIncomeTarget).removePrefix("Rp "), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = EmeraldDark, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Section 2: Kategori Pengeluaran
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmeraldSoft)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "2. Kategori Pengeluaran (${dashboard.profileName})",
                                color = EmeraldDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        dashboard.expenseCategories.forEachIndexed { idx, row ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (idx % 2 == 1) Color(0xFFF8FAFC) else CardWhite)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = row.categoryName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusBadge(status = row.status)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Anggaran: ${FormatHelper.rupiah(row.budget)}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Aktual: ${FormatHelper.rupiah(row.actual)}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val barColor = when {
                                        row.usedPercent >= 100.0 -> StatusOverText
                                        row.usedPercent >= 80.0 -> StatusWarnText
                                        else -> EmeraldPrimary
                                    }
                                    LinearProgressIndicator(
                                        progress = { (row.usedPercent.toFloat() / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50)),
                                        color = barColor,
                                        trackColor = Color(0xFFE2E8F0)
                                    )
                                    Text(
                                        text = "${String.format("%.1f", row.usedPercent)}% • Sisa ${FormatHelper.rupiah(row.remaining)}",
                                        fontSize = 11.sp,
                                        color = if (row.remaining >= 0) TextSecondary else StatusOverText,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                            HorizontalDivider(color = BorderLight, thickness = 0.5.dp)
                        }

                        // Footer Total Pengeluaran
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmeraldSoft)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("TOTAL PENGELUARAN", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                Text(
                                    text = "${FormatHelper.rupiah(kpi.totalExpenseActual)} / ${FormatHelper.rupiah(kpi.totalExpenseBudget)}",
                                    fontSize = 11.sp,
                                    color = EmeraldPrimary
                                )
                            }
                            StatusBadge(status = kpi.footerStatus)
                        }
                    }
                }
            }
        }
    }
}
