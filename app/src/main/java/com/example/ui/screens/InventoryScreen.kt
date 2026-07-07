package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.KuberCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StatusType
import com.example.ui.theme.BlueActive
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.OrangeActive
import com.example.data.InventoryItem
import com.example.data.InventoryRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    modifier: Modifier = Modifier
) {
    // Reference the dynamic shared repository list
    val inventoryList = InventoryRepository.inventoryList

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterTab by remember { mutableStateOf("All") } // All, Low Stock, Out of Stock, Fast Moving
    var showAddDialog by remember { mutableStateOf(false) }
    var itemToUpdateStock by remember { mutableStateOf<InventoryItem?>(null) }

    // Dialog form inputs for Adding Product
    var newProdName by remember { mutableStateOf("") }
    var newProdCategory by remember { mutableStateOf("Grocery") }
    var newProdCost by remember { mutableStateOf("") }
    var newProdSell by remember { mutableStateOf("") }
    var newProdStock by remember { mutableStateOf("") }
    var newProdThreshold by remember { mutableStateOf("10") }
    var newProdUnit by remember { mutableStateOf("Pkt") }
    var newProdGst by remember { mutableStateOf("18.0") }

    // Categories
    val categories = listOf("Grocery", "Dairy", "Snacks", "Detergent", "Edible Oil", "Beverages", "Personal Care")

    // Filter items based on category tab & search query
    val filteredList = inventoryList.filter { item ->
        val matchesSearch = item.name.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)

        val matchesTab = when (selectedFilterTab) {
            "Low Stock" -> item.stockCount > 0 && item.stockCount <= item.threshold
            "Out of Stock" -> item.stockCount == 0
            "Fast Moving" -> item.stockCount > item.threshold * 3
            else -> true // "All"
        }

        matchesSearch && matchesTab
    }

    // Add product logic
    fun handleAddProduct() {
        if (newProdName.isBlank() || newProdCost.isBlank() || newProdSell.isBlank() || newProdStock.isBlank()) return

        val cost = newProdCost.toDoubleOrNull() ?: 0.0
        val sell = newProdSell.toDoubleOrNull() ?: 0.0
        val stock = newProdStock.toIntOrNull() ?: 0
        val thresh = newProdThreshold.toIntOrNull() ?: 10
        val gst = newProdGst.toDoubleOrNull() ?: 18.0

        val newItem = InventoryItem(
            id = (inventoryList.size + 1).toString(),
            name = newProdName,
            category = newProdCategory,
            costPrice = cost,
            sellPrice = sell,
            stockCount = stock,
            threshold = thresh,
            unit = newProdUnit,
            gstRate = gst
        )

        InventoryRepository.addProduct(newItem)

        // Reset fields
        newProdName = ""
        newProdCost = ""
        newProdSell = ""
        newProdStock = ""
        newProdThreshold = "10"
        newProdUnit = "Pkt"
        newProdGst = "18.0"
        showAddDialog = false
    }

    // Stock count update
    fun handleUpdateStockCount(itemId: String, newCount: Int) {
        InventoryRepository.updateStock(itemId, newCount.coerceAtLeast(0))
        itemToUpdateStock = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Row for title & "Add Product" button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Inventory Ledger",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Manage products, check warning status, and update stock levels",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { showAddDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_product_button")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Product", fontWeight = FontWeight.Bold)
            }
        }

        // Stats Row (Low Stock and Out of stock summary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val totalItems = inventoryList.size
            val lowStockCount = inventoryList.count { it.stockCount > 0 && it.stockCount <= it.threshold }
            val outOfStockCount = inventoryList.count { it.stockCount == 0 }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Total SKU", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$totalItems Products", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Low Stock SKU", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$lowStockCount Warning", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = OrangeActive)
                    }
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Out of Stock SKU", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$outOfStockCount Empty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Search Bar
        TextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search products by name or category...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .testTag("inventory_search_bar"),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Filter Tabs Row
        ScrollableTabRow(
            selectedTabIndex = when (selectedFilterTab) {
                "All" -> 0
                "Low Stock" -> 1
                "Out of Stock" -> 2
                "Fast Moving" -> 3
                else -> 0
            },
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[when (selectedFilterTab) {
                        "All" -> 0
                        "Low Stock" -> 1
                        "Out of Stock" -> 2
                        "Fast Moving" -> 3
                        else -> 0
                    }]),
                    color = EmeraldActive
                )
            }
        ) {
            listOf("All", "Low Stock", "Out of Stock", "Fast Moving").forEach { tab ->
                Tab(
                    selected = selectedFilterTab == tab,
                    onClick = { selectedFilterTab = tab },
                    text = { Text(tab, fontWeight = FontWeight.SemiBold) },
                    selectedContentColor = EmeraldDark,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Inventory List
        LazyColumn(
            modifier = Modifier.weight(1f).testTag("inventory_items_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            if (filteredList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No inventory records match current criteria.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredList) { item ->
                    val isOutOfStock = item.stockCount == 0
                    val isLowStock = !isOutOfStock && item.stockCount <= item.threshold

                    KuberCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { itemToUpdateStock = item }
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.5f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    StatusBadge(text = item.category, statusType = StatusType.NEUTRAL)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = "CP: ₹${"%.1f".format(item.costPrice)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "SP: ₹${"%.1f".format(item.sellPrice)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "GST: ${item.gstRate.toInt()}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                    )

                                    val profit = item.sellPrice - item.costPrice
                                    val margin = if (item.sellPrice > 0) (profit / item.sellPrice) * 100 else 0.0
                                    Text(
                                        text = "Margin: ${"%.0f".format(margin)}%",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldActive
                                    )
                                }
                            }

                            // Stock status section
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                when {
                                    isOutOfStock -> {
                                        StatusBadge(text = "OUT OF STOCK", statusType = StatusType.DANGER)
                                    }
                                    isLowStock -> {
                                        StatusBadge(text = "LOW STOCK: ${item.stockCount}", statusType = StatusType.WARNING)
                                    }
                                    else -> {
                                        StatusBadge(text = "${item.stockCount} ${item.unit}", statusType = StatusType.SUCCESS)
                                    }
                                }

                                Text(
                                    text = "Tap to update stock",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Interactive Dialog: UPDATE STOCK COUNT
    itemToUpdateStock?.let { item ->
        var tempStockCount by remember { mutableStateOf(item.stockCount.toString()) }

        Dialog(onDismissRequest = { itemToUpdateStock = null }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.width(360.dp).padding(16.dp).testTag("update_stock_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Quick Adjust Stock",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Item: ${item.name}",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val current = tempStockCount.toIntOrNull() ?: 0
                                tempStockCount = (current - 1).coerceAtLeast(0).toString()
                            },
                            modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Reduce")
                        }

                        TextField(
                            value = tempStockCount,
                            onValueChange = { tempStockCount = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.width(80.dp),
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontWeight = FontWeight.Bold),
                            singleLine = true
                        )

                        IconButton(
                            onClick = {
                                val current = tempStockCount.toIntOrNull() ?: 0
                                tempStockCount = (current + 1).toString()
                            },
                            modifier = Modifier.size(36.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { itemToUpdateStock = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = { handleUpdateStockCount(item.id, tempStockCount.toIntOrNull() ?: item.stockCount) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive),
                            modifier = Modifier.weight(1f).testTag("save_stock_btn")
                        ) {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // Dialog: ADD NEW PRODUCT
    if (showAddDialog) {
        Dialog(onDismissRequest = { showAddDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.width(420.dp).padding(16.dp).testTag("add_product_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Register New SKU",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    TextField(
                        value = newProdName,
                        onValueChange = { newProdName = it },
                        label = { Text("Product Name") },
                        modifier = Modifier.fillMaxWidth().testTag("add_prod_name"),
                        singleLine = true
                    )

                    // Category selection dropdown sim
                    Text("Select Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ScrollableTabRow(
                        selectedTabIndex = categories.indexOf(newProdCategory).coerceAtLeast(0),
                        edgePadding = 0.dp,
                        containerColor = Color.Transparent,
                        divider = {}
                    ) {
                        categories.forEach { cat ->
                            Tab(
                                selected = newProdCategory == cat,
                                onClick = { newProdCategory = cat },
                                text = { Text(cat, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextField(
                            value = newProdCost,
                            onValueChange = { newProdCost = it },
                            label = { Text("Cost Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("add_prod_cost"),
                            singleLine = true
                        )
                        TextField(
                            value = newProdSell,
                            onValueChange = { newProdSell = it },
                            label = { Text("Selling Price (₹)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("add_prod_sell"),
                            singleLine = true
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextField(
                            value = newProdStock,
                            onValueChange = { newProdStock = it },
                            label = { Text("Initial Stock") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("add_prod_stock"),
                            singleLine = true
                        )
                        TextField(
                            value = newProdUnit,
                            onValueChange = { newProdUnit = it },
                            label = { Text("Unit (Pkt/Kg/Bag)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    TextField(
                        value = newProdThreshold,
                        onValueChange = { newProdThreshold = it },
                        label = { Text("Low Stock Threshold Warning") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "GST SLAB RATE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf("0%", "5%", "12%", "18%", "28%").forEach { slab ->
                            val value = slab.replace("%", "")
                            val isSelected = newProdGst == value
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) EmeraldActive else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { newProdGst = value }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = slab,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAddDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = { handleAddProduct() },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive),
                            modifier = Modifier.weight(1.5f).testTag("submit_new_product")
                        ) {
                            Text("Create Product", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
