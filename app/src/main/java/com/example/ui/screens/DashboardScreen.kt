package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.StatusBadge
import com.example.ui.components.StatusType
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToBilling: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToAI: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showQuickToast by remember { mutableStateOf<String?>(null) }
    var hasLoaded by remember { mutableStateOf(false) }
    var showCommandSearch by remember { mutableStateOf(false) }
    var commandSearchQuery by remember { mutableStateOf("") }
    var searchResultText by remember { mutableStateOf<String?>(null) }

    // Trigger animations on screen launch
    LaunchedEffect(Unit) {
        delay(100)
        hasLoaded = true
    }

    LaunchedEffect(showQuickToast) {
        if (showQuickToast != null) {
            delay(2500)
            showQuickToast = null
        }
    }

    val alphaAnim by animateFloatAsState(
        targetValue = if (hasLoaded) 1f else 0f,
        animationSpec = tween(durationMillis = 600, easing = EaseOutCubic),
        label = "fade_in"
    )

    val scaleAnim by animateFloatAsState(
        targetValue = if (hasLoaded) 1f else 0.95f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale_in"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF070D19)) // Deep slate dark blue
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alphaAnim)
                .scale(scaleAnim)
                .testTag("dashboard_scroll_container"),
            contentPadding = PaddingValues(bottom = 100.dp, top = 24.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // TOP BAR: Logo & Notifications + Avatar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo and name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KuberLogo()
                        Text(
                            text = "KUBER",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 1.sp
                        )
                    }

                    // Notification bell and Profile
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Bell with Notification badge
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B).copy(alpha = 0.6f))
                                .clickable { showQuickToast = "Viewing 3 new alerts" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                            // Red badge with number 3
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                                    .align(Alignment.TopEnd),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "3",
                                    color = Color.White,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Shubham Profile Avatar
                        ShubhamAvatar(onClick = { showQuickToast = "Profile opened" })
                    }
                }
            }

            // GREETING HEADER
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Good Morning, Shubham 👋",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = "Store",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Kuber Kirana Store",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8)
                        )
                    }
                    Text(
                        text = "Monday, 13 May 2024",
                        fontSize = 13.sp,
                        color = Color(0xFF64748B),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // METRICS GRID (6 CARDS, 3 ROWS)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Row 1
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KuberMetricCard(
                            title = "Today's Sales",
                            value = "₹18,450",
                            trendText = "↗ 12% vs Yesterday",
                            icon = Icons.Default.ShoppingBag,
                            iconBgColor = Color(0xFF10B981),
                            trendColor = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                        KuberMetricCard(
                            title = "Today's Profit",
                            value = "₹2,850",
                            trendText = "↗ 8% vs Yesterday",
                            icon = Icons.Default.TrendingUp,
                            iconBgColor = Color(0xFF10B981),
                            trendColor = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KuberMetricCard(
                            title = "Cash Balance",
                            value = "₹6,750",
                            trendText = "Updated just now",
                            icon = Icons.Default.AccountBalanceWallet,
                            iconBgColor = Color(0xFF6366F1),
                            trendColor = Color(0xFF94A3B8),
                            modifier = Modifier.weight(1f)
                        )
                        KuberMetricCard(
                            title = "UPI Collection",
                            value = "₹7,350",
                            trendText = "↗ 15% vs Yesterday",
                            icon = Icons.Default.DoubleArrow,
                            iconBgColor = Color(0xFF3B82F6),
                            trendColor = Color(0xFF10B981),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 3
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KuberMetricCard(
                            title = "Total Receivable",
                            value = "₹52,400",
                            trendText = "24 Customers",
                            icon = Icons.Default.Person,
                            iconBgColor = Color(0xFFF97316),
                            trendColor = Color(0xFFF97316),
                            showChevron = true,
                            onClick = onNavigateToReports,
                            modifier = Modifier.weight(1f)
                        )
                        KuberMetricCard(
                            title = "Total Payable",
                            value = "₹18,200",
                            trendText = "7 Suppliers",
                            icon = Icons.Default.CreditCard,
                            iconBgColor = Color(0xFFEF4444),
                            trendColor = Color(0xFFEF4444),
                            showChevron = true,
                            onClick = onNavigateToReports,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // BUSINESS HEALTH HERO CARD
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Radial progress indicator (Left)
                        Box(
                            modifier = Modifier.size(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeWidth = 8.dp.toPx()
                                drawArc(
                                    color = Color(0xFF1E293B),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(Color(0xFF10B981), Color(0xFF3B82F6), Color(0xFF10B981))
                                    ),
                                    startAngle = -90f,
                                    sweepAngle = 360f * 0.94f,
                                    useCenter = false,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                                        width = strokeWidth,
                                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                                    )
                                )
                            }
                            Text(
                                text = "94%",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Middle details (Middle)
                        Column(
                            modifier = Modifier.weight(1.1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Business Health",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Info",
                                    tint = Color(0xFF64748B),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Excellent",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF10B981)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Your business is performing better than yesterday.",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8),
                                lineHeight = 15.sp
                            )
                        }

                        // Chart (Right)
                        BusinessHealthChart(
                            modifier = Modifier
                                .weight(1f)
                                .height(70.dp)
                        )
                    }
                }
            }

            // TODAY'S AI BRIEF
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Brief",
                                    tint = Color(0xFF8B5CF6),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Today's AI Brief",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            // Ask KUBER Button
                            Button(
                                onClick = { showCommandSearch = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(34.dp)
                                    .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                                    .testTag("global_command_bar") // Maps command search triggers
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SmartToy,
                                        contentDescription = null,
                                        tint = Color(0xFF8B5CF6),
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Ask KUBER",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color(0xFF1E293B))

                        // Brief insights
                        Column {
                            KuberInsightRow(
                                icon = Icons.Default.Error,
                                iconColor = Color(0xFFEF4444),
                                text = "Sugar stock will finish tomorrow.",
                                badgeText = "High",
                                badgeColor = Color(0xFFEF4444)
                            )
                            HorizontalDivider(color = Color(0xFF1E293B).copy(alpha = 0.5f))

                            KuberInsightRow(
                                icon = Icons.Default.Person,
                                iconColor = Color(0xFFF97316),
                                text = "Collect ₹12,500 from Rajesh.",
                                badgeText = "Medium",
                                badgeColor = Color(0xFFF97316)
                            )
                            HorizontalDivider(color = Color(0xFF1E293B).copy(alpha = 0.5f))

                            KuberInsightRow(
                                icon = Icons.Default.TrendingUp,
                                iconColor = Color(0xFF10B981),
                                text = "Milk sales increased by 18%.",
                                badgeText = "Low",
                                badgeColor = Color(0xFF10B981)
                            )
                            HorizontalDivider(color = Color(0xFF1E293B).copy(alpha = 0.5f))

                            KuberInsightRow(
                                icon = Icons.Default.TrendingDown,
                                iconColor = Color(0xFFF97316),
                                text = "Oil profit margin dropped by 6%.",
                                badgeText = "Medium",
                                badgeColor = Color(0xFFF97316)
                            )
                            HorizontalDivider(color = Color(0xFF1E293B).copy(alpha = 0.5f))

                            KuberInsightRow(
                                icon = Icons.Default.ShoppingCart,
                                iconColor = Color(0xFF3B82F6),
                                text = "Purchase detergent today.",
                                badgeText = "Low",
                                badgeColor = Color(0xFF3B82F6)
                            )
                        }
                    }
                }
            }

            // QUICK ACTIONS SECTION
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Quick Actions",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickActionCard(
                            label = "New Bill",
                            icon = Icons.Default.Lock,
                            iconContainerColor = Color(0xFF10B981),
                            onClick = onNavigateToBilling,
                            hasHighlightBorder = true,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCard(
                            label = "Purchase",
                            icon = Icons.Default.LocalShipping,
                            iconContainerColor = Color(0xFF8B5CF6),
                            onClick = { showQuickToast = "New wholesale purchase ledger" },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCard(
                            label = "Add Product",
                            icon = Icons.Default.Inbox,
                            iconContainerColor = Color(0xFF3B82F6),
                            onClick = onNavigateToInventory,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCard(
                            label = "Expense",
                            icon = Icons.Default.Description,
                            iconContainerColor = Color(0xFFF97316),
                            onClick = { showQuickToast = "Expense entry form opened" },
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionCard(
                            label = "Customer",
                            icon = Icons.Default.Person,
                            iconContainerColor = Color(0xFF0D9488),
                            onClick = { showQuickToast = "Customer directory opened" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Notion-style Global Command Dialog
        if (showCommandSearch) {
            Dialog(onDismissRequest = {
                showCommandSearch = false
                commandSearchQuery = ""
                searchResultText = null
            }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("command_search_dialog"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Prompt",
                                    tint = Color(0xFF8B5CF6),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Kuber AI Hub",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                            IconButton(onClick = {
                                showCommandSearch = false
                                commandSearchQuery = ""
                                searchResultText = null
                            }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                            }
                        }

                        // Search Text Field
                        TextField(
                            value = commandSearchQuery,
                            onValueChange = {
                                commandSearchQuery = it
                                searchResultText = when {
                                    it.contains("profit", ignoreCase = true) -> "Today's profit stands at ₹2,850 (+8.0% compared to yesterday)."
                                    it.contains("owe", ignoreCase = true) || it.contains("debt", ignoreCase = true) || it.contains("rajesh", ignoreCase = true) -> "Outstanding Credit:\n• Rajesh Verma: ₹12,500 outstanding"
                                    it.contains("sugar", ignoreCase = true) || it.contains("stock", ignoreCase = true) -> "Sugar 1kg: Low stock warning (stock finishes tomorrow)."
                                    it.contains("bill", ignoreCase = true) -> "Navigate to 'Billing' tab or tap 'New Bill' to checkout a new transaction."
                                    else -> null
                                }
                            },
                            placeholder = { Text("Ask Kuber anything...", fontSize = 14.sp, color = Color(0xFF64748B)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .testTag("command_search_text_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF070D19),
                                unfocusedContainerColor = Color(0xFF070D19)
                            )
                        )

                        if (searchResultText != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF8B5CF6).copy(alpha = 0.12f))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = searchResultText!!,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Prompts Suggestions
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Suggested Prompts:",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF64748B)
                            )

                            val suggestions = listOf(
                                "Today's profit",
                                "Rajesh udhaar",
                                "Sugar stock"
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                suggestions.forEach { text ->
                                    SuggestionChip(
                                        onClick = {
                                            commandSearchQuery = text
                                            searchResultText = when (text) {
                                                "Today's profit" -> "Today's profit stands at ₹2,850 (+8.0% compared to yesterday)."
                                                "Rajesh udhaar" -> "Outstanding Credit:\n• Rajesh Verma: ₹12,500 outstanding"
                                                "Sugar stock" -> "Sugar 1kg: Low stock warning (stock finishes tomorrow)."
                                                else -> null
                                            }
                                        },
                                        label = { Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6)) },
                                        colors = SuggestionChipDefaults.suggestionChipColors(
                                            containerColor = Color(0xFF070D19)
                                        ),
                                        border = SuggestionChipDefaults.suggestionChipBorder(
                                            enabled = true,
                                            borderColor = Color(0xFF8B5CF6).copy(alpha = 0.3f)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Toast feedback overlay
        AnimatedVisibility(
            visible = showQuickToast != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        ) {
            Surface(
                color = Color(0xFF1E293B),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                Text(
                    text = showQuickToast ?: "",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

// Logo custom-drawn Canvas
@Composable
fun KuberLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height

        // Isometric Hexagon / 3D Cube shape
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.25f)
            lineTo(w, h * 0.75f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.75f)
            lineTo(0f, h * 0.25f)
            close()
        }
        drawPath(
            path = path,
            color = Color(0xFF10B981),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx())
        )

        // Geometric Inner grid
        drawLine(
            color = Color(0xFF10B981).copy(alpha = 0.8f),
            start = androidx.compose.ui.geometry.Offset(w * 0.5f, 0f),
            end = androidx.compose.ui.geometry.Offset(w * 0.5f, h),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = Color(0xFF10B981).copy(alpha = 0.8f),
            start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.5f),
            end = androidx.compose.ui.geometry.Offset(0f, h * 0.25f),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = Color(0xFF10B981).copy(alpha = 0.8f),
            start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.5f),
            end = androidx.compose.ui.geometry.Offset(w, h * 0.25f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

// Custom illustrated portrait avatar representing Shubham
@Composable
fun ShubhamAvatar(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .border(1.5.dp, Color(0xFF10B981), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Radiant radial gradient background
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF3B82F6), Color(0xFF0F172A))
                )
            )

            // Stylized head portrait (Shubham smiling with beard)
            // Neck
            drawRect(
                color = Color(0xFFFCD34D).copy(alpha = 0.9f),
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.44f, size.height * 0.55f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.12f, size.height * 0.15f)
            )

            // Head (yellow-ish skin)
            drawCircle(
                color = Color(0xFFFCD34D),
                radius = 10.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.42f)
            )

            // Smiling eyes
            drawArc(
                color = Color(0xFF111827),
                startAngle = 0f,
                sweepAngle = -180f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.36f),
                size = androidx.compose.ui.geometry.Size(2.dp.toPx(), 2.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )
            drawArc(
                color = Color(0xFF111827),
                startAngle = 0f,
                sweepAngle = -180f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.54f, size.height * 0.36f),
                size = androidx.compose.ui.geometry.Size(2.dp.toPx(), 2.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )

            // Smiling mouth
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.44f, size.height * 0.44f),
                size = androidx.compose.ui.geometry.Size(5.dp.toPx(), 3.dp.toPx()),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
            )

            // Beard
            drawArc(
                color = Color(0xFF1F2937),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.5f - 9.5.dp.toPx(), size.height * 0.41f),
                size = androidx.compose.ui.geometry.Size(19.dp.toPx(), 13.dp.toPx())
            )

            // Hair/Cap
            drawArc(
                color = Color(0xFF111827),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.5f - 10.dp.toPx(), size.height * 0.31f),
                size = androidx.compose.ui.geometry.Size(20.dp.toPx(), 10.dp.toPx())
            )

            // Green Shirt shoulders
            val shoulders = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.18f, size.height)
                lineTo(size.width * 0.82f, size.height)
                quadraticTo(size.width * 0.74f, size.height * 0.7f, size.width * 0.5f, size.height * 0.7f)
                quadraticTo(size.width * 0.26f, size.height * 0.7f, size.width * 0.18f, size.height)
                close()
            }
            drawPath(path = shoulders, color = Color(0xFF10B981))
        }
    }
}

