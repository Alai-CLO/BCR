/*
 * SPDX-FileCopyrightText: 2026 Andrew Gunnerson
 * SPDX-FileCopyrightText: 2026 Lunaris AOSP
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.ui.theme

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val CommandDarkColorScheme = darkColorScheme(
    primary = Color(0xFFF3F4F7),
    onPrimary = Color(0xFF08090C),
    primaryContainer = Color(0xFF191C23),
    onPrimaryContainer = Color(0xFFF3F4F7),
    secondary = Color(0xFF939AAA),
    onSecondary = Color(0xFF08090C),
    secondaryContainer = Color(0xFF1E222B),
    onSecondaryContainer = Color(0xFFF3F4F7),
    tertiary = Color(0xFF34C759),
    onTertiary = Color(0xFF06210E),
    tertiaryContainer = Color(0xFF0F3320),
    onTertiaryContainer = Color(0xFF4ADE80),
    error = Color(0xFFFF5B57),
    onError = Color(0xFF2B0909),
    errorContainer = Color(0xFF361416),
    onErrorContainer = Color(0xFFFF9B98),
    background = Color(0xFF08090C),
    onBackground = Color(0xFFF3F4F7),
    surface = Color(0xFF08090C),
    onSurface = Color(0xFFF3F4F7),
    surfaceVariant = Color(0xFF191C23),
    onSurfaceVariant = Color(0xFF939AAA),
    surfaceContainerLowest = Color(0xFF0D0F14),
    surfaceContainerLow = Color(0xFF111318),
    surfaceContainer = Color(0xFF161920),
    surfaceContainerHigh = Color(0xFF191C23),
    surfaceContainerHighest = Color(0xFF20232C),
    outline = Color(0xFF3D4352),
    outlineVariant = Color(0x14FFFFFF),
)

private val CommandLightColorScheme = lightColorScheme(
    primary = Color(0xFF0F1116),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF2F3F6),
    onPrimaryContainer = Color(0xFF0F1116),
    secondary = Color(0xFF555C6B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFECEEF3),
    onSecondaryContainer = Color(0xFF0F1116),
    tertiary = Color(0xFF1B8A3E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE1F4E6),
    onTertiaryContainer = Color(0xFF0D4B21),
    error = Color(0xFFC62828),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDE8E8),
    onErrorContainer = Color(0xFF7F1D1D),
    background = Color(0xFFF6F6F8),
    onBackground = Color(0xFF0F1116),
    surface = Color(0xFFF6F6F8),
    onSurface = Color(0xFF0F1116),
    surfaceVariant = Color(0xFFF2F3F6),
    onSurfaceVariant = Color(0xFF555C6B),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF1F2F6),
    surfaceContainerHigh = Color(0xFFF2F3F6),
    surfaceContainerHighest = Color(0xFFE7E9EF),
    outline = Color(0xFFAEB5C2),
    outlineVariant = Color(0x170F1219),
)

private val CommandShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

private val BaseTypography = Typography()
private val CommandTypography = BaseTypography.copy(
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = BaseTypography.titleLarge.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = BaseTypography.titleMedium.copy(
        fontWeight = FontWeight.SemiBold,
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontWeight = FontWeight.SemiBold,
    ),
    labelSmall = BaseTypography.labelSmall.copy(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
    ),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val darkTheme = isSystemInDarkTheme()
    val colorScheme = if (darkTheme) CommandDarkColorScheme else CommandLightColorScheme
    val view = LocalView.current
    val context = LocalContext.current

    if (!view.isInEditMode) {
        SideEffect {
            var owner = context
            while (owner is ContextWrapper && owner !is Activity) {
                owner = owner.baseContext
            }
            (owner as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = CommandShapes,
        typography = CommandTypography,
        content = content,
    )
}
