package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.BillingCycle
import com.example.data.model.MEMBERSHIP_PLANS
import com.example.data.model.MembershipStatus
import com.example.data.model.PaymentRecord
import com.example.data.model.PlanTier
import com.example.data.model.UserProfile
import com.example.data.payment.EligiblePaymentMethod
import com.example.data.payment.RazorpayCheckoutPreparationState
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TierBadge
import com.example.ui.theme.AmberPro
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedGlass
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoseError
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SubscriptionPlansScreen(
    profile: UserProfile?,
    testMode: Boolean,
    checkoutState: RazorpayCheckoutPreparationState,
    onBack: () -> Unit,
    onInitiateCheckout: (PlanTier, BillingCycle, Int, EligiblePaymentMethod) -> Unit,
    onDismissCheckoutState: () -> Unit,
    onCancelMembership: () -> Unit,
    onOpenPaymentHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCycle by remember { mutableStateOf(BillingCycle.MONTHLY) }
    var selectedMethod by remember { mutableStateOf(EligiblePaymentMethod.UPI) }
    var showCancelConfirm by remember { mutableStateOf(false) }

    val activeTier = profile?.resolvedTier() ?: PlanTier.FREE
    val activeStatus = profile?.resolvedStatus() ?: MembershipStatus.ACTIVE
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("subscription_plans_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("plans_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
                StatusPillBadge(
                    text = if (testMode) "RAZORPAY TEST MODE" else "RAZORPAY LIVE",
                    color = if (testMode) AmberPro else EmeraldVerified,
                )
                TextButton(
                    onClick = onOpenPaymentHistory,
                    modifier = Modifier.testTag("plans_history_button"),
                ) {
                    Text("History", color = CyberCyanBright)
                }
            }
        }

        item {
            Column {
                Text(
                    text = "Membership Plans",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Unlock Pro & Premium AI tools. Paid tiers activate strictly after server-verified Razorpay HMAC signature validation.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }

        // Billing Cycle Selector
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("billing_cycle_selector"),
            ) {
                SegmentedButton(
                    selected = selectedCycle == BillingCycle.MONTHLY,
                    onClick = { selectedCycle = BillingCycle.MONTHLY },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = ElectricPurple.copy(alpha = 0.28f),
                        activeContentColor = InkPrimary,
                        inactiveContainerColor = CarbonCard,
                        inactiveContentColor = InkSecondary,
                    ),
                ) {
                    Text("Monthly")
                }
                SegmentedButton(
                    selected = selectedCycle == BillingCycle.ANNUAL,
                    onClick = { selectedCycle = BillingCycle.ANNUAL },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = CyberCyanBright.copy(alpha = 0.24f),
                        activeContentColor = InkPrimary,
                        inactiveContainerColor = CarbonCard,
                        inactiveContentColor = InkSecondary,
                    ),
                ) {
                    Text("Annual • Save 16%")
                }
            }
        }

        // Eligible Payment Method Selector (UPI & Cards)
        item {
            NeonGlassCard {
                Text(
                    text = "Eligible Razorpay Payment Method",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EligiblePaymentMethod.entries.forEach { method ->
                        val isSelected = selectedMethod == method
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedMethod = method },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (method == EligiblePaymentMethod.UPI) {
                                        Icons.Filled.AccountBalanceWallet
                                    } else {
                                        Icons.Filled.CreditCard
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text(if (method == EligiblePaymentMethod.UPI) "UPI" else "Cards") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyberCyanBright.copy(alpha = 0.22f),
                                selectedLabelColor = InkPrimary,
                                containerColor = ElevatedGlass,
                                labelColor = InkSecondary,
                            ),
                            modifier = Modifier.testTag("payment_method_${method.razorpayMethodKey}"),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Selected: ${selectedMethod.label}. Secret keys stay exclusively on the payment backend — never in the APK.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }

        // Membership Plan Cards
        items(MEMBERSHIP_PLANS) { plan ->
            val isCurrent = activeTier == plan.tier
            val priceInr = if (selectedCycle == BillingCycle.MONTHLY) {
                plan.monthlyPriceInr
            } else {
                plan.annualPriceInr
            }
            val periodLabel = when {
                plan.tier == PlanTier.FREE -> "forever"
                selectedCycle == BillingCycle.MONTHLY -> "/month"
                else -> "/year"
            }

            NeonGlassCard(
                accentBorder = plan.tier != PlanTier.FREE || isCurrent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_card_${plan.tier.name.lowercase()}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TierBadge(tier = plan.tier)
                        if (plan.badge != null) {
                            StatusPillBadge(text = plan.badge, color = CyberCyanBright)
                        }
                    }
                    if (isCurrent) {
                        StatusPillBadge(text = "CURRENT", color = EmeraldVerified)
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "₹$priceInr",
                        style = MaterialTheme.typography.displaySmall,
                        color = InkPrimary,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = periodLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = InkSecondary,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = plan.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Spacer(Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    plan.features.forEach { feature ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (plan.tier == PlanTier.PREMIUM) AmberPro else CyberCyanBright,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = feature,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                when {
                    plan.tier == PlanTier.FREE -> {
                        OutlinedButton(
                            onClick = {},
                            enabled = false,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (isCurrent) "Active Default Plan" else "Included Always")
                        }
                    }

                    isCurrent && activeStatus == MembershipStatus.ACTIVE -> {
                        val exp = profile?.membershipExpiresAt?.toDate()?.let { dateFormatter.format(it) }
                        if (exp != null) {
                            Text(
                                text = "Renews / Expires on $exp",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberCyanBright,
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        OutlinedButton(
                            onClick = { showCancelConfirm = true },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cancel_membership_button"),
                        ) {
                            Text("Cancel Auto-Renewal")
                        }
                    }

                    else -> {
                        CyberGradientButton(
                            text = "Pay ₹$priceInr via Razorpay (${if (testMode) "Test" else "Live"})",
                            icon = Icons.Filled.WorkspacePremium,
                            loading = checkoutState is RazorpayCheckoutPreparationState.CreatingServerOrder,
                            onClick = {
                                onInitiateCheckout(plan.tier, selectedCycle, priceInr, selectedMethod)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_${plan.tier.name.lowercase()}_button"),
                        )
                    }
                }
            }
        }

        // Security Architecture Footer
        item {
            NeonGlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = EmeraldVerified, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Zero-Secret Payment Verification Flow",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "1. App requests a signed Razorpay Order ID from your backend using your Firebase Auth ID token.\n" +
                        "2. Razorpay Checkout processes eligible UPI or Card payment in Test Mode.\n" +
                        "3. Backend verifies the Razorpay HMAC-SHA256 signature with the server-side Key Secret and activates membership in Firestore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            containerColor = CarbonCard,
            title = { Text("Cancel Membership Renewal?", color = InkPrimary) },
            text = {
                Text(
                    "Auto-renewal will be disabled and your subscription status will be marked Cancelled in Firestore. Access remains until the current expiry date.",
                    color = InkSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelConfirm = false
                        onCancelMembership()
                    },
                ) {
                    Text("Confirm Cancel", color = RoseError)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirm = false }) {
                    Text("Keep Plan", color = CyberCyanBright)
                }
            },
        )
    }

    // Checkout Preparation State Dialogs (transparent, zero faked payment activation)
    when (val state = checkoutState) {
        is RazorpayCheckoutPreparationState.BackendEndpointRequired -> {
            AlertDialog(
                onDismissRequest = onDismissCheckoutState,
                containerColor = CarbonCard,
                icon = { Icon(Icons.Filled.Info, contentDescription = null, tint = AmberPro) },
                title = {
                    Text(
                        text = "Payment Backend Required (Test Mode)",
                        color = InkPrimary,
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Selected: ${state.planTier.label} (${state.billingCycle.label}) — ₹${state.amountInr} via ${state.preferredMethod.label}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyanBright,
                        )
                        Text(
                            text = "Your Razorpay Retrofit client and Firestore rules are prepared, and NO Razorpay secret key is embedded in this APK.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkPrimary,
                        )
                        Text(
                            text = "Because PAYMENT_BACKEND_BASE_URL is not configured yet, no order was created and membership was NOT activated. Deploy your secure server endpoints (/api/payments/razorpay/create-order & /verify-signature) and set PAYMENT_BACKEND_BASE_URL to launch live Test Mode checkout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = onDismissCheckoutState) {
                        Text("Understood", color = CyberCyanBright)
                    }
                },
            )
        }

        is RazorpayCheckoutPreparationState.OrderReadyForCheckout -> {
            AlertDialog(
                onDismissRequest = onDismissCheckoutState,
                containerColor = CarbonCard,
                icon = { Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = EmeraldVerified) },
                title = { Text("Server Order Created", color = InkPrimary) },
                text = {
                    Text(
                        "Order ID: ${state.order.razorpayOrderId}\n" +
                            "Amount: ₹${state.order.amountPaise / 100} (${state.order.currency})\n" +
                            "Mode: ${if (state.order.testMode) "TEST" else "LIVE"}\n" +
                            "Method: ${state.preferredMethod.label}\n\n" +
                            "Attach the Razorpay Android Checkout SDK activity callback to submit razorpay_payment_id and razorpay_signature to /verify-signature.",
                        color = InkSecondary,
                    )
                },
                confirmButton = {
                    TextButton(onClick = onDismissCheckoutState) {
                        Text("Close", color = CyberCyanBright)
                    }
                },
            )
        }

        is RazorpayCheckoutPreparationState.Error -> {
            AlertDialog(
                onDismissRequest = onDismissCheckoutState,
                containerColor = CarbonCard,
                title = { Text("Checkout Error", color = RoseError) },
                text = { Text(state.message, color = InkSecondary) },
                confirmButton = {
                    TextButton(onClick = onDismissCheckoutState) {
                        Text("Dismiss", color = CyberCyanBright)
                    }
                },
            )
        }

        RazorpayCheckoutPreparationState.Idle,
        RazorpayCheckoutPreparationState.CreatingServerOrder,
        -> Unit
    }
}

@Composable
fun PaymentHistoryScreen(
    payments: List<PaymentRecord>,
    onBack: () -> Unit,
    onOpenPlans: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("payment_history_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("payment_history_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    StatusPillBadge(text = "FIRESTORE AUDIT LEDGER", color = CyberCyanBright)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Payment History",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                    )
                }
            }
        }

        if (payments.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.ReceiptLong,
                    title = "No Verified Payments Yet",
                    subtitle = "Once your payment backend verifies a Razorpay UPI or Card transaction signature, your receipts and order IDs will appear here automatically.",
                    actionLabel = "View Membership Plans",
                    onActionClick = onOpenPlans,
                )
            }
        } else {
            items(payments, key = { it.id.ifBlank { it.razorpayOrderId } }) { record ->
                val statusColor = when (record.status.uppercase()) {
                    "VERIFIED" -> EmeraldVerified
                    "PENDING" -> AmberPro
                    "FAILED" -> RoseError
                    else -> CyberCyanBright
                }
                val dateStr = record.createdAt?.toDate()?.let { dateFormatter.format(it) } ?: "Pending timestamp"
                NeonGlassCard(accentBorder = record.signatureVerified) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${record.planTier} • ${record.billingCycle}",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Text(
                            text = "₹${record.amountInr}",
                            style = MaterialTheme.typography.titleLarge,
                            color = CyberCyanBright,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPillBadge(text = record.status, color = statusColor)
                        StatusPillBadge(text = record.paymentMethod, color = ElectricPurple)
                        StatusPillBadge(text = record.mode, color = AmberPro)
                    }
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ElevatedGlass)
                            .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Order ID: ${record.razorpayOrderId}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkPrimary,
                        )
                        if (record.razorpayPaymentId.isNotBlank()) {
                            Text(
                                text = "Payment ID: ${record.razorpayPaymentId}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                            )
                        }
                        Text(
                            text = "Signature Verified: ${if (record.signatureVerified) "Yes (HMAC-SHA256)" else "Pending"} • $dateStr",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (record.signatureVerified) EmeraldVerified else InkSecondary,
                        )
                    }
                }
            }
        }
    }
}
