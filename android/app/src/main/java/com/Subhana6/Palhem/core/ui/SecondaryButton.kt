package com.Subhana6.Palhem.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Subhana6.Palhem.core.theme.ParchmentBase
import com.Subhana6.Palhem.core.theme.ParchmentBorder
import com.Subhana6.Palhem.core.theme.TerracottaAccent
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextPrimary

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    active: Boolean = false,
    leadingPainter: Painter? = null,
    leadingDescription: String? = null,
    state: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "secondary_press"
    )
    val container by animateColorAsState(
        targetValue = when {
            !enabled -> ParchmentBorder.copy(alpha = 0.45f)
            active -> TerracottaAccent.copy(alpha = 0.22f)
            else -> ParchmentBase.copy(alpha = 0.9f)
        },
        animationSpec = tween(durationMillis = 220),
        label = "secondary_fill"
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        border = BorderStroke(
            width = if (active) 2.dp else 1.dp,
            color = if (active) TerracottaAccent else ParchmentBorder
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = container,
            contentColor = if (active) TerracottaAccent else TextPrimary,
            disabledContainerColor = container,
            disabledContentColor = TextMuted
        ),
        modifier = modifier
            .height(48.dp)
            .scale(press)
            .semantics { state?.let { value -> stateDescription = value } }
    ) {
        if (leadingPainter != null) {
            Image(
                painter = leadingPainter,
                contentDescription = leadingDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontSize = 13.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
    }
}
