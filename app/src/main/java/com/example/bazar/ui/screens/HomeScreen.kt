package com.example.bazar.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bazar.R
import com.example.bazar.data.GroceryCategory
import com.example.bazar.data.GroceryData
import com.example.bazar.data.GroceryItem
import com.example.bazar.data.getTodayDateBangla
import com.example.bazar.ui.components.BazarAbstractBackground
import com.example.bazar.ui.components.GroceryCard
import com.example.bazar.ui.theme.AccentCheckGreen
import com.example.bazar.ui.theme.BazarTheme
import com.example.bazar.ui.theme.BazarThemeColors

fun Modifier.drawScrollbar(
    state: ScrollState,
    color: Color = AccentCheckGreen,
    width: Dp = 4.dp
): Modifier = this.drawWithContent {
    drawContent()
    if (state.maxValue > 0) {
        val viewHeight = size.height
        val totalContentHeight = viewHeight + state.maxValue
        val scrollbarHeight = ((viewHeight / totalContentHeight) * viewHeight).coerceAtLeast(30.dp.toPx())
        val scrollbarOffsetY = (state.value.toFloat() / state.maxValue) * (viewHeight - scrollbarHeight)

        drawRoundRect(
            color = color.copy(alpha = 0.45f),
            topLeft = Offset(size.width - width.toPx() - 2.dp.toPx(), scrollbarOffsetY),
            size = Size(width.toPx(), scrollbarHeight),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
    }
}

@Composable
fun HomeScreen(
    items: List<GroceryItem>,
    onToggleSelect: (String) -> Unit,
    onIncreaseQuantity: (String) -> Unit,
    onDecreaseQuantity: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onGoToList: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    var itemToDelete by remember { mutableStateOf<GroceryItem?>(null) }

    val meatFishItems = items.filter { it.category == GroceryCategory.MEAT_FISH }
    val spiceItems = items.filter { it.category == GroceryCategory.SPICES }
    val vegItems = items.filter { it.category == GroceryCategory.VEGETABLES }
    val essentialItems = items.filter { it.category == GroceryCategory.ESSENTIALS }

    BazarAbstractBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .drawScrollbar(scrollState, color = BazarThemeColors.quantityText)
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Today's Date Banner (Centered in Bangla: e.g. "আজ ২১ নভেম্বর, ২০২৬")
            Text(
                text = getTodayDateBangla(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = BazarThemeColors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 8.dp)
                    .padding(bottom = 8.dp)
            )

            // 1. Meat & Fish Top Row (2 wide cards side by side, matching reference)
            if (meatFishItems.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    meatFishItems.forEach { item ->
                        GroceryCard(
                            item = item,
                            onToggleSelect = onToggleSelect,
                            onIncreaseQuantity = onIncreaseQuantity,
                            onDecreaseQuantity = onDecreaseQuantity,
                            isLargeHeaderCard = true,
                            onDeleteItem = { id -> itemToDelete = items.find { it.id == id } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // 2. Section Headers & 2 Columns (Spices on left, Vegetables on right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Column: Spices ("মসলা")
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader(
                        title = "মসলা",
                        iconRes = R.drawable.ic_turmeric
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        spiceItems.forEach { item ->
                            GroceryCard(
                                item = item,
                                onToggleSelect = onToggleSelect,
                                onIncreaseQuantity = onIncreaseQuantity,
                                onDecreaseQuantity = onDecreaseQuantity,
                                isLargeHeaderCard = false,
                                onDeleteItem = { id -> itemToDelete = items.find { it.id == id } }
                            )
                        }
                    }
                }

                // Right Column: Vegetables ("শাকসবজি")
                Column(modifier = Modifier.weight(1f)) {
                    SectionHeader(
                        title = "শাকসবজি",
                        iconRes = R.drawable.ic_spice_leaf
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        vegItems.forEach { item ->
                            GroceryCard(
                                item = item,
                                onToggleSelect = onToggleSelect,
                                onIncreaseQuantity = onIncreaseQuantity,
                                onDecreaseQuantity = onDecreaseQuantity,
                                isLargeHeaderCard = false,
                                onDeleteItem = { id -> itemToDelete = items.find { it.id == id } }
                            )
                        }
                    }
                }
            }

            // 3. Essentials Section ("অন্যান্য": চাল, ডাল, তেল, লবণ, ইত্যাদি)
            if (essentialItems.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))

                // Centered "অন্যান্য" Section Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_spice_leaf),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "অন্যান্য",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = BazarThemeColors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(0.55f),
                        thickness = 1.5.dp,
                        color = BazarThemeColors.textPrimary.copy(alpha = 0.20f)
                    )
                }

                val chunkSize = 2
                essentialItems.chunked(chunkSize).forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 9.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { item ->
                            GroceryCard(
                                item = item,
                                onToggleSelect = onToggleSelect,
                                onIncreaseQuantity = onIncreaseQuantity,
                                onDecreaseQuantity = onDecreaseQuantity,
                                isLargeHeaderCard = false,
                                onDeleteItem = { id -> itemToDelete = items.find { it.id == id } },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size < chunkSize) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Bottom breathing space
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Delete Confirmation Dialog for Custom Items
        if (itemToDelete != null) {
            AlertDialog(
                onDismissRequest = { itemToDelete = null },
                title = {
                    Text(
                        text = "আইটেম মুছে ফেলুন",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = BazarThemeColors.textPrimary
                    )
                },
                text = {
                    Text(
                        text = "\"${itemToDelete?.nameBangla}\" আইটেমটি কি তালিকা থেকে মুছে ফেলতে চান?",
                        fontSize = 14.sp,
                        color = BazarThemeColors.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            itemToDelete?.let { onDeleteItem(it.id) }
                            itemToDelete = null
                        }
                    ) {
                        Text(
                            text = "হ্যাঁ",
                            fontWeight = FontWeight.Bold,
                            color = Color.Red
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { itemToDelete = null }
                    ) {
                        Text(
                            text = "না",
                            color = BazarThemeColors.textSecondary
                        )
                    }
                },
                containerColor = BazarThemeColors.cardUnselectedBg,
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    iconRes: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = BazarThemeColors.textPrimary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(0.85f),
            thickness = 1.5.dp,
            color = BazarThemeColors.textPrimary.copy(alpha = 0.20f)
        )
    }
}

@Preview(showBackground = true, heightDp = 800)
@Composable
fun HomeScreenPreview() {
    BazarTheme {
        HomeScreen(
            items = GroceryData.getDefaultItems(),
            onToggleSelect = {},
            onIncreaseQuantity = {},
            onDecreaseQuantity = {},
            onDeleteItem = {},
            onGoToList = {}
        )
    }
}
