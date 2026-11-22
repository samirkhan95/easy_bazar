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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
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
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    val animatedBgColor by animateColorAsState(
        targetValue = if (item.isSelected) BazarThemeColors.cardSelectedBg else BazarThemeColors.cardUnselectedBg,
        animationSpec = tween(durationMillis = 200),
        label = "bgColor"
    )

    val animatedBorderColor by animateColorAsState(
        targetValue = if (item.isSelected) BazarThemeColors.cardSelectedBorder else BazarThemeColors.cardUnselectedBorder,
        animationSpec = tween(durationMillis = 200),
        label = "borderColor"
    )

    val cardShape = RoundedCornerShape(14.dp)
    val cardHeight = if (isLargeHeaderCard) 62.dp else 52.dp
    val imageSize = if (isLargeHeaderCard) 34.dp else 28.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .scale(scale)
            .clip(cardShape)
            .background(animatedBgColor)
            .border(width = 1.2.dp, color = animatedBorderColor, shape = cardShape)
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
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Image thumbnail
        Image(
            painter = painterResource(id = item.iconResId),
            contentDescription = item.nameBangla,
            modifier = Modifier.size(imageSize)
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Title and quantity display column
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = item.nameBangla,
                fontSize = if (isLargeHeaderCard) 14.sp else 13.sp,
                fontWeight = FontWeight.Bold,
                color = BazarThemeColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (item.isSelected) {
                Text(
                    text = item.getCurrentQuantityText(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BazarThemeColors.quantityText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(2.dp))

        // Minus & Plus quantity control buttons
        if (item.isSelected) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Plus (+) button on top
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 19.dp)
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
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                }

                // Minus (-) button on bottom
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 19.dp)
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
                        modifier = Modifier.size(13.dp)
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
        Row(modifier = Modifier.padding(16.dp)) {
            GroceryCard(
                item = GroceryItem("1", "মাছ", GroceryCategory.MEAT_FISH, R.drawable.ic_fish, isSelected = false),
                onToggleSelect = {},
                onIncreaseQuantity = {},
                onDecreaseQuantity = {},
                isLargeHeaderCard = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            GroceryCard(
                item = GroceryItem("2", "হলুদ", GroceryCategory.SPICES, R.drawable.ic_turmeric, isSelected = true, quantityStepIndex = 1),
                onToggleSelect = {},
                onIncreaseQuantity = {},
                onDecreaseQuantity = {},
                isLargeHeaderCard = false,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
