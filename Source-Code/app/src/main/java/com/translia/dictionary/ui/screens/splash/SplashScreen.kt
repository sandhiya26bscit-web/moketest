package com.translia.dictionary.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.translia.dictionary.ui.components.TransliaLogoMark
import com.translia.dictionary.ui.theme.GoldenYellowSecondary
import com.translia.dictionary.ui.theme.SageGreenTertiary
import com.translia.dictionary.ui.theme.TerracottaPrimary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val logoScale = remember { Animatable(0.65f) }
    val logoAlpha = remember { Animatable(0f) }
    val glyphReveal = remember { Animatable(0f) }
    val wordmarkAlpha = remember { Animatable(0f) }
    val wordmarkOffsetY = remember { Animatable(24f) }
    val dividerProgress = remember { Animatable(0f) }
    val subtitleAlpha = remember { Animatable(0f) }

    val taglineWords = remember {
        listOf("Learn", "Tamil", "and", "English", "together")
    }
    val wordAlphas = remember { taglineWords.map { Animatable(0f) } }
    val wordOffsets = remember { taglineWords.map { Animatable(18f) } }

    val infinite = rememberInfiniteTransition(label = "ambientPulse")
    val haloScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloScale"
    )
    val dotPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dotPhase"
    )

    LaunchedEffect(Unit) {
        // 1. Medallion enters with tactile spring
        launch {
            logoAlpha.animateTo(1f, tween(360, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        // 2. Sculptural letter T & sage leaves reveal
        launch {
            delay(180)
            glyphReveal.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        // 3. TRANSLIA wordmark rises smoothly
        launch {
            delay(500)
            wordmarkAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        launch {
            delay(500)
            wordmarkOffsetY.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
        }
        // 4. Warm three-tone divider sweeps outward
        launch {
            delay(760)
            dividerProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        // 5. Animated tagline reveals word-by-word
        launch {
            delay(960)
            taglineWords.indices.forEach { idx ->
                launch {
                    delay(idx * 120L)
                    wordAlphas[idx].animateTo(1f, tween(380, easing = FastOutSlowInEasing))
                }
                launch {
                    delay(idx * 120L)
                    wordOffsets[idx].animateTo(0f, tween(420, easing = FastOutSlowInEasing))
                }
            }
        }
        // 6. Subtle bilingual caption & pulse dots
        launch {
            delay(1600)
            subtitleAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }

        delay(2750)
        onFinished()
    }

    val bgBrush = Brush.verticalGradient(
        colors = if (isDark) {
            listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surface
            )
        } else {
            listOf(
                MaterialTheme.colorScheme.surface,
                MaterialTheme.colorScheme.background
            )
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle ambient warm organic circles in terracotta, gold, and sage
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = TerracottaPrimary.copy(alpha = if (isDark) 0.14f else 0.08f),
                radius = size.minDimension * 0.45f,
                center = Offset(size.width * 0.12f, size.height * 0.14f)
            )
            drawCircle(
                color = GoldenYellowSecondary.copy(alpha = if (isDark) 0.12f else 0.09f),
                radius = size.minDimension * 0.38f,
                center = Offset(size.width * 0.88f, size.height * 0.22f)
            )
            drawCircle(
                color = SageGreenTertiary.copy(alpha = if (isDark) 0.15f else 0.10f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.82f, size.height * 0.86f)
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Golden breathing halo behind the medallion logo
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .scale(haloScale * logoScale.value)
                        .alpha(0.28f * logoAlpha.value)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    GoldenYellowSecondary.copy(alpha = 0.55f),
                                    TerracottaPrimary.copy(alpha = 0.12f),
                                    MaterialTheme.colorScheme.background.copy(alpha = 0f)
                                )
                            )
                        )
                )
                TransliaLogoMark(
                    size = 128.dp,
                    revealProgress = glyphReveal.value,
                    modifier = Modifier
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Wordmark
            Text(
                text = "TRANSLIA",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    letterSpacing = (2.5f + 3.5f * wordmarkAlpha.value).sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.graphicsLayer {
                    alpha = wordmarkAlpha.value
                    translationY = wordmarkOffsetY.value
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Expanding warm terracotta • golden yellow • sage green rule
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width((42f * dividerProgress.value).dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(TerracottaPrimary)
                )
                Box(
                    modifier = Modifier
                        .size((8f * dividerProgress.value).dp)
                        .clip(CircleShape)
                        .background(GoldenYellowSecondary)
                )
                Box(
                    modifier = Modifier
                        .width((42f * dividerProgress.value).dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(50))
                        .background(SageGreenTertiary)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Animated word-by-word tagline: "Learn Tamil and English together"
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                verticalArrangement = Arrangement.Center
            ) {
                taglineWords.forEachIndexed { index, word ->
                    val tint = when (word) {
                        "Tamil" -> MaterialTheme.colorScheme.primary
                        "English" -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val weight = if (word == "Tamil" || word == "English") {
                        FontWeight.SemiBold
                    } else {
                        FontWeight.Normal
                    }
                    Text(
                        text = if (index < taglineWords.lastIndex) "$word " else word,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = weight,
                            letterSpacing = 0.2.sp
                        ),
                        color = tint,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.graphicsLayer {
                            alpha = wordAlphas[index].value
                            translationY = wordOffsets[index].value
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "தமிழ் ↔ English Dictionary",
                style = MaterialTheme.typography.bodySmall.copy(letterSpacing = 0.8.sp),
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.alpha(subtitleAlpha.value)
            )
        }

        // Bottom pulsing warm indicator dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 44.dp)
                .alpha(subtitleAlpha.value),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val dotColors = listOf(TerracottaPrimary, GoldenYellowSecondary, SageGreenTertiary)
            dotColors.forEachIndexed { index, color ->
                val dist = kotlin.math.abs(dotPhase - index).coerceAtMost(1f)
                val activeScale = 1f + (1f - dist) * 0.45f
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .scale(activeScale)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.55f + (1f - dist) * 0.45f))
                )
            }
        }
    }
}
