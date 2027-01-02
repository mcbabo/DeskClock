/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.alarm.presentation.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.grapheneos.deskclock.core.presentation.components.groupitems.GroupRow

private const val MAX_LABEL_LENGTH = 30

/**
 * A row used for editing an alarm's label in place. Tapping the row swaps the
 * trailing text for a focused text field.
 */
@Composable
fun AlarmLabelRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    var isEditing by remember { mutableStateOf(false) }
    var text by remember(value) { mutableStateOf(value) }
    var hasBeenFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val view = LocalView.current

    fun commit() {
        onValueChange(text.trim())
        isEditing = false
        hasBeenFocused = false
        keyboardController?.hide()
    }

    GroupRow(
        modifier = if (!isEditing && enabled) {
            modifier.clickable {
                isEditing = true
                view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            }
        } else {
            modifier
        },
        leadingContent = leadingIcon,
        trailingContent = {
            if (isEditing) {
                BasicTextField(
                    value = text,
                    onValueChange = { newText ->
                        if (newText.length <= MAX_LABEL_LENGTH) {
                            text = newText
                        }
                    },
                    singleLine = true,
                    enabled = enabled,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { commit() }),
                    modifier = Modifier
                        .widthIn(min = 80.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { focusState ->
                            if (focusState.isFocused) {
                                hasBeenFocused = true
                            } else if (hasBeenFocused) {
                                commit()
                            }
                        }
                )
            } else {
                Text(
                    text = value.ifBlank { placeholder },
                )
            }
        },
        enabled = enabled,
        content = { Text(label) }
    )

    LaunchedEffect(isEditing) {
        if (isEditing) focusRequester.requestFocus()
    }
}
