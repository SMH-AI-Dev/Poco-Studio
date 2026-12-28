package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LocalStudioStrings
import kotlinx.coroutines.launch
import kotlin.math.abs

private data class OnboardingPage(
    val titleFa: String,
    val subtitleFa: String,
    val badgeFa: String,
    val icon: ImageVector,
    val accentA: Color,
    val accentB: Color
)

@Composable
fun OnboardingScreen(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStudioStrings.current
    val pages = listOf(
        OnboardingPage(
            titleFa = s.onbTitles[0],
            subtitleFa = s.onbSubtitles[0],
            badgeFa = s.onbBadges[0],
            icon = Icons.Rounded.DashboardCustomize,
            accentA = Color(0xFFFFD600),
            accentB = Color(0xFF00E5FF)
        ),
        OnboardingPage(
            titleFa = s.onbTitles[1],
            subtitleFa = s.onbSubtitles[1],
            badgeFa = s.onbBadges[1],
            icon = Icons.Rounded.Keyboard,
            accentA = Color(0xFFA78BFA),
            accentB = Color(0xFFFB7185)
        ),
        OnboardingPage(
            titleFa = s.onbTitles[2],
            subtitleFa = s.onbSubtitles[2],
            badgeFa = s.onbBadges[2],
            icon = Icons.Rounded.CloudSync,
            accentA = Color(0xFF34D399),
            accentB = Color(0xFF38BDF8)
        ),
        OnboardingPage(
            titleFa = s.onbTitles[3],
            subtitleFa = s.onbSubtitles[3],
            badgeFa = s.onbBadges[3],
            icon = Icons.Rounded.BatteryChargingFull,
            accentA = Color(0xFFF5B942),
            accentB = Color(0xFF2DD4BF)
        )
    )

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    val infiniteTransition = rememberInfiniteTransition(label = "onboarding_motion")
    val ringSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_spin"
    )
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float_offset"
    )

    val currentAccent = pages[pagerState.currentPage].accentA

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E17))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(currentAccent.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.34f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f, size.height * 0.34f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF00E5FF).copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.78f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.18f, size.height * 0.78f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: brand + skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFFFD600), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.appTitle, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(s.skipBtn, color = Color(0xFF94A3B8))
                }
            }

            // Swipeable Pager Slides
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { pageIdx ->
                val page = pages[pageIdx]
                val pageOffset = ((pagerState.currentPage - pageIdx) + pagerState.currentPageOffsetFraction).coerceIn(-1f, 1f)
                val scale = 1f - abs(pageOffset) * 0.12f
                val alpha = 1f - abs(pageOffset) * 0.45f

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(164.dp)
                            .offset(y = floatOffset.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(156.dp)
                                .rotate(ringSpin)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(page.accentA, page.accentB, Color.Transparent, page.accentA)
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(142.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF111827))
                                .border(1.dp, page.accentA.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = page.icon,
                                contentDescription = page.titleFa,
                                tint = page.accentA,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(28.dp))

                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = page.accentA.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, page.accentA.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = page.badgeFa,
                            color = page.accentA,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = page.titleFa,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = page.subtitleFa,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFFCBD5E1),
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp
                    )
                }
            }

            // Bottom indicator + Next / Start button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val active = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                            label = "dot_w"
                        )
                        val dotColor by animateColorAsState(
                            targetValue = if (active) currentAccent else Color.White.copy(alpha = 0.28f),
                            label = "dot_color"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < pages.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onFinish()
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (pagerState.currentPage == pages.lastIndex) s.startBtn else s.nextBtn,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (pagerState.currentPage < pages.lastIndex) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
