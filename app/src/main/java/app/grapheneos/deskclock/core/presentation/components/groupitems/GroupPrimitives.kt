/*
 * Copyright 2027 mcbabo
 * SPDX-License-Identifier: Apache-2.0
 */

package app.grapheneos.deskclock.core.presentation.components.groupitems

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.grapheneos.deskclock.core.presentation.Layout

/**
 * A single card-like surface used as the visual container for one row in a
 * grouped list. [index] and [count] determine which corners get rounded
 * (top/middle/bottom of the group), via [Layout.getGroupedShapes].
 */
@Composable
fun GroupItem(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val cornerRadius = CornerSize(Layout.GroupedList.CornerRadius)

    Surface(
        shape = Layout.getGroupedShapes(index, count, cornerRadius),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
            .fillMaxWidth()
            .combinedClickable(
                enabled = (onClick != null || onLongClick != null) && enabled,
                onClick = onClick ?: {},
                onLongClick = onLongClick
            )
    ) {
        content()
    }
}

/**
 * A low-level layout primitive for a single row. It enforces Material 3
 * standards for settings rows (min heights, typography colors) while remaining
 * agnostic to the specific content.
 */
@Composable
fun BaseRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: (@Composable () -> Unit)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically
) {
    val contentAlpha = if (enabled) 1f else 0.38f
    val minHeight = if (subtitle != null) 72.dp else 56.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = verticalAlignment
    ) {
        if (leading != null) {
            Box(modifier = Modifier.padding(end = 16.dp)) {
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
                ) {
                    leading()
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha)
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                    LocalTextStyle provides MaterialTheme.typography.bodyMedium
                ) {
                    subtitle()
                }
            }
        }

        if (trailing != null) {
            Box(modifier = Modifier.padding(start = 12.dp)) {
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                    LocalTextStyle provides MaterialTheme.typography.bodyMedium
                ) {
                    trailing()
                }
            }
        }
    }
}

/**
 * A wrapper around [BaseRow] that allows for custom content in the headline slot.
 */
@Composable
fun GroupRow(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    supportingContent: (@Composable () -> Unit)? = null,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val contentAlpha = if (enabled) 1f else 0.38f
    val minHeight = if (supportingContent != null) 72.dp else 56.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .then(
                if ((onClick != null || onLongClick != null) && enabled) {
                    Modifier.combinedClickable(
                        onClick = onClick ?: {},
                        onLongClick = onLongClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = verticalAlignment
    ) {
        if (leadingContent != null) {
            Box(modifier = Modifier.padding(end = 16.dp)) {
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha)
                ) {
                    leadingContent()
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            CompositionLocalProvider(
                LocalContentColor provides MaterialTheme.colorScheme.onSurface.copy(alpha = contentAlpha),
                LocalTextStyle provides MaterialTheme.typography.bodyLarge
            ) {
                content()
            }
            if (supportingContent != null) {
                Spacer(modifier = Modifier.height(2.dp))
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                    LocalTextStyle provides MaterialTheme.typography.bodyMedium
                ) {
                    supportingContent()
                }
            }
        }

        if (trailingContent != null) {
            Box(modifier = Modifier.padding(start = 12.dp)) {
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha),
                    LocalTextStyle provides MaterialTheme.typography.bodyMedium
                ) {
                    trailingContent()
                }
            }
        }
    }
}

/**
 * Section header text shared by both [ListGroup] and
 * [LazyListScope.lazyGroup] / [LazyListScope.groupHeader], so both APIs
 * render identical-looking headers from one definition.
 */
@Composable
fun GroupTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp, top = 8.dp)
    )
}
