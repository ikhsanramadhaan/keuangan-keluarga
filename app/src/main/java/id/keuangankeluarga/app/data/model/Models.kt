package id.keuangankeluarga.app.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean = true,
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class ProfileDto(
    val id: String,
    val name: String,
    val roleLabel: String = "Anggota",
    val colorHex: String = "#00695C",
    val isActive: Boolean = true,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class CreateProfileRequest(
    val name: String,
    val roleLabel: String = "Anggota",
    val colorHex: String = "#00695C"
)

@Serializable
data class UpdateProfileRequest(
    val name: String? = null,
    val roleLabel: String? = null,
    val colorHex: String? = null,
    val isActive: Boolean? = null
)

@Serializable
data class BudgetCategoryDto(
    val id: String,
    val profileId: String,
    val profileName: String = "",
    val type: String, // INCOME | EXPENSE
    val name: String,
    val budgetAmount: Double = 0.0,
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)

@Serializable
data class CreateBudgetCategoryRequest(
    val profileId: String,
    val type: String,
    val name: String,
    val budgetAmount: Double = 0.0,
    val sortOrder: Int = 0
)

@Serializable
data class UpdateBudgetCategoryRequest(
    val name: String? = null,
    val budgetAmount: Double? = null,
    val sortOrder: Int? = null,
    val isActive: Boolean? = null
)

@Serializable
data class TransactionDto(
    val id: String,
    val date: String,
    val periodYear: Int,
    val periodMonth: Int,
    val periodLabel: String,
    val profileId: String,
    val profileName: String,
    val categoryId: String? = null,
    val categoryName: String,
    val type: String, // INCOME | EXPENSE
    val description: String,
    val paymentMethod: String,
    val amount: Double,
    val notes: String? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

@Serializable
data class CreateTransactionRequest(
    val date: String,
    val profileId: String,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val type: String,
    val description: String,
    val paymentMethod: String = "Transfer Bank",
    val amount: Double,
    val notes: String? = null
)

@Serializable
data class UpdateTransactionRequest(
    val date: String? = null,
    val profileId: String? = null,
    val categoryId: String? = null,
    val categoryName: String? = null,
    val type: String? = null,
    val description: String? = null,
    val paymentMethod: String? = null,
    val amount: Double? = null,
    val notes: String? = null
)

@Serializable
data class IncomeLineDto(
    val categoryId: String? = null,
    val categoryName: String,
    val profileId: String? = null,
    val profileName: String = "",
    val target: Double = 0.0,
    val actual: Double = 0.0,
    val difference: Double = 0.0
)

@Serializable
data class ExpenseLineDto(
    val categoryId: String? = null,
    val categoryName: String,
    val profileId: String? = null,
    val profileName: String = "",
    val budget: Double = 0.0,
    val actual: Double = 0.0,
    val remaining: Double = 0.0,
    val usedPercent: Double = 0.0,
    val status: String = "Aman"
)

@Serializable
data class DashboardKpiDto(
    val totalIncomeActual: Double = 0.0,
    val totalIncomeTarget: Double = 0.0,
    val totalExpenseActual: Double = 0.0,
    val totalExpenseBudget: Double = 0.0,
    val balance: Double = 0.0,
    val balanceStatus: String = "Surplus / Aman",
    val expenseRatioPercent: Double = 0.0,
    val footerStatus: String = "Terkendali"
)

@Serializable
data class DashboardResponseDto(
    val year: Int,
    val month: Int,
    val periodLabel: String,
    val profileId: String,
    val profileName: String,
    val kpi: DashboardKpiDto,
    val incomeSources: List<IncomeLineDto> = emptyList(),
    val expenseCategories: List<ExpenseLineDto> = emptyList(),
    val updatedAt: String = ""
)

@Serializable
data class ProfileBudgetSummaryDto(
    val profileId: String,
    val profileName: String,
    val roleLabel: String = "Anggota",
    val colorHex: String = "#00695C",
    val totalIncomeTarget: Double = 0.0,
    val totalExpenseBudget: Double = 0.0,
    val estimatedSurplus: Double = 0.0,
    val expenseRatioPercent: Double = 0.0,
    val incomeCategories: List<BudgetCategoryDto> = emptyList(),
    val expenseCategories: List<BudgetCategoryDto> = emptyList()
)

@Serializable
data class MasterBudgetResponseDto(
    val profiles: List<ProfileBudgetSummaryDto> = emptyList(),
    val combinedIncomeTarget: Double = 0.0,
    val combinedExpenseBudget: Double = 0.0,
    val combinedEstimatedSurplus: Double = 0.0,
    val combinedExpenseRatioPercent: Double = 0.0
)

@Serializable
data class MonthlyCashFlowDto(
    val month: Int,
    val monthName: String,
    val monthShort: String,
    val income: Double = 0.0,
    val expense: Double = 0.0,
    val surplus: Double = 0.0,
    val expenseRatioPercent: Double = 0.0
)

@Serializable
data class ProfileYearlyBreakdownDto(
    val profileId: String,
    val profileName: String,
    val colorHex: String = "#00695C",
    val months: List<MonthlyCashFlowDto> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalSurplus: Double = 0.0,
    val expenseRatioPercent: Double = 0.0
)

@Serializable
data class YearlyRecapResponseDto(
    val year: Int,
    val profileId: String,
    val profileName: String,
    val months: List<MonthlyCashFlowDto> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalSurplus: Double = 0.0,
    val expenseRatioPercent: Double = 0.0,
    val profileBreakdowns: List<ProfileYearlyBreakdownDto> = emptyList()
)

@Serializable
data class SyncEventDto(
    val entity: String = "",
    val action: String = "",
    val entityId: String? = null,
    val timestamp: String = ""
)
