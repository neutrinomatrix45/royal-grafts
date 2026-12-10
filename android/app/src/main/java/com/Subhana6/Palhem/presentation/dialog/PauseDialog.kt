package com.Subhana6.Palhem.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Subhana6.Palhem.R
import com.Subhana6.Palhem.core.theme.ParchmentBase
import com.Subhana6.Palhem.core.theme.SageAccent
import com.Subhana6.Palhem.core.theme.TextMuted
import com.Subhana6.Palhem.core.theme.TextPrimary
import com.Subhana6.Palhem.core.theme.TextSecondary
import com.Subhana6.Palhem.core.ui.roman

@Composable
fun PauseDialog(
    plotIndex: Int,
    sealedCount: Int,
    totalCount: Int,
    onResume: () -> Unit,
    onRules: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        shape = RoundedCornerShape(14.dp),
        containerColor = ParchmentBase,
        title = {
            Text(
                text = stringResource(R.string.pause_title),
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
                    text = stringResource(
                        R.string.pause_progress,
                        roman(plotIndex),
                        sealedCount,
                        totalCount
                    ),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 1.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text(
                    text = stringResource(R.string.resume),
                    color = SageAccent,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onRules) {
                    Text(
                        text = stringResource(R.string.rules),
                        color = TextMuted,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onMenu) {
                    Text(
                        text = stringResource(R.string.menu),
                        color = TextMuted,
                        fontSize = 14.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    )
}
