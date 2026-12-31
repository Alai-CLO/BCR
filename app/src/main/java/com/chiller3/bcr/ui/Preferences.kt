/*
 * SPDX-FileCopyrightText: 2026 Andrew Gunnerson
 * SPDX-FileCopyrightText: 2026 Lunaris AOSP
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.ui

import android.content.SharedPreferences
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chiller3.bcr.Preferences
import com.chiller3.bcr.ui.theme.Icons

object PreferenceDefaults {
    val HorizontalPadding = 16.dp
    val SegmentedGap = 0.dp

    // Matches Command horizontal section alignment.
    val CategoryHorizontalPadding = 8.dp
    val CategoryTopPadding = 22.dp
    val CategoryBottomPadding = 8.dp

    val MaxWidth = 720.dp

    val ListPadding = PaddingValues(horizontal = HorizontalPadding, vertical = 8.dp)

    val containerColor: Color
        @Composable get() = MaterialTheme.colorScheme.surface
    val scrolledContainerColor: Color
        @Composable get() = MaterialTheme.colorScheme.surface

    @Composable
    fun appBarColors() = TopAppBarDefaults.topAppBarColors(
        containerColor = containerColor,
        scrolledContainerColor = scrolledContainerColor,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
    )

    @Composable
    fun preferenceColors(): ListItemColors {
        val colors = MaterialTheme.colorScheme
        return ListItemDefaults.segmentedColors(
            containerColor = colors.surfaceContainerLow,
            contentColor = colors.onSurface,
            supportingContentColor = colors.onSurfaceVariant,
            disabledContainerColor = colors.surfaceContainerLow.copy(alpha = 0.55f),
            disabledContentColor = colors.onSurface.copy(alpha = 0.42f),
            disabledSupportingContentColor = colors.onSurfaceVariant.copy(alpha = 0.42f),
        )
    }

    @Composable
    fun preferenceInfoColors(): ListItemColors {
        val colors = MaterialTheme.colorScheme
        return ListItemDefaults.segmentedColors(
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurfaceVariant,
            supportingContentColor = colors.onSurfaceVariant,
            disabledContainerColor = colors.surfaceContainer,
            disabledContentColor = colors.onSurfaceVariant,
            disabledSupportingContentColor = colors.onSurfaceVariant,
        )
    }

    @Composable
    fun switchColors(): SwitchColors {
        val colors = MaterialTheme.colorScheme
        return SwitchDefaults.colors(
            checkedThumbColor = colors.onPrimary,
            checkedTrackColor = colors.primary,
            checkedBorderColor = colors.primary,
            checkedIconColor = colors.primary,
            uncheckedThumbColor = colors.onSurfaceVariant,
            uncheckedTrackColor = colors.surfaceContainerHighest,
            uncheckedBorderColor = colors.outline,
            uncheckedIconColor = colors.surfaceContainerHighest,
        )
    }
}

@Composable
private fun Modifier.commandDeckSlice(shape: Shape): Modifier {
    val stroke = MaterialTheme.colorScheme.outlineVariant
    val rounded = shape as? RoundedCornerShape ?: return this.clip(shape)
    val density = LocalDensity.current
    val probe = androidx.compose.ui.geometry.Size(1000f, 1000f)
    val topRadius = rounded.topStart.toPx(probe, density)
    val bottomRadius = rounded.bottomStart.toPx(probe, density)
    val first = topRadius > 0.5f
    val last = bottomRadius > 0.5f

    return if (first && last) {
        this
            .clip(shape)
            .border(1.dp, stroke, shape)
    } else {
        this
            .clip(shape)
            .drawWithContent {
                drawContent()
                val s = 1.dp.toPx()
                val half = s / 2f
                val r = if (first) rounded.topStart.toPx(size, this) else rounded.bottomStart.toPx(size, this)
                drawLine(
                    color = stroke,
                    start = Offset(half, if (first) r else 0f),
                    end = Offset(half, if (last) size.height - r else size.height),
                    strokeWidth = s,
                )
                drawLine(
                    color = stroke,
                    start = Offset(size.width - half, if (first) r else 0f),
                    end = Offset(size.width - half, if (last) size.height - r else size.height),
                    strokeWidth = s,
                )
                if (first) {
                    drawLine(
                        color = stroke,
                        start = Offset(r, half),
                        end = Offset(size.width - r, half),
                        strokeWidth = s,
                    )
                }
                if (last) {
                    drawLine(
                        color = stroke,
                        start = Offset(r, size.height - half),
                        end = Offset(size.width - r, size.height - half),
                        strokeWidth = s,
                    )
                } else {
                    val inset = 14.dp.toPx()
                    drawLine(
                        color = stroke,
                        start = Offset(inset, size.height - half),
                        end = Offset(size.width - inset, size.height - half),
                        strokeWidth = s,
                    )
                }
            }
    }
}

@Composable
fun PreferenceColumn(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(),
    fillScreen: Boolean = true,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(PreferenceDefaults.SegmentedGap),
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    flingBehavior: FlingBehavior = ScrollableDefaults.flingBehavior(),
    overscrollEffect: OverscrollEffect? = rememberOverscrollEffect(),
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = if (fillScreen) {
            Modifier.fillMaxSize().then(modifier)
        } else {
            modifier
        },
        state = state,
        contentPadding = if (fillScreen) {
            contentPadding + PreferenceDefaults.ListPadding
        } else {
            contentPadding
        },
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        flingBehavior = flingBehavior,
        overscrollEffect = overscrollEffect,
        content = content,
    )
}

@Composable
fun PreferenceCategory(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    segmentedGap: Dp = PreferenceDefaults.SegmentedGap,
) {
    Box(
        modifier = Modifier
            .widthIn(max = PreferenceDefaults.MaxWidth)
            .fillMaxWidth()
            .padding(
                start = PreferenceDefaults.CategoryHorizontalPadding,
                top = (PreferenceDefaults.CategoryTopPadding - segmentedGap).coerceAtLeast(0.dp),
                end = PreferenceDefaults.CategoryHorizontalPadding,
                bottom = (PreferenceDefaults.CategoryBottomPadding - segmentedGap).coerceAtLeast(0.dp),
            )
            .then(modifier),
        contentAlignment = Alignment.CenterStart,
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant) {
            ProvideTextStyle(
                value = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp,
                ),
            ) {
                // Separate box so the accessibility heading node is not full-width.
                Box(modifier = Modifier.semantics(mergeDescendants = true) { heading() }) {
                    title()
                }
            }
        }
    }
}

@Composable
fun Preference(
    onClick: () -> Unit,
    shapes: ListItemShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    summary: @Composable (() -> Unit)? = null,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    colors: ListItemColors = PreferenceDefaults.preferenceColors(),
    title: @Composable () -> Unit,
) {
    SegmentedListItem(
        onClick = onClick,
        shapes = shapes,
        modifier = Modifier
            .widthIn(max = PreferenceDefaults.MaxWidth)
            .commandDeckSlice(shapes.shape)
            .then(modifier),
        enabled = enabled,
        supportingContent = summary,
        verticalAlignment = verticalAlignment,
        onLongClick = onLongClick,
        onLongClickLabel = onLongClickLabel,
        colors = colors,
        content = title,
    )
}

@Composable
private fun PreferenceSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    switchColors: SwitchColors = PreferenceDefaults.switchColors(),
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        thumbContent = {
            Icon(
                imageVector = if (checked) Icons.Check else Icons.Close,
                contentDescription = null,
                modifier = Modifier.size(SwitchDefaults.IconSize),
            )
        },
        colors = switchColors,
    )
}

@Composable
fun SwitchPreference(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shapes: ListItemShapes,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    summary: @Composable (() -> Unit)? = null,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    colors: ListItemColors = PreferenceDefaults.preferenceColors(),
    switchColors: SwitchColors = PreferenceDefaults.switchColors(),
    title: @Composable () -> Unit,
) {
    SegmentedListItem(
        onClick = { onCheckedChange(!checked) },
        shapes = shapes,
        modifier = Modifier
            .widthIn(max = PreferenceDefaults.MaxWidth)
            .commandDeckSlice(shapes.shape)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .then(modifier),
        enabled = enabled,
        trailingContent = {
            PreferenceSwitch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                switchColors = switchColors,
            )
        },
        supportingContent = summary,
        verticalAlignment = verticalAlignment,
        onLongClick = onLongClick,
        onLongClickLabel = onLongClickLabel,
        colors = colors,
        content = title,
    )
}

@Composable
fun PreferenceGap(
    modifier: Modifier = Modifier,
    gap: Dp = PreferenceDefaults.HorizontalPadding,
    segmentedGap: Dp = PreferenceDefaults.SegmentedGap,
) {
    Spacer(modifier = Modifier.size((gap - segmentedGap * 2).coerceAtLeast(0.dp)).then(modifier))
}

@Composable
fun PreferencesChangedEffect(
    key1: Any?,
    vararg keys: Any?,
    onPreferenceChanged: (String?) -> Unit,
) {
    val context = LocalContext.current

    DisposableEffect(key1, *keys) {
        val prefs = Preferences(context)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            onPreferenceChanged(key)
        }

        prefs.registerListener(listener)

        onDispose {
            prefs.unregisterListener(listener)
        }
    }
}
