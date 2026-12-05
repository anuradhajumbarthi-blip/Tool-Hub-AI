package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.SafeUrlLauncher
import com.example.data.model.AiTool
import com.example.data.model.PlanTier
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.PricingBadge
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TierBadge
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AmberPro
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoseError

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolDetailsScreen(
    tool: AiTool?,
    isFavorited: Boolean,
    userTier: PlanTier,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onUpgradeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var launchFeedback by remember { mutableStateOf<String?>(null) }

    if (tool == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .padding(16.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.minimumInteractiveComponentSize()) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
            }
            EmptyStateCard(
                icon = Icons.Filled.Lock,
                title = "Tool Not Found",
                subtitle = "This AI tool may have been removed or unpublished by an administrator.",
                actionLabel = "Go Back",
                onActionClick = onBack,
            )
        }
        return
    }

    val category = tool.resolvedCategory()
    val accent = categoryAccentColor(category)
    val requiredTier = tool.resolvedRequiredTier()
    val hasAccess = userTier.hasAccessTo(requiredTier)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("tool_details_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
                        .testTag("tool_details_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Navigate back",
                        tint = InkPrimary,
                    )
                }
                Text(
                    text = "TOOL INTEL",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyberCyanBright,
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("tool_details_favorite_button"),
                ) {
                    Icon(
                        imageVector = if (isFavorited) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isFavorited) "Remove from favorites" else "Save to favorites",
                        tint = if (isFavorited) CyberCyanBright else InkSecondary,
                    )
                }
            }
        }

        // Main Hero Card
        item {
            NeonGlassCard(accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = categoryIcon(category),
                            contentDescription = category.label,
                            tint = accent,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tool.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = AmberPro,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${String.format("%.1f", tool.rating)} / 5.0",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkPrimary,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = tool.tagline,
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberCyanBright,
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusPillBadge(text = category.label, color = accent)
                    PricingBadge(pricing = tool.resolvedPricing())
                    TierBadge(tier = requiredTier)
                }
            }
        }

        // Access Control Gate / Launch Action
        item {
            if (hasAccess) {
                NeonGlassCard(accentBorder = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldVerified,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Unlocked with your ${userTier.label} membership",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldVerified,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    CyberGradientButton(
                        text = "Launch Official Tool",
                        icon = Icons.AutoMirrored.Filled.OpenInNew,
                        onClick = {
                            val opened = SafeUrlLauncher.openExternalTool(context, tool.websiteUrl)
                            launchFeedback = if (opened) null else "Could not open HTTPS URL on this device."
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tool_launch_button"),
                    )
                    if (launchFeedback != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = launchFeedback ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoseError,
                        )
                    }
                }
            } else {
                NeonGlassCard(accentBorder = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = AmberPro,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${requiredTier.label} Membership Required",
                            style = MaterialTheme.typography.titleMedium,
                            color = AmberPro,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    val priceLabel = if (requiredTier == PlanTier.PRO) "₹99/month" else "₹199/month"
                    Text(
                        text = "Direct launch links and curated workflow playbooks for ${tool.name} unlock with ${requiredTier.label} ($priceLabel). Your current plan is ${userTier.label}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    Spacer(Modifier.height(14.dp))
                    CyberGradientButton(
                        text = "View ${requiredTier.label} Plans",
                        icon = Icons.Filled.WorkspacePremium,
                        onClick = onUpgradeClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tool_upgrade_cta"),
                    )
                }
            }
        }

        // Description
        item {
            NeonGlassCard {
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = tool.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
        }

        // Highlights
        if (tool.highlights.isNotEmpty()) {
            item {
                NeonGlassCard {
                    Text(
                        text = "Key Capabilities",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        tool.highlights.forEach { bullet ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = CyberCyanBright,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 2.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = bullet,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Tags
        if (tool.tags.isNotEmpty()) {
            item {
                NeonGlassCard {
                    Text(
                        text = "Tags",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tool.tags.forEach { tag ->
                            StatusPillBadge(text = "#$tag", color = ElectricPurple)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
