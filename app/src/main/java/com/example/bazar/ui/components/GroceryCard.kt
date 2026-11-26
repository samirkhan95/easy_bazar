package com.example.bazar.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bazar.R
import com.example.bazar.data.GroceryCategory
import com.example.bazar.data.GroceryItem
import com.example.bazar.ui.theme.BazarTheme
import com.example.bazar.ui.theme.BazarThemeColors

/**
 * Premium Grocery Card:
 * - Large food representations & larger font sizes.
 * - Selection indicated cleanly by the rounded border & tinted background.
 * - Original stacked Plus (+) and Minus (-) quantity controls on the right when selected.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroceryCard(
    item: GroceryItem,
    onToggleSelect: (String) -> Unit,
    onIncreaseQuantity: (String) -> Unit,
    onDecreaseQuantity: (String) -> Unit,
    modifier: Modifier = Modifier,
    isLargeHeaderCard: Boolean = false,
    onDeleteItem: ((String) -> Unit)? = null,
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )

    val animatedBgColor by animateColorAsState(
        targetValue = if (item.isSelected) BazarThemeColors.cardSelectedBg else BazarThemeColors.cardUnselectedBg,
        animationSpec = tween(durationMillis = 220),
        label = "bgColor"
    )

    val animatedBorderColor by animateColorAsState(
        targetValue = if (item.isSelected) BazarThemeColors.cardSelectedBorder else BazarThemeColors.cardUnselectedBorder,
        animationSpec = tween(durationMillis = 220),
        label = "borderColor"
    )

    // Decreased corner radius from 28dp pill shape to a clean, modern rounded box
    val cardShape = if (isLargeHeaderCard) RoundedCornerShape(14.dp) else RoundedCornerShape(12.dp)
    val cardHeight = if (isLargeHeaderCard) 86.dp else 58.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .scale(scale)
            .shadow(
                elevation = if (item.isSelected) 4.dp else 1.5.dp,
                shape = cardShape,
                ambientColor = Color.Black.copy(alpha = 0.04f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clip(cardShape)
            .background(animatedBgColor)
            .border(
                width = if (item.isSelected) 1.8.dp else 1.dp,
                color = animatedBorderColor,
                shape = cardShape
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleSelect(item.id)
                },
                onLongClick = if (item.isCustom && onDeleteItem != null) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDeleteItem(item.id)
                    }
                } else null
            )
            .padding(
                horizontal = if (isLargeHeaderCard) 14.dp else 10.dp,
                vertical = if (isLargeHeaderCard) 8.dp else 6.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Food Illustration / Image (Large & Representative)
        if (isLargeHeaderCard) {
            Box(
                modifier = Modifier.size(width = 64.dp, height = 52.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = item.iconResId),
                    contentDescription = item.nameBangla,
                    modifier = Modifier.size(52.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier.size(46.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = item.iconResId),
                    contentDescription = item.nameBangla,
                    modifier = Modifier.size(42.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(if (isLargeHeaderCard) 10.dp else 8.dp))

        // 2. Title and quantity display column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = item.nameBangla,
                fontSize = if (isLargeHeaderCard) 18.sp else 16.sp,
                fontWeight = FontWeight.Bold,
                color = BazarThemeColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (item.isSelected) {
                Text(
                    text = item.getCurrentQuantityText(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BazarThemeColors.quantityText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 3. Minus & Plus quantity control buttons (stacked as it was)
        if (item.isSelected) {
            Spacer(modifier = Modifier.width(4.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Plus (+) button on top
                Box(
                    modifier = Modifier
                        .size(width = 25.dp, height = 20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(BazarThemeColors.accent)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onIncreaseQuantity(item.id)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase Quantity",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }

                // Minus (-) button on bottom
                Box(
                    modifier = Modifier
                        .size(width = 25.dp, height = 20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(BazarThemeColors.accent.copy(alpha = 0.22f))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDecreaseQuantity(item.id)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease Quantity",
                        tint = BazarThemeColors.accent,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GroceryCardPreview() {
    BazarTheme {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GroceryCard(
                    item = GroceryItem("1", "মাছ", GroceryCategory.MEAT_FISH, R.drawable.ic_fish, isSelected = false),
                    onToggleSelect = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    isLargeHeaderCard = true,
                    modifier = Modifier.weight(1f)
                )
                GroceryCard(
                    item = GroceryItem("2", "মুরগি", GroceryCategory.MEAT_FISH, R.drawable.ic_chicken, isSelected = true, quantityStepIndex = 1),
                    onToggleSelect = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    isLargeHeaderCard = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GroceryCard(
                    item = GroceryItem("3", "হলুদ", GroceryCategory.SPICES, R.drawable.ic_turmeric, isSelected = true, quantityStepIndex = 2),
                    onToggleSelect = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    isLargeHeaderCard = false,
                    modifier = Modifier.weight(1f)
                )
                GroceryCard(
                    item = GroceryItem("4", "পেঁয়াজ", GroceryCategory.VEGETABLES, R.drawable.ic_onion, isSelected = false),
                    onToggleSelect = {},
                    onIncreaseQuantity = {},
                    onDecreaseQuantity = {},
                    isLargeHeaderCard = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
