package com.Subhana6.Palhem.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.di.AppViewModelFactory
import com.Subhana6.Palhem.core.theme.ParchmentBase
import com.Subhana6.Palhem.core.theme.ParchmentBorder
import com.Subhana6.Palhem.core.theme.ParchmentPage
import com.Subhana6.Palhem.core.theme.RoyalGold
import com.Subhana6.Palhem.core.theme.SageAccent
import com.Subhana6.Palhem.core.theme.TerracottaAccent
import com.Subhana6.Palhem.core.theme.TextPrimary
import com.Subhana6.Palhem.core.theme.TextSecondary
import com.Subhana6.Palhem.core.theme.TraitCrimson
import com.Subhana6.Palhem.core.ui.CrestCard
import com.Subhana6.Palhem.core.ui.LeafSwatch
import com.Subhana6.Palhem.core.ui.PitGlyph
import com.Subhana6.Palhem.core.ui.PrimaryButton
import com.Subhana6.Palhem.core.ui.ScreenBackground
import com.Subhana6.Palhem.core.ui.SecondaryButton
import com.Subhana6.Palhem.core.ui.StatCard
import com.Subhana6.Palhem.core.ui.StemGlyph
import com.Subhana6.Palhem.core.ui.TraitChip
import com.Subhana6.Palhem.core.ui.clockLabel
import com.Subhana6.Palhem.core.ui.leafColourOf
import com.Subhana6.Palhem.core.ui.leafNameRes
import com.Subhana6.Palhem.core.ui.pitNameRes
import com.Subhana6.Palhem.core.ui.roman
import com.Subhana6.Palhem.core.ui.stemNameRes
import com.Subhana6.Palhem.domain.model.RoundSummary
import com.Subhana6.Palhem.domain.model.Variety
import com.Subhana6.Palhem.presentation.dialog.PauseDialog
import kotlin.math.abs
import kotlin.math.floor

@Composable
fun GameRoute(
    session: Int,
    onGameOver: (RoundSummary) -> Unit,
    onRules: () -> Unit,
    onMenu: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(
        key = "ledger_game_$session",
        factory = AppViewModelFactory()
    )
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.RoundOver -> onGameOver(event.summary)
            }
        }
    }

    DisposableEffect(gameViewModel) {
        gameViewModel.resume()
        onDispose { gameViewModel.pause() }
    }

    GameScreen(
        state = state,
        onSelectSeedling = { index -> gameViewModel.selectSeedling(index) },
        onTapCrest = { id -> gameViewModel.tapCrest(id) },
        onGraft = { gameViewModel.graft() },
        onToggleStrike = { gameViewModel.toggleStrikeMode() },
        onClear = { gameViewModel.clearSelection() },
        onOpenPause = { gameViewModel.openPause() },
        onClosePause = { gameViewModel.closePause() },
        onRules = onRules,
        onMenu = onMenu
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onSelectSeedling: (Int) -> Unit,
    onTapCrest: (Int) -> Unit,
    onGraft: () -> Unit,
    onToggleStrike: () -> Unit,
    onClear: () -> Unit,
    onOpenPause: () -> Unit,
    onClosePause: () -> Unit,
    onRules: () -> Unit,
    onMenu: () -> Unit
) {
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.shakeToken) {
        if (state.shakeToken > 0) {
            shake.snapTo(0f)
            shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 500
                    (-8f) at 60
                    8f at 160
                    (-5f) at 260
                    3f at 360
                    0f at 500
                }
            )
        }
    }

    ScreenBackground(
        overlay = listOf(
            Color(0xE6F2EAD8),
            Color(0xF0E8DDC4),
            Color(0xF5DCCFB2)
        ),
        grainTint = TextPrimary,
        grainSeed = 97
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(TerracottaAccent.copy(alpha = abs(shake.value) / 8f * 0.2f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onOpenPause = onOpenPause)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))
                SeedlingRail(state = state, onSelectSeedling = onSelectSeedling)
                Spacer(modifier = Modifier.height(8.dp))
                TargetCard(
                    state = state,
                    modifier = Modifier.offset(x = shake.value.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                BannerSlot(state = state)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CrestGrid(state = state, onTapCrest = onTapCrest)
                }
            }

            ControlsBlock(
                state = state,
                onGraft = onGraft,
                onToggleStrike = onToggleStrike,
                onClear = onClear
            )
        }

        if (state.paused) {
            PauseDialog(
                plotIndex = state.plotIndex,
                sealedCount = state.sealedCount,
                totalCount = state.seedlings.size,
                onResume = onClosePause,
                onRules = onRules,
                onMenu = onMenu
            )
        }
    }
}

