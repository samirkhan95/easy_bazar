package com.example.bazar.ui

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bazar.R
import com.example.bazar.data.BazarRepository
import com.example.bazar.ui.components.AddCustomItemDialog
import com.example.bazar.ui.components.FloatingGlassNavigationBar
import com.example.bazar.ui.screens.HistoryScreen
import com.example.bazar.ui.screens.HomeScreen
import com.example.bazar.ui.screens.ListScreen
import com.example.bazar.ui.screens.SettingsScreen
import com.example.bazar.ui.theme.BazarTheme
import com.example.bazar.ui.theme.BazarThemeColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BazarApp(
    viewModel: BazarViewModel? = null
) {
    val context = LocalContext.current
    val actualViewModel = viewModel ?: remember(context) {
        BazarViewModel(BazarRepository(context.applicationContext))
    }
    val uiState by actualViewModel.uiState.collectAsState()

    fun shareListOnWhatsApp() {
        val shareText = actualViewModel.getWhatsAppShareText()
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
            setPackage("com.whatsapp")
        }
        try {
            context.startActivity(sendIntent)
        } catch (_: Exception) {
            val chooserIntent = Intent.createChooser(
                Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, shareText)
                    type = "text/plain"
                },
                "তালিকা শেয়ার করুন"
            )
            context.startActivity(chooserIntent)
        }
    }

    BazarTheme(darkTheme = uiState.isDarkTheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "বাজার",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        Image(
                            painter = painterResource(id = R.drawable.ic_bazar_basket),
                            contentDescription = "Bazar Logo",
                            modifier = Modifier
                                .padding(start = 14.dp, end = 8.dp)
                                .size(30.dp)
                        )
                    },
                    actions = {
                        when (uiState.activeTab) {
                            0 -> {
                                IconButton(onClick = { actualViewModel.showAddCustomDialog(true) }) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add Custom Item",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            1 -> {
                                IconButton(onClick = { shareListOnWhatsApp() }) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share List",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BazarThemeColors.headerBg
                    )
                )
            },
            bottomBar = {
                FloatingGlassNavigationBar(
                    activeTab = uiState.activeTab,
                    onTabSelected = { actualViewModel.setActiveTab(it) },
                    isDarkTheme = uiState.isDarkTheme
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Main Screen Content
                when (uiState.activeTab) {
                    0 -> HomeScreen(
                        items = uiState.items,
                        onToggleSelect = { id -> actualViewModel.toggleItemSelection(id) },
                        onIncreaseQuantity = { id -> actualViewModel.increaseQuantity(id) },
                        onDecreaseQuantity = { id -> actualViewModel.decreaseQuantity(id) },
                        onDeleteItem = { id -> actualViewModel.deleteItem(id) },
                        onGoToList = { actualViewModel.setActiveTab(1) }
                    )
                    1 -> ListScreen(
                        selectedItems = actualViewModel.getSelectedItems(),
                        boughtItemIds = uiState.boughtItemIds,
                        onToggleItemBought = { id -> actualViewModel.toggleItemBought(id) }
                    )
                    2 -> SettingsScreen(
                        isDarkTheme = uiState.isDarkTheme,
                        onToggleDarkTheme = { actualViewModel.toggleDarkTheme() }
                    )
                }

                // Add Custom Item Dialog
                if (uiState.isAddCustomDialogVisible) {
                    AddCustomItemDialog(
                        onDismiss = { actualViewModel.showAddCustomDialog(false) },
                        onAddItem = { name ->
                            actualViewModel.addCustomItem(name)
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BazarAppPreview() {
    BazarTheme {
        BazarApp()
    }
}
