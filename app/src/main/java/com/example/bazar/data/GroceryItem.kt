package com.example.bazar.data

import androidx.annotation.DrawableRes
import com.example.bazar.R
import java.util.Calendar

enum class GroceryCategory(val titleBangla: String) {
    MEAT_FISH("মাছ ও মাংস"),
    SPICES("মসলা"),
    VEGETABLES("শাকসবজি"),
    ESSENTIALS("অন্যান্য")
}

data class GroceryItem(
    val id: String,
    val nameBangla: String,
    val category: GroceryCategory,
    @DrawableRes val iconResId: Int,
    val isSelected: Boolean = false,
    val quantityStepIndex: Int = 0,
    val isCustom: Boolean = false,
) {
    fun getSteps(): List<String> = getQuantityStepsForItem(this)

    fun getCurrentQuantityText(): String {
        val steps = getSteps()
        if (!isSelected || (quantityStepIndex <= 0)) return "0"
        val idx = (quantityStepIndex - 1).coerceIn(0, steps.lastIndex)
        return steps[idx]
    }
}

fun getQuantityStepsForItem(item: GroceryItem): List<String> {
    val id = item.id.lowercase()
    val name = item.nameBangla.lowercase()

    return when {
        // Vim bar (ভিমবার)
        id == "vim_bar" || name.contains("ভিমবার") || name.contains("vim") -> listOf(
            "১ প্যাকেট",
            "২ প্যাকেট",
            "৩ প্যাকেট",
            "৪ প্যাকেট",
            "৫ প্যাকেট"
        )

        // Scrubber (স্ক্রাবার)
        id == "scrubber" || name.contains("স্ক্রাবার") || name.contains("scrubber") -> listOf(
            "১ টি",
            "২ টি",
            "৩ টি",
            "৪ টি",
            "৫ টি"
        )

        // Curd (দই)
        id == "curd" || name.contains("দই") || name.contains("curd") -> listOf(
            "২৫০ গ্রাম",
            "৫০০ গ্রাম",
            "১ কেজি",
            "২ কেজি",
            "৩ কেজি"
        )

        // Coriander leaves & Green chilli (ধনিয়া পাতা, কাঁচা মরিচ) -> 100g step
        id in listOf("coriander_leaves", "green_chilli") || name.contains("ধনিয়া পাতা") || name.contains("কাঁচা মরিচ") -> listOf(
            "১০০ গ্রাম",
            "২০০ গ্রাম",
            "৩০০ গ্রাম",
            "৪০০ গ্রাম",
            "৫০০ গ্রাম",
            "১ কেজি"
        )

        // Rice / চাল
        (id == "rice") || name.contains("চাল") || name.contains("rice") -> listOf(
            "১ কেজি",
            "২ কেজি",
            "৩ কেজি",
            "৪ কেজি",
            "৫ কেজি",
            "১০ কেজি",
            "২৫ কেজি"
        )

        // Spices
        id in listOf("turmeric", "chilli", "cumin", "coriander", "garam_masala", "chicken_masala", "biryani_masala") || item.category == GroceryCategory.SPICES -> listOf(
            "৫০ গ্রাম",
            "১০০ গ্রাম",
            "২০০ গ্রাম",
            "৫০০ গ্রাম",
            "১ কেজি",
            "১.৫ কেজি",
            "২ কেজি",
            "৩ কেজি"
        )

        // Onion, Potato (পেঁয়াজ, আলু)
        id in listOf("potato", "onion") || name.contains("আলু") || name.contains("পেঁয়াজ") -> listOf(
            "২৫০ গ্রাম",
            "৫০০ গ্রাম",
            "১ কেজি",
            "১.৫ কেজি",
            "২ কেজি",
            "৩ কেজি",
            "৫ কেজি"
        )

        // Roshun / Garlic (রসুন)
        id == "garlic" || name.contains("রসুন") || name.contains("garlic") -> listOf(
            "২৫০ গ্রাম",
            "৫০০ গ্রাম",
            "১ কেজি",
            "১.৫ কেজি",
            "২ কেজি",
            "৩ কেজি"
        )

        // Tomato, Dal, Vegetables (টমেটো, ডাল, সবজি)
        id in listOf("tomato", "dal", "mixed_veg") || name.contains("টমেটো") || name.contains("ডাল") || name.contains("সবজি") -> listOf(
            "৫০০ গ্রাম",
            "১ কেজি",
            "১.৫ কেজি",
            "২ কেজি",
            "২.৫ কেজি",
            "৩ কেজি",
            "৫ কেজি"
        )

        // Salt / Lobon (লবণ)
        id == "salt" || name.contains("লবণ") || name.contains("salt") -> listOf(
            "১ কেজি",
            "২ কেজি",
            "৩ কেজি",
            "৪ কেজি",
            "৫ কেজি"
        )

        // Egg / ডিম
        id in listOf("egg", "dim") || name.contains("ডিম") || name.contains("egg") -> listOf(
            "৪ টি",
            "৮ টি",
            "১২ টি",
            "১৬ টি",
            "২০ টি",
            "২৪ টি",
            "৩০ টি"
        )

        // Oil / Tel (তেল)
        id == "oil" || name.contains("তেল") || name.contains("oil") -> listOf(
            "১ লিটার",
            "২ লিটার",
            "৩ লিটার",
            "৫ লিটার"
        )

        // Biryani (বিরিয়ানি)
        name.contains("বিরিয়ানি") || name.contains("biryani") -> listOf(
            "হাফ কেজি",
            "১ কেজি",
            "২ কেজি",
            "৩ কেজি",
            "৪ কেজি",
            "৫ কেজি"
        )

        // Fish / Chicken / Meat (মাছ, মুরগি)
        id in listOf("fish", "chicken") || item.category == GroceryCategory.MEAT_FISH -> listOf(
            "১ টি",
            "২ টি",
            "৩ টি",
            "৪ টি",
            "৫ টি",
            "৬ টি",
            "৭ টি",
            "৮ টি",
            "৯ টি",
            "১০ টি"
        )

        // General / Custom items count default: 1 pc, 2 pcs...
        else -> listOf(
            "১ টি",
            "২ টি",
            "৩ টি",
            "৪ টি",
            "৫ টি",
            "৬ টি",
            "৭ টি",
            "৮ টি",
            "৯ টি",
            "১০ টি"
        )
    }
}

