package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.KuberCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StatusType
import com.example.ui.theme.BlueActive
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLight
import com.example.ui.theme.OrangeActive

data class LedgerTransaction(
    val invoiceNo: String,
    val customer: String,
    val amount: Double,
    val time: String,
    val mode: String,
    val status: StatusType
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier
) {
    var selectedPeriodTab by remember { mutableStateOf("This Week") } // Today, This Week, This Month

    val mockTransactions = remember {
        listOf(
            LedgerTransaction("KB-1102", "Walk-in Customer", 320.0, "05:15 PM", "Cash", StatusType.SUCCESS),
            LedgerTransaction("KB-1101", "Aman Sharma", 1432.0, "04:30 PM", "UPI", StatusType.SUCCESS),
            LedgerTransaction("KB-1100", "Ramesh Verma", 2000.0, "03:10 PM", "Credit", StatusType.WARNING),
            LedgerTransaction("KB-1099", "Sunita Patil", 420.0, "01:15 PM", "UPI", StatusType.SUCCESS),
            LedgerTransaction("KB-1098", "Walk-in Customer", 66.0, "12:05 PM", "Cash", StatusType.SUCCESS),
            LedgerTransaction("KB-1097", "Vijay Kumar", 1150.0, "10:40 AM", "Credit", StatusType.WARNING),
            LedgerTransaction("KB-1096", "Meena Gupta", 540.0, "Yesterday", "UPI", StatusType.SUCCESS)
        )
    }

    // Canvas charts data mapping
    val salesPoints = when (selectedPeriodTab) {
        "Today" -> listOf(1000f, 4000f, 3000f, 9000f, 15000f, 24850f)
        "This Week" -> listOf(12000f, 18000f, 15000f, 22000f, 19000f, 25000f, 24850f)
        else -> listOf(80000f, 110000f, 95000f, 140000f, 120000f, 160000f, 175400f)
    }

    val periodSales = when (selectedPeriodTab) {
        "Today" -> "₹24,850"
        "This Week" -> "₹1,55,700"
        else -> "₹6,81,200"
    }

    val periodProfit = when (selectedPeriodTab) {
        "Today" -> "₹3,420"
        "This Week" -> "₹21,460"
        else -> "₹93,800"
    }

    val periodMargin = when (selectedPeriodTab) {
        "Today" -> "13.8%"
        "This Week" -> "13.7%"
        else -> "13.8%"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Business Intelligence",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Daily and monthly sales trajectories and ledger audits",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Default.BarChart,
                contentDescription = "Reports",
                tint = EmeraldActive,
                modifier = Modifier.size(28.dp)
            )
        }

        // Time Period Filter Tabs
        ScrollableTabRow(
            selectedTabIndex = when (selectedPeriodTab) {
                "Today" -> 0
                "This Week" -> 1
                "This Month" -> 2
                else -> 1
            },
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            divider = {},
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[when (selectedPeriodTab) {
                        "Today" -> 0
                        "This Week" -> 1
                        "This Month" -> 2
                        else -> 1
                    }]),
                    color = EmeraldActive
                )
            }
        ) {
            listOf("Today", "This Week", "This Month").forEach { tab ->
                Tab(
                    selected = selectedPeriodTab == tab,
                    onClick = { selectedPeriodTab = tab },
                    text = { Text(tab, fontWeight = FontWeight.Bold) },
                    selectedContentColor = EmeraldDark,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Analytical summary ribbon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Sales Revenue", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(periodSales, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = null, tint = EmeraldActive, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("+12.4%", style = MaterialTheme.typography.bodySmall, color = EmeraldActive)
                    }
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Net Margin", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(periodProfit, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, tint = BlueActive, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(periodMargin, style = MaterialTheme.typography.bodySmall, color = BlueActive)
                    }
                }
            }
        }

        // Curved Bezier line chart - Completely dynamic using Jetpack Compose native Canvas drawing
        KuberCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .testTag("reports_bezier_chart")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Revenue Curve ($selectedPeriodTab)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        val maxVal = salesPoints.maxOrNull() ?: 1000f
                        val minVal = 0f
                        val range = maxVal - minVal

                        val points = salesPoints.mapIndexed { index, value ->
                            val x = index * (width / (salesPoints.size - 1))
                            val y = height - ((value - minVal) / range) * (height * 0.8f) - (height * 0.1f)
                            Offset(x, y)
                        }

                        // Drawing Background Grid lines
                        val gridLines = 4
                        for (i in 0..gridLines) {
                            val y = i * (height / gridLines)
                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.3f),
                                start = Offset(0f, y),
                                end = Offset(width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Draw curved path
                        val path = Path()
                        if (points.isNotEmpty()) {
                            path.moveTo(points[0].x, points[0].y)
                            for (i in 0 until points.size - 1) {
                                val p1 = points[i]
                                val p2 = points[i + 1]
                                val controlPoint1 = Offset(p1.x + (p2.x - p1.x) / 2f, p1.y)
                                val controlPoint2 = Offset(p1.x + (p2.x - p1.x) / 2f, p2.y)
                                path.cubicTo(
                                    controlPoint1.x, controlPoint1.y,
                                    controlPoint2.x, controlPoint2.y,
                                    p2.x, p2.y
                                )
                            }

                            // Draw Bezier fill
                            val fillPath = Path().apply {
                                addPath(path)
                                lineTo(width, height)
                                lineTo(0f, height)
                                close()
                            }

                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        EmeraldActive.copy(alpha = 0.25f),
                                        EmeraldActive.copy(alpha = 0.0f)
                                    )
                                )
                            )

                            // Draw curve stroke
                            drawPath(
                                path = path,
                                color = EmeraldActive,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Draw dots at junctions
                            points.forEach { pt ->
                                drawCircle(
                                    color = EmeraldDark,
                                    radius = 4.dp.toPx(),
                                    center = pt
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 2.dp.toPx(),
                                    center = pt
                                )
                            }
                        }
                    }
                }
            }
        }

        // Transactions Audit Ledger title
        Text(
            text = "Audit Ledger",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        // Transactions Ledger table
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .testTag("reports_ledger_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            items(mockTransactions) { tx ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(14.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.5f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = tx.invoiceNo.substringAfter("-"),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = tx.customer,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = tx.time, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Box(modifier = Modifier.size(4.dp).background(MaterialTheme.colorScheme.outline, RoundedCornerShape(2.dp)))
                                    Text(text = tx.mode, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "₹${"%.2f".format(tx.amount)}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            StatusBadge(
                                text = if (tx.status == StatusType.SUCCESS) "SETTLED" else "DUE",
                                statusType = tx.status
                            )
                        }
                    }
                }
            }
        }
    }
}
