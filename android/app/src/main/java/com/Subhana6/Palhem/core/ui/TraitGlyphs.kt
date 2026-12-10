package com.Subhana6.Palhem.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.theme.ParchmentBase
import com.Subhana6.Palhem.core.theme.TextPrimary
import com.Subhana6.Palhem.core.theme.TraitAmber
import com.Subhana6.Palhem.core.theme.TraitCrimson
import com.Subhana6.Palhem.core.theme.TraitJade
import com.Subhana6.Palhem.domain.model.LeafColour
import com.Subhana6.Palhem.domain.model.PitShape
import com.Subhana6.Palhem.domain.model.StemAngle
import kotlin.math.cos
import kotlin.math.sin

fun leafColourOf(leaf: LeafColour): Color = when (leaf) {
    LeafColour.JADE -> TraitJade
    LeafColour.AMBER -> TraitAmber
    LeafColour.CRIMSON -> TraitCrimson
}

fun leafNameRes(leaf: LeafColour): Int = when (leaf) {
    LeafColour.JADE -> R.string.leaf_jade
    LeafColour.AMBER -> R.string.leaf_amber
    LeafColour.CRIMSON -> R.string.leaf_crimson
}

fun stemNameRes(stem: StemAngle): Int = when (stem) {
    StemAngle.UPRIGHT -> R.string.stem_upright
    StemAngle.SLANTED -> R.string.stem_slanted
    StemAngle.ARCHED -> R.string.stem_arched
}

fun pitNameRes(pit: PitShape): Int = when (pit) {
    PitShape.ROUND -> R.string.pit_round
    PitShape.OVAL -> R.string.pit_oval
    PitShape.POINTED -> R.string.pit_pointed
}

@Composable
fun LeafSwatch(
    leaf: LeafColour,
    highContrast: Boolean,
    modifier: Modifier = Modifier,
    glyphSize: Dp = 16.dp
) {
    val tint = leafColourOf(leaf)
    val badge = when (leaf) {
        LeafColour.JADE -> stringResource(R.string.badge_jade)
        LeafColour.AMBER -> stringResource(R.string.badge_amber)
        LeafColour.CRIMSON -> stringResource(R.string.badge_crimson)
    }
    Box(
        modifier = modifier.size(glyphSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(glyphSize)) {
            drawRoundRectFill(tint)
            if (highContrast) {
                drawLeafPattern(leaf)
            }
        }
        if (highContrast) {
            Text(
                text = badge,
                color = ParchmentBase,
                fontSize = 9.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun DrawScope.drawRoundRectFill(tint: Color) {
    drawRoundRect(
        color = tint,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.minDimension * 0.22f)
    )
}

private fun DrawScope.drawLeafPattern(leaf: LeafColour) {
    val ink = ParchmentBase.copy(alpha = 0.75f)
    val step = size.minDimension / 4f
    when (leaf) {
        LeafColour.JADE -> {
            var x = -size.width
            while (x < size.width) {
                drawLine(
                    color = ink,
                    start = Offset(x, size.height),
                    end = Offset(x + size.height, 0f),
                    strokeWidth = 1.2f
                )
                x += step
            }
        }

        LeafColour.AMBER -> {
            var row = step / 2f
            while (row < size.height) {
                var col = step / 2f
                while (col < size.width) {
                    drawCircle(color = ink, radius = 0.9f, center = Offset(col, row))
                    col += step
                }
                row += step
            }
        }

        LeafColour.CRIMSON -> {
            var x = 0f
            while (x <= size.width) {
                drawLine(
                    color = ink,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = 0f
            while (y <= size.height) {
                drawLine(
                    color = ink,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
    }
}

@Composable
fun StemGlyph(
    stem: StemAngle,
    highContrast: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary,
    glyphSize: Dp = 18.dp
) {
    val stroke = if (highContrast) 3f else 2f
    Canvas(modifier = modifier.size(glyphSize)) {
        val width = size.width
        val height = size.height
        when (stem) {
            StemAngle.UPRIGHT -> drawLine(
                color = tint,
                start = Offset(width / 2f, height * 0.08f),
                end = Offset(width / 2f, height * 0.92f),
                strokeWidth = stroke * density
            )

            StemAngle.SLANTED -> {
                val angle = Math.toRadians(28.0)
                val half = height * 0.42f
                val dx = (sin(angle) * half).toFloat()
                val dy = (cos(angle) * half).toFloat()
                drawLine(
                    color = tint,
                    start = Offset(width / 2f - dx, height / 2f + dy),
                    end = Offset(width / 2f + dx, height / 2f - dy),
                    strokeWidth = stroke * density
                )
            }

            StemAngle.ARCHED -> {
                val path = Path()
                path.moveTo(width * 0.24f, height * 0.9f)
                path.cubicTo(
                    width * 0.18f, height * 0.3f,
                    width * 0.72f, height * 0.12f,
                    width * 0.84f, height * 0.26f
                )
                drawPath(path = path, color = tint, style = Stroke(width = stroke * density))
            }
        }
    }
}

@Composable
fun PitGlyph(
    pit: PitShape,
    highContrast: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary,
    glyphSize: Dp = 18.dp
) {
    val stroke = if (highContrast) 3f else 2f
    Canvas(modifier = modifier.size(glyphSize)) {
        val width = size.width
        val height = size.height
        when (pit) {
            PitShape.ROUND -> drawCircle(
                color = tint,
                radius = width * 0.34f,
                center = Offset(width / 2f, height / 2f),
                style = Stroke(width = stroke * density)
            )

            PitShape.OVAL -> drawOval(
                color = tint,
                topLeft = Offset(width * 0.26f, height * 0.12f),
                size = Size(width * 0.48f, height * 0.76f),
                style = Stroke(width = stroke * density)
            )

            PitShape.POINTED -> {
                val path = Path()
                path.moveTo(width / 2f, height * 0.1f)
                path.cubicTo(
                    width * 0.9f, height * 0.5f,
                    width * 0.82f, height * 0.9f,
                    width / 2f, height * 0.9f
                )
                path.cubicTo(
                    width * 0.18f, height * 0.9f,
                    width * 0.1f, height * 0.5f,
                    width / 2f, height * 0.1f
                )
                drawPath(path = path, color = tint, style = Stroke(width = stroke * density))
            }
        }
    }
}
