package com.example.bazar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bazar.ui.theme.BazarTheme
import com.example.bazar.ui.theme.BazarThemeColors

data class GlassNavTab(
    val title: String,
    val icon: ImageVector,
)

val defaultGlassNavTabs = listOf(
    GlassNavTab("Home", Icons.Default.Home),
    GlassNavTab("List", Icons.Default.FormatListNumbered),
    GlassNavTab("Settings", Icons.Default.Settings)
)

/**
 * Docked Bottom Navigation Bar matching the reference:
 * - Not floating: sits docked at the bottom of the screen.
 * - Rounded top corners (topStart = 28.dp, topEnd = 28.dp).
 * - Rich green background color extending through navigation bar insets.
 * - Active tab has a rounded circle/pill container enclosing both the icon and the English label.
 * - Unselected tabs display clean icons with English text underneath.
 */
@Composable
fun FloatingGlassNavigationBar(
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    tabs: List<GlassNavTab> = defaultGlassNavTabs,
    isDarkTheme: Boolean = false,
) {
    val haptic = LocalHapticFeedback.current
    val navShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = navShape,
        color = BazarThemeColors.navBg,
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = activeTab == index
                val interactionSource = remember { MutableInteractionSource() }

                val pillBgColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White.copy(alpha = 0.22f) else Color.Transparent,
                    animationSpec = tween(durationMillis = 200),
                    label = "pillBgColor"
                )

                Box(
                    modifier = Modifier
                        .width(78.dp)
                        .height(62.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(pillBgColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTabSelected(index)
                                }
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.title,
                            tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(24.dp)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = tab.title,
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FloatingGlassNavigationBarPreview() {
    BazarTheme {
        FloatingGlassNavigationBar(
            activeTab = 0,
            onTabSelected = {}
        )
    }
}
