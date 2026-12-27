package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.BioCardCoral
import com.example.ui.theme.BioCardCyan
import com.example.ui.theme.BioCardGold
import com.example.ui.theme.BioCardLavender
import com.example.ui.theme.BioCardLime
import com.example.ui.theme.BioCardMint
import com.example.ui.theme.BioCardOrange
import com.example.ui.theme.BioCardSky
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.VazirmatnFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class BioLineSpec(
    val text: String,
    val fontFamily: FontFamily,
    val fontSize: TextUnit,
    val fontWeight: FontWeight,
    val textColor: Color,
    val borderColor: Color,
    val bgColor: Color,
    val isRtl: Boolean,
    val italic: Boolean = false,
    val linkUrl: String? = null,
    val tag: String
)

@Composable
fun AboutScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(80)
        revealed = true
    }

    val infiniteTransition = rememberInfiniteTransition(label = "about_motion")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "wave_phase"
    )
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing), RepeatMode.Restart),
        label = "ring_rotation"
    )
    val breathAlpha by infiniteTransition.animateFloat(
        initialValue = 0.62f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath_alpha"
    )
    val floatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "float_y"
    )
    val shimmerX by infiniteTransition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(3800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "shimmer_x"
    )

    val bioLines = remember {
        listOf(
            BioLineSpec(
                text = "سید مهدی حسینی مهندس نرم افزار کامپیوتر و متخصص هوش مصنوعی",
                fontFamily = VazirmatnFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textColor = BioCardGold,
                borderColor = BioCardGold.copy(alpha = 0.65f),
                bgColor = Color(0xFF1F1B0C).copy(alpha = 0.85f),
                isRtl = true,
                tag = "bio_card_fa"
            ),
            BioLineSpec(
                text = "👤 Seyed Mehdi Hosseini",
                fontFamily = PlayfairDisplayFamily,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                textColor = BioCardCyan,
                borderColor = BioCardCyan.copy(alpha = 0.65f),
                bgColor = Color(0xFF0A1F29).copy(alpha = 0.85f),
                isRtl = false,
                tag = "bio_card_name_en"
            ),
            BioLineSpec(
                text = "💻 Computer Software Engineer and AI specialist",
                fontFamily = SpaceGroteskFamily,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.SemiBold,
                textColor = BioCardLavender,
                borderColor = BioCardLavender.copy(alpha = 0.65f),
                bgColor = Color(0xFF1A142D).copy(alpha = 0.85f),
                isRtl = false,
                italic = true,
                tag = "bio_card_role"
            ),
            BioLineSpec(
                text = "📧 dev.smh.ai@gmail.com",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                textColor = BioCardCoral,
                borderColor = BioCardCoral.copy(alpha = 0.65f),
                bgColor = Color(0xFF28121B).copy(alpha = 0.85f),
                isRtl = false,
                linkUrl = "mailto:dev.smh.ai@gmail.com",
                tag = "bio_card_email"
            ),
            BioLineSpec(
                text = "📱 +98 902 491 2785",
                fontFamily = OutfitFamily,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textColor = BioCardMint,
                borderColor = BioCardMint.copy(alpha = 0.65f),
                bgColor = Color(0xFF0B231D).copy(alpha = 0.85f),
                isRtl = false,
                linkUrl = "tel:+989024912785",
                tag = "bio_card_phone"
            ),
            BioLineSpec(
                text = "🤗 https://huggingface.co/SMH-DEV-AI/",
                fontFamily = SpaceGroteskFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                textColor = BioCardOrange,
                borderColor = BioCardOrange.copy(alpha = 0.65f),
                bgColor = Color(0xFF27180D).copy(alpha = 0.85f),
                isRtl = false,
                linkUrl = "https://huggingface.co/SMH-DEV-AI/",
                tag = "bio_card_hf"
            ),
            BioLineSpec(
                text = "💻 https://github.com/SMH-AI-Dev/",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                textColor = BioCardLime,
                borderColor = BioCardLime.copy(alpha = 0.65f),
                bgColor = Color(0xFF17240E).copy(alpha = 0.85f),
                isRtl = false,
                linkUrl = "https://github.com/SMH-AI-Dev/",
                tag = "bio_card_github"
            ),
            BioLineSpec(
                text = "💻 www.linkedin.com/in/SMH-DEV-AI",
                fontFamily = OutfitFamily,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                textColor = BioCardSky,
                borderColor = BioCardSky.copy(alpha = 0.65f),
                bgColor = Color(0xFF0E1D33).copy(alpha = 0.85f),
                isRtl = false,
                linkUrl = "https://www.linkedin.com/in/SMH-DEV-AI",
                tag = "bio_card_linkedin"
            )
        )
    }

    val cosmicPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_about_cosmic_1798407441764) else null
    val emblemPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_creator_emblem_1798407441786) else null

    Box(modifier = modifier.fillMaxSize()) {
        // Cosmic artwork base
        AsyncImage(
            model = R.drawable.img_about_cosmic_1798407441764,
            contentDescription = stringResource(R.string.cd_about_cosmic),
            placeholder = cosmicPreview,
            error = cosmicPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.55f)
        )

        // Motion-Graphics Aurora Waves & Floating Stardust
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF080C1A).copy(alpha = 0.82f),
                        Color(0xFF0B1124).copy(alpha = 0.62f),
                        Color(0xFF080C1A).copy(alpha = 0.90f)
                    )
                )
            )

            // Animated aurora ribbon 1
            val path1 = Path().apply {
                moveTo(0f, h * 0.25f)
                for (i in 0..8) {
                    val x = w * (i / 8f)
                    val y = h * 0.25f + sin(wavePhase + i * 0.7f) * 38f
                    lineTo(x, y)
                }
            }
            drawPath(
                path = path1,
                brush = Brush.horizontalGradient(listOf(BioCardCyan.copy(alpha = 0.22f), BioCardGold.copy(alpha = 0.28f), BioCardLavender.copy(alpha = 0.22f))),
                style = Stroke(width = 6f)
            )

            // Animated aurora ribbon 2
            val path2 = Path().apply {
                moveTo(0f, h * 0.72f)
                for (i in 0..8) {
                    val x = w * (i / 8f)
                    val y = h * 0.72f + cos(wavePhase * 0.8f + i * 0.6f) * 44f
                    lineTo(x, y)
                }
            }
            drawPath(
                path = path2,
                brush = Brush.horizontalGradient(listOf(BioCardMint.copy(alpha = 0.22f), BioCardSky.copy(alpha = 0.25f), BioCardGold.copy(alpha = 0.18f))),
                style = Stroke(width = 5f)
            )

            // Orbiting luminous particles
            for (i in 0 until 24) {
                val baseX = ((i * 97) % 100) / 100f * w
                val baseY = ((i * 53) % 100) / 100f * h
                val px = baseX + sin(wavePhase + i * 0.9f) * 16f
                val py = baseY + cos(wavePhase + i * 1.1f) * 20f
                val dotColor = when (i % 4) {
                    0 -> BioCardGold
                    1 -> BioCardCyan
                    2 -> BioCardLavender
                    else -> BioCardMint
                }
                drawCircle(
                    color = dotColor.copy(alpha = 0.32f + (i % 3) * 0.14f),
                    radius = 2.5f + (i % 4) * 1.4f,
                    center = Offset(px, py)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated Neural Emblem Header
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(126.dp)
                            .offset(y = floatY.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(124.dp)
                                .rotate(ringRotation)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(BioCardGold, BioCardCyan, BioCardLavender, BioCardMint, BioCardGold)
                                    )
                                )
                        )
                        AsyncImage(
                            model = R.drawable.img_creator_emblem_1798407441786,
                            contentDescription = stringResource(R.string.cd_creator_emblem),
                            placeholder = emblemPreview,
                            error = emblemPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(114.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color(0xFF0A0E17), CircleShape)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "درباره سازنده و چشم‌انداز ما",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Uplifting, Inspiring Animated Persian Message
            item {
                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn(tween(750)) + slideInVertically(tween(750)) { 30 }
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0F172A).copy(alpha = 0.80f),
                        border = BorderStroke(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    BioCardGold.copy(alpha = breathAlpha),
                                    BioCardCyan.copy(alpha = breathAlpha),
                                    BioCardLavender.copy(alpha = breathAlpha)
                                )
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(Color.Transparent, BioCardGold, BioCardCyan, Color.Transparent),
                                            startX = shimmerX * 300f - 100f,
                                            endX = shimmerX * 300f + 160f
                                        )
                                    )
                            )
                            Text(
                                text = "«هر صفحه‌ای که می‌سازید، امضای خلاقیت شماست؛ باور داریم فناوری وقتی زیباترین شکل خود را پیدا می‌کند که سرعت، سادگی و ذوق انسانی را در کنار هم بیاورد. با اعتمادبه‌نفس رؤیاهایتان را طراحی کنید، یاد بگیرید و آینده را رنگ بزنید — شما شایسته بهترین تجربه‌ها هستید.»",
                                fontFamily = VazirmatnFamily,
                                fontSize = 15.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFF1F5F9).copy(alpha = 0.88f + 0.12f * breathAlpha),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "✨ همیشه رو به جلو • با عشق به مهندسی و هنر دیجیتال ✨",
                                fontFamily = VazirmatnFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = BioCardGold.copy(alpha = breathAlpha),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Each requested specification line in its OWN SEPARATE styled frame with distinct font, size, and color!
            bioLines.forEachIndexed { index, spec ->
                item(key = spec.tag) {
                    AnimatedVisibility(
                        visible = revealed,
                        enter = fadeIn(tween(550, delayMillis = 120 + index * 75)) +
                            slideInVertically(tween(550, delayMillis = 120 + index * 75)) { 26 }
                    ) {
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (spec.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = spec.bgColor,
                                border = BorderStroke(1.5.dp, spec.borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag(spec.tag)
                                    .then(
                                        if (spec.linkUrl != null) {
                                            Modifier.clickable {
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(spec.linkUrl)))
                                                } catch (_: Exception) {
                                                }
                                            }
                                        } else Modifier
                                    )
                            ) {
                                Text(
                                    text = spec.text,
                                    fontFamily = spec.fontFamily,
                                    fontSize = spec.fontSize,
                                    fontWeight = spec.fontWeight,
                                    fontStyle = if (spec.italic) FontStyle.Italic else FontStyle.Normal,
                                    color = spec.textColor,
                                    textAlign = TextAlign.Center,
                                    lineHeight = (spec.fontSize.value + 8f).sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Separate decorative laptop badge frame
            item {
                AnimatedVisibility(
                    visible = revealed,
                    enter = fadeIn(tween(650, delayMillis = 820))
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color(0xFF131C31).copy(alpha = 0.85f),
                        border = BorderStroke(1.5.dp, BioCardGold.copy(alpha = 0.5f)),
                        modifier = Modifier.offset(y = (floatY * 0.6f).dp)
                    ) {
                        Text(
                            text = "💻💻",
                            fontSize = 24.sp,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
