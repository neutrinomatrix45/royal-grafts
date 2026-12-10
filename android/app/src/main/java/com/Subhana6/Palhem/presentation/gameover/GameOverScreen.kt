package com.Subhana6.Palhem.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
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
import com.Subhana6.Palhem.core.theme.GoldDeep
import com.Subhana6.Palhem.core.theme.ParchmentBorder
import com.Subhana6.Palhem.core.theme.RoyalGold
import com.Subhana6.Palhem.core.theme.SageAccent
import com.Subhana6.Palhem.core.theme.TerracottaAccent
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TraitCrimson
import com.Subhana6.Palhem.core.ui.PrimaryButton
import com.Subhana6.Palhem.core.ui.ScreenBackground
import com.Subhana6.Palhem.core.ui.SecondaryButton
import com.Subhana6.Palhem.core.ui.StatCard
import com.Subhana6.Palhem.core.ui.roman
import com.Subhana6.Palhem.domain.model.RoundOutcome
import com.Subhana6.Palhem.domain.model.RoundSummary

@Composable
fun GameOverRoute(
    summary: RoundSummary,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val resultViewModel: GameOverViewModel = viewModel(
        key = "ledger_result_${summary.seed}_${summary.score}_${summary.linksSealed}",
        factory = AppViewModelFactory(summary)
    )
    val state by resultViewModel.state.collectAsStateWithLifecycle()
    GameOverScreen(state = state, onPlayAgain = onPlayAgain, onMenu = onMenu)
}

@Composable
fun GameOverScreen(
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val summary = state.summary
    val transition = rememberInfiniteTransition(label = "result_decor")
    val halo by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.42f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "result_halo"
    )
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        revealed = true
    }
    val stamp by animateFloatAsState(
        targetValue = if (revealed) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 300f),
        label = "result_stamp"
    )

    ScreenBackground(
        overlay = listOf(
            Color(0xF0241C14),
            Color(0xEE3B2F23),
            Color(0xF2241C14)
        ),
        grainTint = Color(0xFFF2EAD8),
        grainSeed = 131
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (summary.newRecord) {
                Text(
                    text = stringResource(R.string.result_record),
                    color = RoyalGold,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            Box(
                modifier = Modifier.size(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = RoyalGold.copy(alpha = halo * 0.5f),
                        radius = size.minDimension * 0.46f,
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = Stroke(width = 2f * density)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.sprite_5),
                    contentDescription = stringResource(R.string.cd_seal),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(108.dp)
                        .scale(1.5f - 0.5f * stamp)
                        .alpha(stamp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(
                    if (summary.outcome == RoundOutcome.LANTERN_OUT) {
                        R.string.result_lantern
                    } else {
                        R.string.result_seals
                    }
                ),
                color = TraitCrimson,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (summary.score > 0) {
                    stringResource(R.string.result_points, summary.score)
                } else {
                    stringResource(R.string.result_no_luck)
                },
                color = ParchmentBorder,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                letterSpacing = 0.8.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))
            ResultStats(state = state)

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(
                    R.string.result_seed,
                    roman(summary.plotIndex),
                    summary.seed
                ),
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))
            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                gradient = listOf(RoyalGold, GoldDeep),
                leadingPainter = painterResource(R.drawable.ic_refresh),
                state = stringResource(R.string.state_ready),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = stringResource(R.string.cd_home),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ResultStats(state: GameOverUiState) {
    val summary = state.summary
    val cells = mutableListOf<Triple<String, String, Color>>()
    if (summary.score > 0) {
        cells.add(
            Triple(
                stringResource(R.string.stat_score),
                summary.score.toString(),
                RoyalGold
            )
        )
    }
    if (summary.linksSealed > 0) {
        cells.add(
            Triple(
                stringResource(R.string.stat_links),
                summary.linksSealed.toString(),
                SageAccent
            )
        )
    }
    if (summary.bestLine > 0) {
        cells.add(
            Triple(
                stringResource(R.string.stat_best_line),
                summary.bestLine.toString(),
                TerracottaAccent
            )
        )
    }
    if (cells.size < 2 && state.bestScore > 0) {
        cells.add(
            Triple(
                stringResource(R.string.stat_best_pedigree),
                state.bestScore.toString(),
                SageAccent
            )
        )
    }
    if (cells.size < 2) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cells.take(3).forEach { cell ->
            StatCard(
                caption = cell.first,
                value = cell.second,
                accent = cell.third,
                modifier = Modifier
                    .weight(1f)
                    .height(84.dp)
            )
        }
    }
}
