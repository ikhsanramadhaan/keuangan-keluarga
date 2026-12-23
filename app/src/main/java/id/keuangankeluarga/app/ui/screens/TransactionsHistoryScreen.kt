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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.keuangankeluarga.app.data.model.TransactionDto
import id.keuangankeluarga.app.ui.components.FormatHelper
import id.keuangankeluarga.app.ui.state.MainUiState
import id.keuangankeluarga.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsHistoryScreen(
    uiState: MainUiState,
    onAdd: () -> Unit,
    onEdit: (TransactionDto) -> Unit,
    onDelete: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filterMonth by remember { mutableStateOf<Int?>(uiState.selectedMonth) }
    var filterProfileId by remember { mutableStateOf(uiState.selectedProfileId) }
    var filterType by remember { mutableStateOf("ALL") }
    var filterCategory by remember { mutableStateOf("ALL") }

    var monthExpanded by remember { mutableStateOf(false) }
    var profileExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<TransactionDto?>(null) }

    val uniqueCategories = remember(uiState.allCategories, uiState.transactions) {
        buildSet {
            uiState.allCategories.forEach { add(it.name) }
            uiState.transactions.forEach { add(it.categoryName) }
        }.sorted()
    }

    val filtered = remember(uiState.transactions, search, filterMonth, filterProfileId, filterType, filterCategory) {
        val q = search.trim().lowercase()
        uiState.transactions.filter { tx ->
            if (filterMonth != null && tx.periodMonth != filterMonth) return@filter false
            if (filterProfileId != "ALL" && tx.profileId != filterProfileId) return@filter false
            if (filterType != "ALL" && tx.type != filterType) return@filter false
            if (filterCategory != "ALL" && tx.categoryName != filterCategory) return@filter false
            if (q.isNotEmpty()) {
                val match = tx.description.lowercase().contains(q) ||
                    tx.categoryName.lowercase().contains(q) ||
                    (tx.notes?.lowercase()?.contains(q) == true)
                if (!match) return@filter false
            }
            true
        }
    }

    val totalIn = filtered.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalOut = filtered.filter { it.type == "EXPENSE" }.sumOf { it.amount }

    val monthLabel = filterMonth?.let { FormatHelper.MONTHS_ID[it - 1] } ?: "Semua Bulan"
    val profileLabel = if (filterProfileId == "ALL") "Gabungan"
    else uiState.profiles.firstOrNull { it.id == filterProfileId }?.name ?: "Gabungan"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Header & Filters
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmeraldPrimary)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat Transaksi",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(
                    onClick = onAdd,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.White,
                        contentColor = EmeraldDark
                    ),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Cari deskripsi / kategori...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = EmeraldDark,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = monthExpanded,
                    onExpandedChange = { monthExpanded = !monthExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = monthLabel,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(monthExpanded) },
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = EmeraldSoftBorder.copy(alpha = 0.6f),
                            focusedTrailingIconColor = Color.White,
                            unfocusedTrailingIconColor = EmeraldSoft
                        ),
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = monthExpanded, onDismissRequest = { monthExpanded = false }) {
                        DropdownMenuItem(text = { Text("Semua Bulan") }, onClick = { filterMonth = null; monthExpanded = false })
                        FormatHelper.MONTHS_ID.forEachIndexed { idx, name ->
                            DropdownMenuItem(text = { Text(name) }, onClick = { filterMonth = idx + 1; monthExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = profileExpanded,
                    onExpandedChange = { profileExpanded = !profileExpanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = profileLabel,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(profileExpanded) },
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.White,
                            unfocusedBorderColor = EmeraldSoftBorder.copy(alpha = 0.6f),
                            focusedTrailingIconColor = Color.White,
                            unfocusedTrailingIconColor = EmeraldSoft
                        ),
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = profileExpanded, onDismissRequest = { profileExpanded = false }) {
                        DropdownMenuItem(text = { Text("Gabungan") }, onClick = { filterProfileId = "ALL"; profileExpanded = false })
                        uiState.profiles.forEach { p ->
                            DropdownMenuItem(text = { Text(p.name) }, onClick = { filterProfileId = p.id; profileExpanded = false })
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("ALL" to "Semua", "INCOME" to "Masuk", "EXPENSE" to "Keluar").forEach { (k, lbl) ->
                    FilterChip(
                        selected = filterType == k,
                        onClick = { filterType = k },
                        label = { Text(lbl, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color.White,
                            selectedLabelColor = EmeraldDark,
                            containerColor = EmeraldDark.copy(alpha = 0.5f),
                            labelColor = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    AssistChip(
                        onClick = { categoryExpanded = true },
                        label = { Text(if (filterCategory == "ALL") "Kategori" else filterCategory.take(10), fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = EmeraldSoft, labelColor = EmeraldDark),
                        modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        DropdownMenuItem(text = { Text("Semua Kategori") }, onClick = { filterCategory = "ALL"; categoryExpanded = false })
                        uniqueCategories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = { filterCategory = cat; categoryExpanded = false })
                        }
                    }
                }
            }
        }

        // Summary Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmeraldSoft)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("${filtered.size} transaksi", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = EmeraldDark)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("+${FormatHelper.rupiah(totalIn)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StatusAmanText)
                Text("-${FormatHelper.rupiah(totalOut)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = StatusOverText)
            }
        }

        // List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Text("Tidak ada transaksi sesuai filter.", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            } else {
                items(filtered, key = { it.id }) { tx ->
                    val isIncome = tx.type == "INCOME"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderLight, RoundedCornerShape(14.dp)),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.description, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    Text(
                                        "${tx.categoryName} • ${tx.profileName} • ${tx.paymentMethod}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = "${if (isIncome) "+" else "-"}${FormatHelper.rupiah(tx.amount)}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIncome) EmeraldPrimary else Color(0xFFE11D48)
                                )
                            }
                            if (!tx.notes.isNullOrBlank()) {
                                Text(tx.notes, fontSize = 11.sp, color = TextSecondary)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${tx.date} (${tx.periodLabel})", fontSize = 11.sp, color = TextSecondary)
                                Row {
                                    IconButton(onClick = { onEdit(tx) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { deleteCandidate = tx }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusOverText, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Hapus Transaksi?") },
            text = { Text("Yakin ingin menghapus \"${target.description}\" (${FormatHelper.rupiah(target.amount)})?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDelete(target.id)
                        deleteCandidate = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusOverText)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Batal") }
            }
        )
    }
}
