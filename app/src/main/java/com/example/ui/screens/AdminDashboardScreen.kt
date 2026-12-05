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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pending
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AiTool
import com.example.data.model.PlanTier
import com.example.data.model.PricingModel
import com.example.data.model.ToolCategory
import com.example.data.model.UserProfile
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.PricingBadge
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
import com.example.viewmodel.UiState

@Composable
fun AdminDashboardScreen(
    isAdmin: Boolean,
    adminToolsState: UiState<List<AiTool>>,
    adminUsersState: UiState<List<UserProfile>>,
    isPaymentBackendConfigured: Boolean,
    onBack: () -> Unit,
    onSeedSampleCatalog: () -> Unit,
    onSaveTool: (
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
    ) -> Unit,
    onDeleteTool: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!isAdmin) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .padding(16.dp)
                .testTag("admin_access_denied_screen"),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
            }
            Spacer(Modifier.height(24.dp))
            EmptyStateCard(
                icon = Icons.Filled.Lock,
                title = "Protected Admin Dashboard",
                subtitle = "Access denied. Only verified administrators listed in Firestore /admins/{uid} or the bootstrapped verified admin email can access catalog CRUD and user directories.",
                actionLabel = "Return to Profile",
                onActionClick = onBack,
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingTool by remember { mutableStateOf<AiTool?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

    val tools = (adminToolsState as? UiState.Success)?.data.orEmpty()
    val users = (adminUsersState as? UiState.Success)?.data.orEmpty()
    val publishedCount = tools.count { it.published }
    val draftCount = tools.count { !it.published }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("admin_dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = InkPrimary)
                    }
                    Column {
                        StatusPillBadge(text = "RBAC VERIFIED ADMIN", color = EmeraldVerified)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Admin Console",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                    }
                }
            }
        }

        // KPI Overview Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdminStatCard(label = "Published", value = "$publishedCount", color = CyberCyanBright, modifier = Modifier.weight(1f))
                AdminStatCard(label = "Drafts", value = "$draftCount", color = AmberPro, modifier = Modifier.weight(1f))
                AdminStatCard(label = "Users", value = "${users.size}", color = ElectricPurple, modifier = Modifier.weight(1f))
            }
        }

        // Tabs
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CarbonCard,
                contentColor = InkPrimary,
                indicator = { positions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                        color = CyberCyanBright,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, GlassBorder, RoundedCornerShape(14.dp)),
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Tools") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Users") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("System") })
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CyberGradientButton(
                            text = "Add AI Tool",
                            icon = Icons.Filled.Add,
                            onClick = {
                                editingTool = null
                                showEditorDialog = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_add_tool_button"),
                        )
                        OutlinedButton(
                            onClick = onSeedSampleCatalog,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("admin_seed_catalog_button"),
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Seed 18")
                        }
                    }
                }

                if (tools.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.CloudUpload,
                            title = "Firestore Catalog is Empty",
                            subtitle = "Users currently browse built-in sample data. Tap 'Seed 18' to populate live Cloud Firestore documents or add a custom AI tool.",
                            actionLabel = "Seed Sample Catalog Now",
                            onActionClick = onSeedSampleCatalog,
                        )
                    }
                } else {
                    items(tools, key = { it.id }) { tool ->
                        NeonGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tool.name, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                    Text(tool.tagline, style = MaterialTheme.typography.bodySmall, color = InkSecondary, maxLines = 1)
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            editingTool = tool
                                            showEditorDialog = true
                                        },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit ${tool.name}", tint = CyberCyanBright)
                                    }
                                    IconButton(
                                        onClick = { onDeleteTool(tool.id) },
                                        modifier = Modifier.minimumInteractiveComponentSize(),
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete ${tool.name}", tint = RoseError)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPillBadge(
                                    text = if (tool.published) "PUBLISHED" else "DRAFT",
                                    color = if (tool.published) EmeraldVerified else AmberPro,
                                )
                                PricingBadge(pricing = tool.resolvedPricing())
                                TierBadge(tier = tool.resolvedRequiredTier())
                            }
                        }
                    }
                }
            }

            1 -> {
                if (users.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Lock,
                            title = "No User Profiles Found",
                            subtitle = "Authenticated user profiles appear here once members sign in.",
                        )
                    }
                } else {
                    items(users, key = { it.id.ifBlank { it.userId } }) { user ->
                        NeonGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.displayName.ifBlank { "Member" }, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                    Text(user.email, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                                }
                                TierBadge(tier = user.resolvedTier())
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPillBadge(text = "ROLE: ${user.role}", color = ElectricPurple)
                                StatusPillBadge(text = user.resolvedStatus().label, color = CyberCyanBright)
                            }
                        }
                    }
                }
            }

            2 -> {
                item {
                    NeonGlassCard(accentBorder = true) {
                        Text(
                            text = "Production Readiness Checklist",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(10.dp))
                        ReadinessRow("Firebase Auth (Google Sign-In)", true, "Provisioned & active via Credential Manager")
                        ReadinessRow("Cloud Firestore & Zero-Trust Rules", true, "Scoped ownership, PII isolation, & RBAC deployed")
                        ReadinessRow("Firebase AI Logic (Gemini Search)", true, "App Check configured + structured JSON failover")
                        ReadinessRow(
                            "Razorpay Secure Server Backend",
                            isPaymentBackendConfigured,
                            if (isPaymentBackendConfigured) {
                                "Backend endpoint configured in BuildConfig"
                            } else {
                                "Pending external server URL (BuildConfig.PAYMENT_BACKEND_BASE_URL). Zero secret keys stored in APK."
                            },
                        )
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        AdminToolEditorDialog(
            initial = editingTool,
            onDismiss = { showEditorDialog = false },
            onConfirm = { name, tagline, description, category, pricing, tier, url, rating, featured, published, tags, highlights ->
                onSaveTool(
                    editingTool?.id,
                    name,
                    tagline,
                    description,
                    category,
                    pricing,
                    tier,
                    url,
                    rating,
                    featured,
                    published,
                    tags,
                    highlights,
                )
                showEditorDialog = false
            },
        )
    }
}

@Composable
private fun AdminStatCard(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    NeonGlassCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
    ) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = color)
        Text(label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
    }
}

