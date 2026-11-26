package com.example.bazar.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bazar.R
import com.example.bazar.data.GroceryCategory
import com.example.bazar.data.GroceryItem
import com.example.bazar.data.toBanglaDigits
import com.example.bazar.ui.components.BazarAbstractBackground
import com.example.bazar.ui.theme.BazarTheme
import com.example.bazar.ui.theme.BazarThemeColors
import androidx.compose.foundation.layout.PaddingValues

@Composable
fun ListScreen(
    selectedItems: List<GroceryItem>,
    boughtItemIds: Set<String> = emptySet(),
    onToggleItemBought: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val headerShape = RoundedCornerShape(16.dp)

    val totalCount = selectedItems.size
    val boughtCount = selectedItems.count { boughtItemIds.contains(it.id) }
    val progress = if (totalCount > 0) boughtCount.toFloat() / totalCount else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 350),
        label = "shoppingProgress"
    )

    BazarAbstractBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
        // Summary Header Card with Progress Bar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(width = 1.dp, color = BazarThemeColors.cardSelectedBorder, shape = headerShape),
            shape = headerShape,
            colors = CardDefaults.cardColors(containerColor = BazarThemeColors.cardSelectedBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "আজকের বাজার",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = BazarThemeColors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "মোট: ${toBanglaDigits(totalCount)} টি আইটেম",
                    fontSize = 14.sp,
                    color = BazarThemeColors.textSecondary,
                    textAlign = TextAlign.Center
                )

                if (totalCount > 0) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress bar
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = BazarThemeColors.accent,
                        trackColor = BazarThemeColors.cardUnselectedBorder,
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (boughtCount == totalCount)
                            "সব আইটেম কেনা সম্পন্ন! (${toBanglaDigits(boughtCount)}/${toBanglaDigits(totalCount)})"
                        else
                            "${toBanglaDigits(boughtCount)} / ${toBanglaDigits(totalCount)} সম্পন্ন (${toBanglaDigits((progress * 100).toInt())}%)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BazarThemeColors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCartCheckout,
                        contentDescription = null,
                        tint = BazarThemeColors.textSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "আজকের তালিকা খালি!",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BazarThemeColors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "হোম স্ক্রিন থেকে আইটেম বাছাই করুন।",
                        fontSize = 14.sp,
                        color = BazarThemeColors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Categorized & Serialized Shopping List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                itemsIndexed(selectedItems, key = { _, item -> item.id }) { index, item ->
                    val isBought = boughtItemIds.contains(item.id)
                    ShoppingListItemCard(
                        index = index,
                        item = item,
                        isBought = isBought,
                        onToggleBought = onToggleItemBought
                    )
                }
            }
        }
    }
}
}

@Composable
fun ShoppingListItemCard(
    index: Int,
    item: GroceryItem,
    isBought: Boolean,
    onToggleBought: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val cardShape = RoundedCornerShape(16.dp)
    val contentAlpha = if (isBought) 0.45f else 1.0f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onToggleBought(item.id)
            },
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = BazarThemeColors.cardUnselectedBg
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Serial Number (১., ২., ৩. ...)
            Text(
                text = "${toBanglaDigits(index + 1)}.",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = BazarThemeColors.textPrimary.copy(alpha = contentAlpha),
                modifier = Modifier.width(28.dp)
            )

            // Item Icon
            Image(
                painter = painterResource(id = item.iconResId),
                contentDescription = item.nameBangla,
                modifier = Modifier
                    .size(36.dp)
                    .graphicsLayer(alpha = contentAlpha)
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Quantity text
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.nameBangla,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BazarThemeColors.textPrimary.copy(alpha = contentAlpha),
                        textDecoration = if (isBought) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.getCurrentQuantityText(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BazarThemeColors.quantityText.copy(alpha = contentAlpha),
                        textDecoration = if (isBought) TextDecoration.LineThrough else TextDecoration.None
                    )
                }
            }

            // Checkbox / Done Icon
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleBought(item.id)
                },
                modifier = Modifier.size(28.dp)
            ) {
                if (isBought) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Bought",
                        tint = BazarThemeColors.quantityText,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = "Not bought",
                        tint = BazarThemeColors.textSecondary.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListScreenPreview() {
    BazarTheme {
        ListScreen(
            selectedItems = listOf(
                GroceryItem("fish", "মাছ", GroceryCategory.MEAT_FISH, R.drawable.ic_fish, isSelected = true, quantityStepIndex = 1),
                GroceryItem("turmeric", "হলud", GroceryCategory.SPICES, R.drawable.ic_turmeric, isSelected = true, quantityStepIndex = 1)
            ),
            boughtItemIds = setOf("fish")
        )
    }
}
