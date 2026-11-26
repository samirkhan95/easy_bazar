package com.example.bazar.data

import android.content.Context
import android.content.SharedPreferences
import com.example.bazar.R
import org.json.JSONArray
import org.json.JSONObject

class BazarRepository(context: Context?) {

    private val prefs: SharedPreferences? = try {
        context?.applicationContext?.getSharedPreferences("bazar_prefs", Context.MODE_PRIVATE)
            ?: context?.getSharedPreferences("bazar_prefs", Context.MODE_PRIVATE)
    } catch (e: Exception) {
        null
    }

    companion object {
        private const val KEY_ITEMS = "key_items"
        private const val KEY_BOUGHT_IDS = "key_bought_ids"
        private const val KEY_HISTORY = "key_history"
        private const val KEY_DARK_THEME = "key_dark_theme"
    }

    fun saveItems(items: List<GroceryItem>) {
        val sharedPrefs = prefs ?: return
        val jsonArray = JSONArray()
        items.forEach { item ->
            val jsonObject = JSONObject().apply {
                put("id", item.id)
                put("nameBangla", item.nameBangla)
                put("category", item.category.name)
                put("isSelected", item.isSelected)
                put("quantityStepIndex", item.quantityStepIndex)
                put("isCustom", item.isCustom)
            }
            jsonArray.put(jsonObject)
        }
        sharedPrefs.edit().putString(KEY_ITEMS, jsonArray.toString()).apply()
    }

    fun loadItems(): List<GroceryItem> {
        val sharedPrefs = prefs ?: return GroceryData.getDefaultItems()
        val jsonString = sharedPrefs.getString(KEY_ITEMS, null) ?: return GroceryData.getDefaultItems()

        return try {
            val jsonArray = JSONArray(jsonString)
            val defaultItemsMap = GroceryData.getDefaultItems().associateBy { it.id }
            val loadedItems = mutableListOf<GroceryItem>()

            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val id = jsonObject.getString("id")
                val nameBangla = jsonObject.getString("nameBangla")
                val categoryStr = jsonObject.getString("category")
                val category = try {
                    GroceryCategory.valueOf(categoryStr)
                } catch (e: Exception) {
                    GroceryCategory.ESSENTIALS
                }
                val isSelected = jsonObject.optBoolean("isSelected", false)
                val quantityStepIndex = jsonObject.optInt("quantityStepIndex", 0)
                val isCustom = jsonObject.optBoolean("isCustom", false)

                val iconResId = if (isCustom) {
                    getCustomIconRes(category)
                } else {
                    defaultItemsMap[id]?.iconResId ?: getCustomIconRes(category)
                }

                loadedItems.add(
                    GroceryItem(
                        id = id,
                        nameBangla = nameBangla,
                        category = category,
                        iconResId = iconResId,
                        isSelected = isSelected,
                        quantityStepIndex = quantityStepIndex,
                        isCustom = isCustom
                    )
                )
            }
            if (loadedItems.isEmpty()) {
                GroceryData.getDefaultItems()
            } else {
                val loadedIds = loadedItems.map { it.id }.toSet()
                val missingDefaults = GroceryData.getDefaultItems().filterNot { loadedIds.contains(it.id) }
                loadedItems + missingDefaults
            }
        } catch (e: Exception) {
            e.printStackTrace()
            GroceryData.getDefaultItems()
        }
    }

    private fun getCustomIconRes(category: GroceryCategory): Int {
        return when (category) {
            GroceryCategory.MEAT_FISH -> R.drawable.ic_fish
            GroceryCategory.SPICES -> R.drawable.ic_turmeric
            GroceryCategory.VEGETABLES -> R.drawable.ic_tomato
            GroceryCategory.ESSENTIALS -> R.drawable.ic_salt
        }
    }

    fun saveBoughtItemIds(ids: Set<String>) {
        val sharedPrefs = prefs ?: return
        val jsonArray = JSONArray()
        ids.forEach { jsonArray.put(it) }
        sharedPrefs.edit().putString(KEY_BOUGHT_IDS, jsonArray.toString()).apply()
    }

    fun loadBoughtItemIds(): Set<String> {
        val sharedPrefs = prefs ?: return emptySet()
        val jsonString = sharedPrefs.getString(KEY_BOUGHT_IDS, null) ?: return emptySet()
        return try {
            val jsonArray = JSONArray(jsonString)
            val set = mutableSetOf<String>()
            for (i in 0 until jsonArray.length()) {
                set.add(jsonArray.getString(i))
            }
            set
        } catch (e: Exception) {
            emptySet()
        }
    }

    fun saveHistoryRecords(records: List<ShoppingHistoryRecord>) {
        val sharedPrefs = prefs ?: return
        val jsonArray = JSONArray()
        records.forEach { record ->
            val jsonObject = JSONObject().apply {
                put("id", record.id)
                put("date", record.date)
                put("itemCount", record.itemCount)
                put("itemsSummary", record.itemsSummary)
            }
            jsonArray.put(jsonObject)
        }
        sharedPrefs.edit().putString(KEY_HISTORY, jsonArray.toString()).apply()
    }

    fun loadHistoryRecords(): List<ShoppingHistoryRecord> {
        val sharedPrefs = prefs ?: return emptyList()
        val jsonString = sharedPrefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(jsonString)
            val list = mutableListOf<ShoppingHistoryRecord>()
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                list.add(
                    ShoppingHistoryRecord(
                        id = jsonObject.getString("id"),
                        date = jsonObject.getString("date"),
                        itemCount = jsonObject.getInt("itemCount"),
                        itemsSummary = jsonObject.getString("itemsSummary")
                    )
                )
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveDarkTheme(isDark: Boolean) {
        prefs?.edit()?.putBoolean(KEY_DARK_THEME, isDark)?.apply()
    }

    fun loadDarkTheme(): Boolean {
        return prefs?.getBoolean(KEY_DARK_THEME, false) ?: false
    }
}
