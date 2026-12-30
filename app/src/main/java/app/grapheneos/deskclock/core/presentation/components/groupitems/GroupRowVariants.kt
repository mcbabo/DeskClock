package app.grapheneos.deskclock.core.presentation.components.groupitems

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import app.grapheneos.deskclock.core.presentation.Layout
import app.grapheneos.deskclock.core.presentation.components.Avatar
import app.grapheneos.deskclock.core.presentation.screenPadding
import app.grapheneos.deskclock.core.theme.DeskClockTheme

/**
 * A [BaseRow] pre-configured for a read-only settings item.
 * Typically navigates to a picker or editor on tap.
 */
@Composable
fun ValueGroupRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    BaseRow(
        title = label,
        modifier = modifier,
        subtitle = supportingContent,
        leading = leadingIcon,
        trailing = {
            Text(text = value)
        },
        enabled = enabled
    )
}

/**
 * A [BaseRow] pre-configured with a [Switch] in the trailing slot.
 */
@Composable
fun SwitchGroupRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    BaseRow(
        title = label,
        modifier = modifier,
        subtitle = supportingContent,
        leading = leadingIcon,
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = if (enabled) onCheckedChange else null,
                enabled = enabled,
            )
        },
        enabled = enabled
    )
}

/** Preview showcasing every row variant defined in this file. */
@Preview
@Composable
fun GroupedListPreview() {
    DeskClockTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.screenPadding(),
                verticalArrangement = Arrangement.spacedBy(Layout.SectionSpacing)
            ) {
                ListGroup(title = "Alarm Configuration") {
                    item {
                        ValueGroupRow(
                            label = "Alarm Label",
                            value = "Work",
                            leadingIcon = {
                                Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = null)
                            }
                        )
                    }

                    item {
                        ValueGroupRow(
                            label = "Ringtone",
                            value = "Cesium",
                            leadingIcon = {
                                Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
                            }
                        )
                    }

                    item {
                        SwitchGroupRow(
                            label = "Vibrate",
                            checked = true,
                            onCheckedChange = {},
                            leadingIcon = {
                                Icon(Icons.Outlined.Vibration, contentDescription = null)
                            }
                        )
                    }
                }

                ListGroup(title = "Actions") {
                    item {
                        BaseRow(
                            title = "Delete Alarm",
                            leading = {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }

                ListGroup(title = "Basic items") {
                    repeat(2) { i ->
                        item {
                            BaseRow(title = "Simple Item ${i + 1}")
                        }
                    }
                }

                ListGroup(title = "Items with avatar") {
                    repeat(2) { i ->
                        item {
                            BaseRow(
                                title = "Simple Item ${i + 1}",
                                leading = { Avatar("S") }
                            )
                        }
                    }
                }
            }
        }
    }
}
