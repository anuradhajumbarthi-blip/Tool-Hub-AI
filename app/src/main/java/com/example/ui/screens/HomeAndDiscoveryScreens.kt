package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AiTool
import com.example.data.model.PlanTier
import com.example.data.model.PricingModel
import com.example.data.model.ToolCategory
import com.example.data.model.UserProfile
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TierBadge
import com.example.ui.components.ToolListCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.AmberPro
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedGlass
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBlack

@Composable
fun HomeScreen(
    profile: UserProfile?,
    tools: List<AiTool>,
    isSampleCatalog: Boolean,
    favoriteIds: Set<String>,
    onToolClick: (String) -> Unit,
    onToggleFavorite: (AiTool, Boolean) -> Unit,
    onOpenAiSearch: () -> Unit,
    onOpenFreeTools: () -> Unit,
    onOpenCategories: (ToolCategory?) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val userTier = profile?.resolvedTier() ?: PlanTier.FREE
    val featuredTools = remember(tools) { tools.filter { it.featured }.ifEmpty { tools.take(5) } }
    val displayName = profile?.displayName?.ifBlank { "Explorer" } ?: "Explorer"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("home_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI TOOL HUB",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyberCyanBright,
                    )
                    Text(
                        text = "Hello, $displayName",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TierBadge(
                        tier = userTier,
                        modifier = Modifier.clickable(onClick = onOpenPlans),
                    )
                    IconButton(
                        onClick = onOpenProfile,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CarbonCard)
                            .border(1.dp, GlassBorder, CircleShape)
                            .testTag("home_profile_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Open Profile",
                            tint = CyberCyanBright,
                        )
                    }
                }
            }
        }

        // Hero Neural Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(ElectricPurple.copy(alpha = 0.6f), NeonCyan.copy(alpha = 0.6f))),
                        RoundedCornerShape(24.dp),
                    )
                    .clickable(onClick = onOpenAiSearch)
                    .testTag("home_hero_banner"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_neural_1796478809854),
                    contentDescription = "Futuristic neural discovery banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.94f),
                                    ObsidianBlack.copy(alpha = 0.68f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPillBadge(text = "GEMINI AI SEARCH", color = CyberCyanBright)
                        if (isSampleCatalog) {
                            StatusPillBadge(text = "SAMPLE CATALOG", color = ElectricPurple)
                        } else {
                            StatusPillBadge(text = "LIVE CLOUD SYNC", color = EmeraldVerified)
                        }
                    }
                    Column {
                        Text(
                            text = "Find the Exact AI Tool\nfor Your Next Build",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(ElevatedGlass.copy(alpha = 0.92f))
                                .border(1.dp, CyberCyanBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = CyberCyanBright,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Ask AI: \"Best free tools for video & voice\"...",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Quick Action Tiles
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickNavTile(
                    label = "Free ₹0",
                    icon = Icons.Filled.CardGiftcard,
                    color = EmeraldVerified,
                    onClick = onOpenFreeTools,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_free_tools"),
                )
                QuickNavTile(
                    label = "Categories",
                    icon = Icons.Filled.Category,
                    color = CyberCyanBright,
                    onClick = { onOpenCategories(null) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_categories"),
                )
                QuickNavTile(
                    label = "Saved",
                    icon = Icons.Filled.Bookmark,
                    color = ElectricPurple,
                    onClick = onOpenFavorites,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_favorites"),
                )
                QuickNavTile(
                    label = "Plans",
                    icon = Icons.Filled.WorkspacePremium,
                    color = AmberPro,
                    onClick = onOpenPlans,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_quick_plans"),
                )
            }
        }

        // Featured Spotlight Carousel
        item {
            SectionHeader(
                title = "Featured Spotlight",
                actionText = "AI Search",
                onAction = onOpenAiSearch,
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(featuredTools, key = { "feat_${it.id}" }) { tool ->
                    val category = tool.resolvedCategory()
                    val accent = categoryAccentColor(category)
                    NeonGlassCard(
                        modifier = Modifier
                            .width(248.dp)
                            .testTag("featured_tool_${tool.id}"),
                        accentBorder = true,
                        onClick = { onToolClick(tool.id) },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StatusPillBadge(text = category.label, color = accent)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = AmberPro,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = String.format("%.1f", tool.rating),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = InkPrimary,
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = tool.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tool.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.height(34.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TierBadge(tier = tool.resolvedRequiredTier())
                        }
                    }
                }
            }
        }

        // Categories strip
        item {
            SectionHeader(
                title = "Browse Categories",
                actionText = "See All",
                onAction = { onOpenCategories(null) },
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(ToolCategory.entries) { cat ->
                    val accent = categoryAccentColor(cat)
                    val count = tools.count { it.resolvedCategory() == cat }
                    NeonGlassCard(
                        modifier = Modifier
                            .width(136.dp)
                            .testTag("home_category_${cat.name.lowercase()}"),
                        onClick = { onOpenCategories(cat) },
                        contentPadding = PaddingValues(12.dp),
                    ) {
                        Icon(
                            imageVector = categoryIcon(cat),
                            contentDescription = cat.label,
                            tint = accent,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            maxLines = 1,
                        )
                        Text(
                            text = "$count tools",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary,
                        )
                    }
                }
            }
        }

        // Trending Catalog Header
        item {
            SectionHeader(
                title = "Top AI Tools",
                actionText = "Free Only",
                onAction = onOpenFreeTools,
            )
        }

        items(tools.take(10), key = { it.id }) { tool ->
            ToolListCard(
                tool = tool,
                isFavorited = tool.id in favoriteIds,
                userTier = userTier,
                onToolClick = { onToolClick(tool.id) },
                onFavoriteClick = { onToggleFavorite(tool, tool.id in favoriteIds) },
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun QuickNavTile(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NeonGlassCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = color,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = InkPrimary,
        )
        TextButton(onClick = onAction) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = CyberCyanBright,
            )
        }
    }
}

