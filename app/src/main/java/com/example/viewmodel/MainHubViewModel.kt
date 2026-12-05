package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiSearchResult
import com.example.data.ai.AiSearchService
import com.example.data.model.AiTool
import com.example.data.model.BillingCycle
import com.example.data.model.FavoriteTool
import com.example.data.model.PaymentRecord
import com.example.data.model.PlanTier
import com.example.data.model.SampleCatalogData
import com.example.data.model.UserProfile
import com.example.data.payment.EligiblePaymentMethod
import com.example.data.payment.RazorpayCheckoutPreparationState
import com.example.data.payment.RazorpayPaymentCoordinator
import com.example.data.repository.AiToolHubRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val TAG = "MainHubViewModel"
private const val STOP_TIMEOUT_MS = 5000L

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiSearchUiState {
    data object Idle : AiSearchUiState
    data object Loading : AiSearchUiState
    data class Success(val query: String, val result: AiSearchResult) : AiSearchUiState
    data class Error(val message: String) : AiSearchUiState
}

class MainHubViewModel(
    private val repository: AiToolHubRepository,
    private val aiSearchService: AiSearchService,
    val paymentCoordinator: RazorpayPaymentCoordinator,
    val currentUserId: String,
    initialDisplayName: String? = null,
    initialFocusArea: String? = null,
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _aiSearchState = MutableStateFlow<AiSearchUiState>(AiSearchUiState.Idle)
    val aiSearchState: StateFlow<AiSearchUiState> = _aiSearchState.asStateFlow()

    private val _checkoutState = MutableStateFlow<RazorpayCheckoutPreparationState>(
        RazorpayCheckoutPreparationState.Idle,
    )
    val checkoutState: StateFlow<RazorpayCheckoutPreparationState> = _checkoutState.asStateFlow()

    private val _adminToolsState = MutableStateFlow<UiState<List<AiTool>>>(UiState.Loading)
    val adminToolsState: StateFlow<UiState<List<AiTool>>> = _adminToolsState.asStateFlow()

    private val _adminUsersState = MutableStateFlow<UiState<List<UserProfile>>>(UiState.Loading)
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> = _adminUsersState.asStateFlow()

    private var adminObserversStarted = false

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .toSafeUiState("Failed to load user profile")

    val publishedToolsState: StateFlow<UiState<List<AiTool>>> = repository.observePublishedTools(currentUserId)
        .toSafeUiState("Failed to load AI tools catalog")

    val favoritesState: StateFlow<UiState<List<FavoriteTool>>> = repository.observeFavorites(currentUserId)
        .toSafeUiState("Failed to load favorites")

    val paymentHistoryState: StateFlow<UiState<List<PaymentRecord>>> = repository.observePaymentHistory(currentUserId)
        .toSafeUiState("Failed to load payment history")

    init {
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null && currentUser.uid == currentUserId) {
            viewModelScope.launch {
                repository.ensureUserProfile(
                    user = currentUser,
                    initialDisplayName = initialDisplayName,
                    initialFocusArea = initialFocusArea,
                )
                val adminVerified = repository.checkIsAdmin(currentUser)
                _isAdmin.value = adminVerified
                if (adminVerified) {
                    startAdminStreams()
                }
            }
        }
    }

    private fun startAdminStreams() {
        if (adminObserversStarted) return
        adminObserversStarted = true
        viewModelScope.launch {
            repository.observeAllToolsForAdmin(currentUserId)
                .map<List<AiTool>, UiState<List<AiTool>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error((firestoreError ?: error).message ?: "Admin tool list error"))
                }
                .collect { _adminToolsState.value = it }
        }
        viewModelScope.launch {
            repository.observeAllUsersForAdmin(currentUserId)
                .map<List<UserProfile>, UiState<List<UserProfile>>> { UiState.Success(it) }
                .catch { error ->
                    val firestoreError = unwrapFirestoreError(error)
                    if (firestoreError == null && error is CancellationException) throw error
                    emit(UiState.Error((firestoreError ?: error).message ?: "Admin users list error"))
                }
                .collect { _adminUsersState.value = it }
        }
    }

    private fun <T> Flow<T>.toSafeUiState(fallbackMessage: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackMessage, rootError)
                emit(UiState.Error(rootError.message ?: fallbackMessage))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading,
            )

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    fun effectiveCatalog(firestoreTools: List<AiTool>): Pair<List<AiTool>, Boolean> {
        return if (firestoreTools.isNotEmpty()) {
            firestoreTools to false
        } else {
            SampleCatalogData.tools to true
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun toggleFavorite(tool: AiTool, currentlyFavorited: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(currentUserId, tool, currentlyFavorited)
            result.onSuccess {
                _actionMessage.value = if (currentlyFavorited) {
                    "Removed ${tool.name} from favorites"
                } else {
                    "Saved ${tool.name} to favorites"
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not update favorites"
            }
        }
    }

    fun updateProfile(displayName: String, bio: String, focusArea: String) {
        viewModelScope.launch {
            val result = repository.updateUserProfile(currentUserId, displayName, bio, focusArea)
            result.onSuccess {
                _actionMessage.value = "Profile saved to Cloud Firestore"
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to update profile"
            }
        }
    }

    fun cancelMembership() {
        viewModelScope.launch {
            val result = repository.cancelActiveMembership(currentUserId)
            result.onSuccess {
                _actionMessage.value = "Auto-renew disabled. Membership marked cancelled."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Unable to cancel membership"
            }
        }
    }

    fun runAiSearch(query: String, catalog: List<AiTool>) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            _aiSearchState.value = AiSearchUiState.Idle
            return
        }
        viewModelScope.launch {
            _aiSearchState.value = AiSearchUiState.Loading
            try {
                val result = aiSearchService.searchToolsWithAi(trimmed, catalog)
                _aiSearchState.value = AiSearchUiState.Success(trimmed, result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI search timed out", e)
                _aiSearchState.value = AiSearchUiState.Error(
                    "AI Search timed out. Please try again in a moment.",
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI search failed", e)
                _aiSearchState.value = AiSearchUiState.Error(
                    e.localizedMessage ?: "AI Search failed. Check network or App Check status.",
                )
            }
        }
    }

    fun resetAiSearch() {
        _aiSearchState.value = AiSearchUiState.Idle
    }

    fun startRazorpayCheckoutPreparation(
        planTier: PlanTier,
        billingCycle: BillingCycle,
        amountInr: Int,
        preferredMethod: EligiblePaymentMethod,
    ) {
        viewModelScope.launch {
            _checkoutState.value = RazorpayCheckoutPreparationState.CreatingServerOrder
            val idToken = try {
                Firebase.auth.currentUser?.getIdToken(false)?.await()?.token.orEmpty()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ""
            }
            _checkoutState.value = paymentCoordinator.prepareServerOrder(
                firebaseIdToken = idToken,
                planTier = planTier,
                billingCycle = billingCycle,
                amountInr = amountInr,
                preferredMethod = preferredMethod,
            )
        }
    }

    fun dismissCheckoutState() {
        _checkoutState.value = RazorpayCheckoutPreparationState.Idle
    }

    fun seedSampleCatalogAsAdmin() {
        if (!_isAdmin.value) {
            _actionMessage.value = "Admin privileges required."
            return
        }
        viewModelScope.launch {
            repository.seedSampleCatalogAsAdmin()
                .onSuccess { count ->
                    _actionMessage.value = "Seeded $count curated AI tools to Firestore"
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to seed catalog"
                }
        }
    }

    fun saveToolAsAdmin(
        toolId: String?,
        name: String,
        tagline: String,
        description: String,
        category: String,
        pricingModel: String,
        requiredTier: String,
        websiteUrl: String,
        rating: Double,
        featured: Boolean,
        published: Boolean,
        tagsRaw: String,
        highlightsRaw: String,
    ) {
        if (!_isAdmin.value) {
            _actionMessage.value = "Admin privileges required."
            return
        }
        viewModelScope.launch {
            val tags = tagsRaw.split(",").map { it.trim() }.filter { it.isNotBlank() }
            val highlights = highlightsRaw.lines().map { it.trim() }.filter { it.isNotBlank() }
            repository.saveToolAsAdmin(
                toolId = toolId,
                name = name,
                tagline = tagline,
                description = description,
                category = category,
                pricingModel = pricingModel,
                requiredTier = requiredTier,
                websiteUrl = websiteUrl,
                rating = rating,
                featured = featured,
                published = published,
                tags = tags,
                highlights = highlights,
            ).onSuccess {
                _actionMessage.value = if (toolId.isNullOrBlank()) {
                    "Created AI tool in Firestore"
                } else {
                    "Updated AI tool in Firestore"
                }
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Failed to save AI tool"
            }
        }
    }

    fun deleteToolAsAdmin(toolId: String) {
        if (!_isAdmin.value) {
            _actionMessage.value = "Admin privileges required."
            return
        }
        viewModelScope.launch {
            repository.deleteToolAsAdmin(toolId)
                .onSuccess { _actionMessage.value = "Deleted tool from Firestore" }
                .onFailure { err -> _actionMessage.value = err.localizedMessage ?: "Delete failed" }
        }
    }
}
