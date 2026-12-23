package id.keuangankeluarga.app.data.repository

import id.keuangankeluarga.app.data.model.*
import id.keuangankeluarga.app.data.remote.FinanceApiService
import id.keuangankeluarga.app.data.remote.NetworkClient

class FinanceRepository(
    private val api: FinanceApiService = NetworkClient.api
) {
    private suspend fun <T> safeCall(block: suspend () -> ApiResponse<T>): Result<T> =
        try {
            val res = block()
            val data = res.data
            if (res.success && data != null) {
                Result.success(data)
            } else {
                Result.failure(Exception(res.message ?: "Respons server kosong."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }

    suspend fun getDashboard(year: Int, month: Int, profileId: String) =
        safeCall { api.getDashboard(year, month, profileId) }

    suspend fun getYearlyRecap(year: Int, profileId: String) =
        safeCall { api.getYearlyRecap(year, profileId) }

    suspend fun listProfiles() =
        safeCall { api.listProfiles() }

    suspend fun createProfile(req: CreateProfileRequest) =
        safeCall { api.createProfile(req) }

    suspend fun updateProfile(id: String, req: UpdateProfileRequest) =
        safeCall { api.updateProfile(id, req) }

    suspend fun deleteProfile(id: String) =
        safeCall { api.deleteProfile(id) }

    suspend fun getMasterBudget() =
        safeCall { api.getMasterBudget() }

    suspend fun listCategories(profileId: String? = null, type: String? = null) =
        safeCall { api.listBudgetCategories(profileId, type) }

    suspend fun createCategory(req: CreateBudgetCategoryRequest) =
        safeCall { api.createBudgetCategory(req) }

    suspend fun updateCategory(id: String, req: UpdateBudgetCategoryRequest) =
        safeCall { api.updateBudgetCategory(id, req) }

    suspend fun deleteCategory(id: String) =
        safeCall { api.deleteBudgetCategory(id) }

    suspend fun listTransactions(
        year: Int? = null,
        month: Int? = null,
        profileId: String? = null,
        type: String? = null,
        category: String? = null,
        search: String? = null
    ) = safeCall {
        api.listTransactions(
            year = year,
            month = month,
            profileId = if (profileId == "ALL") null else profileId,
            type = if (type == "ALL") null else type,
            category = if (category == "ALL") null else category,
            search = search?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun createTransaction(req: CreateTransactionRequest) =
        safeCall { api.createTransaction(req) }

    suspend fun updateTransaction(id: String, req: UpdateTransactionRequest) =
        safeCall { api.updateTransaction(id, req) }

    suspend fun deleteTransaction(id: String) =
        safeCall { api.deleteTransaction(id) }
}
