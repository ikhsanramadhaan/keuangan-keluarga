package id.keuangankeluarga.app.data.remote

import id.keuangankeluarga.app.BuildConfig
import id.keuangankeluarga.app.data.model.*
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface FinanceApiService {
    @GET("api/dashboard")
    suspend fun getDashboard(
        @Query("year") year: Int,
        @Query("month") month: Int,
        @Query("profileId") profileId: String = "ALL"
    ): ApiResponse<DashboardResponseDto>

    @GET("api/recap/yearly")
    suspend fun getYearlyRecap(
        @Query("year") year: Int,
        @Query("profileId") profileId: String = "ALL"
    ): ApiResponse<YearlyRecapResponseDto>

    @GET("api/profiles")
    suspend fun listProfiles(): ApiResponse<List<ProfileDto>>

    @POST("api/profiles")
    suspend fun createProfile(@Body body: CreateProfileRequest): ApiResponse<ProfileDto>

    @PUT("api/profiles/{id}")
    suspend fun updateProfile(
        @Path("id") id: String,
        @Body body: UpdateProfileRequest
    ): ApiResponse<ProfileDto>

    @DELETE("api/profiles/{id}")
    suspend fun deleteProfile(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("api/master-budget")
    suspend fun getMasterBudget(): ApiResponse<MasterBudgetResponseDto>

    @GET("api/budget-categories")
    suspend fun listBudgetCategories(
        @Query("profileId") profileId: String? = null,
        @Query("type") type: String? = null
    ): ApiResponse<List<BudgetCategoryDto>>

    @POST("api/budget-categories")
    suspend fun createBudgetCategory(
        @Body body: CreateBudgetCategoryRequest
    ): ApiResponse<BudgetCategoryDto>

    @PUT("api/budget-categories/{id}")
    suspend fun updateBudgetCategory(
        @Path("id") id: String,
        @Body body: UpdateBudgetCategoryRequest
    ): ApiResponse<BudgetCategoryDto>

    @DELETE("api/budget-categories/{id}")
    suspend fun deleteBudgetCategory(@Path("id") id: String): ApiResponse<Map<String, String>>

    @GET("api/transactions")
    suspend fun listTransactions(
        @Query("year") year: Int? = null,
        @Query("month") month: Int? = null,
        @Query("profileId") profileId: String? = null,
        @Query("type") type: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): ApiResponse<List<TransactionDto>>

    @POST("api/transactions")
    suspend fun createTransaction(
        @Body body: CreateTransactionRequest
    ): ApiResponse<TransactionDto>

    @PUT("api/transactions/{id}")
    suspend fun updateTransaction(
        @Path("id") id: String,
        @Body body: UpdateTransactionRequest
    ): ApiResponse<TransactionDto>

    @DELETE("api/transactions/{id}")
    suspend fun deleteTransaction(@Path("id") id: String): ApiResponse<Map<String, String>>
}

object NetworkClient {
    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
            else HttpLoggingInterceptor.Level.NONE
        }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    val api: FinanceApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(FinanceApiService::class.java)
    }

    fun connectSyncWebSocket(
        onSyncEvent: (SyncEventDto) -> Unit,
        onConnectionChanged: (Boolean) -> Unit
    ): WebSocket {
        val request = Request.Builder()
            .url(BuildConfig.WS_URL)
            .build()
        return okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                onConnectionChanged(true)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching {
                    val evt = json.decodeFromString<SyncEventDto>(text)
                    if (evt.entity != "SYSTEM") {
                        onSyncEvent(evt)
                    }
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                onConnectionChanged(false)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                onConnectionChanged(false)
            }
        })
    }
}
