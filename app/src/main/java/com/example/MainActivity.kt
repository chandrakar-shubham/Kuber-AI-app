package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.components.StatusBadge
import com.example.ui.components.StatusType
import com.example.ui.screens.*
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.MyApplicationTheme

enum class KuberTab(val label: String, val activeIcon: ImageVector, val inactiveIcon: ImageVector) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    BILLING("Billing", Icons.Filled.Description, Icons.Outlined.Description),
    INVENTORY("Inventory", Icons.Filled.Inventory, Icons.Outlined.Inventory2),
    REPORTS("Business", Icons.Filled.DonutLarge, Icons.Outlined.DonutLarge),
    AI("KUBER AI", Icons.Filled.SmartToy, Icons.Outlined.SmartToy)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true) {
                KuberAppFrame()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KuberAppFrame() {
    var activeTab by remember { mutableStateOf(KuberTab.HOME) }
    var showAiOverlay by remember { mutableStateOf(false) }
    var showFeatureAlert by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("kuber_app_scaffold"),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .testTag("kuber_bottom_navigation")
                    .windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                KuberTab.values().forEach { tab ->
                    val isSelected = activeTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { activeTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.activeIcon else tab.inactiveIcon,
                                contentDescription = tab.label,
                                tint = if (isSelected) EmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 11.sp,
                                color = if (isSelected) EmeraldDark else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = EmeraldContainer
                        ),
                        modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                    )
                }
            }
        },
        floatingActionButton = {
            // Only show "Create Bill" FAB when not currently on the Billing tab
            AnimatedVisibility(
                visible = activeTab != KuberTab.BILLING,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                FloatingActionButton(
                    onClick = { activeTab = KuberTab.BILLING },
                    containerColor = EmeraldActive,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .testTag("create_bill_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Create New Bill",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Dynamic Screen Dispatcher
            when (activeTab) {
                KuberTab.HOME -> {
                    DashboardScreen(
                        onNavigateToBilling = { activeTab = KuberTab.BILLING },
                        onNavigateToInventory = { activeTab = KuberTab.INVENTORY },
                        onNavigateToReports = { activeTab = KuberTab.REPORTS },
                        onNavigateToAI = { activeTab = KuberTab.AI }
                    )
                }
                KuberTab.BILLING -> {
                    BillingScreen()
                }
                KuberTab.INVENTORY -> {
                    InventoryScreen()
                }
                KuberTab.REPORTS -> {
                    ReportsScreen()
                }
                KuberTab.AI -> {
                    AiScreen()
                }
            }

            // Future-ready floating AI action button overlay, visible on Home/Reports for fast query
            if (activeTab != KuberTab.AI) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 16.dp, bottom = 16.dp)
                ) {
                    ExtendedFloatingActionButton(
                        onClick = { showAiOverlay = true },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Ask Kuber AI",
                                tint = EmeraldActive,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        text = {
                            Text(
                                text = "Kuber AI",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = EmeraldDark
                            )
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = EmeraldActive,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .border(1.dp, EmeraldActive.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .testTag("persistent_ai_overlay_fab")
                    )
                }
            }
        }
    }

    // Persistent AI Future-Ready Dialog overlay (shows contextual analytics helper UI)
    if (showAiOverlay) {
        Dialog(onDismissRequest = { showAiOverlay = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmeraldActive.copy(alpha = 0.3f)),
                modifier = Modifier
                    .width(360.dp)
                    .padding(16.dp)
                    .testTag("ai_overlay_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = EmeraldActive,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kuber AI Copilot",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                        StatusBadge(text = "LIVE ANALYST", statusType = StatusType.SUCCESS)
                    }

                    Text(
                        text = "I am ready to help you draft credit reminders, review stock velocities, or analyze GST metrics.\n\nTo begin a deep consulting session, let's head over to the dedicated AI workspace.",
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAiOverlay = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Dismiss")
                        }

                        Button(
                            onClick = {
                                showAiOverlay = false
                                activeTab = KuberTab.AI
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldActive),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Open Chat Workspace", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