object GroceryData {
    fun getDefaultItems(): List<GroceryItem> = listOf(
        // Featured Meat & Fish
        GroceryItem(
            id = "fish",
            nameBangla = "মাছ",
            category = GroceryCategory.MEAT_FISH,
            iconResId = R.drawable.ic_fish,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "chicken",
            nameBangla = "মুরগি",
            category = GroceryCategory.MEAT_FISH,
            iconResId = R.drawable.ic_chicken,
            isSelected = false,
            quantityStepIndex = 0
        ),
        // Spices (হলুদ, মরিচ, জিরা, ধনিয়া, মুরগির মসলা, বিরিয়ানি মসলা, গরম মসলা)
        GroceryItem(
            id = "turmeric",
            nameBangla = "হলুদ",
            category = GroceryCategory.SPICES,
            iconResId = R.drawable.ic_turmeric,
            isSelected = true,
            quantityStepIndex = 2 // Starts at 100g
        ),
        GroceryItem(
            id = "chilli",
            nameBangla = "মরিচ",
            category = GroceryCategory.SPICES,
            iconResId = R.drawable.ic_chilli,
            isSelected = true,
            quantityStepIndex = 2 // Starts at 100g
        ),
        GroceryItem(
            id = "cumin",
            nameBangla = "জিরা",
            category = GroceryCategory.SPICES,
            iconResId = R.drawable.ic_cumin,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "coriander",
            nameBangla = "ধনিয়া",
            category = GroceryCategory.SPICES,
            iconResId = R.drawable.ic_coriander,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "chicken_masala",
            nameBangla = "মুরগির মসলা",
            category = GroceryCategory.SPICES,
            iconResId = R.drawable.ic_chicken_masala,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "biryani_masala",
            nameBangla = "বিরিয়ানি মসলা",
            category = GroceryCategory.SPICES,
            iconResId = R.drawable.ic_biryani_masala,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "garam_masala",
            nameBangla = "গরম মসলা",
            category = GroceryCategory.SPICES,
            iconResId = R.drawable.ic_garam_masala,
            isSelected = false,
            quantityStepIndex = 0
        ),
        // Vegetables ("সবজি")
        GroceryItem(
            id = "onion",
            nameBangla = "পেঁয়াজ",
            category = GroceryCategory.VEGETABLES,
            iconResId = R.drawable.ic_onion,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "garlic",
            nameBangla = "রসুন",
            category = GroceryCategory.VEGETABLES,
            iconResId = R.drawable.ic_garlic,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "potato",
            nameBangla = "আলু",
            category = GroceryCategory.VEGETABLES,
            iconResId = R.drawable.ic_potato,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "tomato",
            nameBangla = "টমেটো",
            category = GroceryCategory.VEGETABLES,
            iconResId = R.drawable.ic_tomato,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "coriander_leaves",
            nameBangla = "ধনিয়া পাতা",
            category = GroceryCategory.VEGETABLES,
            iconResId = R.drawable.ic_coriander_leaves,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "green_chilli",
            nameBangla = "কাঁচা মরিচ",
            category = GroceryCategory.VEGETABLES,
            iconResId = R.drawable.ic_green_chilli,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "mixed_veg",
            nameBangla = "পালং শাক",
            category = GroceryCategory.VEGETABLES,
            iconResId = R.drawable.ic_spinach,
            isSelected = false,
            quantityStepIndex = 0
        ),
        // Essentials ("অন্যান্য": চাল, ডাল, তেল, লবণ, ভিমবার, স্ক্রাবার, দই)
        GroceryItem(
            id = "rice",
            nameBangla = "চাল",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_rice,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "dal",
            nameBangla = "ডাল",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_dal,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "oil",
            nameBangla = "তেল",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_oil,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "salt",
            nameBangla = "লবণ",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_salt,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "egg",
            nameBangla = "ডিম",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_egg,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "vim_bar",
            nameBangla = "ভিমবার",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_vim_bar,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "scrubber",
            nameBangla = "স্ক্রাবার",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_scrubber,
            isSelected = false,
            quantityStepIndex = 0
        ),
        GroceryItem(
            id = "curd",
            nameBangla = "দই",
            category = GroceryCategory.ESSENTIALS,
            iconResId = R.drawable.ic_curd,
            isSelected = false,
            quantityStepIndex = 0
        )
    )
}

data class ShoppingHistoryRecord(
    val id: String,
    val date: String,
    val itemCount: Int,
    val itemsSummary: String
)

fun toBanglaDigits(number: Int): String {
    val digits = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )
    return number.toString().map { digits[it] ?: it }.joinToString("")
}

fun toBanglaDigits(text: String): String {
    val digits = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )
    return text.map { digits[it] ?: it }.joinToString("")
}

fun getTodayDateBangla(): String {
    val calendar = Calendar.getInstance()
    val day = calendar.get(Calendar.DAY_OF_MONTH)
    val monthIndex = calendar.get(Calendar.MONTH)
    val year = calendar.get(Calendar.YEAR)

    val banglaMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    val dayBangla = toBanglaDigits(day)
    val monthBangla = banglaMonths.getOrElse(monthIndex) { "" }
    val yearBangla = toBanglaDigits(year)

    return "আজ $dayBangla $monthBangla, $yearBangla"
}

