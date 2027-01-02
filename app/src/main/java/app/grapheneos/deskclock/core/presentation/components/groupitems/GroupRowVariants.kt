/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.core.presentation.components.groupitems

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.byValue
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.grapheneos.deskclock.R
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

@Composable
fun NumberGroupRow(
    label: String,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    value: Int,
    range: IntRange,
    step: Int = 1,
    valueText: String = value.toString(),
    decreaseDescription: String? = null,
    increaseDescription: String? = null
) {
    val currentValue = rememberUpdatedState(value)
    val currentValueText = rememberUpdatedState(valueText)
    val currentOnValueChange = rememberUpdatedState(onValueChange)
    val textFieldState = rememberTextFieldState(initialText = value.toString())
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var hasBeenFocused by rememberSaveable { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    fun finishEditing() {
        isEditing = false
        hasBeenFocused = false
        keyboardController?.hide()
    }

    fun commit() {
        if (!isEditing) return
        val newValue = textFieldState.text.toString().toIntOrNull()
            ?.coerceIn(range.first, range.last)
        if (newValue != null && newValue != currentValue.value) {
            currentOnValueChange.value(newValue)
        }
        finishEditing()
    }

    fun cancel() {
        if (!isEditing) return
        textFieldState.setTextAndPlaceCursorAtEnd(currentValue.value.toString())
        finishEditing()
    }

    LaunchedEffect(isEditing) {
        if (isEditing) {
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    BaseRow(
        title = label,
        modifier = modifier,
        subtitle = supportingContent,
        leading = leadingIcon,
        trailing = {
            Row(
                modifier = Modifier.width(160.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        currentOnValueChange.value(currentValue.value - step)
                    },
                    enabled = enabled && !isEditing && currentValue.value - step >= range.first
                ) {
                    Icon(
                        Icons.Default.HorizontalRule,
                        contentDescription = decreaseDescription
                            ?: stringResource(R.string.content_description_decrease)
                    )
                }

                if (isEditing) {
                    BasicTextField(
                        state = textFieldState,
                        inputTransformation = InputTransformation.byValue { _, proposed ->
                            proposed.toString().filter { it in '0'..'9' }
                        },
                        enabled = enabled,
                        textStyle = typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontFeatureSettings = "tnum",
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        onKeyboardAction = KeyboardActionHandler { commit() },
                        lineLimits = TextFieldLineLimits.SingleLine,
                        modifier = Modifier
                            .width(64.dp)
                            .focusRequester(focusRequester)
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    hasBeenFocused = true
                                } else if (hasBeenFocused) {
                                    cancel()
                                }
                            }
                    )
                } else {
                    Text(
                        text = currentValueText.value,
                        style = typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .width(64.dp)
                            .clickable(
                                enabled = enabled,
                                onClickLabel = stringResource(
                                    R.string.content_description_edit_number,
                                    label
                                ),
                                role = Role.Button
                            ) {
                                textFieldState.setTextAndPlaceCursorAtEnd(
                                    currentValue.value.toString()
                                )
                                hasBeenFocused = false
                                isEditing = true
                            }
                    )
                }

                IconButton(
                    onClick = {
                        currentOnValueChange.value(currentValue.value + step)
                    },
                    enabled = enabled && !isEditing && currentValue.value + step <= range.last
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = increaseDescription
                            ?: stringResource(R.string.content_description_increase)
                    )
                }
            }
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

                    item {
                        NumberGroupRow(
                            label = "Minutes",
                            value = 3,
                            onValueChange = {},
                            range = 1..10,
                            step = 1,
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
