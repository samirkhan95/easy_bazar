package com.example.bazar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Modifier that applies the header background color cleanly without any pattern motifs.
 */
fun Modifier.bazarHeaderPattern(
    backgroundColor: Color,
    patternColor: Color = Color.Black,
    patternOpacity: Float = 0f,
    patternSpacing: Dp = 52.dp
): Modifier = this.background(backgroundColor)

/**
 * A Box wrapper component that renders a clean solid header background.
 */
@Composable
fun BazarHeaderBackground(
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    patternOpacity: Float = 0f,
    patternSpacing: Dp = 52.dp,
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = modifier.background(backgroundColor),
        content = content
    )
}
