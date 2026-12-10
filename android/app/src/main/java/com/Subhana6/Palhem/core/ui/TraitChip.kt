package com.Subhana6.Palhem.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Subhana6.Palhem.core.theme.ParchmentBase
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextPrimary

@Composable
fun TraitChip(
    label: String,
    value: String,
    sprite: Painter,
    spriteDescription: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    glyph: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = ParchmentBase.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = label,
                color = TextMuted,
                fontSize = 9.sp,
                lineHeight = 11.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.Bold
            )
            Image(
                painter = sprite,
                contentDescription = spriteDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(26.dp)
            )
            glyph()
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = value,
                color = TextPrimary,
                fontSize = 11.sp,
                lineHeight = 13.sp,
                letterSpacing = 0.6.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}
