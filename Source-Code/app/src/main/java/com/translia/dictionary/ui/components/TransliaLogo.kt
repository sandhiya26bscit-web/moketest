package com.translia.dictionary.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.translia.dictionary.ui.theme.CreamBackground
import com.translia.dictionary.ui.theme.DarkBrownOnBackground
import com.translia.dictionary.ui.theme.GoldenYellowSecondary
import com.translia.dictionary.ui.theme.SageGreenTertiary
import com.translia.dictionary.ui.theme.TerracottaPrimary

/**
 * Bespoke TRANSLIA emblem featuring a sculptural serif "T" framed in a warm cream
 * medallion with golden yellow trim, terracotta finial, and sage green leaf accents.
 */
@Composable
fun TransliaLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    revealProgress: Float = 1f,
    showShadow: Boolean = true
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val s = minOf(w, h) / 100f
        val progress = revealProgress.coerceIn(0f, 1f)

        // Optional soft warm dark brown shadow
        if (showShadow) {
            drawRoundRect(
                color = DarkBrownOnBackground.copy(alpha = 0.16f * progress),
                topLeft = Offset(8f * s, 11f * s),
                size = Size(84f * s, 84f * s),
                cornerRadius = CornerRadius(24f * s, 24f * s)
            )
        }

        // Cream medallion base
        drawRoundRect(
            color = CreamBackground,
            topLeft = Offset(8f * s, 6f * s),
            size = Size(84f * s, 84f * s),
            cornerRadius = CornerRadius(24f * s, 24f * s)
        )

        // Terracotta outer rim accent
        drawRoundRect(
            color = TerracottaPrimary.copy(alpha = 0.18f),
            topLeft = Offset(8f * s, 6f * s),
            size = Size(84f * s, 84f * s),
            cornerRadius = CornerRadius(24f * s, 24f * s),
            style = Stroke(width = 1.6f * s)
        )

        // Golden yellow refined inner border
        drawRoundRect(
            color = GoldenYellowSecondary.copy(alpha = 0.92f * progress),
            topLeft = Offset(15f * s, 13f * s),
            size = Size(70f * s, 70f * s),
            cornerRadius = CornerRadius(17f * s, 17f * s),
            style = Stroke(width = 2.6f * s)
        )

        // Inner emblem scale reveal
        val glyphScale = 0.85f + 0.15f * progress
        scale(scale = glyphScale, pivot = Offset(50f * s, 48f * s)) {
            // Terracotta crown diamond finial
            val diamond = Path().apply {
                moveTo(50f * s, 19.5f * s)
                lineTo(55.5f * s, 25f * s)
                lineTo(50f * s, 30.5f * s)
                lineTo(44.5f * s, 25f * s)
                close()
            }
            drawPath(diamond, color = TerracottaPrimary.copy(alpha = progress))

            // Sculptural serif letter T in rich dark brown
            val letterT = Path().apply {
                moveTo(25.5f * s, 33f * s)
                lineTo(74.5f * s, 33f * s)
                lineTo(74.5f * s, 44.5f * s)
                lineTo(69.2f * s, 44.5f * s)
                quadraticTo(67.2f * s, 39f * s, 62.5f * s, 38.8f * s)
                lineTo(55.8f * s, 38.8f * s)
                lineTo(55.8f * s, 69f * s)
                quadraticTo(55.8f * s, 72.2f * s, 60.4f * s, 72.8f * s)
                lineTo(60.4f * s, 76.8f * s)
                lineTo(39.6f * s, 76.8f * s)
                lineTo(39.6f * s, 72.8f * s)
                quadraticTo(44.2f * s, 72.2f * s, 44.2f * s, 69f * s)
                lineTo(44.2f * s, 38.8f * s)
                lineTo(37.5f * s, 38.8f * s)
                quadraticTo(32.8f * s, 39f * s, 30.8f * s, 44.5f * s)
                lineTo(25.5f * s, 44.5f * s)
                close()
            }
            drawPath(letterT, color = DarkBrownOnBackground.copy(alpha = progress))

            // Golden yellow shimmer bar along top edge of T
            drawLine(
                color = GoldenYellowSecondary.copy(alpha = 0.95f * progress),
                start = Offset(31f * s, 33.4f * s),
                end = Offset(69f * s, 33.4f * s),
                strokeWidth = 2.4f * s,
                cap = StrokeCap.Round
            )

            // Twin sage green palm-leaf flourishes flanking the base of T
            val leftLeaf = Path().apply {
                moveTo(39f * s, 75.8f * s)
                quadraticTo(29.5f * s, 74.8f * s, 24.5f * s, 66.8f * s)
                quadraticTo(32f * s, 66.2f * s, 39f * s, 72.2f * s)
                close()
            }
            val rightLeaf = Path().apply {
                moveTo(61f * s, 75.8f * s)
                quadraticTo(70.5f * s, 74.8f * s, 75.5f * s, 66.8f * s)
                quadraticTo(68f * s, 66.2f * s, 61f * s, 72.2f * s)
                close()
            }
            drawPath(leftLeaf, color = SageGreenTertiary.copy(alpha = progress))
            drawPath(rightLeaf, color = SageGreenTertiary.copy(alpha = progress))
        }
    }
}

/**
 * Small warm terracotta circular brand badge for headers/about cards.
 */
@Composable
fun TransliaCompactLogo(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    TransliaLogoMark(
        modifier = modifier,
        size = size,
        revealProgress = 1f,
        showShadow = false
    )
}
