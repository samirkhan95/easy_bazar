# Bazar — Daily Grocery & Market List Tracker 🛒

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4.svg?style=flat&logo=android)](https://developer.android.com/jetpack/compose)
[![Android SDK](https://img.shields.io/badge/Min%20SDK-24%2B-3DDC84.svg?style=flat&logo=android)](https://developer.android.com/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Bazar** (`আজকের বাজার`) is a modern, lightweight, privacy-focused Android application designed specifically to simplify daily grocery shopping and market trip planning. Built with **Kotlin** and **Jetpack Compose (Material 3)**, it offers an intuitive UI tailored for local shopping habits with step-based quantity measurements, localized Bengali typography (**Hind Siliguri**), and instant WhatsApp list sharing.

---

## 📱 Releases & APK Download

You can download the pre-built, ready-to-install Android APK directly from the GitHub Releases section:

📦 **[Download Latest Release APK](../../releases)**

### Installation Steps:
1. Download the `.apk` file from the **Releases** page onto your Android device.
2. Open the file and grant permissions for *"Install from Unknown Sources"* if prompted.
3. Install and start managing your daily market lists!

---

## 💡 What is Bazar & Why is it Helpful?

### The Problem
Traditional note-taking or general todo apps are inefficient for grocery shopping:
* **Inflexible Quantities:** Standard apps use simple integers (1, 2, 3), whereas real-world market items require nuanced steps like `৫০ গ্রাম` (50g), `১০০ গ্রাম` (100g), `২৫০ গ্রাম` (250g), `৫০০ গ্রাম` (500g), or `১ কেজি` (1kg).
* **Stale Checklists:** When you buy items today and uncheck them for tomorrow's market, typical apps leave them marked as "done", forcing manual resets.
* **Lack of Localization:** Sharing shopping lists with family members via messaging apps often lacks structured Bengali text formatting.

### The Solution
**Bazar** solves these everyday friction points with a tailored feature set:
* **Smart Step-Based Quantity Engine:** One-tap increments tailored to each category (e.g., spices start at `৫০ গ্রাম`, vegetables start at `৫০০ গ্রাম` or `১ কেজি`).
* **Auto-Reset Done State:** When items are unselected or re-added from the Home catalog, their checkoff state automatically resets so tomorrow's shopping list starts completely fresh.
* **1-Tap WhatsApp List Exporter:** Instantly generates a clean, numbered Bengali shopping list ready to share with family members in one click.
* **100% Local Privacy:** Operates entirely offline without tracking, accounts, or external servers.

---

## ✨ Key Features

1. **Categorized Market Catalog:**
   * **Meat & Fish (`মাছ ও মাংস`)**, **Spices (`মসলা`)**, **Vegetables (`সবজি`)**, and **Essentials (`নিত্যপ্রয়োজনীয়`)**.
   * Large visual cards with intuitive quantity increment/decrement controls.

2. **Custom Item Support:**
   * Add custom items with custom names instantly through a clean, distraction-free dialog (**Add items**).

3. **Interactive Shopping Checklist:**
   * Live progress indicator tracking `X / Y` items bought with completion percentages.
   * Smooth haptic feedback and strikethrough animation when checking off items in store.

4. **Subtle Canvas Vector Header Motif:**
   * Custom native Compose `Canvas` drawing engine (`bazarHeaderPattern`) rendering an organic leaf & market sprig motif in low-opacity overlay for crisp visual texture.

5. **Localized Typography:**
   * Powered by Google Downloadable Fonts using **Hind Siliguri** for optimal Bengali and Latin legibility.

6. **Adaptive Dark / Light Material 3 Theme:**
   * Custom color palette with deep green headers (`DarkGreenHeader`), navy slate dark mode, and soft teal accents.

---

## 🏗️ Architecture & Directory Structure

The project follows the **MVVM (Model-View-ViewModel)** architectural pattern with unidirectional data flow (UDF) powered by Kotlin `StateFlow`.

```text
app/src/main/java/com/example/bazar/
├── data/
│   ├── BazarRepository.kt         # Offline SharedPreferences persistence manager
│   ├── GroceryCategory.kt         # Category enums & Bengali translations
│   ├── GroceryData.kt             # Default catalog items initializer
│   ├── GroceryItem.kt             # Core item entity & step-based quantity logic
│   └── ShoppingHistoryRecord.kt   # Archived market trip record model
├── ui/
│   ├── components/
│   │   ├── AddCustomItemDialog.kt # Dialog for user custom item input
│   │   ├── BazarHeaderBackground.kt # Custom Canvas vector motif top app bar
│   │   └── GroceryCard.kt         # Card component with step controls & badges
│   ├── screens/
│   │   ├── HistoryScreen.kt       # Logged past shopping trip records
│   │   ├── HomeScreen.kt          # Categorized market catalog grid/list
│   │   ├── ListScreen.kt          # Interactive in-store checklist
│   │   └── SettingsScreen.kt      # Appearance & theme toggle settings
│   ├── theme/
│   │   ├── Color.kt               # Light & Dark color definitions
│   │   ├── Theme.kt               # BazarTheme scheme & color accessor
│   │   └── Type.kt                # Hind Siliguri Google Fonts typography
│   ├── BazarApp.kt                # Main Scaffold navigation & app bar layout
│   └── BazarViewModel.kt          # Central StateFlow state management engine
└── MainActivity.kt                # Activity entry point
```

---

## 🛠️ Tech Stack & Libraries

* **Language:** Kotlin 2.2.10
* **UI Framework:** Jetpack Compose (Material 3)
* **Architecture:** MVVM + Unidirectional Data Flow (`StateFlow` / `ViewModel`)
* **Typography:** Google Downloadable Fonts (`Hind Siliguri` via `androidx.compose.ui:ui-text-google-fonts`)
* **Graphics:** Native Compose `Canvas` & `DrawScope` vector path rendering
* **Persistence:** `SharedPreferences` + `Gson` JSON serialization
* **Async & Reactive:** Kotlin Coroutines & Flow

---

## 🔍 Code Highlights

### 1. Vector Leaf Pattern Canvas Engine (`BazarHeaderBackground.kt`)
```kotlin
fun Modifier.bazarHeaderPattern(
    backgroundColor: Color,
    patternColor: Color = Color.Black,
    patternOpacity: Float = 0.10f,
    patternSpacing: Dp = 52.dp
): Modifier = this.drawBehind {
    drawRect(color = backgroundColor)

    val spacingPx = patternSpacing.toPx()
    val columns = (size.width / spacingPx).toInt() + 2
    val rows = (size.height / spacingPx).toInt() + 2
    val effectivePatternColor = patternColor.copy(alpha = patternOpacity)

    for (col in -1..columns) {
        for (row in -1..rows) {
            val offsetX = col * spacingPx + (if (row % 2 == 0) 0f else spacingPx * 0.5f)
            val offsetY = row * spacingPx

            translate(left = offsetX, top = offsetY) {
                val itemType = (col * 3 + row * 7) % 3
                val rotationAngle = ((col * 43 + row * 17) % 360).toFloat()

                rotate(degrees = rotationAngle, pivot = Offset.Zero) {
                    when (itemType) {
                        0 -> drawSubtleLeaf(color = effectivePatternColor, scaleFactor = 0.85f)
                        1 -> drawSubtleLeaf(color = effectivePatternColor, scaleFactor = 0.65f)
                        else -> drawSubtleMarketSprig(color = effectivePatternColor, scaleFactor = 0.9f)
                    }
                }
            }
        }
    }
}
```

### 2. Auto-Reset Done State Logic (`BazarViewModel.kt`)
```kotlin
fun toggleItemSelection(id: String) {
    _uiState.update { currentState ->
        val updatedItems = currentState.items.map { item ->
            if (item.id == id) {
                val newIsSelected = !item.isSelected
                val initialStep = getInitialStepFor(item)
                item.copy(
                    isSelected = newIsSelected,
                    quantityStepIndex = if (newIsSelected) (if (item.quantityStepIndex > 0) item.quantityStepIndex else initialStep) else 0
                )
            } else item
        }
        // Automatically reset bought status when item selection state changes
        val updatedBought = currentState.boughtItemIds - id
        repository?.saveItems(updatedItems)
        repository?.saveBoughtItemIds(updatedBought)
        currentState.copy(
            items = updatedItems,
            boughtItemIds = updatedBought
        )
    }
}
```

---

## 🚀 How to Build & Run locally

### Prerequisites
* **Android Studio:** Ladybug (2024.2+) or newer
* **JDK:** Version 17 or higher
* **Android SDK:** Target API 36 / Min API 24

### Steps:
1. Clone the repository:
   ```bash
   git clone https://github.com/samirkhan95/easy_bazar.git
   cd Bazar
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle scripts (`Gradle Sync`).
4. Connect an Android device or start an emulator.
5. Run the app (`Shift + F10` or click **Run app**).

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

Developed with ❤️ by [Samir Khan](https://github.com/samirkhan95).
