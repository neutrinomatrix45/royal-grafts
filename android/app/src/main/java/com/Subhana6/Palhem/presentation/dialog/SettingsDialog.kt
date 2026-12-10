package com.Subhana6.Palhem.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.theme.ParchmentBase
import com.Subhana6.Palhem.core.theme.ParchmentBorder
import com.Subhana6.Palhem.core.theme.RoyalGold
import com.Subhana6.Palhem.core.theme.SageAccent
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextPrimary
import com.Subhana6.Palhem.core.theme.TextSecondary
import com.Subhana6.Palhem.core.ui.SecondaryButton
import com.Subhana6.Palhem.core.ui.roman
import com.Subhana6.Palhem.domain.model.GameSettings

@Composable
fun SettingsDialog(
    settings: GameSettings,
    onStartingPlot: (Int) -> Unit,
    onAutoStrike: (Boolean) -> Unit,
    onHighContrast: (Boolean) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(14.dp),
        containerColor = ParchmentBase,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.settings_title),
                color = TextPrimary,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                letterSpacing = 1.6.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.settings_start_plot),
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (plot in 1..3) {
                        SecondaryButton(
                            text = roman(plot),
                            onClick = { onStartingPlot(plot) },
                            active = settings.startingPlot == plot,
                            state = stringResource(
                                if (settings.startingPlot == plot) {
                                    R.string.state_selected
                                } else {
                                    R.string.state_available
                                }
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                SettingsToggle(
                    label = stringResource(R.string.settings_auto_strike),
                    hint = stringResource(R.string.settings_auto_strike_hint),
                    checked = settings.autoStrike,
                    onCheckedChange = onAutoStrike
                )
                Spacer(modifier = Modifier.height(10.dp))
                SettingsToggle(
                    label = stringResource(R.string.settings_contrast),
                    hint = stringResource(R.string.settings_contrast_hint),
                    checked = settings.highContrast,
                    onCheckedChange = onHighContrast
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
                Text(
                    text = stringResource(R.string.save),
                    color = SageAccent,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.close),
                    color = TextMuted,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun SettingsToggle(
    label: String,
    hint: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val stateLabel = stringResource(if (checked) R.string.state_on else R.string.state_off)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .semantics { stateDescription = stateLabel },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = hint,
                color = TextMuted,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ParchmentBase,
                checkedTrackColor = SageAccent,
                checkedBorderColor = RoyalGold,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = ParchmentBorder,
                uncheckedBorderColor = ParchmentBorder
            )
        )
    }
}
