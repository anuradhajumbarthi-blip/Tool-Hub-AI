package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AiTool
import com.example.data.model.PlanTier
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.ToolListCard
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedGlass
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.RoseError
import com.example.viewmodel.AiSearchUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSearchScreen(
    tools: List<AiTool>,
    favoriteIds: Set<String>,
    userTier: PlanTier,
    aiSearchState: AiSearchUiState,
    onRunAiSearch: (String) -> Unit,
    onResetAiSearch: () -> Unit,
    onToolClick: (String) -> Unit,
    onToggleFavorite: (AiTool, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }

    val starterPrompts = listOf(
        "Free tools for YouTube Shorts & voiceovers",
        "Best AI stack for Android Kotlin coding",
        "Academic research with citations & audio notes",
        "Create pitch decks & UI mockups fast",
    )

    val instantMatches = remember(query, tools) {
        if (query.isBlank()) {
            emptyList()
        } else {
            tools.filter { tool ->
                tool.name.contains(query, ignoreCase = true) ||
                    tool.tagline.contains(query, ignoreCase = true) ||
                    tool.category.contains(query, ignoreCase = true) ||
                    tool.tags.any { it.contains(query, ignoreCase = true) }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .testTag("ai_search_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                StatusPillBadge(text = "POWERED BY FIREBASE AI LOGIC", color = CyberCyanBright)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "AI Tool Search",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Describe your goal in plain language for Gemini-ranked tool stacks, or filter instantly by keyword.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
        }

        item {
            NeonGlassCard(accentBorder = true) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("What are you trying to build or automate?") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = CyberCyanBright,
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    query = ""
                                    onResetAiSearch()
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear search",
                                    tint = InkSecondary,
                                )
                            }
                        }
                    },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberCyanBright,
                        unfocusedBorderColor = GlassBorder,
                        focusedContainerColor = ElevatedGlass,
                        unfocusedContainerColor = ElevatedGlass,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_search_input"),
                )
                Spacer(Modifier.height(12.dp))
                CyberGradientButton(
                    text = "Find Best AI Tools",
                    icon = Icons.Filled.AutoAwesome,
                    loading = aiSearchState is AiSearchUiState.Loading,
                    enabled = query.isNotBlank(),
                    onClick = { onRunAiSearch(query) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_search_submit_button"),
                )
            }
        }

        // Starter Prompt Chips
        item {
            Text(
                text = "Try an AI Prompt",
                style = MaterialTheme.typography.labelMedium,
                color = InkSecondary,
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                starterPrompts.forEach { sample ->
                    AssistChip(
                        onClick = {
                            query = sample
                            onRunAiSearch(sample)
                        },
                        label = {
                            Text(
                                text = sample,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = CarbonCard,
                        ),
                    )
                }
            }
        }

        // Gemini AI Search Output
        when (aiSearchState) {
            is AiSearchUiState.Loading -> {
                item {
                    NeonGlassCard(accentBorder = true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = CyberCyanBright,
                                strokeWidth = 2.5.dp,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Analyzing AI Tool Hub Catalog...",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                )
                                Text(
                                    text = "Matching your workflow with Gemini structured discovery",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary,
                                )
                            }
                        }
                    }
                }
            }

            is AiSearchUiState.Error -> {
                item {
                    NeonGlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = RoseError,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "AI Search Error",
                                style = MaterialTheme.typography.titleSmall,
                                color = RoseError,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = aiSearchState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(Modifier.height(10.dp))
                        CyberGradientButton(
                            text = "Retry AI Search",
                            onClick = { onRunAiSearch(query) },
                        )
                    }
                }
            }

            is AiSearchUiState.Success -> {
                item {
                    NeonGlassCard(accentBorder = true) {
                        StatusPillBadge(text = "GEMINI WORKFLOW RECOMMENDATION", color = ElectricPurple)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = aiSearchState.result.summary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkPrimary,
                        )
                        AnimatedVisibility(visible = aiSearchState.result.workflowTip.isNotBlank()) {
                            Column {
                                Spacer(Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CyberCyanBright.copy(alpha = 0.12f))
                                        .border(1.dp, CyberCyanBright.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TipsAndUpdates,
                                        contentDescription = null,
                                        tint = CyberCyanBright,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = aiSearchState.result.workflowTip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkPrimary,
                                    )
                                }
                            }
                        }
                    }
                }

                val toolById = tools.associateBy { it.id }
                val matchedPairs = aiSearchState.result.recommendations.mapNotNull { rec ->
                    toolById[rec.toolId]?.let { it to rec.matchReason }
                }

                if (matchedPairs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Search,
                            title = "No exact tool matches returned",
                            subtitle = "Try broadening your prompt or browsing by category.",
                        )
                    }
                } else {
                    items(matchedPairs, key = { "ai_${it.first.id}" }) { (tool, reason) ->
                        ToolListCard(
                            tool = tool,
                            isFavorited = tool.id in favoriteIds,
                            userTier = userTier,
                            onToolClick = { onToolClick(tool.id) },
                            onFavoriteClick = { onToggleFavorite(tool, tool.id in favoriteIds) },
                            highlightNote = reason,
                        )
                    }
                }
            }

            AiSearchUiState.Idle -> Unit
        }

        // Instant local keyword matches while typing
        if (instantMatches.isNotEmpty() && aiSearchState !is AiSearchUiState.Success) {
            item {
                Text(
                    text = "Instant Keyword Matches (${instantMatches.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
            }
            items(instantMatches, key = { "kw_${it.id}" }) { tool ->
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
