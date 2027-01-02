/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.stopwatch.presentation.components

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.core.presentation.components.groupitems.GroupRow
import app.grapheneos.deskclock.stopwatch.data.Lap
import app.grapheneos.deskclock.stopwatch.util.formatLapTime
import kotlinx.coroutines.launch

@Composable
fun LapListItem(
    lap: Lap,
    isFastestLap: Boolean,
    isSlowestLap: Boolean,
    modifier: Modifier = Modifier
) {
    val localClipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val highlightFontWeight = if (isFastestLap || isSlowestLap) {
        FontWeight.Bold
    } else {
        null
    }

    val highlightColor = if (isFastestLap || isSlowestLap) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val clipData = ClipData.newPlainText(
        "${stringResource(R.string.lap)} ${lap.number}",
        formatLapTime(lap.splitMillis)
    )

    GroupRow(
        modifier = modifier
            .fillMaxWidth()
            .background(highlightColor),
        onLongClick = {
            scope.launch { localClipboard.setClipEntry(clipData.toClipEntry()) }
            Toast.makeText(
                context,
                R.string.lap_time_copied,
                Toast.LENGTH_SHORT
            ).show()
        },
        content = {
            Text(
                text = "${stringResource(R.string.lap)} ${lap.number}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = highlightFontWeight,
            )
        },
        supportingContent = {
            Text(
                text = "+${formatLapTime(lap.splitMillis)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = highlightFontWeight,
            )
        },
        trailingContent = {
            Text(
                text = formatLapTime(lap.totalMillis),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = highlightFontWeight,
            )
        }
    )
}