@Composable
private fun ReadinessRow(title: String, ready: Boolean, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = if (ready) Icons.Filled.CheckCircle else Icons.Filled.Pending,
            contentDescription = null,
            tint = if (ready) EmeraldVerified else AmberPro,
            modifier = Modifier
                .size(18.dp)
                .padding(top = 2.dp),
        )
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
    }
}

@Composable
private fun AdminToolEditorDialog(
    initial: AiTool?,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        tagline: String,
        description: String,
        category: String,
        pricing: String,
        tier: String,
        url: String,
        rating: Double,
        featured: Boolean,
        published: Boolean,
        tags: String,
        highlights: String,
    ) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var tagline by remember { mutableStateOf(initial?.tagline.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }
    var websiteUrl by remember { mutableStateOf(initial?.websiteUrl ?: "https://") }
    var ratingText by remember { mutableStateOf((initial?.rating ?: 4.7).toString()) }
    var category by remember { mutableStateOf(initial?.resolvedCategory() ?: ToolCategory.PRODUCTIVITY) }
    var pricing by remember { mutableStateOf(initial?.resolvedPricing() ?: PricingModel.FREE) }
    var requiredTier by remember { mutableStateOf(initial?.resolvedRequiredTier() ?: PlanTier.FREE) }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }
    var published by remember { mutableStateOf(initial?.published ?: true) }
    var tagsRaw by remember { mutableStateOf(initial?.tags?.joinToString(", ").orEmpty()) }
    var highlightsRaw by remember { mutableStateOf(initial?.highlights?.joinToString("\n").orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CarbonCard,
        title = {
            Text(
                text = if (initial == null) "Add AI Tool" else "Edit ${initial.name}",
                color = InkPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Tool Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedGlass,
                        unfocusedContainerColor = ElevatedGlass,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = tagline,
                    onValueChange = { if (it.length <= 140) tagline = it },
                    label = { Text("Tagline") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedGlass,
                        unfocusedContainerColor = ElevatedGlass,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 1200) description = it },
                    label = { Text("Description (min 10 chars)") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedGlass,
                        unfocusedContainerColor = ElevatedGlass,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = websiteUrl,
                    onValueChange = { if (it.length <= 300) websiteUrl = it },
                    label = { Text("HTTPS Website URL") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedGlass,
                        unfocusedContainerColor = ElevatedGlass,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = ratingText,
                    onValueChange = { ratingText = it },
                    label = { Text("Rating (0.0 - 5.0)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ElevatedGlass,
                        unfocusedContainerColor = ElevatedGlass,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Category", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ToolCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricPurple.copy(alpha = 0.25f),
                            ),
                        )
                    }
                }

                Text("Pricing Model", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PricingModel.entries.forEach { pm ->
                        FilterChip(
                            selected = pricing == pm,
                            onClick = { pricing = pm },
                            label = { Text(pm.label) },
                        )
                    }
                }

                Text("Required Membership Tier", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PlanTier.entries.forEach { tier ->
                        FilterChip(
                            selected = requiredTier == tier,
                            onClick = { requiredTier = tier },
                            label = { Text(tier.label) },
                        )
                    }
                }

                OutlinedTextField(
                    value = tagsRaw,
                    onValueChange = { tagsRaw = it },
                    label = { Text("Tags (comma separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = highlightsRaw,
                    onValueChange = { highlightsRaw = it },
                    label = { Text("Highlights (one per line)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Featured on Home", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Published (Visible to Users)", style = MaterialTheme.typography.bodySmall, color = InkPrimary)
                    Switch(checked = published, onCheckedChange = { published = it })
                }

                if (validationError != null) {
                    Text(validationError ?: "", style = MaterialTheme.typography.bodySmall, color = RoseError)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsedRating = ratingText.toDoubleOrNull()
                    when {
                        name.trim().length < 2 -> validationError = "Name must be at least 2 characters."
                        tagline.trim().length < 4 -> validationError = "Tagline must be at least 4 characters."
                        description.trim().length < 10 -> validationError = "Description must be at least 10 characters."
                        !websiteUrl.trim().startsWith("https://") -> validationError = "URL must start with https://"
                        parsedRating == null || parsedRating !in 0.0..5.0 -> validationError = "Rating must be 0.0 to 5.0."
                        else -> onConfirm(
                            name,
                            tagline,
                            description,
                            category.name,
                            pricing.name,
                            requiredTier.name,
                            websiteUrl,
                            parsedRating,
                            featured,
                            published,
                            tagsRaw,
                            highlightsRaw,
                        )
                    }
                },
            ) {
                Text("Save to Firestore", color = CyberCyanBright)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = InkSecondary)
            }
        },
    )
}
