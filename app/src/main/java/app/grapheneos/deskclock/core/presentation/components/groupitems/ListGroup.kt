/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.core.presentation.components.groupitems

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp

/**
 * DSL scope used inside [ListGroup] to declare each row, without
 * exposing the underlying list collection to callers.
 */
interface ListGroupScope {
    @Composable
    fun item(
        onClick: (() -> Unit)? = null,
        enabled: Boolean = true,
        content: @Composable () -> Unit
    )

    @Composable
    fun switchItem(
        label: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        enabled: Boolean = true,
        leadingIcon: (@Composable () -> Unit)? = null,
        supportingContent: (@Composable () -> Unit)? = null,
    )

    @Composable
    fun numberItem(
        label: String,
        value: Int,
        onValueChange: (Int) -> Unit,
        range: IntRange,
        step: Int = 1,
        valueText: String = value.toString(),
        enabled: Boolean = true,
        decreaseDescription: String? = null,
        increaseDescription: String? = null,
        leadingIcon: (@Composable () -> Unit)? = null,
        supportingContent: (@Composable () -> Unit)? = null,
    )

    @Composable
    fun valueItem(
        label: String,
        value: String,
        onClick: (() -> Unit)? = null,
        enabled: Boolean = true,
        leadingIcon: (@Composable () -> Unit)? = null,
        supportingContent: (@Composable () -> Unit)? = null,
    )
}

/**
 * An eager (non-lazy) group of rows rendered as [GroupItem]s inside a
 * [Column], with an optional [title] header. Use this for a fixed, known set
 * of rows (e.g. a settings section or an alarm's editor drawer). For large
 * or dynamic lists inside a `LazyColumn`, use [lazyGroup] instead.
 */
@Composable
fun ListGroup(
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ListGroupScope.() -> Unit
) {
    val view = LocalView.current

    data class ItemInfo(
        val onClick: (() -> Unit)?,
        val enabled: Boolean,
        val content: @Composable () -> Unit
    )

    val itemData = mutableListOf<ItemInfo>()
    val scope = object : ListGroupScope {
        @Composable
        override fun item(
            onClick: (() -> Unit)?,
            enabled: Boolean,
            content: @Composable () -> Unit
        ) {
            itemData.add(ItemInfo(onClick, enabled, content))
        }

        @Composable
        override fun switchItem(
            label: String,
            checked: Boolean,
            onCheckedChange: (Boolean) -> Unit,
            enabled: Boolean,
            leadingIcon: (@Composable () -> Unit)?,
            supportingContent: (@Composable () -> Unit)?
        ) {
            // Retained row click lambdas must read the latest values at click time.
            val currentChecked = rememberUpdatedState(checked)
            val currentOnCheckedChange = rememberUpdatedState(onCheckedChange)
            val handleCheckedChange: (Boolean) -> Unit = { newChecked ->
                if (newChecked) {
                    view.performHapticFeedback(HapticFeedbackConstants.TOGGLE_ON)
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.TOGGLE_OFF)
                }
                currentOnCheckedChange.value(newChecked)
            }
            item(
                enabled = enabled,
                onClick = { handleCheckedChange(!currentChecked.value) }
            ) {
                SwitchGroupRow(
                    label = label,
                    checked = checked,
                    onCheckedChange = handleCheckedChange,
                    enabled = enabled,
                    leadingIcon = leadingIcon,
                    supportingContent = supportingContent
                )
            }
        }

        @Composable
        override fun numberItem(
            label: String,
            value: Int,
            onValueChange: (Int) -> Unit,
            range: IntRange,
            step: Int,
            valueText: String,
            enabled: Boolean,
            decreaseDescription: String?,
            increaseDescription: String?,
            leadingIcon: (@Composable () -> Unit)?,
            supportingContent: (@Composable () -> Unit)?
        ) {
            item(enabled = enabled) {
                NumberGroupRow(
                    label = label,
                    value = value,
                    onValueChange = onValueChange,
                    range = range,
                    step = step,
                    valueText = valueText,
                    enabled = enabled,
                    decreaseDescription = decreaseDescription,
                    increaseDescription = increaseDescription,
                    leadingIcon = leadingIcon,
                    supportingContent = supportingContent
                )
            }
        }

        @Composable
        override fun valueItem(
            label: String,
            value: String,
            onClick: (() -> Unit)?,
            enabled: Boolean,
            leadingIcon: (@Composable () -> Unit)?,
            supportingContent: (@Composable () -> Unit)?
        ) {
            item(
                enabled = enabled,
                onClick = onClick?.let {
                    {
                        view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        it()
                    }
                }
            ) {
                ValueGroupRow(
                    label = label,
                    value = value,
                    enabled = enabled,
                    leadingIcon = leadingIcon,
                    supportingContent = supportingContent
                )
            }
        }
    }
    scope.content()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
    ) {
        if (title != null) {
            GroupTitle(title)
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            itemData.forEachIndexed { index, item ->
                GroupItem(
                    index = index,
                    count = itemData.size,
                    onClick = item.onClick,
                    enabled = item.enabled,
                    content = item.content
                )
            }
        }
    }
}
