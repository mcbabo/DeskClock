package app.grapheneos.deskclock.timer.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.grapheneos.deskclock.R
import app.grapheneos.deskclock.timer.data.Pomodoro

@Composable
fun PomodoroDurationRow(
    label: String,
    minutes: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    PomodoroStepperRow(
        label = label,
        value = minutes,
        valueText = stringResource(R.string.pomodoro_minutes, minutes),
        minValue = Pomodoro.MIN_DURATION_MINUTES,
        maxValue = Pomodoro.MAX_DURATION_MINUTES,
        onDecrease = onDecrease,
        onIncrease = onIncrease,
        decreaseDescription = stringResource(R.string.decrease_duration, label),
        increaseDescription = stringResource(R.string.increase_duration, label),
        modifier = modifier
    )
}

@Composable
fun PomodoroPhaseCountRow(
    label: String,
    count: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    PomodoroStepperRow(
        label = label,
        value = count,
        valueText = count.toString(),
        minValue = Pomodoro.MIN_FOCUS_SESSIONS_BEFORE_LONG_BREAK,
        maxValue = Pomodoro.MAX_FOCUS_SESSIONS_BEFORE_LONG_BREAK,
        onDecrease = onDecrease,
        onIncrease = onIncrease,
        decreaseDescription = stringResource(R.string.decrease_focus_phases),
        increaseDescription = stringResource(R.string.increase_focus_phases),
        modifier = modifier
    )
}

@Composable
private fun PomodoroStepperRow(
    label: String,
    value: Int,
    valueText: String,
    minValue: Int,
    maxValue: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    decreaseDescription: String,
    increaseDescription: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f)
        )
        StepperButton(
            onClick = onDecrease,
            enabled = value > minValue,
            contentDescription = decreaseDescription,
            icon = Icons.Outlined.Remove
        )
        Text(
            text = valueText,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(64.dp)
        )
        StepperButton(
            onClick = onIncrease,
            enabled = value < maxValue,
            contentDescription = increaseDescription,
            icon = Icons.Outlined.Add
        )
    }
}

@Composable
private fun StepperButton(
    onClick: () -> Unit,
    enabled: Boolean,
    contentDescription: String,
    icon: ImageVector
) {
    FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}