@Composable
private fun GameHeader(state: GameUiState, onOpenPause: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(TextPrimary.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(onClick = onOpenPause),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(40.dp)
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.game_plot, roman(state.plotIndex)),
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(
                    R.string.game_sealed,
                    state.sealedCount,
                    state.seedlings.size
                ),
                color = TextPrimary,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = clockLabel(state.secondsLeft),
                color = if (state.secondsLeft <= 15) TraitCrimson else TextPrimary,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            Spacer(modifier = Modifier.height(3.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                for (index in 0 until 3) {
                    val spent = index >= state.sealsLeft
                    Box(modifier = Modifier.size(18.dp)) {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = if (index == 0) {
                                stringResource(R.string.cd_seals)
                            } else {
                                null
                            },
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(if (spent) 0.22f else 1f)
                        )
                        if (spent) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawLine(
                                    color = TraitCrimson,
                                    start = Offset(size.width * 0.15f, size.height * 0.15f),
                                    end = Offset(size.width * 0.85f, size.height * 0.85f),
                                    strokeWidth = 2f * density
                                )
                                drawLine(
                                    color = TraitCrimson,
                                    start = Offset(size.width * 0.85f, size.height * 0.15f),
                                    end = Offset(size.width * 0.15f, size.height * 0.85f),
                                    strokeWidth = 2f * density
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(RoyalGold.copy(alpha = 0.35f))
    )
}

@Composable
private fun SeedlingRail(state: GameUiState, onSelectSeedling: (Int) -> Unit) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(state.seedlings) { index, seedling ->
            val active = index == state.activeSeedling
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ParchmentBase.copy(alpha = 0.92f),
                border = BorderStroke(
                    width = if (active) 2.dp else 1.dp,
                    color = if (active) RoyalGold else ParchmentBorder
                ),
                modifier = Modifier
                    .width(54.dp)
                    .height(62.dp)
                    .scale(if (active) 1.06f else 1f)
                    .clickable { onSelectSeedling(index) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    Image(
                        painter = painterResource(R.drawable.sprite_2),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = roman(index + 1),
                        color = TextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (seedling.link != null) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = null,
                            tint = RoyalGold,
                            modifier = Modifier.size(13.dp)
                        )
                    } else {
                        Spacer(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.dp)
                                .background(ParchmentBorder)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetCard(state: GameUiState, modifier: Modifier = Modifier) {
    val seedling = state.active
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = ParchmentBase.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, ParchmentBorder),
        modifier = modifier
            .fillMaxWidth()
            .height(126.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.game_target,
                    roman(state.activeSeedling + 1)
                ),
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (seedling != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TraitChip(
                        label = stringResource(R.string.trait_leaf),
                        value = stringResource(leafNameRes(seedling.traits.leaf)),
                        sprite = painterResource(R.drawable.sprite_2),
                        spriteDescription = stringResource(R.string.cd_leaf),
                        accent = leafColourOf(seedling.traits.leaf),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        LeafSwatch(
                            leaf = seedling.traits.leaf,
                            highContrast = state.highContrast,
                            glyphSize = 16.dp
                        )
                    }
                    TraitChip(
                        label = stringResource(R.string.trait_stem),
                        value = stringResource(stemNameRes(seedling.traits.stem)),
                        sprite = painterResource(R.drawable.sprite_4),
                        spriteDescription = stringResource(R.string.cd_stem),
                        accent = SageAccent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        StemGlyph(
                            stem = seedling.traits.stem,
                            highContrast = state.highContrast,
                            glyphSize = 16.dp
                        )
                    }
                    TraitChip(
                        label = stringResource(R.string.trait_pit),
                        value = stringResource(pitNameRes(seedling.traits.pit)),
                        sprite = painterResource(R.drawable.sprite_3),
                        spriteDescription = stringResource(R.string.cd_pit),
                        accent = TerracottaAccent,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        PitGlyph(
                            pit = seedling.traits.pit,
                            highContrast = state.highContrast,
                            glyphSize = 16.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerSlot(state: GameUiState) {
    val banner = state.banner
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = banner != null,
            enter = fadeIn(tween(durationMillis = 220)) +
                slideInVertically(tween(durationMillis = 220)) { full -> -full / 3 },
            exit = fadeOut(tween(durationMillis = 260))
        ) {
            if (banner != null) {
                val message = if (banner.varietyNameRes != null && banner.seedlingIndex != null) {
                    stringResource(
                        banner.messageRes,
                        stringResource(banner.varietyNameRes),
                        roman(banner.seedlingIndex + 1)
                    )
                } else if (banner.seedlingIndex != null) {
                    stringResource(banner.messageRes, roman(banner.seedlingIndex + 1))
                } else {
                    stringResource(banner.messageRes)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ParchmentBase.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, RoyalGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sprite_1),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = message,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CrestGrid(state: GameUiState, onTapCrest: (Int) -> Unit) {
    val varieties = state.varieties
    if (varieties.isEmpty()) return
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = state.columns
        val frame = 12f
        val gap = 8f
        val available = minOf(maxWidth.value, 380f)
        val tileWidth = floor((available - 2f * frame - gap * (columns - 1)) / columns)
        val tileHeight = if (columns == 3) 104f else 90f
        val rows = (varieties.size + columns - 1) / columns
        val boardWidth = tileWidth * columns + gap * (columns - 1) + 2f * frame
        val boardHeight = tileHeight * rows + gap * (rows - 1) + 2f * frame
        val selected = state.selected

        Box(
            modifier = Modifier
                .width(boardWidth.dp)
                .height(boardHeight.dp)
                .align(Alignment.Center)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val anchor = Offset(size.width / 2f, 0f)
                val activeLink = state.active?.link
                val proven = mutableListOf<Int>()
                if (activeLink != null) {
                    proven.add(activeLink.low)
                    proven.add(activeLink.high)
                }
                val drawn = if (proven.isNotEmpty()) proven else selected
                val alpha = if (proven.isNotEmpty()) 0.55f else 0.85f
                drawn.forEach { id ->
                    val position = varieties.indexOfFirst { it.id == id }
                    if (position >= 0) {
                        val row = position / columns
                        val column = position % columns
                        val centre = Offset(
                            x = (frame + column * (tileWidth + gap) + tileWidth / 2f) * density,
                            y = (frame + row * (tileHeight + gap) + tileHeight / 2f) * density
                        )
                        val path = Path()
                        path.moveTo(anchor.x, anchor.y)
                        path.cubicTo(
                            anchor.x, anchor.y + (centre.y - anchor.y) * 0.5f,
                            centre.x, anchor.y + (centre.y - anchor.y) * 0.3f,
                            centre.x, centre.y
                        )
                        drawPath(
                            path = path,
                            color = RoyalGold.copy(alpha = alpha),
                            style = Stroke(width = 2f * density)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(frame.dp),
                verticalArrangement = Arrangement.spacedBy(gap.dp)
            ) {
                for (row in 0 until rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
                        for (column in 0 until columns) {
                            val position = row * columns + column
                            if (position < varieties.size) {
                                CrestTile(
                                    variety = varieties[position],
                                    state = state,
                                    tileWidth = tileWidth,
                                    tileHeight = tileHeight,
                                    onTapCrest = onTapCrest
                                )
                            } else {
                                Spacer(
                                    modifier = Modifier
                                        .width(tileWidth.dp)
                                        .height(tileHeight.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CrestTile(
    variety: Variety,
    state: GameUiState,
    tileWidth: Float,
    tileHeight: Float,
    onTapCrest: (Int) -> Unit
) {
    val struck = state.struck.contains(variety.id)
    val selected = state.selected.contains(variety.id)
    val stateLabel = when {
        struck -> stringResource(R.string.state_struck)
        selected -> stringResource(R.string.state_selected)
        else -> stringResource(R.string.state_available)
    }
    CrestCard(
        name = stringResource(variety.nameRes),
        vintage = variety.vintage.toString(),
        traits = variety.traits,
        selected = selected,
        struck = struck,
        proven = state.proven.contains(variety.id),
        highContrast = state.highContrast,
        sprite = painterResource(R.drawable.sprite_3),
        spriteDescription = null,
        tileWidth = tileWidth.dp,
        tileHeight = tileHeight.dp,
        state = stateLabel,
        onClick = { onTapCrest(variety.id) }
    )
}

@Composable
private fun ControlsBlock(
    state: GameUiState,
    onGraft: () -> Unit,
    onToggleStrike: () -> Unit,
    onClear: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        color = ParchmentPage.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            LedgerStrip(state = state)
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = stringResource(R.string.graft_action),
                onClick = onGraft,
                enabled = state.canGraft,
                leadingPainter = painterResource(R.drawable.sprite_1),
                leadingDescription = stringResource(R.string.cd_knife),
                state = if (state.canGraft) {
                    stringResource(R.string.state_ready)
                } else {
                    stringResource(R.string.hint_select_two)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.strike_out),
                    onClick = onToggleStrike,
                    active = state.strikeMode,
                    state = stringResource(
                        if (state.strikeMode) {
                            R.string.state_marking_on
                        } else {
                            R.string.state_marking_off
                        }
                    ),
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.clear_selection),
                    onClick = onClear,
                    enabled = state.selected.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LedgerStrip(state: GameUiState) {
    val multiplierLabel = stringResource(
        when (state.multiplierTier) {
            0 -> R.string.mult_one
            1 -> R.string.mult_one_half
            2 -> R.string.mult_two
            else -> R.string.mult_three
        }
    )
    val cards = mutableListOf<LedgerCell>()
    if (state.score > 0) {
        cards.add(
            LedgerCell(
                caption = stringResource(R.string.stat_score),
                value = state.score.toString(),
                accent = TextPrimary
            )
        )
    }
    cards.add(
        LedgerCell(
            caption = stringResource(R.string.stat_line),
            value = multiplierLabel,
            accent = SageAccent
        )
    )
    if (state.openCount > 0) {
        cards.add(
            LedgerCell(
                caption = stringResource(R.string.stat_open),
                value = state.openCount.toString(),
                accent = TerracottaAccent
            )
        )
    }
    if (cards.size < 2) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cards.forEach { cell ->
            StatCard(
                caption = cell.caption,
                value = cell.value,
                accent = cell.accent,
                announce = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

private data class LedgerCell(
    val caption: String,
    val value: String,
    val accent: Color
)
