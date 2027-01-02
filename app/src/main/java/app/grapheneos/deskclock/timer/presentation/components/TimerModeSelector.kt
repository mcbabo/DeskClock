/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.timer.presentation.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.timer.data.TimerMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerModeSelector(
    selectedMode: TimerMode,
    enabled: Boolean,
    onModeSelected: (TimerMode) -> Unit,
    modifier: Modifier = Modifier
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        TimerMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selectedMode == mode,
                onClick = { onModeSelected(mode) },
                enabled = enabled,
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = TimerMode.entries.size
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(
                        if (mode == TimerMode.REGULAR) R.string.timer else R.string.pomodoro
                    )
                )
            }
        }
    }
}
