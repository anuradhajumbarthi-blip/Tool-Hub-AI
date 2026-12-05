package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.onGoogleSignInClicked
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.StatusPillBadge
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
import com.example.ui.theme.RoseError

enum class AuthMode {
    LOGIN,
    REGISTER,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthGatewayScreen(
    initialMode: AuthMode = AuthMode.LOGIN,
    onAuthSuccess: (displayName: String?, focusArea: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var authMode by remember { mutableStateOf(initialMode) }
    var preferredName by remember { mutableStateOf("") }
    var selectedFocus by remember { mutableStateOf("Coding & Automation") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val focusOptions = listOf(
        "Coding & Automation",
        "Video & Audio Creation",
        "Writing & Research",
        "Design & Image Gen",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        ElectricPurple.copy(alpha = 0.14f),
                        ObsidianBlack,
                        ObsidianBlack,
                    ),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(12.dp))
            Image(
                painter = painterResource(id = R.drawable.img_app_icon_fg_1796478808796),
                contentDescription = "AI Tool Hub logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.5.dp,
                        Brush.linearGradient(listOf(ElectricPurple, CyberCyanBright)),
                        RoundedCornerShape(20.dp),
                    ),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "AI TOOL HUB",
                style = MaterialTheme.typography.headlineMedium,
                color = InkPrimary,
            )
            Spacer(Modifier.height(4.dp))
            StatusPillBadge(text = "FIREBASE ZERO-TRUST AUTH", color = CyberCyanBright)
            Spacer(Modifier.height(22.dp))

            // Switch between Login and Registration screens
            TabRow(
                selectedTabIndex = authMode.ordinal,
                containerColor = CarbonCard,
                contentColor = InkPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[authMode.ordinal]),
                        color = CyberCyanBright,
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
            ) {
                Tab(
                    selected = authMode == AuthMode.LOGIN,
                    onClick = {
                        authMode = AuthMode.LOGIN
                        errorMessage = null
                    },
                    text = { Text("Login", style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("auth_tab_login"),
                )
                Tab(
                    selected = authMode == AuthMode.REGISTER,
                    onClick = {
                        authMode = AuthMode.REGISTER
                        errorMessage = null
                    },
                    text = { Text("Register", style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("auth_tab_register"),
                )
            }

            Spacer(Modifier.height(20.dp))

            AnimatedContent(
                targetState = authMode,
                label = "auth_mode_transition",
            ) { mode ->
                NeonGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentBorder = true,
                ) {
                    if (mode == AuthMode.LOGIN) {
                        Text(
                            text = "Welcome Back",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Sign in with your Google account to access your synced favorites, AI Search history, membership tier, and protected role permissions.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(Modifier.height(18.dp))
                        CyberGradientButton(
                            text = "Sign in with Google",
                            icon = Icons.Filled.Lock,
                            loading = isLoading,
                            onClick = {
                                isLoading = true
                                errorMessage = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess(null, null)
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    },
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_google_button"),
                        )
                    } else {
                        Text(
                            text = "Create Your AI Hub Account",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Customize your starter profile below, then register securely with Google Sign-In. New accounts start on Free ₹0.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = preferredName,
                            onValueChange = { if (it.length <= 60) preferredName = it },
                            label = { Text("Display Name (optional)") },
                            placeholder = { Text("e.g., Anuradha Dev") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyanBright,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = ElevatedGlass,
                                unfocusedContainerColor = ElevatedGlass,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_name_input"),
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Primary AI Focus",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            focusOptions.forEach { option ->
                                val selected = selectedFocus == option
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedFocus = option },
                                    label = {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricPurple.copy(alpha = 0.25f),
                                        selectedLabelColor = InkPrimary,
                                        containerColor = ElevatedGlass,
                                        labelColor = InkSecondary,
                                    ),
                                )
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        CyberGradientButton(
                            text = "Register with Google",
                            icon = Icons.Filled.PersonAdd,
                            loading = isLoading,
                            onClick = {
                                isLoading = true
                                errorMessage = null
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isLoading = false
                                        onAuthSuccess(
                                            preferredName.trim().ifBlank { null },
                                            selectedFocus,
                                        )
                                    },
                                    onAuthError = { msg ->
                                        isLoading = false
                                        errorMessage = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isLoading = false
                                    },
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_google_button"),
                        )
                    }
                }
            }

            if (errorMessage != null) {
                Spacer(Modifier.height(14.dp))
                NeonGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMessage ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseError,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Honest Auth Provider & Security Notice
            NeonGlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = EmeraldVerified,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Authentication & Role Protection",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "• Google Sign-In via Jetpack Credential Manager is active and provisioned on Firebase Auth.\n" +
                        "• Email/Password sign-in is not auto-provisioned in this environment and must be enabled manually in Firebase Console if needed later.\n" +
                        "• Firestore security rules enforce strict per-user isolation and block client-side role or plan tampering.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
