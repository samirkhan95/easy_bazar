package com.example.bazar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.bazar.ui.theme.BazarThemeColors

/**
 * Renders a clean, single solid color background across the screen.
 */
@Composable
fun BazarAbstractBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BazarThemeColors.screenBackground),
        content = content,
    )
}
