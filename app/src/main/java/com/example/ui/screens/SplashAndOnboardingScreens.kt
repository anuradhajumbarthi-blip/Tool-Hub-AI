package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CyberGradientButton
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CyberCyanBright
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianBlack
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    val pulseTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_scale",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        ElectricPurple.copy(alpha = 0.22f),
                        ObsidianBlack,
                        ObsidianBlack,
                    ),
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    NeonCyan.copy(alpha = 0.35f),
                                    ElectricPurple.copy(alpha = 0.12f),
                                    ObsidianBlack.copy(alpha = 0f),
                                ),
                            ),
                        ),
                )
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_fg_1796478808796),
                    contentDescription = "AI Tool Hub emblem",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(104.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(ElectricPurple, CyberCyanBright)),
                            shape = RoundedCornerShape(28.dp),
                        ),
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = "AI TOOL HUB",
                style = MaterialTheme.typography.displaySmall,
                color = InkPrimary,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "CURATED NEURAL DISCOVERY ENGINE",
                style = MaterialTheme.typography.labelMedium,
                color = CyberCyanBright,
            )
        }
    }
}

private data class OnboardingSlide(
    val badge: String,
    val title: String,
    val description: String,
    val drawableRes: Int,
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val slides = listOf(
        OnboardingSlide(
            badge = "CURATED DIRECTORY",
            title = "Every Frontier AI Tool in One Command Center",
            description = "Explore vetted Writing, Coding, Image, Video, Audio, Research, and Design AI tools — including 100% Free ₹0 picks.",
            drawableRes = R.drawable.img_onboarding_discover_1796478809393,
        ),
        OnboardingSlide(
            badge = "GEMINI AI SEARCH",
            title = "Describe Your Goal, Get Your Ideal AI Stack",
            description = "Use built-in Gemini-powered AI Search to match your workflow goals with ranked tools and practical step-by-step tips.",
            drawableRes = R.drawable.img_hero_neural_1796478809854,
        ),
        OnboardingSlide(
            badge = "PRO & PREMIUM ACCESS",
            title = "Cloud Sync, Secure Billing & Protected Roles",
            description = "Sync favorites across devices with Firebase, compare Free ₹0, Pro ₹99/mo & Premium ₹199/mo tiers, and manage verified subscriptions.",
            drawableRes = R.drawable.img_onboarding_membership_1796478811527,
        ),
    )
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("onboarding_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "AI TOOL HUB",
                    style = MaterialTheme.typography.titleSmall,
                    color = CyberCyanBright,
                )
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("onboarding_skip_button"),
                ) {
                    Text(
                        text = "Skip",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary,
                    )
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Image(
                        painter = painterResource(id = slide.drawableRes),
                        contentDescription = slide.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(
                                1.dp,
                                Brush.linearGradient(
                                    listOf(
                                        ElectricPurple.copy(alpha = 0.5f),
                                        NeonCyan.copy(alpha = 0.5f),
                                    ),
                                ),
                                RoundedCornerShape(26.dp),
                            ),
                    )
                    Spacer(Modifier.height(28.dp))
                    StatusPillBadge(text = slide.badge, color = CyberCyanBright)
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = slide.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(slides.size) { index ->
                    val active = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .width(if (active) 28.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (active) CyberCyanBright else InkMuted.copy(alpha = 0.4f)),
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            val isLastPage = pagerState.currentPage == slides.lastIndex
            CyberGradientButton(
                text = if (isLastPage) "Get Started" else "Continue",
                icon = if (isLastPage) Icons.Filled.AutoAwesome else Icons.AutoMirrored.Filled.ArrowForward,
                onClick = {
                    if (isLastPage) {
                        onFinished()
                    } else {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_next_button"),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
