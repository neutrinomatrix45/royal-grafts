package com.Subhana6.Palhem.presentation.almanac

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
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
import com.Subhana6.Palhem.core.theme.RoyalGold
import com.Subhana6.Palhem.core.theme.SageAccent
import com.Subhana6.Palhem.core.theme.TerracottaAccent
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextPrimary
import com.Subhana6.Palhem.core.theme.TextSecondary
import com.Subhana6.Palhem.core.ui.LeafSwatch
import com.Subhana6.Palhem.core.ui.LedgerCard
import com.Subhana6.Palhem.core.ui.PitGlyph
import com.Subhana6.Palhem.core.ui.ScreenBackground
import com.Subhana6.Palhem.core.ui.SecondaryButton
import com.Subhana6.Palhem.core.ui.StemGlyph
import com.Subhana6.Palhem.core.ui.leafNameRes
import com.Subhana6.Palhem.core.ui.pitNameRes
import com.Subhana6.Palhem.core.ui.stemNameRes
import com.Subhana6.Palhem.domain.model.LeafColour
import com.Subhana6.Palhem.domain.model.PitShape
import com.Subhana6.Palhem.domain.model.StemAngle

@Composable
fun AlmanacRoute(onBack: () -> Unit) {
    val almanacViewModel: AlmanacViewModel = viewModel(factory = AppViewModelFactory())
    val state by almanacViewModel.state.collectAsStateWithLifecycle()
    AlmanacPanel(state = state, onBack = onBack)
}

@Composable
fun AlmanacPanel(state: AlmanacUiState, onBack: () -> Unit) {
    ScreenBackground(
        overlay = listOf(
            Color(0xF5FAF5EC),
            Color(0xF0E8DDC4)
        ),
        grainTint = TextPrimary,
        grainSeed = 71
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.icon_home),
                        contentDescription = stringResource(R.string.cd_home),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.almanac_title),
                    color = TextPrimary,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(RoyalGold.copy(alpha = 0.4f))
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 14.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(R.drawable.sprite_1),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.almanac_hero),
                            color = TextSecondary,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                item {
                    RuleCard(
                        sprite = painterResource(R.drawable.sprite_2),
                        title = stringResource(R.string.rule_leaf_title),
                        body = stringResource(R.string.rule_leaf_body),
                        accent = SageAccent
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LeafColour.values().forEach { leaf ->
                                LeafSwatch(leaf = leaf, highContrast = true, glyphSize = 18.dp)
                            }
                        }
                    }
                }

                item {
                    RuleCard(
                        sprite = painterResource(R.drawable.sprite_4),
                        title = stringResource(R.string.rule_stem_title),
                        body = stringResource(R.string.rule_stem_body),
                        accent = TerracottaAccent
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            StemAngle.values().forEach { stem ->
                                StemGlyph(stem = stem, highContrast = true, glyphSize = 20.dp)
                            }
                        }
                    }
                }

                item {
                    RuleCard(
                        sprite = painterResource(R.drawable.sprite_3),
                        title = stringResource(R.string.rule_pit_title),
                        body = stringResource(R.string.rule_pit_body),
                        accent = RoyalGold
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            PitShape.values().forEach { pit ->
                                PitGlyph(pit = pit, highContrast = true, glyphSize = 20.dp)
                            }
                        }
                    }
                }

                item {
                    RuleCard(
                        sprite = painterResource(R.drawable.sprite_5),
                        title = stringResource(R.string.rule_ledger_title),
                        body = stringResource(R.string.rule_ledger_body),
                        accent = TextMuted
                    ) {
                        Text(
                            text = stringResource(R.string.almanac_table),
                            color = TextMuted,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                item {
                    LedgerCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.almanac_example_title),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val traits = state.exampleTraits
                        if (traits != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LeafSwatch(
                                    leaf = traits.leaf,
                                    highContrast = true,
                                    glyphSize = 18.dp
                                )
                                StemGlyph(
                                    stem = traits.stem,
                                    highContrast = true,
                                    glyphSize = 20.dp
                                )
                                PitGlyph(
                                    pit = traits.pit,
                                    highContrast = true,
                                    glyphSize = 20.dp
                                )
                                Text(
                                    text = stringResource(
                                        R.string.almanac_example_reading,
                                        stringResource(leafNameRes(traits.leaf)),
                                        stringResource(stemNameRes(traits.stem)),
                                        stringResource(pitNameRes(traits.pit))
                                    ),
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    letterSpacing = 0.6.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(
                                    R.string.almanac_example_candidates,
                                    state.candidateCount
                                ),
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(
                                    R.string.almanac_example_answer,
                                    stringResource(state.exampleFirstName),
                                    stringResource(state.exampleSecondName)
                                ),
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                item {
                    LedgerCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.almanac_legend_title),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LeafColour.values().forEach { leaf ->
                            LegendRow(name = stringResource(leafNameRes(leaf))) {
                                LeafSwatch(leaf = leaf, highContrast = true, glyphSize = 16.dp)
                            }
                        }
                        StemAngle.values().forEach { stem ->
                            LegendRow(name = stringResource(stemNameRes(stem))) {
                                StemGlyph(stem = stem, highContrast = true, glyphSize = 16.dp)
                            }
                        }
                        PitShape.values().forEach { pit ->
                            LegendRow(name = stringResource(pitNameRes(pit))) {
                                PitGlyph(pit = pit, highContrast = true, glyphSize = 16.dp)
                            }
                        }
                    }
                }

                item {
                    LedgerCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.almanac_varieties_title),
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 17.sp,
                            letterSpacing = 1.6.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        state.varieties.forEach { variety ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(24.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(variety.nameRes),
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = variety.vintage.toString(),
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun RuleCard(
    sprite: Painter,
    title: String,
    body: String,
    accent: Color,
    glyphs: @Composable () -> Unit
) {
    LedgerCard(
        modifier = Modifier.fillMaxWidth(),
        border = accent.copy(alpha = 0.45f)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = sprite,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        glyphs()
    }
}

@Composable
private fun LegendRow(name: String, glyph: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        glyph()
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = name,
            color = TextSecondary,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            letterSpacing = 0.8.sp
        )
    }
}
