package com.Subhana6.Palhem.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.di.AppViewModelFactory
import com.Subhana6.Palhem.core.theme.RoyalGold
import com.Subhana6.Palhem.core.theme.SageAccent
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextOnDark
import com.Subhana6.Palhem.core.ui.ScreenBackground
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun SplashRoute(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = AppViewModelFactory())
    val finished by splashViewModel.finished.collectAsStateWithLifecycle()
    SplashScreen(finished = finished, onFinished = onFinished)
}

@Composable
fun SplashScreen(finished: Boolean, onFinished: () -> Unit) {
    var handedOver by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(finished, handedOver) {
        if (finished && !handedOver) {
            handedOver = true
            onFinished()
        }
    }

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }
    val entry by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splash_entry"
    )

    val transition = rememberInfiniteTransition(label = "splash_decor")
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_sweep"
    )
    val breathe by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_breathe"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "splash_drift"
    )

    val motes = remember {
        val random = Random(31)
        List(14) {
            Mote(
                x = random.nextFloat(),
                y = random.nextFloat(),
                radius = 1.2f + random.nextFloat() * 2.4f,
                alpha = 0.18f + random.nextFloat() * 0.14f,
                phase = random.nextFloat()
            )
        }
    }

    ScreenBackground(
        overlay = listOf(
            Color(0xF02A2118),
            Color(0xF51B160F),
            Color(0xFA120E09)
        ),
        grainTint = Color(0xFFF2EAD8),
        grainSeed = 19
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            motes.forEach { mote ->
                val shift = ((mote.phase + drift) % 1f)
                drawCircle(
                    color = RoyalGold.copy(alpha = mote.alpha * (1f - shift)),
                    radius = mote.radius * density,
                    center = Offset(
                        x = mote.x * size.width,
                        y = (mote.y - shift * 0.22f + 1f) % 1f * size.height
                    )
                )
            }
            val inset = 20f * density
            drawRect(
                color = RoyalGold.copy(alpha = 0.3f),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(
                    size.width - inset * 2f,
                    size.height - inset * 2f
                ),
                style = Stroke(width = 1f * density)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension * 0.42f
                    val centre = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                RoyalGold.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            center = centre,
                            radius = radius * 1.3f
                        ),
                        radius = radius * 1.3f,
                        center = centre
                    )
                    for (index in 0 until 8) {
                        val angle = Math.toRadians((sweep + index * 45f).toDouble())
                        val point = Offset(
                            x = centre.x + (cos(angle) * radius).toFloat(),
                            y = centre.y + (sin(angle) * radius).toFloat()
                        )
                        drawCircle(
                            color = SageAccent.copy(alpha = 0.35f),
                            radius = 5f * density,
                            center = point,
                            style = Stroke(width = 2f * density)
                        )
                    }
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(160.dp)
                        .scale(breathe * (0.86f + 0.14f * entry))
                        .alpha(entry)
                )
            }

            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = stringResource(R.string.splash_title_first),
                color = TextOnDark,
                fontSize = 40.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.splash_title_second),
                color = TextOnDark,
                fontSize = 40.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                color = RoyalGold,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 3.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(34.dp))
            LinearProgressIndicator(
                color = SageAccent,
                trackColor = Color(0x33F2EAD8),
                modifier = Modifier
                    .width(180.dp)
                    .height(3.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.splash_loading),
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private data class Mote(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val phase: Float
)
