package com.Subhana6.Palhem.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.theme.TextPrimary
import kotlin.random.Random

@Composable
fun ScreenBackground(
    overlay: List<Color>,
    modifier: Modifier = Modifier,
    grainTint: Color = TextPrimary,
    grainSeed: Int = 7,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Brush.verticalGradient(overlay))
        )
        PaperGrain(
            modifier = Modifier.matchParentSize(),
            tint = grainTint,
            seed = grainSeed
        )
        content()
    }
}

@Composable
fun PaperGrain(
    modifier: Modifier = Modifier,
    tint: Color = TextPrimary,
    seed: Int = 7,
    dots: Int = 820
) {
    val marks = remember(seed, dots) {
        val random = Random(seed)
        List(dots) {
            GrainMark(
                x = random.nextFloat(),
                y = random.nextFloat(),
                alpha = 0.03f + random.nextFloat() * 0.035f,
                radius = 0.8f + random.nextFloat() * 1.4f
            )
        }
    }
    Canvas(modifier = modifier) {
        marks.forEach { mark ->
            drawCircle(
                color = tint.copy(alpha = mark.alpha),
                radius = mark.radius,
                center = Offset(mark.x * size.width, mark.y * size.height)
            )
        }
    }
}

private data class GrainMark(
    val x: Float,
    val y: Float,
    val alpha: Float,
    val radius: Float
)