@Composable
fun FreeToolsScreen(
    tools: List<AiTool>,
    favoriteIds: Set<String>,
    userTier: PlanTier,
    onToolClick: (String) -> Unit,
    onToggleFavorite: (AiTool, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var strictlyFreeOnly by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<ToolCategory?>(null) }
    var searchText by remember { mutableStateOf("") }

    val filteredTools = remember(tools, strictlyFreeOnly, selectedCategory, searchText) {
        tools.filter { tool ->
            val pricing = tool.resolvedPricing()
            val tierOk = tool.resolvedRequiredTier() == PlanTier.FREE
            val priceOk = if (strictlyFreeOnly) {
                pricing == PricingModel.FREE
            } else {
                pricing == PricingModel.FREE || pricing == PricingModel.FREEMIUM
            }
            val categoryOk = selectedCategory == null || tool.resolvedCategory() == selectedCategory
            val queryOk = searchText.isBlank() ||
                tool.name.contains(searchText, ignoreCase = true) ||
                tool.tagline.contains(searchText, ignoreCase = true) ||
                tool.tags.any { it.contains(searchText, ignoreCase = true) }
            tierOk && priceOk && categoryOk && queryOk
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("free_tools_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                StatusPillBadge(text = "ZERO COST ACCESS • ₹0", color = EmeraldVerified)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Free AI Tools",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Curated high-impact AI tools available immediately on the Free ₹0 tier.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                placeholder = { Text("Filter free tools by name or tag...") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = CyberCyanBright)
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberCyanBright,
                    unfocusedBorderColor = GlassBorder,
                    focusedContainerColor = CarbonCard,
                    unfocusedContainerColor = CarbonCard,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("free_tools_search_input"),
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = !strictlyFreeOnly,
                        onClick = { strictlyFreeOnly = false },
                        label = { Text("Free + Freemium") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldVerified.copy(alpha = 0.22f),
                            selectedLabelColor = InkPrimary,
                            containerColor = CarbonCard,
                            labelColor = InkSecondary,
                        ),
                    )
                }
                item {
                    FilterChip(
                        selected = strictlyFreeOnly,
                        onClick = { strictlyFreeOnly = true },
                        label = { Text("100% Free Only") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldVerified.copy(alpha = 0.22f),
                            selectedLabelColor = InkPrimary,
                            containerColor = CarbonCard,
                            labelColor = InkSecondary,
                        ),
                    )
                }
                items(ToolCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = if (selectedCategory == cat) null else cat
                        },
                        label = { Text(cat.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricPurple.copy(alpha = 0.25f),
                            selectedLabelColor = InkPrimary,
                            containerColor = CarbonCard,
                            labelColor = InkSecondary,
                        ),
                    )
                }
            }
        }

        if (filteredTools.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.CardGiftcard,
                    title = "No matching free tools",
                    subtitle = "Try clearing the category or search filter to explore all Free ₹0 tools.",
                    actionLabel = "Reset Filters",
                    onActionClick = {
                        strictlyFreeOnly = false
                        selectedCategory = null
                        searchText = ""
                    },
                )
            }
        } else {
            items(filteredTools, key = { it.id }) { tool ->
                ToolListCard(
                    tool = tool,
                    isFavorited = tool.id in favoriteIds,
                    userTier = userTier,
                    onToolClick = { onToolClick(tool.id) },
                    onFavoriteClick = { onToggleFavorite(tool, tool.id in favoriteIds) },
                )
            }
        }
    }
}

