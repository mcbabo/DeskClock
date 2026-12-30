package app.grapheneos.deskclock.core.presentation.components.groupitems

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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

    val itemData = remember {
        mutableListOf<ItemInfo>()
    }
    val scope = remember(view) {
        object : ListGroupScope {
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
                item(
                    enabled = enabled,
                    onClick = {
                        val newChecked = !checked
                        if (newChecked) {
                            view.performHapticFeedback(HapticFeedbackConstants.TOGGLE_ON)
                        } else {
                            view.performHapticFeedback(HapticFeedbackConstants.TOGGLE_OFF)
                        }
                        onCheckedChange(newChecked)
                    }
                ) {
                    SwitchGroupRow(
                        label = label,
                        checked = checked,
                        onCheckedChange = {}, // Handled by item onClick
                        enabled = enabled,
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
    }
    itemData.clear()
    scope.content()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
    ) {
        if (title != null) {
            GroupTitle(title)
        }

        Column {
            itemData.forEachIndexed { index, item ->
                GroupItem(
                    index = index,
                    count = itemData.size,
                    onClick = item.onClick,
                    enabled = item.enabled,
                    content = item.content
                )
                if (index < itemData.size - 1) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}
