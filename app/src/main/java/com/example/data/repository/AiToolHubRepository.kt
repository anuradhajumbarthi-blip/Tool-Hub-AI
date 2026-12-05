package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AiTool
import com.example.data.model.FavoriteTool
import com.example.data.model.PaymentRecord
import com.example.data.model.SampleCatalogData
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val BOOTSTRAPPED_ADMIN_EMAIL = "anuradhajumbarthi@gmail.com"

class AiToolHubRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureUserProfile(
        user: FirebaseUser,
        initialDisplayName: String? = null,
        initialFocusArea: String? = null,
    ): Result<Unit> {
        val path = "users/${user.uid}"
        return try {
            val docRef = db.collection("users").document(user.uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (initialDisplayName?.trim()?.takeIf { it.isNotBlank() }
                    ?: user.displayName?.trim()?.takeIf { it.isNotBlank() }
                    ?: user.email?.substringBefore("@")
                    ?: "AI Explorer").take(60)
                val safeFocus = initialFocusArea?.trim()?.take(60).orEmpty()
                val payload = mapOf(
                    "userId" to user.uid,
                    "displayName" to safeName,
                    "email" to (user.email ?: "").take(120),
                    "role" to "user",
                    "planTier" to "FREE",
                    "billingCycle" to "NONE",
                    "membershipStatus" to "ACTIVE",
                    "autoRenew" to false,
                    "bio" to "Discovering next-gen AI tools on AI Tool Hub.",
                    "focusArea" to safeFocus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> {
        val path = "users/$userId"
        return db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                logIfAuthenticated(error, userId, OperationType.GET, path)
                throw error
            }
    }

    suspend fun updateUserProfile(
        userId: String,
        displayName: String,
        bio: String,
        focusArea: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val cleanName = displayName.trim()
            require(cleanName.length in 1..60) { "Display name must be between 1 and 60 characters." }
            val cleanBio = bio.trim().take(240)
            val cleanFocus = focusArea.trim().take(60)
            db.collection("users").document(userId).update(
                mapOf(
                    "displayName" to cleanName,
                    "bio" to cleanBio,
                    "focusArea" to cleanFocus,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelActiveMembership(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user cancellation." }
            db.collection("users").document(userId).update(
                mapOf(
                    "autoRenew" to false,
                    "membershipStatus" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun checkIsAdmin(user: FirebaseUser): Boolean {
        if (user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return true
        }
        val path = "admins/${user.uid}"
        return try {
            db.collection("admins").document(user.uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            false
        }
    }

    // Matches firestore.rules allow list: resource.data.published == true
    fun observePublishedTools(userId: String): Flow<List<AiTool>> {
        val path = "ai_tools"
        return db.collection("ai_tools")
            .whereEqualTo("published", true)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AiTool::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.rating }
            }
            .catch { error ->
                logIfAuthenticated(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeAllToolsForAdmin(userId: String): Flow<List<AiTool>> {
        val path = "ai_tools"
        return db.collection("ai_tools")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    AiTool::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedBy { it.name.lowercase() }
            }
            .catch { error ->
                logIfAuthenticated(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeAllUsersForAdmin(userId: String): Flow<List<UserProfile>> {
        val path = "users"
        return db.collection("users")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedBy { it.displayName.lowercase() }
            }
            .catch { error ->
                logIfAuthenticated(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteTool>> {
        val path = "users/$userId/favorites"
        return db.collection("users").document(userId).collection("favorites")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    FavoriteTool::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logIfAuthenticated(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun toggleFavorite(
        userId: String,
        tool: AiTool,
        currentlyFavorited: Boolean,
    ): Result<Unit> {
        val safeToolId = tool.id.ifBlank { "tool_unknown" }
        val path = "users/$userId/favorites/$safeToolId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user favorite toggle." }
            val docRef = db.collection("users").document(userId)
                .collection("favorites").document(safeToolId)
            if (currentlyFavorited) {
                docRef.delete().await()
            } else {
                val payload = mapOf(
                    "toolId" to safeToolId,
                    "toolName" to tool.name.take(80),
                    "category" to tool.category.take(40),
                    "pricingModel" to tool.pricingModel,
                    "requiredTier" to tool.requiredTier,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (currentlyFavorited) OperationType.DELETE else OperationType.CREATE,
                path,
            )
            Result.failure(e)
        }
    }

    fun observePaymentHistory(userId: String): Flow<List<PaymentRecord>> {
        val path = "users/$userId/payments"
        return db.collection("users").document(userId).collection("payments")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    PaymentRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                ).sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { error ->
                logIfAuthenticated(error, userId, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun saveToolAsAdmin(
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
        tags: List<String>,
        highlights: List<String>,
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanName = name.trim()
        val cleanTagline = tagline.trim()
        val cleanDescription = description.trim()
        val cleanUrl = websiteUrl.trim()

        if (cleanName.length !in 2..80) return Result.failure(IllegalArgumentException("Name must be 2–80 characters."))
        if (cleanTagline.length !in 4..140) return Result.failure(IllegalArgumentException("Tagline must be 4–140 characters."))
        if (cleanDescription.length !in 10..1200) return Result.failure(IllegalArgumentException("Description must be 10–1200 characters."))
        if (!cleanUrl.startsWith("https://") || cleanUrl.length > 300) {
            return Result.failure(IllegalArgumentException("Website URL must start with https:// (max 300 chars)."))
        }

        val clampedRating = rating.coerceIn(0.0, 5.0)
        val cleanTags = tags.map { it.trim() }.filter { it.isNotBlank() }.take(8)
        val cleanHighlights = highlights.map { it.trim() }.filter { it.isNotBlank() }.take(6)

        val resolvedId = toolId?.takeIf { it.isNotBlank() }
            ?: cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(48)
                .ifBlank { "tool_${System.currentTimeMillis()}" }
        val path = "ai_tools/$resolvedId"

        return try {
            val docRef = db.collection("ai_tools").document(resolvedId)
            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "name" to cleanName,
                        "tagline" to cleanTagline,
                        "description" to cleanDescription,
                        "category" to category,
                        "pricingModel" to pricingModel,
                        "requiredTier" to requiredTier,
                        "websiteUrl" to cleanUrl,
                        "rating" to clampedRating,
                        "featured" to featured,
                        "published" to published,
                        "tags" to cleanTags,
                        "highlights" to cleanHighlights,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "name" to cleanName,
                        "tagline" to cleanTagline,
                        "description" to cleanDescription,
                        "category" to category,
                        "pricingModel" to pricingModel,
                        "requiredTier" to requiredTier,
                        "websiteUrl" to cleanUrl,
                        "rating" to clampedRating,
                        "featured" to featured,
                        "published" to published,
                        "tags" to cleanTags,
                        "highlights" to cleanHighlights,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteToolAsAdmin(toolId: String): Result<Unit> {
        val path = "ai_tools/$toolId"
        return try {
            requireUserId()
            require(toolId.isNotBlank()) { "Tool ID required." }
            db.collection("ai_tools").document(toolId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun seedSampleCatalogAsAdmin(): Result<Int> {
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            SampleCatalogData.tools.forEach { tool ->
                val ref = db.collection("ai_tools").document(tool.id)
                batch.set(
                    ref,
                    mapOf(
                        "name" to tool.name,
                        "tagline" to tool.tagline,
                        "description" to tool.description,
                        "category" to tool.category,
                        "pricingModel" to tool.pricingModel,
                        "requiredTier" to tool.requiredTier,
                        "websiteUrl" to tool.websiteUrl,
                        "rating" to tool.rating,
                        "featured" to tool.featured,
                        "published" to tool.published,
                        "tags" to tool.tags.take(8),
                        "highlights" to tool.highlights.take(6),
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(SampleCatalogData.tools.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "ai_tools")
            Result.failure(e)
        }
    }

    private fun logIfAuthenticated(
        error: Throwable,
        expectedUid: String,
        operationType: OperationType,
        path: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
