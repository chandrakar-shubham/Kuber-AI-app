package com.example.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Shared Data Structures
data class InventoryItem(
    val id: String,
    val name: String,
    val category: String,
    val costPrice: Double,
    val sellPrice: Double,
    var stockCount: Int,
    val threshold: Int,
    val unit: String,
    val gstRate: Double = 18.0
)

data class ProductItem(
    val id: String,
    val name: String,
    val price: Double,
    val category: String,
    val unit: String,
    val stock: Int,
    val emoji: String,
    val gradientColors: List<Color>,
    val gstRate: Double = 18.0
)

fun InventoryItem.toProductItem(): ProductItem {
    val categoryLower = category.lowercase()
    val emoji = when {
        categoryLower.contains("dairy") || name.lowercase().contains("milk") -> "🥛"
        categoryLower.contains("grocery") || name.lowercase().contains("atta") || name.lowercase().contains("salt") -> "🍚"
        categoryLower.contains("detergent") || categoryLower.contains("household") || name.lowercase().contains("surf") -> "🧼"
        categoryLower.contains("oil") || name.lowercase().contains("oil") -> "🌻"
        categoryLower.contains("snacks") || categoryLower.contains("biscuit") || name.lowercase().contains("marie") || name.lowercase().contains("lays") || name.lowercase().contains("chips") -> "🍪"
        categoryLower.contains("personal") || name.lowercase().contains("dettol") || name.lowercase().contains("wash") -> "🧴"
        categoryLower.contains("beverage") || categoryLower.contains("drink") || name.lowercase().contains("tea") || name.lowercase().contains("cola") -> "🥤"
        categoryLower.contains("chocolate") || name.lowercase().contains("silk") || name.lowercase().contains("cadbury") -> "🍫"
        categoryLower.contains("bakery") || name.lowercase().contains("bread") -> "🍞"
        else -> "📦"
    }

    val gradientColors = when {
        categoryLower.contains("dairy") || name.lowercase().contains("milk") -> listOf(Color(0xFF3B82F6), Color(0xFF60A5FA))
        categoryLower.contains("grocery") || name.lowercase().contains("atta") || name.lowercase().contains("salt") -> listOf(Color(0xFFF59E0B), Color(0xFFFBBF24))
        categoryLower.contains("detergent") || categoryLower.contains("household") || name.lowercase().contains("surf") -> listOf(Color(0xFF10B981), Color(0xFF34D399))
        categoryLower.contains("oil") || name.lowercase().contains("oil") -> listOf(Color(0xFF84CC16), Color(0xFFA3E635))
        categoryLower.contains("snacks") || categoryLower.contains("biscuit") || name.lowercase().contains("marie") || name.lowercase().contains("lays") || name.lowercase().contains("chips") -> listOf(Color(0xFFD97706), Color(0xFFF59E0B))
        categoryLower.contains("personal") || name.lowercase().contains("dettol") || name.lowercase().contains("wash") -> listOf(Color(0xFFEC4899), Color(0xFFF472B6))
        categoryLower.contains("beverage") || categoryLower.contains("drink") || name.lowercase().contains("tea") || name.lowercase().contains("cola") -> listOf(Color(0xFF14B8A6), Color(0xFF2DD4BF))
        categoryLower.contains("chocolate") || name.lowercase().contains("silk") || name.lowercase().contains("cadbury") -> listOf(Color(0xFF8B5CF6), Color(0xFFA78BFA))
        categoryLower.contains("bakery") || name.lowercase().contains("bread") -> listOf(Color(0xFFF97316), Color(0xFFFB923C))
        else -> listOf(Color(0xFF6B7280), Color(0xFF9CA3AF))
    }

    return ProductItem(
        id = id,
        name = name,
        price = sellPrice,
        category = category,
        unit = unit,
        stock = stockCount,
        emoji = emoji,
        gradientColors = gradientColors,
        gstRate = gstRate
    )
}

object InventoryRepository {
    var inventoryList by mutableStateOf(
        listOf(
            InventoryItem("1", "Amul Gold Milk 1L", "Dairy", 54.0, 66.0, 120, 15, "Pkt", gstRate = 0.0),
            InventoryItem("2", "Aashirvaad Atta 5kg", "Grocery", 230.0, 275.0, 48, 10, "Bag", gstRate = 5.0),
            InventoryItem("3", "Surf Excel Easy Wash 1kg", "Detergent", 110.0, 140.0, 12, 5, "Pack", gstRate = 18.0),
            InventoryItem("4", "Fortune Sunflower Oil 1L", "Edible Oil", 138.0, 165.0, 34, 8, "Bottle", gstRate = 5.0),
            InventoryItem("5", "Tata Salt Lite 1kg", "Grocery", 20.0, 28.0, 35, 12, "Pkt", gstRate = 0.0),
            InventoryItem("6", "Britannia Marie Gold 250g", "Snacks", 27.0, 35.0, 95, 20, "Pack", gstRate = 18.0),
            InventoryItem("7", "Dettol Liquid Handwash", "Personal Care", 72.0, 99.0, 14, 6, "Bottle", gstRate = 18.0),
            InventoryItem("8", "Taj Mahal Tea 250g", "Beverages", 92.0, 115.0, 15, 8, "Pack", gstRate = 5.0),
            InventoryItem("9", "Maggi Masala Noodles 12-Pack", "Snacks", 142.0, 168.0, 80, 15, "Pack", gstRate = 18.0),
            InventoryItem("10", "Coca-Cola 1.25L", "Beverages", 50.0, 65.0, 24, 6, "Bottle", gstRate = 28.0),
            InventoryItem("11", "Cadbury Silk Chocolate", "Snacks", 62.0, 80.0, 19, 5, "Bar", gstRate = 18.0),
            InventoryItem("12", "Amul Butter 100g", "Dairy", 45.0, 56.0, 28, 6, "Box", gstRate = 12.0),
            InventoryItem("13", "Harvest Gold Bread 400g", "Bakery", 35.0, 45.0, 12, 4, "Pack", gstRate = 0.0),
            InventoryItem("14", "Lay's Classic Chips", "Snacks", 15.0, 20.0, 45, 10, "Pack", gstRate = 18.0)
        )
    )

    fun addProduct(item: InventoryItem) {
        inventoryList = inventoryList + item
    }

    fun updateStock(itemId: String, newCount: Int) {
        inventoryList = inventoryList.map {
            if (it.id == itemId) it.copy(stockCount = newCount) else it
        }
    }

    fun deductStock(itemId: String, qty: Int) {
        inventoryList = inventoryList.map {
            if (it.id == itemId) {
                it.copy(stockCount = (it.stockCount - qty).coerceAtLeast(0))
            } else {
                it
            }
        }
    }
}