// Metric Card with Solid Icon backgrounds and gorgeous typography
@Composable
fun KuberMetricCard(
    title: String,
    value: String,
    trendText: String,
    icon: ImageVector,
    iconBgColor: Color,
    trendColor: Color,
    showChevron: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circle Icon background (solid color from screenshot!)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = value,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = trendText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = trendColor
                    )
                }
            }

            if (showChevron) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Navigate",
                    tint = Color(0xFF64748B),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// Custom glow 3D-effect chart showing trend progression
@Composable
fun BusinessHealthChart(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Draw 5 glowing vertical bars with rounded corners, increasing in height
        val barCount = 5
        val gap = 5.dp.toPx()
        val totalGaps = (barCount - 1) * gap
        val barWidth = (w - totalGaps) / barCount

        val barHeights = listOf(0.35f, 0.5f, 0.65f, 0.8f, 0.95f)
        val barBrush = Brush.verticalGradient(
            colors = listOf(Color(0xFF10B981), Color(0xFF3B82F6).copy(alpha = 0.3f))
        )

        for (i in 0 until barCount) {
            val barHeight = h * barHeights[i]
            val x = i * (barWidth + gap)
            val y = h - barHeight
            drawRoundRect(
                brush = barBrush,
                topLeft = androidx.compose.ui.geometry.Offset(x, y),
                size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
        }

        // Rising trend line going upwards to the right
        val points = listOf(
            androidx.compose.ui.geometry.Offset(0f, h * 0.75f),
            androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.6f),
            androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.45f),
            androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.3f),
            androidx.compose.ui.geometry.Offset(w * 0.95f, h * 0.15f)
        )

        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                cubicTo(
                    (prev.x + curr.x) / 2, prev.y,
                    (prev.x + curr.x) / 2, curr.y,
                    curr.x, curr.y
                )
            }
        }

        drawPath(
            path = path,
            color = Color(0xFF10B981),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 2.5.dp.toPx(),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        )

        // Arrow head at the end
        val lastPoint = points.last()
        val arrowPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(lastPoint.x - 10.dp.toPx(), lastPoint.y + 3.dp.toPx())
            lineTo(lastPoint.x, lastPoint.y)
            lineTo(lastPoint.x - 3.dp.toPx(), lastPoint.y + 10.dp.toPx())
            close()
        }
        drawPath(
            path = arrowPath,
            color = Color(0xFF10B981)
        )

        // Little sparkles / success stars
        val sparkles = listOf(
            androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.08f),
            androidx.compose.ui.geometry.Offset(w * 0.96f, h * 0.45f),
            androidx.compose.ui.geometry.Offset(w * 0.65f, h * 0.22f)
        )
        for (sparkle in sparkles) {
            drawLine(
                color = Color(0xFF10B981).copy(alpha = 0.5f),
                start = androidx.compose.ui.geometry.Offset(sparkle.x - 2.5.dp.toPx(), sparkle.y),
                end = androidx.compose.ui.geometry.Offset(sparkle.x + 2.5.dp.toPx(), sparkle.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = Color(0xFF10B981).copy(alpha = 0.5f),
                start = androidx.compose.ui.geometry.Offset(sparkle.x, sparkle.y - 2.5.dp.toPx()),
                end = androidx.compose.ui.geometry.Offset(sparkle.x, sparkle.y + 2.5.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

// Insight Row under "Today's AI Brief"
@Composable
fun KuberInsightRow(
    icon: ImageVector,
    iconColor: Color,
    text: String,
    badgeText: String,
    badgeColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text,
                fontSize = 13.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Urgency Capsule badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(badgeColor.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = badgeText,
                color = badgeColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Quick Action Card with custom styling, centered labels, and highlights
@Composable
fun QuickActionCard(
    label: String,
    icon: ImageVector,
    iconContainerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hasHighlightBorder: Boolean = false
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0F172A)
        ),
        border = BorderStroke(
            width = if (hasHighlightBorder) 1.5.dp else 1.dp,
            color = if (hasHighlightBorder) Color(0xFF10B981) else Color(0xFF1E293B)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 12.dp, start = 6.dp, end = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
