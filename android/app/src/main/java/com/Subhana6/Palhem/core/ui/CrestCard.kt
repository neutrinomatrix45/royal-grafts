package com.Subhana6.Palhem.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.theme.ParchmentBase
import com.Subhana6.Palhem.core.theme.ParchmentBorder
import com.Subhana6.Palhem.core.theme.RoyalGold
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextPrimary
import com.Subhana6.Palhem.core.theme.TraitCrimson
import com.Subhana6.Palhem.domain.model.TraitTriple

@Composable
fun CrestCard(
    name: String,
    vintage: String,
    traits: TraitTriple,
    selected: Boolean,
    struck: Boolean,
    proven: Boolean,
    highContrast: Boolean,
    sprite: Painter,
    spriteDescription: String?,
    tileWidth: Dp,
    tileHeight: Dp,
    state: String?,
    onClick: () -> Unit
) {
    val lift by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 420f),
        label = "crest_lift"
    )
    Box(
        modifier = Modifier
            .width(tileWidth)
            .height(tileHeight)
            .scale(lift)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = ParchmentBase.copy(alpha = if (struck) 0.5f else 0.94f),
            border = BorderStroke(
                width = if (selected) 2.dp else 1.dp,
                color = when {
                    selected -> RoyalGold
                    struck -> TraitCrimson.copy(alpha = 0.45f)
                    else -> ParchmentBorder
                }
            ),
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
                .semantics { state?.let { value -> stateDescription = value } }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (struck) 0.38f else 1f)
                    .padding(horizontal = 5.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Image(
                    painter = sprite,
                    contentDescription = spriteDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = name,
                    color = TextPrimary,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = vintage,
                    color = TextMuted,
                    fontSize = 9.sp,
                    lineHeight = 11.sp,
                    letterSpacing = 0.8.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    LeafSwatch(
                        leaf = traits.leaf,
                        highContrast = highContrast,
                        glyphSize = 11.dp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    StemGlyph(
                        stem = traits.stem,
                        highContrast = highContrast,
                        glyphSize = 11.dp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    PitGlyph(
                        pit = traits.pit,
                        highContrast = highContrast,
                        glyphSize = 11.dp
                    )
                }
            }
        }
        if (struck) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawLine(
                    color = TraitCrimson,
                    start = Offset(size.width * 0.12f, size.height * 0.18f),
                    end = Offset(size.width * 0.88f, size.height * 0.82f),
                    strokeWidth = 2f * density
                )
            }
        }
        if (proven) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                tint = RoyalGold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(14.dp)
            )
        }
    }
}