@Composable
fun CategoriesScreen(
    tools: List<AiTool>,
    favoriteIds: Set<String>,
    userTier: PlanTier,
    initialCategory: ToolCategory?,
    onToolClick: (String) -> Unit,
    onToggleFavorite: (AiTool, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeCategory by remember(initialCategory) { mutableStateOf(initialCategory) }

    BackHandler(enabled = activeCategory != null) {
        activeCategory = null
    }

    val currentCategory = activeCategory
    if (currentCategory == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("categories_screen"),
        ) {
            StatusPillBadge(text = "8 SPECIALIZED DOMAINS", color = CyberCyanBright)
            Spacer(Modifier.height(6.dp))
            Text(
                text = "AI Categories",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
            )
            Text(
                text = "Choose a domain to explore free, Pro, and Premium tools.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
            Spacer(Modifier.height(16.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(ToolCategory.entries) { category ->
                    val count = tools.count { it.resolvedCategory() == category }
                    val accent = categoryAccentColor(category)
                    NeonGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("category_tile_${category.name.lowercase()}"),
                        accentBorder = true,
                        onClick = { activeCategory = category },
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = categoryIcon(category),
                                contentDescription = category.label,
                                tint = accent,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = category.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(10.dp))
                        StatusPillBadge(text = "$count tools", color = accent)
                    }
                }
            }
        }
    } else {
        val categoryTools = remember(tools, currentCategory) {
            tools.filter { it.resolvedCategory() == currentCategory }
        }
        val accent = categoryAccentColor(currentCategory)
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .testTag("category_detail_${currentCategory.name.lowercase()}"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    IconButton(
                        onClick = { activeCategory = null },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("category_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to all categories",
                            tint = InkPrimary,
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        StatusPillBadge(text = "${categoryTools.size} CURATED TOOLS", color = accent)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = currentCategory.label,
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                    }
                }
            }
            if (categoryTools.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = categoryIcon(currentCategory),
                        title = "No tools in ${currentCategory.label} yet",
                        subtitle = "Admins can add new tools to this category anytime from the Admin Dashboard.",
                    )
                }
            } else {
                items(categoryTools, key = { it.id }) { tool ->
                    ToolListCard(
                        tool = tool,
                        isFavorited = tool.id in favoriteIds,
                        userTier = userTier,
                        onToolClick = { onToolClick(tool.id) },
                        onFavoriteClick = { onToggleFavorite(tool, tool.id in favoriteIds) },
                    )
                }
            }
        }
    }
}
