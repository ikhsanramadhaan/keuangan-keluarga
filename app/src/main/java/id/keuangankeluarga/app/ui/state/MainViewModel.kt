package id.keuangankeluarga.app.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.keuangankeluarga.app.data.model.*
import id.keuangankeluarga.app.data.remote.NetworkClient
import id.keuangankeluarga.app.data.repository.FinanceRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.WebSocket

data class MainUiState(
    val selectedYear: Int = 2026,
    val selectedMonth: Int = 11,
    val selectedProfileId: String = "ALL", // "ALL" = Gabungan
    val profiles: List<ProfileDto> = emptyList(),
    val allCategories: List<BudgetCategoryDto> = emptyList(),
    val dashboard: DashboardResponseDto? = null,
    val masterBudget: MasterBudgetResponseDto? = null,
    val transactions: List<TransactionDto> = emptyList(),
    val yearlyRecap: YearlyRecapResponseDto? = null,
    val editingTransaction: TransactionDto? = null,
    val isLoading: Boolean = false,
    val isSyncConnected: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

class MainViewModel(
    private val repository: FinanceRepository = FinanceRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var syncSocket: WebSocket? = null

    init {
        refreshAll()
        startRealtimeSync()
    }

    private fun startRealtimeSync() {
        syncSocket?.cancel()
        syncSocket = NetworkClient.connectSyncWebSocket(
            onSyncEvent = {
                refreshAll(silent = true)
            },
            onConnectionChanged = { connected ->
                _uiState.update { it.copy(isSyncConnected = connected) }
            }
        )
    }

    fun selectPeriod(year: Int, month: Int) {
        _uiState.update { it.copy(selectedYear = year, selectedMonth = month) }
        refreshAll()
    }

    fun selectProfile(profileId: String) {
        _uiState.update { it.copy(selectedProfileId = profileId) }
        refreshAll()
    }

    fun setEditingTransaction(tx: TransactionDto?) {
        _uiState.update { it.copy(editingTransaction = tx) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun refreshAll(silent: Boolean = false) {
        val state = _uiState.value
        viewModelScope.launch {
            if (!silent) _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val profDef = async { repository.listProfiles() }
            val catDef = async { repository.listCategories() }
            val dashDef = async {
                repository.getDashboard(state.selectedYear, state.selectedMonth, state.selectedProfileId)
            }
            val masterDef = async { repository.getMasterBudget() }
            val txDef = async { repository.listTransactions(year = state.selectedYear) }
            val recapDef = async { repository.getYearlyRecap(state.selectedYear, state.selectedProfileId) }

            val profRes = profDef.await()
            val catRes = catDef.await()
            val dashRes = dashDef.await()
            val masterRes = masterDef.await()
            val txRes = txDef.await()
            val recapRes = recapDef.await()

            val firstError = listOfNotNull(
                profRes.exceptionOrNull()?.message,
                dashRes.exceptionOrNull()?.message,
                masterRes.exceptionOrNull()?.message
            ).firstOrNull()

            _uiState.update { cur ->
                cur.copy(
                    profiles = profRes.getOrElse { cur.profiles },
                    allCategories = catRes.getOrElse { cur.allCategories },
                    dashboard = dashRes.getOrElse { cur.dashboard },
                    masterBudget = masterRes.getOrElse { cur.masterBudget },
                    transactions = txRes.getOrElse { cur.transactions },
                    yearlyRecap = recapRes.getOrElse { cur.yearlyRecap },
                    isLoading = false,
                    errorMessage = firstError
                )
            }
        }
    }

    // -------------------------------------------------------------------------
    // Transactions CRUD
    // -------------------------------------------------------------------------

    fun saveTransaction(
        existingId: String?,
        request: CreateTransactionRequest,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val result = if (existingId == null) {
                repository.createTransaction(request)
            } else {
                repository.updateTransaction(
                    existingId,
                    UpdateTransactionRequest(
                        date = request.date,
                        profileId = request.profileId,
                        categoryId = request.categoryId,
                        categoryName = request.categoryName,
                        type = request.type,
                        description = request.description,
                        paymentMethod = request.paymentMethod,
                        amount = request.amount,
                        notes = request.notes
                    )
                )
            }
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        editingTransaction = null,
                        snackbarMessage = if (existingId == null) "Transaksi berhasil disimpan" else "Transaksi berhasil diperbarui"
                    )
                }
                refreshAll(silent = true)
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal menyimpan transaksi") }
            }
        }
    }

    fun deleteTransaction(id: String) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Transaksi dihapus") }
                    refreshAll(silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal menghapus transaksi") }
                }
        }
    }

    // -------------------------------------------------------------------------
    // Profiles CRUD
    // -------------------------------------------------------------------------

    fun createProfile(name: String, roleLabel: String, colorHex: String) {
        viewModelScope.launch {
            repository.createProfile(CreateProfileRequest(name, roleLabel, colorHex))
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Profil \"$name\" ditambahkan") }
                    refreshAll(silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal menambah profil") }
                }
        }
    }

    fun updateProfile(id: String, name: String, roleLabel: String, colorHex: String) {
        viewModelScope.launch {
            repository.updateProfile(id, UpdateProfileRequest(name, roleLabel, colorHex))
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Profil diperbarui") }
                    refreshAll(silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal memperbarui profil") }
                }
        }
    }

    fun deleteProfile(id: String) {
        viewModelScope.launch {
            repository.deleteProfile(id)
                .onSuccess {
                    val resetId = if (_uiState.value.selectedProfileId == id) "ALL" else _uiState.value.selectedProfileId
                    _uiState.update { it.copy(selectedProfileId = resetId, snackbarMessage = "Profil dihapus") }
                    refreshAll(silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal menghapus profil") }
                }
        }
    }

    // -------------------------------------------------------------------------
    // Budget Categories CRUD
    // -------------------------------------------------------------------------

    fun createCategory(profileId: String, type: String, name: String, amount: Double) {
        viewModelScope.launch {
            repository.createCategory(CreateBudgetCategoryRequest(profileId, type, name, amount))
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Kategori \"$name\" ditambahkan") }
                    refreshAll(silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal menambah kategori") }
                }
        }
    }

    fun updateCategory(id: String, name: String, amount: Double) {
        viewModelScope.launch {
            repository.updateCategory(id, UpdateBudgetCategoryRequest(name = name, budgetAmount = amount))
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Anggaran diperbarui") }
                    refreshAll(silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal memperbarui anggaran") }
                }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCategory(id)
                .onSuccess {
                    _uiState.update { it.copy(snackbarMessage = "Kategori dihapus") }
                    refreshAll(silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(snackbarMessage = err.message ?: "Gagal menghapus kategori") }
                }
        }
    }

    override fun onCleared() {
        syncSocket?.cancel()
        super.onCleared()
    }
}
