package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.KuberCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.StatusType
import com.example.ui.theme.BlueActive
import com.example.ui.theme.EmeraldActive
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.OrangeActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class Message(
    val id: String,
    val sender: Sender,
    val text: String,
    val timestamp: String,
    val suggestions: List<String> = emptyList()
)

enum class Sender {
    USER, AI
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScreen(
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var messages by remember {
        mutableStateOf(
            listOf(
                Message(
                    "1",
                    Sender.AI,
                    "Namaste Shubham! I am Kuber, your AI Business Partner. I have reviewed your retail logs, stock levels, and ledger registries.\n\nYour sales are up 12.4% today, heavily boosted by UPI payments (58% of today's total). However, you have 4 items running low on stock.\n\nWhat can I help you analyze or automate today?",
                    "05:50 PM"
                )
            )
        )
    }

    var textInput by remember { mutableStateOf("") }
    var isAiTyping by remember { mutableStateOf(false) }

    // Quick suggestion prompts
    val suggestionPrompts = listOf(
        "Margin Alert",
        "Low Stock list",
        "Credit Outstanding",
        "Draft Credit Reminder"
    )

    // Dynamic AI response logic
    fun triggerAiResponse(userMessage: String) {
        isAiTyping = true
        coroutineScope.launch {
            delay(1000) // Realistic simulated processing lag

            val responseText = when {
                userMessage.contains("margin", ignoreCase = true) || userMessage.contains("profit", ignoreCase = true) -> {
                    "Your average profit margin across the catalog stands at **13.8%**.\n\n**Top Performers:**\n• Surf Excel (21% margin)\n• Fortune Sunflower Oil (16% margin)\n• Tata Salt (28% margin)\n\n*Kuber Tip:* 'Aashirvaad Atta' has a lower margin of 11% but accounts for 22% of weekly sales volume. Avoid discounting this item."
                }
                userMessage.contains("stock", ignoreCase = true) || userMessage.contains("low", ignoreCase = true) || userMessage.contains("inventory", ignoreCase = true) -> {
                    "Here is your urgent **Low Stock & Out of Stock** breakdown:\n\n1. **Tata Salt Lite 1kg**: **0 units** remaining (OUT OF STOCK)\n2. **Taj Mahal Tea 250g**: **2 units** remaining (Threshold: 8)\n3. **Surf Excel Easy Wash 1kg**: **3 units** remaining (Threshold: 5)\n\n*Recommended action:* Tap 'Inventory' at the bottom nav, then tap 'Tata Salt Lite' to instantly increment stock once supplier delivers."
                }
                userMessage.contains("credit", ignoreCase = true) || userMessage.contains("udhaar", ignoreCase = true) || userMessage.contains("outstanding", ignoreCase = true) -> {
                    "You have **₹6,400 in total outstanding credit (Udhaar)** across 3 customers.\n\n**Debtor Ledger:**\n• Ramesh Verma: ₹2,000 (Crossed limit of ₹1,500)\n• Vijay Kumar: ₹1,150 (Due for 14 days)\n• Aman Sharma: ₹3,250 (Due for 5 days)\n\nWould you like me to draft a friendly automated reminder?"
                }
                userMessage.contains("draft", ignoreCase = true) || userMessage.contains("reminder", ignoreCase = true) || userMessage.contains("whatsapp", ignoreCase = true) -> {
                    "Here is a drafted credit reminder for **Ramesh Verma**:\n\n*\"Dear Ramesh ji, a friendly reminder from Kuber Kirana. Your outstanding ledger balance is ₹2,000. Kindly settle via UPI (https://pay.kuber/kirana). Thank you!\"*\n\nWould you like me to dispatch this draft directly to his mobile number?"
                }
                else -> {
                    "I understand! As your AI Business Partner, I am currently monitoring checkout registries, cash books, and low stock warnings.\n\nYou can query me about 'Margins', 'Low Stock', 'Credit Outstanding', or 'WhatsApp reminders' for your customers."
                }
            }

            messages = messages + Message(
                id = (messages.size + 1).toString(),
                sender = Sender.AI,
                text = responseText,
                timestamp = "Just Now"
            )
            isAiTyping = false

            // Scroll to end of list
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun sendMessage(msg: String) {
        if (msg.isBlank()) return
        messages = messages + Message(
            id = (messages.size + 1).toString(),
            sender = Sender.USER,
            text = msg,
            timestamp = "Just Now"
        )
        textInput = ""

        // Scroll to end
        coroutineScope.launch {
            delay(100)
            listState.animateScrollToItem(messages.size - 1)
        }

        triggerAiResponse(msg)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Chat Header with status indicators
        Surface(
            modifier = Modifier.fillMaxWidth(),
            tonalElevation = 4.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Kuber",
                            tint = EmeraldActive,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Kuber AI Business Advisor",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldActive)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Ready to assist",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                StatusBadge(text = "PRO VERSION", statusType = StatusType.SUCCESS)
            }
        }

        // Chat Bubble Logs area
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("ai_chat_bubble_list"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
        ) {
            items(messages) { message ->
                val isAi = message.sender == Sender.AI
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
                ) {
                    if (isAi) {
                        // AI Profile Bubble
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp, top = 4.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = EmeraldActive,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Text Bubble
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isAi) {
                                MaterialTheme.colorScheme.surface
                            } else {
                                BlueActive
                            }
                        ),
                        border = if (isAi) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isAi) 4.dp else 16.dp,
                            bottomEnd = if (isAi) 16.dp else 4.dp
                        ),
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .testTag(if (isAi) "ai_message_bubble" else "user_message_bubble")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = message.text,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = if (isAi) MaterialTheme.colorScheme.onSurface else Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = message.timestamp,
                                fontSize = 10.sp,
                                modifier = Modifier.align(Alignment.End),
                                color = if (isAi) MaterialTheme.colorScheme.onSurfaceVariant else Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Simulated Typing Indicator
            if (isAiTyping) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(EmeraldContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = EmeraldActive, modifier = Modifier.size(16.dp))
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Kuber is analyzing database...",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }

        // Suggestion Chips Row (Quick queries)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tap to ask Kuber:",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suggestionPrompts.forEach { prompt ->
                    SuggestionChip(
                        onClick = { sendMessage(prompt) },
                        label = { Text(prompt, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = EmeraldDark
                        ),
                        border = SuggestionChipDefaults.suggestionChipBorder(
                            enabled = true,
                            borderColor = EmeraldActive.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("ai_suggestion_chip_${prompt.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        // Message input dock
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Ask Kuber about business analytics...", fontSize = 14.sp) },
                    modifier = Modifier.weight(1f).testTag("ai_text_input_field"),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    trailingIcon = {
                        if (textInput.isNotEmpty()) {
                            IconButton(onClick = { textInput = "" }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    }
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(EmeraldActive)
                        .clickable(enabled = textInput.isNotBlank()) { sendMessage(textInput) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
