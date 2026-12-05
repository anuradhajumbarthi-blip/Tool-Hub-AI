package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AiTool
import com.example.data.model.FavoriteTool
import com.example.data.model.PlanTier
import com.example.data.model.UserProfile
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TierBadge
import com.example.ui.components.ToolListCard
import com.example.ui.theme.AmberPro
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
fun FavoritesScreen(
    favorites: List<FavoriteTool>,
    catalog: List<AiTool>,
    userTier: PlanTier,
    onToolClick: (String) -> Unit,
    onRemoveFavorite: (AiTool) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val catalogMap = remember(catalog) { catalog.associateBy { it.id } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("favorites_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                StatusPillBadge(text = "CLOUD FIRESTORE SYNCED", color = ElectricPurple)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Saved Favorites",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Your personal AI tool bookmarks synced securely across sessions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }

        if (favorites.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Bookmark,
                    title = "No favorites saved yet",
                    subtitle = "Tap the bookmark icon on any AI tool to keep your go-to stack synced in the cloud.",
                    actionLabel = "Explore AI Tools",
                    onActionClick = onExploreClick,
                )
            }
        } else {
            items(favorites, key = { it.toolId.ifBlank { it.id } }) { fav ->
                val resolvedTool = catalogMap[fav.toolId] ?: AiTool(
                    id = fav.toolId,
                    name = fav.toolName.ifBlank { "Saved AI Tool" },
                    tagline = "Saved tool from ${fav.category}",
                    category = fav.category,
                    pricingModel = fav.pricingModel,
                    requiredTier = fav.requiredTier,
                )
                ToolListCard(
                    tool = resolvedTool,
                    isFavorited = true,
                    userTier = userTier,
                    onToolClick = { onToolClick(resolvedTool.id) },
                    onFavoriteClick = { onRemoveFavorite(resolvedTool) },
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    isAdmin: Boolean,
    favoriteCount: Int,
    paymentCount: Int,
    onSaveProfile: (displayName: String, bio: String, focusArea: String) -> Unit,
    onOpenPlans: () -> Unit,
    onOpenPaymentHistory: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTier = profile?.resolvedTier() ?: PlanTier.FREE
    val activeStatus = profile?.resolvedStatus()
    var editing by remember { mutableStateOf(false) }
    var displayName by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var bio by remember(profile?.bio) { mutableStateOf(profile?.bio.orEmpty()) }
    var focusArea by remember(profile?.focusArea) { mutableStateOf(profile?.focusArea.orEmpty()) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val expiryLabel = profile?.membershipExpiresAt?.toDate()?.let { dateFormatter.format(it) } ?: "No expiry (Free tier)"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                StatusPillBadge(text = "ACCOUNT & ACCESS", color = CyberCyanBright)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
            }
        }

        // Identity Card
        item {
            NeonGlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val initials = (profile?.displayName ?: "AI")
                        .split(" ")
                        .take(2)
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .joinToString("")
                        .ifBlank { "AI" }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricPurple, CyberCyanBright))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleLarge,
                            color = ObsidianBlack,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName?.ifBlank { "AI Explorer" } ?: "AI Explorer",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary,
                        )
                        Text(
                            text = profile?.email?.ifBlank { "Signed in via Google" } ?: "Signed in via Google",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TierBadge(tier = activeTier)
                            StatusPillBadge(
                                text = if (isAdmin) "VERIFIED ADMIN" else "MEMBER",
                                color = if (isAdmin) EmeraldVerified else CyberCyanBright,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                if (editing) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { if (it.length <= 60) displayName = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyanBright,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = ElevatedGlass,
                            unfocusedContainerColor = ElevatedGlass,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = focusArea,
                        onValueChange = { if (it.length <= 60) focusArea = it },
                        label = { Text("AI Focus Area") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyanBright,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = ElevatedGlass,
                            unfocusedContainerColor = ElevatedGlass,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 240) bio = it },
                        label = { Text("Bio") },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberCyanBright,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = ElevatedGlass,
                            unfocusedContainerColor = ElevatedGlass,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { editing = false },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Cancel")
                        }
                        CyberGradientButton(
                            text = "Save",
                            icon = Icons.Filled.Save,
                            enabled = displayName.trim().isNotEmpty(),
                            onClick = {
                                onSaveProfile(displayName, bio, focusArea)
                                editing = false
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_save_button"),
                        )
                    }
                } else {
                    if (!profile?.focusArea.isNullOrBlank()) {
                        Text(
                            text = "Focus: ${profile?.focusArea}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyanBright,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        text = profile?.bio?.ifBlank { "No bio added yet." } ?: "No bio added yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { editing = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("profile_edit_button"),
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profile")
                    }
                }
            }
        }

        // Membership Summary Card
        item {
            NeonGlassCard(accentBorder = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Membership Status",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    StatusPillBadge(
                        text = activeStatus?.label ?: "ACTIVE",
                        color = EmeraldVerified,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Current Tier", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Text(
                            text = when (activeTier) {
                                PlanTier.FREE -> "Free (₹0)"
                                PlanTier.PRO -> "Pro (₹99/mo)"
                                PlanTier.PREMIUM -> "Premium (₹199/mo)"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Validity", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                        Text(
                            text = expiryLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberCyanBright,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Saved Tools: $favoriteCount", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    Text("Payments: $paymentCount", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                }
            }
        }

        // Navigation Links
        item {
            ProfileNavRow(
                icon = Icons.Filled.WorkspacePremium,
                accentColor = AmberPro,
                title = "Subscription Plans",
                subtitle = "Compare Free ₹0, Pro ₹99/mo, & Premium ₹199/mo (Monthly & Annual)",
                onClick = onOpenPlans,
                modifier = Modifier.testTag("profile_open_plans"),
            )
        }
        item {
            ProfileNavRow(
                icon = Icons.Filled.ReceiptLong,
                accentColor = CyberCyanBright,
                title = "Payment History",
                subtitle = "View server-verified Razorpay UPI & Card invoices",
                onClick = onOpenPaymentHistory,
                modifier = Modifier.testTag("profile_open_payments"),
            )
        }
        item {
            ProfileNavRow(
                icon = if (isAdmin) Icons.Filled.AdminPanelSettings else Icons.Filled.Lock,
                accentColor = if (isAdmin) EmeraldVerified else ElectricPurple,
                title = "Protected Admin Dashboard",
                subtitle = if (isAdmin) {
                    "Admin role verified • Manage AI catalog, users, & seed Firestore"
                } else {
                    "Restricted by Firestore RBAC security rules"
                },
                onClick = onOpenAdminDashboard,
                modifier = Modifier.testTag("profile_open_admin"),
            )
        }

        // Sign Out
        item {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_sign_out_button"),
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    accentColor: androidx.compose.ui.graphics.Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NeonGlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = InkSecondary,
            )
        }
    }
}
