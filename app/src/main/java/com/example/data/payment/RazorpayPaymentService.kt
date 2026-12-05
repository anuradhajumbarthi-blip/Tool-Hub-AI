package com.example.data.payment

import com.example.BuildConfig
import com.example.data.model.BillingCycle
import com.example.data.model.PlanTier
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

enum class EligiblePaymentMethod(val label: String, val razorpayMethodKey: String) {
    UPI("UPI (GPay, PhonePe, Paytm)", "upi"),
    CARD("Credit / Debit Cards", "card"),
}

@JsonClass(generateAdapter = true)
data class CreateRazorpayOrderRequest(
    val planTier: String,
    val billingCycle: String,
    val preferredMethod: String,
    val testMode: Boolean,
)

@JsonClass(generateAdapter = true)
data class CreateRazorpayOrderResponse(
    val razorpayOrderId: String,
    val razorpayPublicKeyId: String,
    val amountPaise: Long,
    val currency: String,
    val testMode: Boolean,
    val eligibleMethods: List<String>,
)

@JsonClass(generateAdapter = true)
data class VerifyRazorpaySignatureRequest(
    val razorpayOrderId: String,
    val razorpayPaymentId: String,
    val razorpaySignature: String,
    val planTier: String,
    val billingCycle: String,
)

@JsonClass(generateAdapter = true)
data class VerifyRazorpaySignatureResponse(
    val verified: Boolean,
    val membershipActivated: Boolean,
    val message: String,
)

/**
 * Secure backend contract for Razorpay order creation and HMAC-SHA256 signature verification.
 * Razorpay Key Secret MUST live exclusively on this backend server — NEVER inside the Android APK.
 */
interface PaymentBackendApi {
    @POST("api/payments/razorpay/create-order")
    suspend fun createOrder(
        @Header("Authorization") bearerToken: String,
        @Body request: CreateRazorpayOrderRequest,
    ): CreateRazorpayOrderResponse

    @POST("api/payments/razorpay/verify-signature")
    suspend fun verifySignature(
        @Header("Authorization") bearerToken: String,
        @Body request: VerifyRazorpaySignatureRequest,
    ): VerifyRazorpaySignatureResponse
}

sealed interface RazorpayCheckoutPreparationState {
    data object Idle : RazorpayCheckoutPreparationState
    data object CreatingServerOrder : RazorpayCheckoutPreparationState

    /**
     * Shown transparently when the companion payment server URL has not been deployed/configured yet.
     * Membership is NEVER activated client-side without server-verified payment signature.
     */
    data class BackendEndpointRequired(
        val planTier: PlanTier,
        val billingCycle: BillingCycle,
        val amountInr: Int,
        val preferredMethod: EligiblePaymentMethod,
        val testMode: Boolean,
    ) : RazorpayCheckoutPreparationState

    data class OrderReadyForCheckout(
        val order: CreateRazorpayOrderResponse,
        val planTier: PlanTier,
        val billingCycle: BillingCycle,
        val preferredMethod: EligiblePaymentMethod,
    ) : RazorpayCheckoutPreparationState

    data class Error(val message: String) : RazorpayCheckoutPreparationState
}

class RazorpayPaymentCoordinator(
    private val backendBaseUrl: String = BuildConfig.PAYMENT_BACKEND_BASE_URL,
    val testMode: Boolean = BuildConfig.PAYMENT_TEST_MODE,
) {
    val isBackendConfigured: Boolean
        get() = backendBaseUrl.isNotBlank() && backendBaseUrl.startsWith("https://")

    private val api: PaymentBackendApi? by lazy {
        if (!isBackendConfigured) {
            null
        } else {
            val normalizedUrl = if (backendBaseUrl.endsWith("/")) backendBaseUrl else "$backendBaseUrl/"
            val client = OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .apply {
                    if (BuildConfig.DEBUG) {
                        addInterceptor(
                            HttpLoggingInterceptor().apply {
                                // Never log Authorization headers in debug logs
                                redactHeader("Authorization")
                                level = HttpLoggingInterceptor.Level.BASIC
                            },
                        )
                    }
                }
                .build()
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()
            Retrofit.Builder()
                .baseUrl(normalizedUrl)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(PaymentBackendApi::class.java)
        }
    }

    suspend fun prepareServerOrder(
        firebaseIdToken: String,
        planTier: PlanTier,
        billingCycle: BillingCycle,
        amountInr: Int,
        preferredMethod: EligiblePaymentMethod,
    ): RazorpayCheckoutPreparationState {
        if (planTier == PlanTier.FREE) {
            return RazorpayCheckoutPreparationState.Error("Free plan requires no payment checkout.")
        }
        val service = api
        if (service == null) {
            return RazorpayCheckoutPreparationState.BackendEndpointRequired(
                planTier = planTier,
                billingCycle = billingCycle,
                amountInr = amountInr,
                preferredMethod = preferredMethod,
                testMode = testMode,
            )
        }
        return try {
            val response = service.createOrder(
                bearerToken = "Bearer $firebaseIdToken",
                request = CreateRazorpayOrderRequest(
                    planTier = planTier.name,
                    billingCycle = billingCycle.name,
                    preferredMethod = preferredMethod.razorpayMethodKey,
                    testMode = testMode,
                ),
            )
            RazorpayCheckoutPreparationState.OrderReadyForCheckout(
                order = response,
                planTier = planTier,
                billingCycle = billingCycle,
                preferredMethod = preferredMethod,
            )
        } catch (e: Exception) {
            RazorpayCheckoutPreparationState.Error(
                e.localizedMessage ?: "Failed to create Razorpay order on payment server.",
            )
        }
    }

    suspend fun verifyPaymentSignature(
        firebaseIdToken: String,
        request: VerifyRazorpaySignatureRequest,
    ): Result<VerifyRazorpaySignatureResponse> {
        val service = api
            ?: return Result.failure(IllegalStateException("Payment backend endpoint is not configured."))
        return try {
            Result.success(
                service.verifySignature(
                    bearerToken = "Bearer $firebaseIdToken",
                    request = request,
                ),
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
