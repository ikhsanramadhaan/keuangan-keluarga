package id.keuangankeluarga.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.keuangankeluarga.app.data.model.BudgetCategoryDto
import id.keuangankeluarga.app.data.model.ProfileBudgetSummaryDto
import id.keuangankeluarga.app.ui.components.FormatHelper
import id.keuangankeluarga.app.ui.state.MainUiState
import id.keuangankeluarga.app.ui.theme.*

@Composable
fun MasterBudgetScreen(
    uiState: MainUiState,
    onCreateProfile: (name: String, role: String, colorHex: String) -> Unit,
    onUpdateProfile: (id: String, name: String, role: String, colorHex: String) -> Unit,
    onDeleteProfile: (id: String) -> Unit,
    onCreateCategory: (profileId: String, type: String, name: String, amount: Double) -> Unit,
    onUpdateCategory: (id: String, name: String, amount: Double) -> Unit,
    onDeleteCategory: (id: String) -> Unit
) {
    val master = uiState.masterBudget
    val profiles = master?.profiles.orEmpty()
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Ringkasan, 1=Pemasukan, 2=Pengeluaran, 3=Profil
    var activeProfileId by remember(profiles) {
        mutableStateOf(profiles.firstOrNull()?.profileId.orEmpty())
    }
    val activeProfile: ProfileBudgetSummaryDto? =
        profiles.firstOrNull { it.profileId == activeProfileId } ?: profiles.firstOrNull()

    // Dialog states
    var showProfileDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<ProfileBudgetSummaryDto?>(null) }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var categoryDialogType by remember { mutableStateOf("INCOME") }
    var editingCategory by remember { mutableStateOf<BudgetCategoryDto?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(EmeraldPrimary)
                .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 0.dp)
        ) {
            Text(
                text = "Master Anggaran Bulanan",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Kelola Profil, Sumber Pemasukan & Kategori Pengeluaran",
                color = EmeraldSoft,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            val tabs = listOf("Ringkasan", "Pemasukan", "Pengeluaran", "Profil")
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = Color.White,
                edgePadding = 0.dp
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, fontSize = 13.sp, fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        // Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                // Tab 0: Ringkasan Anggaran Bulanan (Perbandingan antar profil & Gabungan)
                0 -> {
                    if (master != null) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, EmeraldSoftBorder, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = EmeraldSoft)
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("GABUNGAN KELUARGA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Target Pemasukan", fontSize = 12.sp, color = EmeraldDark)
                                        Text(FormatHelper.rupiah(master.combinedIncomeTarget), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Total Anggaran Pengeluaran", fontSize = 12.sp, color = EmeraldDark)
                                        Text(FormatHelper.rupiah(master.combinedExpenseBudget), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Estimasi Surplus / Defisit", fontSize = 12.sp, color = EmeraldDark)
                                        Text(
                                            FormatHelper.rupiah(master.combinedEstimatedSurplus),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (master.combinedEstimatedSurplus >= 0) StatusAmanText else StatusOverText
                                        )
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Rasio Pengeluaran", fontSize = 12.sp, color = EmeraldDark)
                                        Text("${String.format("%.1f", master.combinedExpenseRatioPercent)}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldDark)
                                    }
                                }
                            }
                        }

                        items(master.profiles, key = { it.profileId }) { p ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CardWhite)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(FormatHelper.parseColor(p.colorHex))
                                        )
                                        Text("${p.profileName} (${p.roleLabel})", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                                    }
                                    HorizontalDivider(color = BorderLight)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Target Pemasukan", fontSize = 12.sp, color = TextSecondary)
                                        Text(FormatHelper.rupiah(p.totalIncomeTarget), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = StatusAmanText)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Anggaran Pengeluaran", fontSize = 12.sp, color = TextSecondary)
                                        Text(FormatHelper.rupiah(p.totalExpenseBudget), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Estimasi Surplus/Defisit", fontSize = 12.sp, color = TextSecondary)
                                        Text(
                                            FormatHelper.rupiah(p.estimatedSurplus),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (p.estimatedSurplus >= 0) EmeraldPrimary else StatusOverText
                                        )
                                    }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Rasio Pengeluaran", fontSize = 12.sp, color = TextSecondary)
                                        Text("${String.format("%.1f", p.expenseRatioPercent)}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 1 (Sumber Pemasukan) & Tab 2 (Kategori Pengeluaran)
                1, 2 -> {
                    val isIncome = selectedTab == 1
                    val catType = if (isIncome) "INCOME" else "EXPENSE"

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(profiles) { p ->
                                FilterChip(
                                    selected = activeProfile?.profileId == p.profileId,
                                    onClick = { activeProfileId = p.profileId },
                                    label = { Text(p.profileName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = EmeraldPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    if (activeProfile != null) {
                        val cats = if (isIncome) activeProfile.incomeCategories else activeProfile.expenseCategories
                        val total = if (isIncome) activeProfile.totalIncomeTarget else activeProfile.totalExpenseBudget

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        "${if (isIncome) "Sumber Pemasukan" else "Kategori Pengeluaran"} — ${activeProfile.profileName}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextPrimary
                                    )
                                    Text("Total: ${FormatHelper.rupiah(total)}", fontSize = 12.sp, color = EmeraldPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = {
                                        editingCategory = null
                                        categoryDialogType = catType
                                        showCategoryDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Tambah", fontSize = 12.sp)
                                }
                            }
                        }

                        items(cats, key = { it.id }) { cat ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderLight, RoundedCornerShape(12.dp)),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardWhite)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(cat.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                        Text(FormatHelper.rupiah(cat.budgetAmount), fontSize = 12.sp, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingCategory = cat
                                            categoryDialogType = cat.type
                                            showCategoryDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusOverText, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Tab 3: Profil Dinamis CRUD
                3 -> {
                    item {
                        Button(
                            onClick = {
                                editingProfile = null
                                showProfileDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tambah Profil Anggota Keluarga Baru")
                        }
                    }

                    items(profiles, key = { it.profileId }) { p ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderLight, RoundedCornerShape(14.dp)),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(FormatHelper.parseColor(p.colorHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(p.profileName.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Column {
                                        Text(p.profileName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextPrimary)
                                        Text(p.roleLabel, fontSize = 12.sp, color = TextSecondary)
                                    }
                                }
                                Row {
                                    IconButton(onClick = {
                                        editingProfile = p
                                        showProfileDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = EmeraldPrimary)
                                    }
                                    IconButton(onClick = { onDeleteProfile(p.profileId) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = StatusOverText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add / Edit Profile Dialog
    if (showProfileDialog) {
        var name by remember(editingProfile) { mutableStateOf(editingProfile?.profileName.orEmpty()) }
        var role by remember(editingProfile) { mutableStateOf(editingProfile?.roleLabel ?: "Anggota") }
        var color by remember(editingProfile) { mutableStateOf(editingProfile?.colorHex ?: "#00897B") }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text(if (editingProfile == null) "Tambah Profil Baru" else "Edit Profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Profil") }, singleLine = true)
                    OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Peran (Suami/Istri/Anak)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val ep = editingProfile
                            if (ep == null) onCreateProfile(name.trim(), role.trim().ifEmpty { "Anggota" }, color)
                            else onUpdateProfile(ep.profileId, name.trim(), role.trim().ifEmpty { "Anggota" }, color)
                            showProfileDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showProfileDialog = false }) { Text("Batal") } }
        )
    }

    // Add / Edit Category Dialog
    if (showCategoryDialog && activeProfile != null) {
        var name by remember(editingCategory) { mutableStateOf(editingCategory?.name.orEmpty()) }
        var amountDigits by remember(editingCategory) {
            mutableStateOf(editingCategory?.budgetAmount?.toLong()?.toString().orEmpty())
        }

        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = {
                Text(
                    if (editingCategory == null) {
                        "Tambah ${if (categoryDialogType == "INCOME") "Sumber Pemasukan" else "Kategori Pengeluaran"}"
                    } else "Edit Anggaran"
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Kategori") }, singleLine = true)
                    OutlinedTextField(
                        value = amountDigits,
                        onValueChange = { amountDigits = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Nominal Target / Anggaran (Rp)") },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            val amt = amountDigits.toDoubleOrNull() ?: 0.0
                            val ec = editingCategory
                            if (ec == null) onCreateCategory(activeProfile.profileId, categoryDialogType, name.trim(), amt)
                            else onUpdateCategory(ec.id, name.trim(), amt)
                            showCategoryDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showCategoryDialog = false }) { Text("Batal") } }
        )
    }
}
