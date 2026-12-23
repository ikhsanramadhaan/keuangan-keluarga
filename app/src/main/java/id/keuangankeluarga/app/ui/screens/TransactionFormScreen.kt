package id.keuangankeluarga.app.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.keuangankeluarga.app.data.model.CreateTransactionRequest
import id.keuangankeluarga.app.ui.components.FormatHelper
import id.keuangankeluarga.app.ui.state.MainUiState
import id.keuangankeluarga.app.ui.theme.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionFormScreen(
    uiState: MainUiState,
    onSave: (existingId: String?, request: CreateTransactionRequest) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val editing = uiState.editingTransaction

    var dateStr by remember(editing) {
        mutableStateOf(
            editing?.date ?: String.format(
                "%04d-%02d-%02d",
                uiState.selectedYear,
                uiState.selectedMonth,
                15
            )
        )
    }
    var selectedProfileId by remember(editing, uiState.profiles) {
        mutableStateOf(
            editing?.profileId
                ?: uiState.selectedProfileId.takeIf { it != "ALL" }
                ?: uiState.profiles.firstOrNull()?.id.orEmpty()
        )
    }
    var type by remember(editing) { mutableStateOf(editing?.type ?: "EXPENSE") }
    var selectedCategoryId by remember(editing) { mutableStateOf(editing?.categoryId) }
    var selectedCategoryName by remember(editing) { mutableStateOf(editing?.categoryName.orEmpty()) }
    var description by remember(editing) { mutableStateOf(editing?.description.orEmpty()) }
    var paymentMethod by remember(editing) { mutableStateOf(editing?.paymentMethod ?: "Transfer Bank") }
    var amountDigits by remember(editing) {
        mutableStateOf(editing?.amount?.toLong()?.toString().orEmpty())
    }
    var notes by remember(editing) { mutableStateOf(editing?.notes.orEmpty()) }

    var profileExpanded by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val availableCategories = remember(uiState.allCategories, selectedProfileId, type) {
        uiState.allCategories.filter {
            it.profileId == selectedProfileId && it.type == type && it.isActive
        }
    }

    LaunchedEffect(availableCategories) {
        val currentMatch = availableCategories.firstOrNull {
            it.id == selectedCategoryId || it.name.equals(selectedCategoryName, ignoreCase = true)
        }
        if (currentMatch != null) {
            selectedCategoryId = currentMatch.id
            selectedCategoryName = currentMatch.name
        } else if (availableCategories.isNotEmpty() && editing == null) {
            selectedCategoryId = availableCategories.first().id
            selectedCategoryName = availableCategories.first().name
        }
    }

    val periodLabel = FormatHelper.periodLabelFromDate(dateStr)
    val selectedProfileName = uiState.profiles.firstOrNull { it.id == selectedProfileId }?.name.orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (editing == null) "Input Transaksi" else "Edit Transaksi",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (validationError != null) {
                Card(colors = CardDefaults.cardColors(containerColor = StatusOverBg)) {
                    Text(
                        text = validationError!!,
                        color = StatusOverText,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 13.sp
                    )
                }
            }

            // Tipe Switcher
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("EXPENSE" to "Pengeluaran", "INCOME" to "Pemasukan").forEach { (key, label) ->
                    val active = type == key
                    Button(
                        onClick = { type = key },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when {
                                active && key == "INCOME" -> EmeraldPrimary
                                active && key == "EXPENSE" -> Color(0xFFE11D48)
                                else -> Color.White
                            },
                            contentColor = if (active) Color.White else TextSecondary
                        )
                    ) {
                        Text(label, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Tanggal & Bulan/Periode Otomatis
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = dateStr,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Tanggal") },
                        trailingIcon = {
                            Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih tanggal", tint = EmeraldPrimary)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = EmeraldPrimary
                        )
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable {
                                val parsed = runCatching { LocalDate.parse(dateStr) }.getOrDefault(LocalDate.now())
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        dateStr = String.format("%04d-%02d-%02d", y, m + 1, d)
                                    },
                                    parsed.year,
                                    parsed.monthValue - 1,
                                    parsed.dayOfMonth
                                ).show()
                            }
                    )
                }

                OutlinedTextField(
                    value = periodLabel,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Bulan / Periode") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = EmeraldSoft.copy(alpha = 0.4f),
                        unfocusedContainerColor = EmeraldSoft.copy(alpha = 0.4f),
                        focusedBorderColor = EmeraldPrimary
                    )
                )
            }

            // Pemilik Dropdown
            ExposedDropdownMenuBox(
                expanded = profileExpanded,
                onExpandedChange = { profileExpanded = !profileExpanded }
            ) {
                OutlinedTextField(
                    value = selectedProfileName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pemilik Profil") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = profileExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = EmeraldPrimary
                    )
                )
                ExposedDropdownMenu(expanded = profileExpanded, onDismissRequest = { profileExpanded = false }) {
                    uiState.profiles.forEach { p ->
                        DropdownMenuItem(
                            text = { Text("${p.name} (${p.roleLabel})") },
                            onClick = {
                                selectedProfileId = p.id
                                profileExpanded = false
                            }
                        )
                    }
                }
            }

            // Kategori Dropdown (Otomatis dari Master Anggaran)
            if (availableCategories.isNotEmpty()) {
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategoryName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori (Master Anggaran)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = EmeraldPrimary
                        )
                    )
                    ExposedDropdownMenu(expanded = categoryExpanded, onDismissRequest = { categoryExpanded = false }) {
                        availableCategories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text("${cat.name} (${FormatHelper.rupiah(cat.budgetAmount)})") },
                                onClick = {
                                    selectedCategoryId = cat.id
                                    selectedCategoryName = cat.name
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = selectedCategoryName,
                    onValueChange = { selectedCategoryName = it; selectedCategoryId = null },
                    label = { Text("Kategori") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = EmeraldPrimary
                    )
                )
            }

            // Deskripsi
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Deskripsi (cth: Gajian November, Bayar Hape)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = EmeraldPrimary
                )
            )

            // Jumlah Rupiah
            val numericAmount = amountDigits.toDoubleOrNull() ?: 0.0
            OutlinedTextField(
                value = amountDigits,
                onValueChange = { amountDigits = it.filter { ch -> ch.isDigit() } },
                label = { Text("Jumlah (Rp)") },
                prefix = { Text("Rp ", color = EmeraldPrimary, fontWeight = FontWeight.Bold) },
                supportingText = {
                    if (numericAmount > 0) Text(FormatHelper.rupiah(numericAmount), color = EmeraldPrimary)
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = EmeraldPrimary
                )
            )

            // Metode Pembayaran
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Metode Pembayaran", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FormatHelper.PAYMENT_METHODS.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(method, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldSoft,
                                selectedLabelColor = EmeraldDark
                            )
                        )
                    }
                }
            }

            // Catatan (opsional)
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (Opsional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = EmeraldPrimary
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    validationError = when {
                        selectedProfileId.isBlank() -> "Pilih pemilik profil terlebih dahulu."
                        selectedCategoryName.isBlank() -> "Pilih kategori transaksi."
                        description.isBlank() -> "Deskripsi transaksi wajib diisi."
                        numericAmount <= 0.0 -> "Jumlah harus lebih besar dari Rp 0."
                        else -> null
                    }
                    if (validationError == null) {
                        onSave(
                            editing?.id,
                            CreateTransactionRequest(
                                date = dateStr,
                                profileId = selectedProfileId,
                                categoryId = selectedCategoryId,
                                categoryName = selectedCategoryName.trim(),
                                type = type,
                                description = description.trim(),
                                paymentMethod = paymentMethod,
                                amount = numericAmount,
                                notes = notes.trim().takeIf { it.isNotEmpty() }
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Text(
                    if (editing == null) "Simpan Transaksi" else "Simpan Perubahan",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
