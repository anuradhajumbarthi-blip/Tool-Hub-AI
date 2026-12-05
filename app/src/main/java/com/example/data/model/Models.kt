package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

enum class ToolCategory(val label: String, val subtitle: String) {
    WRITING("Writing", "Copy, blogs, & docs"),
    IMAGE("Image", "Art, design, & renders"),
    VIDEO("Video", "Motion, clips, & avatars"),
    CODING("Coding", "IDEs, debug, & agents"),
    AUDIO("Audio", "Voice, music, & SFX"),
    PRODUCTIVITY("Productivity", "Workflows & automation"),
    RESEARCH("Research", "Citations & deep synthesis"),
    DESIGN("Design", "UI kits & prototyping");

    companion object {
        fun fromRaw(raw: String): ToolCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PRODUCTIVITY
    }
}

enum class PricingModel(val label: String) {
    FREE("Free"),
    FREEMIUM("Freemium"),
    PAID("Paid");

    companion object {
        fun fromRaw(raw: String): PricingModel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FREE
    }
}

enum class PlanTier(val label: String, val rank: Int) {
    FREE("Free", 0),
    PRO("Pro", 1),
    PREMIUM("Premium", 2);

    fun hasAccessTo(required: PlanTier): Boolean = this.rank >= required.rank

    companion object {
        fun fromRaw(raw: String): PlanTier =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: FREE
    }
}

enum class BillingCycle(val label: String) {
    NONE("No billing"),
    MONTHLY("Monthly"),
    ANNUAL("Annual");

    companion object {
        fun fromRaw(raw: String): BillingCycle =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NONE
    }
}

enum class MembershipStatus(val label: String) {
    ACTIVE("Active"),
    CANCELLED("Cancelled"),
    EXPIRED("Expired");

    companion object {
        fun fromRaw(raw: String): MembershipStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ACTIVE
    }
}

data class MembershipPlanSpec(
    val tier: PlanTier,
    val title: String,
    val subtitle: String,
    val monthlyPriceInr: Int,
    val annualPriceInr: Int,
    val badge: String?,
    val features: List<String>,
)

val MEMBERSHIP_PLANS: List<MembershipPlanSpec> = listOf(
    MembershipPlanSpec(
        tier = PlanTier.FREE,
        title = "Free",
        subtitle = "Start discovering top free AI tools",
        monthlyPriceInr = 0,
        annualPriceInr = 0,
        badge = null,
        features = listOf(
            "Full Free AI Tools catalog access",
            "Category browsing & basic search",
            "Save favorite tools synced to cloud",
            "Standard AI Search assistant",
        ),
    ),
    MembershipPlanSpec(
        tier = PlanTier.PRO,
        title = "Pro",
        subtitle = "For creators & builders scaling daily workflows",
        monthlyPriceInr = 99,
        annualPriceInr = 999,
        badge = "MOST POPULAR",
        features = listOf(
            "Everything in Free",
            "Unlock Pro-tier curated AI tools & workflows",
            "Deep Gemini AI Stack recommendations",
            "Unlimited cloud favorites & collections",
            "Priority Razorpay UPI & Card billing support",
        ),
    ),
    MembershipPlanSpec(
        tier = PlanTier.PREMIUM,
        title = "Premium",
        subtitle = "Complete frontier AI stack & enterprise insights",
        monthlyPriceInr = 199,
        annualPriceInr = 1999,
        badge = "FULL ACCESS",
        features = listOf(
            "Everything in Pro",
            "Unlock all Premium-tier autonomous & enterprise AI tools",
            "Advanced multi-tool workflow blueprints",
            "Early access to vetted frontier releases",
            "Dedicated billing audit & invoice history",
        ),
    ),
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "user",
    val planTier: String = "FREE",
    val billingCycle: String = "NONE",
    val membershipStatus: String = "ACTIVE",
    val autoRenew: Boolean = false,
    val bio: String = "",
    val focusArea: String = "",
    val membershipExpiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun resolvedTier(now: Date = Date()): PlanTier {
        val rawTier = PlanTier.fromRaw(planTier)
        if (rawTier == PlanTier.FREE) return PlanTier.FREE
        val status = MembershipStatus.fromRaw(membershipStatus)
        if (status == MembershipStatus.EXPIRED) return PlanTier.FREE
        val expiresAt = membershipExpiresAt?.toDate()
        if (expiresAt != null && expiresAt.before(now)) return PlanTier.FREE
        return rawTier
    }

    fun resolvedStatus(now: Date = Date()): MembershipStatus {
        val rawTier = PlanTier.fromRaw(planTier)
        val status = MembershipStatus.fromRaw(membershipStatus)
        if (rawTier == PlanTier.FREE) return MembershipStatus.ACTIVE
        val expiresAt = membershipExpiresAt?.toDate()
        if (expiresAt != null && expiresAt.before(now)) return MembershipStatus.EXPIRED
        return status
    }

    fun resolvedCycle(): BillingCycle = BillingCycle.fromRaw(billingCycle)
}

@Keep
@IgnoreExtraProperties
data class AiTool(
    @DocumentId val id: String = "",
    val name: String = "",
    val tagline: String = "",
    val description: String = "",
    val category: String = "PRODUCTIVITY",
    val pricingModel: String = "FREE",
    val requiredTier: String = "FREE",
    val websiteUrl: String = "https://example.com",
    val rating: Double = 4.5,
    val featured: Boolean = false,
    val published: Boolean = true,
    val tags: List<String> = emptyList(),
    val highlights: List<String> = emptyList(),
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun resolvedCategory(): ToolCategory = ToolCategory.fromRaw(category)
    fun resolvedPricing(): PricingModel = PricingModel.fromRaw(pricingModel)
    fun resolvedRequiredTier(): PlanTier = PlanTier.fromRaw(requiredTier)
}

@Keep
@IgnoreExtraProperties
data class FavoriteTool(
    @DocumentId val id: String = "",
    val toolId: String = "",
    val toolName: String = "",
    val category: String = "",
    val pricingModel: String = "FREE",
    val requiredTier: String = "FREE",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val planTier: String = "PRO",
    val billingCycle: String = "MONTHLY",
    val amountInr: Long = 0L,
    val currency: String = "INR",
    val paymentMethod: String = "UPI",
    val status: String = "PENDING",
    val mode: String = "TEST",
    val razorpayOrderId: String = "",
    val razorpayPaymentId: String = "",
    val signatureVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
