package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.KuberCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StatusType
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.data.*

data class CartItem(
    val product: ProductItem,
    var quantity: Int
)

data class InvoiceSummary(
    val invoiceNo: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val discount: Double,
    val gst: Double,
    val total: Double,
    val paymentMode: String,
    val customerName: String,
    val customerPhone: String,
    val dateString: String
)

enum class BillingView {
    CATALOG,
    CHECKOUT,
    SUCCESS,
    PAYMENT_DETAILS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingScreen(
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    // Dynamic catalog from unified central InventoryRepository
    val productCatalog = InventoryRepository.inventoryList.map { it.toProductItem() }

    // Categories
    val categories = remember {
        listOf("⭐ Favorites", "🥛 Dairy", "🍚 Grocery", "🥤 Beverages", "🍪 Snacks", "🧼 Personal Care", "🏠 Household", "🍫 Chocolate", "🍞 Bakery")
    }

    // Active state
    var currentView by remember { mutableStateOf(BillingView.CATALOG) }
    var cartItems by remember { mutableStateOf(listOf<CartItem>()) }
    var selectedCategory by remember { mutableStateOf("⭐ Favorites") }
    var searchQuery by remember { mutableStateOf("") }
    var discountPercent by remember { mutableStateOf(0) }
    
    // Customer
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    
    // Dialog / Overlay visibility
    var isCartSheetOpen by remember { mutableStateOf(false) }
    var isVoiceSearchOpen by remember { mutableStateOf(false) }
    var isBarcodeScannerOpen by remember { mutableStateOf(false) }
    
    // Scanner simulation states
    var scannerBeepActive by remember { mutableStateOf(false) }
    
    // Payment process states
    var selectedPaymentMode by remember { mutableStateOf("CASH") } // CASH, UPI, CARD, CREDIT
    var cashReceivedAmount by remember { mutableStateOf("") }
    var simulatedProgress by remember { mutableStateOf(0f) }
    var paymentProcessing by remember { mutableStateOf(false) }
    var khataDueDate by remember { mutableStateOf("30 Days") }
    var isPrintSelected by remember { mutableStateOf(true) }
    
    // Completed Invoice state
    var activeInvoice by remember { mutableStateOf<InvoiceSummary?>(null) }
    var isPrinterSheetOpen by remember { mutableStateOf(false) }
    var isPrintingProgress by remember { mutableStateOf(false) }
    var printingPaperLength by remember { mutableStateOf(0.dp) }

    // Printer Connection States
    var isPrinterConnected by remember { mutableStateOf(false) }
    var connectedPrinterName by remember { mutableStateOf<String?>(null) }
    var isScanningForPrinters by remember { mutableStateOf(false) }
    var isConnectingToPrinter by remember { mutableStateOf(false) }
    var selectedPrinterToConnect by remember { mutableStateOf<String?>(null) }

    // Toast/Micro feedback state
    var microToastMessage by remember { mutableStateOf<String?>(null) }

    // Reset current transaction
    fun resetTransaction() {
        cartItems = emptyList()
        customerName = ""
        customerPhone = ""
        discountPercent = 0
        cashReceivedAmount = ""
        simulatedProgress = 0f
        paymentProcessing = false
        isCartSheetOpen = false
        activeInvoice = null
        currentView = BillingView.CATALOG
    }

    // Trigger feedback message
    fun triggerToast(message: String) {
        microToastMessage = message
        coroutineScope.launch {
            delay(1500)
            if (microToastMessage == message) {
                microToastMessage = null
            }
        }
    }

    // Shared function to run direct print sequence
    fun startDirectPrint(printerName: String? = null) {
        val printer = printerName ?: connectedPrinterName ?: "Thermal Printer"
        isPrinterSheetOpen = true 
        coroutineScope.launch {
            isPrintingProgress = true
            printingPaperLength = 0.dp
            delay(500)
            // Simulate mock paper printing roll out
            while (printingPaperLength < 320.dp) {
                printingPaperLength += 20.dp
                delay(100)
            }
            isPrintingProgress = false
            triggerToast("🖨 Monospace Bill Printed Successfully via $printer!")
        }
    }

    // Calculations
    val subtotal = cartItems.sumOf { it.product.price * it.quantity }
    val discountAmount = subtotal * (discountPercent / 100.0)
    
    // Per-product GST calculation (based on GST rate of each product, calculated on net price after proportional discount)
    val gstIncluded = cartItems.sumOf { item ->
        val itemSubtotal = item.product.price * item.quantity
        val itemDiscount = itemSubtotal * (discountPercent / 100.0)
        val itemNet = itemSubtotal - itemDiscount
        itemNet * (item.product.gstRate / (100.0 + item.product.gstRate))
    }
    
    val finalTotal = subtotal - discountAmount

    // Helper: Add product
    fun addProductToCart(product: ProductItem) {
        val existing = cartItems.find { it.product.id == product.id }
        if (existing != null) {
            cartItems = cartItems.map {
                if (it.product.id == product.id) it.copy(quantity = it.quantity + 1) else it
            }
        } else {
            cartItems = cartItems + CartItem(product, 1)
        }
        triggerToast("🛒 Added ${product.name}")
    }

    // Helper: Remove or decrement product
    fun updateProductQty(productId: String, change: Int) {
        cartItems = cartItems.mapNotNull {
            if (it.product.id == productId) {
                val newQty = it.quantity + change
                if (newQty <= 0) null else it.copy(quantity = newQty)
            } else {
                it
            }
        }
    }

    // Filtered list based on search and category
    val filteredProducts = productCatalog.filter { product ->
        val matchesSearch = product.name.contains(searchQuery, ignoreCase = true) ||
                            product.category.contains(searchQuery, ignoreCase = true)
        val matchesCategory = if (selectedCategory == "⭐ Favorites") {
            // Favorites shows all for rich catalog view or top high-stock items
            product.stock > 15
        } else {
            val cleanCat = selectedCategory.substring(selectedCategory.indexOf(" ") + 1)
            product.category.equals(cleanCat, ignoreCase = true)
        }
        matchesSearch && matchesCategory
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (currentView) {
            BillingView.CATALOG -> {
                // MOBILE CATALOG VIEW
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Premium Mobile Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "KUBER POS",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = EmeraldActive,
                                letterSpacing = 1.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Circle,
                                    contentDescription = null,
                                    tint = EmeraldActive,
                                    modifier = Modifier.size(8.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (customerName.isNotBlank()) "Customer: $customerName" else "Walk-in Cashier",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Top buttons
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Quick Add Customer Button
                            Surface(
                                onClick = {
                                    isCartSheetOpen = true // opens cart to edit customer
                                    triggerToast("Edit customer in Cart sheet")
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PersonAdd,
                                        contentDescription = "Add Customer",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    if (customerName.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = customerName.take(6) + "..",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search and Scanner Container
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                RoundedCornerShape(16.dp)
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { 
                                Text(
                                    "Search products...", 
                                    fontSize = 15.sp, 
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                ) 
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("billing_product_search"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true
                        )

                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Voice Search Button
                        IconButton(
                            onClick = { isVoiceSearchOpen = true },
                            modifier = Modifier
                                .size(40.dp)
                                .background(EmeraldActive.copy(alpha = 0.15f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Voice Search",
                                tint = EmeraldActive,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Barcode Scanner Button
                        IconButton(
                            onClick = { isBarcodeScannerOpen = true },
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Barcode Scanner",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Categories on Left, Products with icons on Right side-by-side Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        // Left Column: Categories Vertical Sidebar (Categories must be on left side)
                        LazyColumn(
                            modifier = Modifier
                                .width(105.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f))
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
                                )
                                .padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            items(categories) { category ->
                                val isSelected = selectedCategory == category
                                val categoryColor = if (isSelected) EmeraldActive else Color.Transparent
                                val textColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                val borderStroke = if (isSelected) BorderStroke(1.dp, EmeraldActive) else null

                                Surface(
                                    onClick = { selectedCategory = category },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp)
                                        .height(72.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = categoryColor,
                                    border = borderStroke
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(4.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        // Emoji extractor from category string (e.g. "🥛 Dairy" -> emoji="🥛", name="Dairy")
                                        val emoji = if (category.contains(" ")) category.substring(0, category.indexOf(" ")) else "📁"
                                        val cleanCat = if (category.contains(" ")) category.substring(category.indexOf(" ") + 1) else category

                                        Text(
                                            text = emoji,
                                            fontSize = 20.sp,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                        Text(
                                            text = cleanCat,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 10.sp
                                            ),
                                            color = textColor,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Right Column: AI recommendations and products
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            // Smart AI Recommendation Panel (Tappable recommendation)
                            KuberCard(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                backgroundColor = EmeraldActive.copy(alpha = 0.08f),
                                borderColor = EmeraldActive.copy(alpha = 0.25f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "AI Recommendation",
                                            tint = EmeraldActive,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Column {
                                            Text(
                                                text = "AI Recommended Combo",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 9.sp),
                                                color = EmeraldActive
                                            )
                                            Text(
                                                text = "Customers buying milk often buy Bread.",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp),
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    
                                    // Quick Add Bread Button
                                    Button(
                                        onClick = {
                                            val bread = productCatalog.find { it.id == "13" }
                                            if (bread != null) addProductToCart(bread)
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        modifier = Modifier.height(24.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(10.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("Bread", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }

                            // Product list with product icon and button on the right side of the card
                            Box(modifier = Modifier.weight(1f)) {
                                if (filteredProducts.isEmpty()) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.Center,
                                        Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Inbox,
                                            contentDescription = "Empty",
                                            tint = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("No items found.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                } else {
                                    LazyVerticalGrid(
                                        columns = GridCells.Fixed(2),
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(bottom = 80.dp), // space for sticky cart
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(filteredProducts) { item ->
                                            val itemsInCart = cartItems.find { it.product.id == item.id }?.quantity ?: 0
                                            
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                border = BorderStroke(
                                                    width = if (itemsInCart > 0) 2.dp else 1.dp,
                                                    color = if (itemsInCart > 0) EmeraldActive else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                                ),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("catalog_item_${item.id}")
                                                    .clickable { addProductToCart(item) }
                                            ) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    // Picture in 1:1 format (Gradient box with emoji in strict 1:1 aspect ratio)
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .aspectRatio(1f)
                                                            .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                                                            .background(Brush.linearGradient(item.gradientColors)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = item.emoji,
                                                            fontSize = 32.sp
                                                        )

                                                        // Items in Cart Indicator badge overlayed on the 1:1 picture
                                                        if (itemsInCart > 0) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopEnd)
                                                                    .padding(6.dp)
                                                                    .size(20.dp)
                                                                    .background(EmeraldActive, CircleShape),
                                                                    contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    text = "$itemsInCart",
                                                                    color = Color.White,
                                                                    fontSize = 10.sp,
                                                                    fontWeight = FontWeight.Black
                                                                )
                                                            }
                                                        }
                                                    }

                                                    // Below text and action container
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        // Product Name
                                                        Text(
                                                            text = item.name,
                                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )

                                                        // Price and Stock and Add Button
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = "₹${"%.2f".format(item.price)}",
                                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                                                                    color = EmeraldActive
                                                                )
                                                                Text(
                                                                    text = "Stock: ${item.stock} ${item.unit}",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                                    fontSize = 8.sp,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                            }

                                                            // Add Action Button
                                                            IconButton(
                                                                onClick = { addProductToCart(item) },
                                                                modifier = Modifier
                                                                    .size(28.dp)
                                                                    .background(EmeraldActive, CircleShape)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Add,
                                                                    contentDescription = "Add Product",
                                                                    tint = Color.White,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // STICKY BOTTOM CART (Always visible at the bottom when cart has items)
                AnimatedVisibility(
                    visible = cartItems.isNotEmpty(),
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clickable { isCartSheetOpen = true },
                        colors = CardDefaults.cardColors(containerColor = EmeraldActive),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Cart",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "${cartItems.sumOf { it.quantity }} Items Added",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Subtotal: ₹${"%.2f".format(finalTotal)}",
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Checkout",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "Arrow",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            BillingView.CHECKOUT -> {
                // PREMIUM FULL SCREEN CHECKOUT & PAYMENT METHOD SELECTOR
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Back to Catalog Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { currentView = BillingView.CATALOG }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                             )
                        }
                        Text(
                            text = "Checkout Payment",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Prominent Bill Summary Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmeraldActive.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, EmeraldActive.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "TOTAL BILL AMOUNT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = EmeraldActive,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹${"%.2f".format(finalTotal)}",
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                                color = EmeraldActive
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Receipt, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${cartItems.sumOf { it.quantity }} items to bill",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "SELECT PAYMENT MODE",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // 2x2 Payment Option Grid
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            // UPI Card
                            PaymentOptionCard(
                                title = "UPI Payment",
                                subtitle = "GPay / PhonePe QR",
                                icon = Icons.Default.QrCode,
                                isSelected = selectedPaymentMode == "UPI",
                                tintColor = BlueActive,
                                modifier = Modifier.weight(1f)
                            ) { 
                                selectedPaymentMode = "UPI"
                                currentView = BillingView.PAYMENT_DETAILS
                            }

                            // Cash Card
                            PaymentOptionCard(
                                title = "Cash received",
                                subtitle = "Physical Currency",
                                icon = Icons.Default.Payments,
                                isSelected = selectedPaymentMode == "CASH",
                                tintColor = EmeraldActive,
                                modifier = Modifier.weight(1f)
                            ) { 
                                selectedPaymentMode = "CASH"
                                currentView = BillingView.PAYMENT_DETAILS
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            // Card Swipe
                            PaymentOptionCard(
                                title = "Card Payment",
                                subtitle = "Tap, Swipe or Dip",
                                icon = Icons.Default.CreditCard,
                                isSelected = selectedPaymentMode == "CARD",
                                tintColor = OrangeActive,
                                modifier = Modifier.weight(1f)
                            ) { 
                                selectedPaymentMode = "CARD"
                                currentView = BillingView.PAYMENT_DETAILS
                            }

                            // Khata Credit
                            PaymentOptionCard(
                                title = "Credit (Khata)",
                                subtitle = "Add to Customer due",
                                icon = Icons.Default.MenuBook,
                                isSelected = selectedPaymentMode == "CREDIT",
                                tintColor = Color(0xFF8B5CF6),
                                modifier = Modifier.weight(1f)
                            ) { 
                                selectedPaymentMode = "CREDIT"
                                currentView = BillingView.PAYMENT_DETAILS
                            }
                        }
                    }

                }
            }

            BillingView.PAYMENT_DETAILS -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Back to Checkout Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { currentView = BillingView.CHECKOUT }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back to Checkout",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Payment Details",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Prominent Bill Summary Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = EmeraldActive.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, EmeraldActive.copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "PAYABLE AMOUNT",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = EmeraldActive,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹${"%.2f".format(finalTotal)}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                color = EmeraldActive
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // DYNAMIC FLOW DETAILS ACCORDING TO SELECTION
                    when (selectedPaymentMode) {
                        "CASH" -> {
                            // CASH BILL NUMPAD AND QUICK CHANGE SELECTOR
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "CASH PAYMENT DETAILS",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Amount Received display
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Amount Received:", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = if (cashReceivedAmount.isEmpty()) "₹0" else "₹$cashReceivedAmount",
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Black,
                                            color = EmeraldActive
                                        )
                                    }

                                    // Real-time Change calculation
                                    val rAmt = cashReceivedAmount.toDoubleOrNull() ?: 0.0
                                    val changeToReturn = if (rAmt >= finalTotal) rAmt - finalTotal else 0.0
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Change to Return:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = "₹${"%.2f".format(changeToReturn)}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (changeToReturn > 0) OrangeActive else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Quick Currency Note Chips
                                    Text("Quick Note Shortcuts:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf("100", "200", "500", "1000", "Exact").forEach { shortcut ->
                                            val isExact = shortcut == "Exact"
                                            val amtValue = if (isExact) finalTotal.toInt().toString() else shortcut
                                            val selected = cashReceivedAmount == amtValue
                                            
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (selected) EmeraldActive else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                                    .clickable { cashReceivedAmount = amtValue }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (isExact) "Exact" else "₹$shortcut",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Custom Numerical Keypad for physical POS action speed
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val keys = listOf(
                                            listOf("1", "2", "3"),
                                            listOf("4", "5", "6"),
                                            listOf("7", "8", "9"),
                                            listOf(".", "0", "C")
                                        )
                                        keys.forEach { rowKeys ->
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                rowKeys.forEach { key ->
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(44.dp)
                                                            .clip(RoundedCornerShape(10.dp))
                                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                                            .clickable {
                                                                if (key == "C") {
                                                                    cashReceivedAmount = ""
                                                                } else if (key == ".") {
                                                                    if (!cashReceivedAmount.contains(".")) {
                                                                        cashReceivedAmount += "."
                                                                    }
                                                                } else {
                                                                    cashReceivedAmount += key
                                                                }
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = key,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 16.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Auto-Print Toggle Option
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Print,
                                                contentDescription = "Print receipt option",
                                                tint = EmeraldActive,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Auto-Print Receipt",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Switch(
                                            checked = isPrintSelected,
                                            onCheckedChange = { isPrintSelected = it },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = EmeraldActive
                                            ),
                                            modifier = Modifier.scale(0.8f).testTag("auto_print_switch")
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Complete cash bill primary button
                                    Button(
                                        onClick = {
                                            activeInvoice = InvoiceSummary(
                                                invoiceNo = "KB-${(100000..999999).random()}",
                                                items = cartItems,
                                                subtotal = subtotal,
                                                discount = discountAmount,
                                                gst = gstIncluded,
                                                total = finalTotal,
                                                paymentMode = "Cash",
                                                customerName = if (customerName.isNotBlank()) customerName else "Walk-in Customer",
                                                customerPhone = if (customerPhone.isNotBlank()) customerPhone else "N/A",
                                                dateString = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                                            )

                                            // Deduct stock globally
                                            cartItems.forEach { item ->
                                                InventoryRepository.deductStock(item.product.id, item.quantity)
                                            }

                                            // Handle print workflow directly or scan
                                            if (isPrintSelected) {
                                                if (isPrinterConnected) {
                                                    startDirectPrint()
                                                    currentView = BillingView.SUCCESS
                                                } else {
                                                    currentView = BillingView.SUCCESS
                                                    isScanningForPrinters = true
                                                }
                                            } else {
                                                currentView = BillingView.SUCCESS
                                            }

                                            triggerToast("💰 Cash Payment Completed")
                                        },
                                        modifier = Modifier.fillMaxWidth().height(52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive)
                                    ) {
                                        Text("Complete Cash Payment (₹${"%.2f".format(finalTotal)})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                }
                            }
                        }

                        "UPI" -> {
                            // INTERACTIVE GORGEOUS UPI GENERATION VIEW
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "DYNAMIC UPI PAYMENT QR",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        StatusBadge(text = "DYNAMIC QR", statusType = StatusType.INFO)
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    // Custom drawn mock QR code box with pixels
                                    Box(
                                        modifier = Modifier
                                            .size(200.dp)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                            .background(Color.White)
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        // Draw a highly realistic QR Code block layout inside canvas
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val sizeVal = size.width
                                            val pixelCount = 15
                                            val pixelSize = sizeVal / pixelCount
                                            
                                            // Mock drawing authentic QR patterns
                                            for (x in 0 until pixelCount) {
                                                for (y in 0 until pixelCount) {
                                                    // Corner positioning blocks
                                                    val isCornerBlock = (x < 4 && y < 4) || (x >= pixelCount - 4 && y < 4) || (x < 4 && y >= pixelCount - 4)
                                                    // Pseudo-random noise for blocks
                                                    val isSolidPixel = isCornerBlock || ((x + y) % 3 == 0) || (x * y % 5 == 1) || (x == 7 || y == 7)
                                                    
                                                    if (isSolidPixel) {
                                                        drawRect(
                                                            color = Color(0xFF0B1329), // Dark Slate
                                                            topLeft = Offset(x * pixelSize, y * pixelSize),
                                                            size = androidx.compose.ui.geometry.Size(pixelSize, pixelSize)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // UPI logo pill in middle
                                        Box(
                                            modifier = Modifier
                                                .background(Color.White, RoundedCornerShape(4.dp))
                                                .border(1.dp, BlueActive, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("UPI", fontSize = 11.sp, fontWeight = FontWeight.Black, color = BlueDark)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Pulse waiting light
                                    val infiniteTransition = rememberInfiniteTransition()
                                    val pulseScale by infiniteTransition.animateFloat(
                                        initialValue = 0.85f,
                                        targetValue = 1.15f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(1200, easing = LinearEasing),
                                            repeatMode = RepeatMode.Reverse
                                        )
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .scale(pulseScale)
                                                .size(10.dp)
                                                .background(BlueActive, CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Waiting for customer scan...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    // Simulate Payment Received
                                    Button(
                                        onClick = {
                                            activeInvoice = InvoiceSummary(
                                                invoiceNo = "KB-${(100000..999999).random()}",
                                                items = cartItems,
                                                subtotal = subtotal,
                                                discount = discountAmount,
                                                gst = gstIncluded,
                                                total = finalTotal,
                                                paymentMode = "UPI",
                                                customerName = if (customerName.isNotBlank()) customerName else "Walk-in Customer",
                                                customerPhone = if (customerPhone.isNotBlank()) customerPhone else "N/A",
                                                dateString = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                                            )
                                            // Deduct stock globally
                                            cartItems.forEach { item ->
                                                InventoryRepository.deductStock(item.product.id, item.quantity)
                                            }

                                            // Print if selected
                                            if (isPrintSelected) {
                                                if (isPrinterConnected) {
                                                    startDirectPrint()
                                                    currentView = BillingView.SUCCESS
                                                } else {
                                                    currentView = BillingView.SUCCESS
                                                    isScanningForPrinters = true
                                                }
                                            } else {
                                                currentView = BillingView.SUCCESS
                                            }

                                            triggerToast("📱 UPI Payment Confirmed!")
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(containerColor = BlueActive),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Simulate Payment Received", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        "CARD" -> {
                            // TAP/CONTACTLESS CARD READER
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Contactless,
                                        contentDescription = "Contactless reader",
                                        tint = OrangeActive,
                                        modifier = Modifier.size(64.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "TAP, INSERT OR SWIPE",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Please tap credit/debit card on terminal reader",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Button(
                                        onClick = {
                                            activeInvoice = InvoiceSummary(
                                                invoiceNo = "KB-${(100000..999999).random()}",
                                                items = cartItems,
                                                subtotal = subtotal,
                                                discount = discountAmount,
                                                gst = gstIncluded,
                                                total = finalTotal,
                                                paymentMode = "Card",
                                                customerName = if (customerName.isNotBlank()) customerName else "Walk-in Customer",
                                                customerPhone = if (customerPhone.isNotBlank()) customerPhone else "N/A",
                                                dateString = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                                            )
                                            // Deduct stock globally
                                            cartItems.forEach { item ->
                                                InventoryRepository.deductStock(item.product.id, item.quantity)
                                            }

                                            // Print if selected
                                            if (isPrintSelected) {
                                                if (isPrinterConnected) {
                                                    startDirectPrint()
                                                    currentView = BillingView.SUCCESS
                                                } else {
                                                    currentView = BillingView.SUCCESS
                                                    isScanningForPrinters = true
                                                }
                                            } else {
                                                currentView = BillingView.SUCCESS
                                            }

                                            triggerToast("💳 Card Tap Success!")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = OrangeActive),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Simulate Card Tap / Insert", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        "CREDIT" -> {
                            // CREDIT KHATA SELECTION FLOW
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "KHATA BOOK / CREDIT ASSIGNMENT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Ensure customer details are entered
                                    if (customerName.isBlank() || customerPhone.isBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.background(OrangeActive.copy(alpha = 0.1f), RoundedCornerShape(8.dp)).padding(10.dp)
                                        ) {
                                            Icon(Icons.Default.Warning, contentDescription = null, tint = OrangeActive, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Customer Name & Phone are MANDATORY for Credit billing. Fill them below:",
                                                fontSize = 11.sp,
                                                color = OrangeActive,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        TextField(
                                            value = customerName,
                                            onValueChange = { customerName = it },
                                            placeholder = { Text("Customer Name") },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = TextFieldDefaults.colors(
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent
                                            )
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        TextField(
                                            value = customerPhone,
                                            onValueChange = { customerPhone = it },
                                            placeholder = { Text("Customer Phone") },
                                            modifier = Modifier.fillMaxWidth(),
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = TextFieldDefaults.colors(
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent
                                            )
                                        )
                                    } else {
                                        // Customer details present
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                                    RoundedCornerShape(10.dp)
                                                )
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(customerName, fontWeight = FontWeight.Bold)
                                                Text(customerPhone, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            StatusBadge(text = "CREDIT CUSTOMER", statusType = StatusType.WARNING)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Due date picker
                                    Text("Credit Due Period:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("7 Days", "15 Days", "30 Days").forEach { period ->
                                            val selected = khataDueDate == period
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (selected) Color(0xFF8B5CF6) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                                    .clickable { khataDueDate = period }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = period,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Button(
                                        onClick = {
                                            if (customerName.isNotBlank() && customerPhone.isNotBlank()) {
                                                activeInvoice = InvoiceSummary(
                                                    invoiceNo = "KB-${(100000..999999).random()}",
                                                    items = cartItems,
                                                    subtotal = subtotal,
                                                    discount = discountAmount,
                                                    gst = gstIncluded,
                                                    total = finalTotal,
                                                    paymentMode = "Khata Credit (Due $khataDueDate)",
                                                    customerName = customerName,
                                                    customerPhone = customerPhone,
                                                    dateString = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
                                                )
                                                // Deduct stock globally
                                                cartItems.forEach { item ->
                                                    InventoryRepository.deductStock(item.product.id, item.quantity)
                                                }

                                                // Print if selected
                                                if (isPrintSelected) {
                                                    if (isPrinterConnected) {
                                                        startDirectPrint()
                                                        currentView = BillingView.SUCCESS
                                                    } else {
                                                        currentView = BillingView.SUCCESS
                                                        isScanningForPrinters = true
                                                    }
                                                } else {
                                                    currentView = BillingView.SUCCESS
                                                }

                                                triggerToast("📒 Bill Saved to Khata Ledger")
                                            } else {
                                                triggerToast("⚠️ Enter customer details first!")
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = customerName.isNotBlank() && customerPhone.isNotBlank()
                                    ) {
                                        Text("Save Credit Bill (₹${"%.2f".format(finalTotal)})", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            BillingView.SUCCESS -> {
                // WORLD-CLASS PAY SUCCESS AND RECEIPT ACTION SCREEN
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val scaleTransition = remember { Animatable(0.4f) }
                    LaunchedEffect(Unit) {
                        scaleTransition.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                        )
                    }

                    // Large Pulsing Check Circle
                    Box(
                        modifier = Modifier
                            .scale(scaleTransition.value)
                            .size(100.dp)
                            .background(EmeraldActive.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success Check",
                            tint = EmeraldActive,
                            modifier = Modifier.size(68.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Bill Generated Successfully!",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = EmeraldActive
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Invoice Number: ${activeInvoice?.invoiceNo ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Brief checkout breakdown card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Customer", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(activeInvoice?.customerName ?: "Walk-in Customer", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Payment Mode", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(activeInvoice?.paymentMode ?: "UPI", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldActive)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Collected", fontWeight = FontWeight.Bold)
                                Text("₹${"%.2f".format(activeInvoice?.total ?: 0.0)}", fontWeight = FontWeight.Black, color = EmeraldActive)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Printer Connectivity Status Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(if (isPrinterConnected) EmeraldActive else Color.Gray, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPrinterConnected) "Printer Active: $connectedPrinterName" else "No Printer Connected (Will scan on print)",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isPrinterConnected) EmeraldActive else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isPrinterConnected) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Disconnect",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable {
                                    isPrinterConnected = false
                                    connectedPrinterName = null
                                    triggerToast("🔌 Printer Disconnected")
                                }
                            )
                        }
                    }

                    // Action buttons
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            // Print Receipt
                            Button(
                                onClick = { 
                                    if (isPrinterConnected) {
                                        startDirectPrint()
                                    } else {
                                        isScanningForPrinters = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPrinterConnected) EmeraldActive.copy(alpha = 0.9f) else MaterialTheme.colorScheme.secondary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPrinterConnected) Icons.Default.Print else Icons.Default.Bluetooth,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isPrinterConnected) "Print Bill" else "Scan & Print",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Share WhatsApp
                            Button(
                                onClick = {
                                    triggerToast("📲 Shared link on WhatsApp to +91 ${activeInvoice?.customerPhone}")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Save Invoice PDF
                        OutlinedButton(
                            onClick = {
                                triggerToast("📄 PDF Saved to device Downloads")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download Invoice PDF", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large Reset & Ready for next customer button
                        Button(
                            onClick = { resetTransaction() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("START NEW BILL", fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        // CUSTOM BOTTOM SHEET: ACTIVE CART DETAIL SLIDE-UP
        AnimatedVisibility(
            visible = isCartSheetOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            // Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { isCartSheetOpen = false }
            )
        }

        AnimatedVisibility(
            visible = isCartSheetOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = EmeraldActive)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Current Invoice Cart",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        IconButton(onClick = { isCartSheetOpen = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Optional customer details inputs
                    KuberCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Customer Information (Optional)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                TextField(
                                    value = customerName,
                                    onValueChange = { customerName = it },
                                    placeholder = { Text("Customer Name", fontSize = 13.sp) },
                                    modifier = Modifier.weight(1.2f).height(50.dp).testTag("customer_name_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )
                                )
                                TextField(
                                    value = customerPhone,
                                    onValueChange = { customerPhone = it },
                                    placeholder = { Text("Mobile Number", fontSize = 13.sp) },
                                    modifier = Modifier.weight(1f).height(50.dp).testTag("customer_phone_input"),
                                    shape = RoundedCornerShape(10.dp),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = TextFieldDefaults.colors(
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Cart item list
                    Box(modifier = Modifier.weight(1f)) {
                        if (cartItems.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.outline)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Your cart is empty", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().testTag("billing_cart_items"),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(cartItems) { item ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .padding(10.dp)
                                                .fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Emoji, Name, Price
                                            Row(
                                                modifier = Modifier.weight(1.3f),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .background(Brush.linearGradient(item.product.gradientColors), RoundedCornerShape(8.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(item.product.emoji, fontSize = 18.sp)
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(item.product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text("₹${"%.2f".format(item.product.price)} / ${item.product.unit}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }

                                            // Plus/Minus Qty
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                IconButton(
                                                    onClick = { updateProductQty(item.product.id, -1) },
                                                    modifier = Modifier.size(28.dp).background(MaterialTheme.colorScheme.surface, CircleShape)
                                                ) {
                                                    Icon(Icons.Default.Remove, contentDescription = "Reduce", modifier = Modifier.size(12.dp))
                                                }

                                                Text(
                                                    text = "${item.quantity}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    modifier = Modifier.widthIn(min = 18.dp),
                                                    textAlign = TextAlign.Center
                                                )

                                                IconButton(
                                                    onClick = { updateProductQty(item.product.id, 1) },
                                                    modifier = Modifier.size(28.dp).background(MaterialTheme.colorScheme.surface, CircleShape)
                                                ) {
                                                    Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(12.dp))
                                                }
                                            }

                                            // Total of Item & Delete
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.weight(0.9f)
                                            ) {
                                                Text(
                                                    text = "₹${"%.0f".format(item.product.price * item.quantity)}",
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 14.sp,
                                                    modifier = Modifier.weight(1f),
                                                    textAlign = TextAlign.End
                                                )

                                                IconButton(
                                                    onClick = { updateProductQty(item.product.id, -9999) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Discount Suggestion row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Discount %", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(0, 5, 10, 15).forEach { pct ->
                                val selected = discountPercent == pct
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selected) EmeraldActive else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                        .clickable { discountPercent = pct }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${pct}%",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Billing Calculation Breakdown Card
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("₹${"%.2f".format(subtotal)}", fontSize = 12.sp)
                            }
                            if (discountAmount > 0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Discount (${discountPercent}%)", fontSize = 12.sp, color = OrangeActive)
                                    Text("-₹${"%.2f".format(discountAmount)}", fontSize = 12.sp, color = OrangeActive)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("GST (Incl. per product)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("₹${"%.2f".format(gstIncluded)}", fontSize = 12.sp)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Net Payable", fontWeight = FontWeight.Bold)
                                Text("₹${"%.2f".format(finalTotal)}", fontWeight = FontWeight.Black, color = EmeraldActive, fontSize = 16.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Final Checkout CTA Button
                    Button(
                        onClick = {
                            isCartSheetOpen = false
                            currentView = BillingView.CHECKOUT
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive),
                        shape = RoundedCornerShape(14.dp),
                        enabled = cartItems.isNotEmpty()
                    ) {
                        Text(
                            text = "PROCEED TO PAYMENT (₹${"%.2f".format(finalTotal)})",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // SIMULATED MICRO VOICE SEARCH SHEET
        AnimatedVisibility(
            visible = isVoiceSearchOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { isVoiceSearchOpen = false }
            )
        }

        AnimatedVisibility(
            visible = isVoiceSearchOpen,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Kuber Voice Assistant",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = EmeraldActive
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Pulsing microphone ring
                    val pulseTransition = rememberInfiniteTransition()
                    val pulseRingSize by pulseTransition.animateFloat(
                        initialValue = 0.85f,
                        targetValue = 1.25f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        )
                    )

                    Box(
                        modifier = Modifier
                            .size(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .scale(pulseRingSize)
                                .size(74.dp)
                                .background(EmeraldActive.copy(alpha = 0.2f), CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(EmeraldActive, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Mic",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Listening to voice input...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Suggested voice commands (Tap to simulate):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Command suggestions
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val commands = listOf("2 Amul Gold Milk", "Five Britannia Marie Biscuit", "Add Taj Mahal Tea")
                        commands.forEach { cmd ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        isVoiceSearchOpen = false
                                        // Parse and add
                                        if (cmd.contains("Milk")) {
                                            val p = productCatalog.find { it.id == "1" }
                                            if (p != null) {
                                                addProductToCart(p)
                                                // add 1 more to make it 2 quantity
                                                addProductToCart(p)
                                            }
                                        } else if (cmd.contains("Marie")) {
                                            val p = productCatalog.find { it.id == "6" }
                                            if (p != null) {
                                                repeat(5) { addProductToCart(p) }
                                            }
                                        } else if (cmd.contains("Taj Mahal")) {
                                            val p = productCatalog.find { it.id == "8" }
                                            if (p != null) addProductToCart(p)
                                        }
                                        triggerToast("🎙 Voice parsed: \"$cmd\"")
                                    }
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(12.dp), tint = EmeraldActive)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(cmd, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }
                }
            }
        }

        // SIMULATED BARCODE CAMERA SCANNER OVERLAY
        AnimatedVisibility(
            visible = isBarcodeScannerOpen,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.9f))
            ) {
                // Top controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SCANNING BARCODE...",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                    IconButton(
                        onClick = { isBarcodeScannerOpen = false },
                        modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Laser Scan Guide Area
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Scanning box
                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .border(2.dp, EmeraldActive, RoundedCornerShape(16.dp))
                    ) {
                        // Laser Green Line sliding down
                        val laserTransition = rememberInfiniteTransition()
                        val laserY by laserTransition.animateFloat(
                            initialValue = 0.1f,
                            targetValue = 0.9f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1500, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            )
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(0.02f)
                                .align(Alignment.TopCenter)
                                .offset(y = 260.dp * laserY)
                                .background(Color.Green)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Position barcode within frame",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Force trigger barcode scan shortcut button
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                scannerBeepActive = true
                                delay(200)
                                scannerBeepActive = false
                                isBarcodeScannerOpen = false
                                // Auto scan Britannia Marie biscuit
                                val p = productCatalog.find { it.id == "6" }
                                if (p != null) addProductToCart(p)
                                triggerToast("📸 Scanned Britannia Marie [BEEP!]")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive)
                    ) {
                        Icon(Icons.Default.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simulate Quick Barcode Scan")
                    }
                }

                // BEEP Flash overlay
                if (scannerBeepActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White.copy(alpha = 0.5f))
                    )
                }
            }
        }

        // SIMULATED printed receipt rolling animation dialog
        if (isPrinterSheetOpen) {
            Dialog(
                onDismissRequest = { isPrinterSheetOpen = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .width(340.dp)
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Thermal Printer (Mock)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                IconButton(onClick = { isPrinterSheetOpen = false }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Receipts roll out preview area
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(350.dp)
                                    .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(280.dp)
                                        .height(printingPaperLength)
                                        .background(Color.White)
                                        .border(1.dp, Color.LightGray)
                                        .padding(12.dp)
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "KUBER BUSINESS OS",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "Noida NCR Branch, India",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "GSTIN: 09AAPCK1291M1Z5",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "------------------------",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "Date: ${activeInvoice?.dateString ?: ""}",
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "Bill No: ${activeInvoice?.invoiceNo ?: ""}",
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "------------------------",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )

                                    // Items details
                                    activeInvoice?.items?.forEach { item ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${item.product.name} x${item.quantity}",
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1.5f)
                                            )
                                            Text(
                                                text = "₹${"%.0f".format(item.product.price * item.quantity)}",
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color.Black,
                                                modifier = Modifier.weight(0.5f),
                                                textAlign = TextAlign.End
                                            )
                                        }
                                    }

                                    Text(
                                        text = "------------------------",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Subtotal", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                                        Text("₹${"%.2f".format(activeInvoice?.subtotal ?: 0.0)}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                                    }
                                    if ((activeInvoice?.discount ?: 0.0) > 0.0) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("Discount", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                                            Text("-₹${"%.2f".format(activeInvoice?.discount ?: 0.0)}", fontSize = 9.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("GST (Incl per prod)", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                                        Text("₹${"%.2f".format(activeInvoice?.gst ?: 0.0)}", fontSize = 8.sp, fontFamily = FontFamily.Monospace, color = Color.Black)
                                    }
                                    
                                    Text(
                                        text = "------------------------",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("GRAND TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Black)
                                        Text("₹${"%.2f".format(activeInvoice?.total ?: 0.0)}", fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color.Black)
                                    }

                                    Text(
                                        text = "------------------------",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black
                                    )

                                    Text(
                                        text = "Thank You for Shopping!",
                                        fontSize = 9.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.Black,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            if (isPrintingProgress) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Printing Receipt Roll...", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                Button(
                                    onClick = { isPrinterSheetOpen = false },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive)
                                ) {
                                    Text("Close Printer")
                                }
                            }
                        }
                    }
                }
            }
        }

        // SIMULATED Printer Scan & Connect Dialog
        if (isScanningForPrinters) {
            Dialog(
                onDismissRequest = { isScanningForPrinters = false }
            ) {
                Card(
                    modifier = Modifier
                        .width(340.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.BluetoothSearching,
                                    contentDescription = null,
                                    tint = EmeraldActive,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Scan for Printer",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp
                                )
                            }
                            IconButton(onClick = { isScanningForPrinters = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isConnectingToPrinter) {
                            // Connecting visual state
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(44.dp),
                                    color = EmeraldActive,
                                    strokeWidth = 3.dp
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Connecting to ${selectedPrinterToConnect}...",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Establishing POS handshakes...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Simulation trigger for connection completion
                            LaunchedEffect(selectedPrinterToConnect) {
                                delay(1200)
                                isPrinterConnected = true
                                connectedPrinterName = selectedPrinterToConnect
                                isConnectingToPrinter = false
                                isScanningForPrinters = false
                                startDirectPrint(selectedPrinterToConnect)
                            }
                        } else {
                            // Pulsing scanning animation & radar feedback
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(EmeraldActive.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val infiniteTransition = rememberInfiniteTransition()
                                    val pulseScale by infiniteTransition.animateFloat(
                                        initialValue = 1f,
                                        targetValue = 1.4f,
                                        animationSpec = infiniteRepeatable(
                                            animation = tween(1200, easing = FastOutSlowInEasing),
                                            repeatMode = RepeatMode.Reverse
                                        )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .scale(pulseScale)
                                            .size(44.dp)
                                            .border(1.5.dp, EmeraldActive.copy(alpha = 0.5f), CircleShape)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Bluetooth,
                                        contentDescription = "Bluetooth scanning",
                                        tint = EmeraldActive,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = "Scanning for nearby thermal printers...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "AVAILABLE PRINTERS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.align(Alignment.Start)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                val printers = listOf(
                                    "Kuber Thermal HP-80 (BT)" to "00:11:22:33:AA:BB",
                                    "Epson TM-T88VI (Wi-Fi)" to "192.168.1.180",
                                    "Star Micronics TSP100 (USB)" to "USB Port 001",
                                    "BT Printer 58mm (BT)" to "00:11:22:99:FF:EE"
                                )

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    printers.forEach { (name, address) ->
                                        Surface(
                                            onClick = {
                                                selectedPrinterToConnect = name
                                                isConnectingToPrinter = true
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Default.Print,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column {
                                                        Text(
                                                            text = name,
                                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                                        )
                                                        Text(
                                                            text = address,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                            fontSize = 9.sp
                                                        )
                                                    }
                                                }
                                                Icon(
                                                    imageVector = Icons.Default.ChevronRight,
                                                    contentDescription = "Connect",
                                                    tint = MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // GLOBAL NOTIFICATION / MICRO-TOAST SYSTEM (for lightning-fast confirmation)
        AnimatedVisibility(
            visible = microToastMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkBackground),
                border = BorderStroke(1.dp, EmeraldActive),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = microToastMessage ?: "",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun PaymentOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    tintColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(96.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) tintColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) tintColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) tintColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = if (isSelected) tintColor else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
