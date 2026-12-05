package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AiTool
import com.example.data.model.PlanTier
import com.example.data.model.PricingModel
import com.example.data.model.ToolCategory
import com.example.ui.theme.AmberPro
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.DeepViolet
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedGlass
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonCyan

val CyberGradientBrush: Brush
    get() = Brush.horizontalGradient(listOf(DeepViolet, ElectricPurple, NeonCyan))

val SubtleCardBorderBrush: Brush
    get() = Brush.linearGradient(
        listOf(
            ElectricPurple.copy(alpha = 0.45f),
            GlassBorder.copy(alpha = 0.4f),
            NeonCyan.copy(alpha = 0.45f),
        ),
    )

fun categoryIcon(category: ToolCategory): ImageVector = when (category) {
    ToolCategory.WRITING -> Icons.Filled.EditNote
    ToolCategory.IMAGE -> Icons.Filled.Image
    ToolCategory.VIDEO -> Icons.Filled.Movie
    ToolCategory.CODING -> Icons.Filled.Code
    ToolCategory.AUDIO -> Icons.Filled.GraphicEq
    ToolCategory.PRODUCTIVITY -> Icons.Filled.RocketLaunch
    ToolCategory.RESEARCH -> Icons.Filled.Science
    ToolCategory.DESIGN -> Icons.Filled.Brush
}

fun categoryAccentColor(category: ToolCategory): Color = when (category) {
    ToolCategory.WRITING -> CyberCyanBright
    ToolCategory.IMAGE -> ElectricPurple
    ToolCategory.VIDEO -> Color(0xFFEC4899)
    ToolCategory.CODING -> EmeraldVerified
    ToolCategory.AUDIO -> AmberPro
    ToolCategory.PRODUCTIVITY -> NeonCyan
    ToolCategory.RESEARCH -> Color(0xFF818CF8)
    ToolCategory.DESIGN -> Color(0xFFC084FC)
}

@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    val borderMod = if (accentBorder) {
        Modifier.border(1.dp, SubtleCardBorderBrush, shape)
    } else {
        Modifier.border(1.dp, GlassBorder.copy(alpha = 0.7f), shape)
    }
    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(
        modifier = modifier
            .clip(shape)
            .background(CarbonCard)
            .then(borderMod)
            .then(clickMod)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun CyberGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val shape = RoundedCornerShape(16.dp)
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = ElevatedGlass,
            contentColor = InkPrimary,
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(
                if (enabled && !loading) CyberGradientBrush
                else Brush.horizontalGradient(listOf(ElevatedGlass, ElevatedGlass)),
            ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = InkPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun StatusPillBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun TierBadge(tier: PlanTier, modifier: Modifier = Modifier) {
    val color = when (tier) {
        PlanTier.FREE -> CyberCyanBright
        PlanTier.PRO -> ElectricPurple
        PlanTier.PREMIUM -> AmberPro
    }
    StatusPillBadge(text = tier.label, color = color, modifier = modifier)
}

@Composable
fun PricingBadge(pricing: PricingModel, modifier: Modifier = Modifier) {
    val color = when (pricing) {
        PricingModel.FREE -> EmeraldVerified
        PricingModel.FREEMIUM -> CyberCyanBright
        PricingModel.PAID -> AmberPro
    }
    StatusPillBadge(text = pricing.label, color = color, modifier = modifier)
}

@Composable
fun ToolListCard(
    tool: AiTool,
    isFavorited: Boolean,
    userTier: PlanTier,
    onToolClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlightNote: String? = null,
) {
    val category = tool.resolvedCategory()
    val requiredTier = tool.resolvedRequiredTier()
    val isLocked = !userTier.hasAccessTo(requiredTier)
    val accent = categoryAccentColor(category)

    NeonGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tool_card_${tool.id}"),
        accentBorder = tool.featured || highlightNote != null,
        onClick = onToolClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = categoryIcon(category),
                    contentDescription = category.label,
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = tool.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isLocked) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Requires ${requiredTier.label} plan",
                            tint = AmberPro,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = tool.tagline,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onFavoriteClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("favorite_toggle_${tool.id}"),
            ) {
                Icon(
                    imageVector = if (isFavorited) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isFavorited) "Remove from favorites" else "Save to favorites",
                    tint = if (isFavorited) CyberCyanBright else InkMuted,
                )
            }
        }

        if (!highlightNote.isNullOrBlank()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElectricPurple.copy(alpha = 0.12f))
                    .border(1.dp, ElectricPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = CyberCyanBright,
                    modifier = Modifier
                        .size(16.dp)
                        .padding(top = 2.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = highlightNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkPrimary,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusPillBadge(text = category.label, color = accent)
                PricingBadge(pricing = tool.resolvedPricing())
                if (requiredTier != PlanTier.FREE) {
                    TierBadge(tier = requiredTier)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Rating",
                    tint = AmberPro,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = String.format("%.1f", tool.rating),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    NeonGlassCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ElectricPurple.copy(alpha = 0.14f))
                    .border(1.dp, ElectricPurple.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CyberCyanBright,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = InkPrimary,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(Modifier.height(16.dp))
                CyberGradientButton(
                    text = actionLabel,
                    onClick = onActionClick,
                )
            }
        }
    }
}
