package com.example.bazar.ui

import androidx.lifecycle.ViewModel
import com.example.bazar.R
import com.example.bazar.data.BazarRepository
import com.example.bazar.data.GroceryCategory
import com.example.bazar.data.GroceryData
import com.example.bazar.data.GroceryItem
import com.example.bazar.data.ShoppingHistoryRecord
import com.example.bazar.data.toBanglaDigits
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BazarUiState(
    val items: List<GroceryItem> = GroceryData.getDefaultItems(),
    val historyRecords: List<ShoppingHistoryRecord> = emptyList(),
    val searchQuery: String = "",
    val activeTab: Int = 0, // 0: Home, 1: List, 2: History, 3: Settings
    val isDarkTheme: Boolean = false,
    val isAddCustomDialogVisible: Boolean = false,
    val boughtItemIds: Set<String> = emptySet(),
)

class BazarViewModel(
    private val repository: BazarRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BazarUiState())
    val uiState: StateFlow<BazarUiState> = _uiState.asStateFlow()

    init {
        loadSavedData()
    }

    private fun loadSavedData() {
        repository?.let { repo ->
            _uiState.update { currentState ->
                currentState.copy(
                    items = repo.loadItems(),
                    boughtItemIds = repo.loadBoughtItemIds(),
                    historyRecords = repo.loadHistoryRecords(),
                    isDarkTheme = repo.loadDarkTheme(),
                )
            }
        }
    }

    private fun getInitialStepFor(item: GroceryItem): Int {
        val id = item.id.lowercase()
        return when {
            id in listOf("turmeric", "chilli", "cumin", "coriander", "chicken_masala", "biryani_masala") -> 2
            id in listOf("potato", "onion") -> 3
            else -> 1
        }
    }

    fun toggleItemSelection(id: String) {
        _uiState.update { currentState ->
            val updatedItems = currentState.items.map { item ->
                if (item.id == id) {
                    val newIsSelected = !item.isSelected
                    val initialStep = getInitialStepFor(item)
                    item.copy(
                        isSelected = newIsSelected,
                        quantityStepIndex = if (newIsSelected) (if (item.quantityStepIndex > 0) item.quantityStepIndex else initialStep) else 0,
                    )
                } else item
            }
            // Remove item from boughtItemIds whenever its selection state changes (unselected or re-selected)
            val updatedBought = currentState.boughtItemIds - id
            repository?.saveItems(updatedItems)
            repository?.saveBoughtItemIds(updatedBought)
            currentState.copy(
                items = updatedItems,
                boughtItemIds = updatedBought,
            )
        }
    }

    fun increaseQuantity(id: String) {
        _uiState.update { currentState ->
            var newlySelected = false
            val updatedItems = currentState.items.map { item ->
                if (item.id == id) {
                    if (!item.isSelected) newlySelected = true
                    val maxStep = item.getSteps().size
                    val initialStep = getInitialStepFor(item)
                    val newStepIndex = if (!item.isSelected || (item.quantityStepIndex <= 0)) {
                        initialStep
                    } else {
                        (item.quantityStepIndex + 1).coerceAtMost(maxStep)
                    }
                    item.copy(
                        isSelected = true,
                        quantityStepIndex = newStepIndex,
                    )
                } else item
            }
            val updatedBought = if (newlySelected) currentState.boughtItemIds - id else currentState.boughtItemIds
            repository?.saveItems(updatedItems)
            repository?.saveBoughtItemIds(updatedBought)
            currentState.copy(
                items = updatedItems,
                boughtItemIds = updatedBought,
            )
        }
    }

    fun decreaseQuantity(id: String) {
        _uiState.update { currentState ->
            var unselected = false
            val updatedItems = currentState.items.map { item ->
                if (item.id == id) {
                    if (item.quantityStepIndex > 1) {
                        item.copy(quantityStepIndex = item.quantityStepIndex - 1)
                    } else {
                        unselected = true
                        item.copy(isSelected = false, quantityStepIndex = 0)
                    }
                } else item
            }
            val updatedBought = if (unselected) currentState.boughtItemIds - id else currentState.boughtItemIds
            repository?.saveItems(updatedItems)
            repository?.saveBoughtItemIds(updatedBought)
            currentState.copy(
                items = updatedItems,
                boughtItemIds = updatedBought,
            )
        }
    }

    fun toggleDarkTheme() {
        _uiState.update { currentState ->
            val newDarkTheme = !currentState.isDarkTheme
            repository?.saveDarkTheme(newDarkTheme)
            currentState.copy(isDarkTheme = newDarkTheme)
        }
    }

    fun showAddCustomDialog(show: Boolean) {
        _uiState.update { it.copy(isAddCustomDialogVisible = show) }
    }

    fun addCustomItem(nameBangla: String, category: GroceryCategory = GroceryCategory.VEGETABLES) {
        if (nameBangla.isBlank()) return

        val iconRes = when (category) {
            GroceryCategory.MEAT_FISH -> R.drawable.ic_fish
            GroceryCategory.SPICES -> R.drawable.ic_turmeric
            GroceryCategory.VEGETABLES -> R.drawable.ic_tomato
            GroceryCategory.ESSENTIALS -> R.drawable.ic_salt
        }

        val newItem = GroceryItem(
            id = "custom_${System.currentTimeMillis()}",
            nameBangla = nameBangla.trim(),
            category = category,
            iconResId = iconRes,
            isSelected = true,
            quantityStepIndex = 1,
            isCustom = true,
        )

        _uiState.update { currentState ->
            val updatedItems = currentState.items + newItem
            repository?.saveItems(updatedItems)
            currentState.copy(
                items = updatedItems,
                isAddCustomDialogVisible = false,
            )
        }
    }

    fun deleteItem(id: String) {
        _uiState.update { currentState ->
            val updatedItems = currentState.items.filterNot { it.id == id }
            val updatedBought = currentState.boughtItemIds - id
            repository?.saveItems(updatedItems)
            repository?.saveBoughtItemIds(updatedBought)
            currentState.copy(
                items = updatedItems,
                boughtItemIds = updatedBought,
            )
        }
    }

    fun selectAll() {
        _uiState.update { currentState ->
            val updatedItems = currentState.items.map {
                it.copy(
                    isSelected = true,
                    quantityStepIndex = if (it.quantityStepIndex > 0) it.quantityStepIndex else 1,
                )
            }
            val emptyBought = emptySet<String>()
            repository?.saveItems(updatedItems)
            repository?.saveBoughtItemIds(emptyBought)
            currentState.copy(
                items = updatedItems,
                boughtItemIds = emptyBought,
            )
        }
    }

    fun clearAllSelected() {
        _uiState.update { currentState ->
            val updatedItems = currentState.items.map {
                it.copy(isSelected = false, quantityStepIndex = 0)
            }
            val emptyBought = emptySet<String>()
            repository?.saveItems(updatedItems)
            repository?.saveBoughtItemIds(emptyBought)
            currentState.copy(
                items = updatedItems,
                boughtItemIds = emptyBought,
            )
        }
    }

    fun toggleItemBought(id: String) {
        _uiState.update { currentState ->
            val updatedBought = if (currentState.boughtItemIds.contains(id)) {
                currentState.boughtItemIds - id
            } else {
                currentState.boughtItemIds + id
            }
            repository?.saveBoughtItemIds(updatedBought)
            currentState.copy(boughtItemIds = updatedBought)
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setActiveTab(tabIndex: Int) {
        _uiState.update { it.copy(activeTab = tabIndex) }
    }

    fun saveCurrentList() {
        val selected = getSelectedItems()
        if (selected.isEmpty()) return

        val dateFormat = SimpleDateFormat("dd MMM, yyyy - hh:mm a", Locale.getDefault())
        val currentDate = dateFormat.format(Date())
        val summary = selected.joinToString(", ") { "${it.nameBangla} (${it.getCurrentQuantityText()})" }

        val newRecord = ShoppingHistoryRecord(
            id = System.currentTimeMillis().toString(),
            date = currentDate,
            itemCount = selected.size,
            itemsSummary = summary,
        )

        _uiState.update { currentState ->
            val updatedHistory = listOf(newRecord) + currentState.historyRecords
            repository?.saveHistoryRecords(updatedHistory)
            currentState.copy(
                historyRecords = updatedHistory,
            )
        }
    }

    fun getSelectedItems(): List<GroceryItem> {
        val selected = _uiState.value.items.filter { it.isSelected }
        return selected.sortedBy { getCategoryPriority(it.category) }
    }

    private fun getCategoryPriority(category: GroceryCategory): Int {
        return when (category) {
            GroceryCategory.MEAT_FISH -> 1
            GroceryCategory.VEGETABLES -> 2
            GroceryCategory.ESSENTIALS -> 3
            GroceryCategory.SPICES -> 4
        }
    }

    fun getWhatsAppShareText(): String {
        val selected = getSelectedItems()
        if (selected.isEmpty()) return "বাজারের তালিকা খালি।"

        val builder = StringBuilder()
        builder.append("*আজকের বাজার*\n")
        builder.append("---------------------\n")
        selected.forEachIndexed { index, item ->
            val banglaIndex = toBanglaDigits(index + 1)
            builder.append("$banglaIndex. ${item.nameBangla} - ${item.getCurrentQuantityText()}\n")
        }
        return builder.toString().trimEnd()
    }
}
