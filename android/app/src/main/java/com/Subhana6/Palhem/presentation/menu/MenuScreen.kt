package com.Subhana6.Palhem.presentation.menu

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.di.AppViewModelFactory
import com.Subhana6.Palhem.core.theme.ParchmentBorder
import com.Subhana6.Palhem.core.theme.RoyalGold
import com.Subhana6.Palhem.core.theme.SageAccent
import com.Subhana6.Palhem.core.theme.TerracottaAccent
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextPrimary
import com.Subhana6.Palhem.core.theme.TextSecondary
import com.Subhana6.Palhem.core.ui.PrimaryButton
import com.Subhana6.Palhem.core.ui.ScreenBackground
import com.Subhana6.Palhem.core.ui.SecondaryButton
import com.Subhana6.Palhem.core.ui.StatCard
import com.Subhana6.Palhem.core.ui.roman
import com.Subhana6.Palhem.presentation.dialog.SettingsDialog

@Composable
fun MenuRoute(onPlay: () -> Unit, onRules: () -> Unit) {
    val menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory())
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    MenuScreen(
        state = state,
        onPlay = onPlay,
        onRules = onRules,
        onOpenSettings = { menuViewModel.openSettings() },
        onDismissSettings = { menuViewModel.dismissSettings() },
        onStartingPlot = { plot -> menuViewModel.selectStartingPlot(plot) },
        onAutoStrike = { enabled -> menuViewModel.setAutoStrike(enabled) },
        onHighContrast = { enabled -> menuViewModel.setHighContrast(enabled) },
        onSaveSettings = { menuViewModel.saveSettings() }
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onRules: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissSettings: () -> Unit,
    onStartingPlot: (Int) -> Unit,
    onAutoStrike: (Boolean) -> Unit,
    onHighContrast: (Boolean) -> Unit,
    onSaveSettings: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "menu_decor")
    val glow by transition.animateFloat(
        initialValue = 0.06f,
        targetValue = 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "menu_glow"
    )

    ScreenBackground(
        overlay = listOf(
            Color(0xF2FAF5EC),
            Color(0xEAF2EAD8),
            Color(0xF0E8DDC4)
        ),
        grainTint = TextPrimary,
        grainSeed = 53
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 24f * density
            val skew = size.height * 0.1f
            var x = -skew
            while (x < size.width + skew) {
                drawLine(
                    color = ParchmentBorder.copy(alpha = 0.4f),
                    start = Offset(x, 0f),
                    end = Offset(x + skew, size.height),
                    strokeWidth = 1f * density
                )
                x += spacing
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SageAccent.copy(alpha = glow), Color.Transparent),
                    center = Offset(size.width * 0.72f, size.height * 0.42f),
                    radius = 220f * density
                ),
                radius = 220f * density,
                center = Offset(size.width * 0.72f, size.height * 0.42f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = stringResource(R.string.menu_eyebrow),
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 2.4.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_title_first),
                color = TextPrimary,
                fontSize = 40.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Text(
                text = stringResource(R.string.splash_title_second),
                color = TextPrimary,
                fontSize = 40.sp,
                lineHeight = 42.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Spacer(
                modifier = Modifier
                    .width(96.dp)
                    .height(2.dp)
                    .background(RoyalGold)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.menu_tagline),
                color = TextSecondary,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_2),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(68.dp)
                        .offset(x = (-118).dp, y = 44.dp)
                        .alpha(0.85f)
                )
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(150.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (state.hasLedger) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        caption = stringResource(R.string.stat_best_pedigree),
                        value = state.bestScore.toString(),
                        accent = SageAccent,
                        description = stringResource(
                            R.string.cd_best_pedigree,
                            state.bestScore
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                    )
                    StatCard(
                        caption = stringResource(R.string.stat_deepest_plot),
                        value = roman(state.deepestPlot),
                        accent = TerracottaAccent,
                        description = stringResource(
                            R.string.cd_deepest_plot,
                            roman(state.deepestPlot)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.menu_empty),
                    color = TextMuted,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    letterSpacing = 1.sp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.menu_hint),
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = stringResource(R.string.play),
                onClick = onPlay,
                leadingPainter = painterResource(R.drawable.ic_play),
                state = stringResource(R.string.state_ready),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.rules),
                    onClick = onRules,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.settings),
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        if (state.settingsOpen) {
            SettingsDialog(
                settings = state.settings,
                onStartingPlot = onStartingPlot,
                onAutoStrike = onAutoStrike,
                onHighContrast = onHighContrast,
                onSave = onSaveSettings,
                onDismiss = onDismissSettings
            )
        }
    }
}
