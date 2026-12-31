/*
 * SPDX-FileCopyrightText: 2026 Andrew Gunnerson
 * SPDX-FileCopyrightText: 2026 Lunaris AOSP
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ListItemDefaults.shapes
import androidx.compose.material3.ListItemShapes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DeckCornerRadius = 16.dp
private val DeckPressedRadius = 14.dp

@Composable
fun betterSegmentedShapes(
    index: Int,
    count: Int,
    defaultShapes: ListItemShapes = shapes(),
): ListItemShapes {
    val first = index == 0
    val last = index >= count - 1
    val shape = RoundedCornerShape(
        topStart = if (first) DeckCornerRadius else 0.dp,
        topEnd = if (first) DeckCornerRadius else 0.dp,
        bottomStart = if (last) DeckCornerRadius else 0.dp,
        bottomEnd = if (last) DeckCornerRadius else 0.dp,
    )
    val pressedShape = RoundedCornerShape(
        topStart = if (first) DeckPressedRadius else 0.dp,
        topEnd = if (first) DeckPressedRadius else 0.dp,
        bottomStart = if (last) DeckPressedRadius else 0.dp,
        bottomEnd = if (last) DeckPressedRadius else 0.dp,
    )
    return defaultShapes.copy(
        shape = shape,
        selectedShape = shape,
        pressedShape = pressedShape,
        focusedShape = shape,
        hoveredShape = shape,
        draggedShape = RoundedCornerShape(DeckCornerRadius),
    )
}

object BetterSegmentedShapes {
    @Composable
    fun top() = betterSegmentedShapes(0, 3)

    @Composable
    fun middle() = betterSegmentedShapes(1, 3)

    @Composable
    fun bottom() = betterSegmentedShapes(2, 3)

    @Composable
    fun single() = betterSegmentedShapes(0, 1)
}
