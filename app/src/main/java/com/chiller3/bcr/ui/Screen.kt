/*
 * SPDX-FileCopyrightText: 2026 Andrew Gunnerson
 * SPDX-FileCopyrightText: 2026 Lunaris AOSP
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.chiller3.bcr.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.chiller3.bcr.R
import com.chiller3.bcr.ui.theme.Icons

object CommandAlertDialogDefaults {
    val shape = RoundedCornerShape(20.dp)
    val tonalElevation = 0.dp

    val containerColor: Color
        @Composable get() = MaterialTheme.colorScheme.surfaceContainerLow

    val titleContentColor: Color
        @Composable get() = MaterialTheme.colorScheme.onSurface

    val textContentColor: Color
        @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
}

data class AppScreenParams(
    val contentPadding: PaddingValues,
    val snackbarHostState: SnackbarHostState,
)

@Composable
fun AppScreen(
    title: @Composable () -> Unit,
    onBack: (() -> Unit)? = null,
    onReset: (() -> Unit)? = null,
    content: @Composable (AppScreenParams) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val snackbarHostState = remember { SnackbarHostState() }
    var showMenu by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val scrolled = scrollBehavior.state.overlappedFraction > 0.01f

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(12.dp),
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurface,
                    actionColor = colors.primary,
                    dismissActionContentColor = colors.onSurfaceVariant,
                )
            }
        },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TopAppBar(
                    title = {
                        Box(
                            modifier = Modifier
                                .padding(start = if (onBack != null) 8.dp else 4.dp)
                                .semantics(mergeDescendants = true) { heading() },
                        ) {
                            ProvideTextStyle(
                                value = if (onBack == null) {
                                    MaterialTheme.typography.headlineMedium
                                } else {
                                    MaterialTheme.typography.titleLarge
                                },
                            ) {
                                title()
                            }
                        }
                    },
                    navigationIcon = {
                        onBack?.let { onClick ->
                            Surface(
                                onClick = onClick,
                                shape = RoundedCornerShape(11.dp),
                                color = colors.surfaceContainerLow,
                                contentColor = colors.onSurface,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    @SuppressLint("PrivateResource")
                                    Icon(
                                        imageVector = Icons.AutoMirrored.ArrowBack,
                                        contentDescription = stringResource(
                                            androidx.appcompat.R.string.abc_action_bar_up_description,
                                        ),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        onReset?.let { onClick ->
                            Surface(
                                onClick = { showMenu = true },
                                shape = RoundedCornerShape(11.dp),
                                color = colors.surfaceContainerLow,
                                contentColor = colors.onSurface,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    @SuppressLint("PrivateResource")
                                    Icon(
                                        imageVector = Icons.MoreVert,
                                        contentDescription = stringResource(
                                            androidx.appcompat.R.string.abc_action_menu_overflow_description,
                                        ),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                shape = RoundedCornerShape(12.dp),
                                containerColor = colors.surfaceContainerLow,
                                tonalElevation = 0.dp,
                                shadowElevation = 0.dp,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                properties = PopupProperties(
                                    // Works around an upstream bug where the popup incorrectly
                                    // respects the display cutout inset in landscape orientation.
                                    clippingEnabled = false,
                                    // From DefaultMenuProperties, which is not public. Without this,
                                    // accessibility tools do not immediately focus the popup.
                                    focusable = true,
                                ),
                            ) {
                                DropdownMenuItem(
                                    text = { Text(text = stringResource(R.string.reset_to_defaults)) },
                                    colors = MenuDefaults.itemColors(
                                        textColor = colors.onSurface,
                                    ),
                                    onClick = {
                                        onClick()
                                        showMenu = false
                                    },
                                )
                            }
                        }
                    },
                    colors = PreferenceDefaults.appBarColors(),
                    scrollBehavior = scrollBehavior,
                )
                if (scrolled) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = colors.outlineVariant,
                    )
                }
            }
        },
        containerColor = PreferenceDefaults.containerColor,
    ) { contentPadding ->
        val outerPadding = contentPadding.copy(start = 0.dp, end = 0.dp, bottom = 0.dp)
        val innerPadding = contentPadding.copy(top = 0.dp)

        Box(modifier = Modifier.padding(outerPadding)) {
            content(AppScreenParams(
                contentPadding = innerPadding,
                snackbarHostState = snackbarHostState,
            ))
        }
    }
}
