package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiSupportSettingsEntity
import com.example.data.model.ContactSettingsEntity
import com.example.data.model.FaqEntity
import com.example.data.model.SupportTicketEntity
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceDark
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun AdminHelpCenterScreen(
    tickets: List<SupportTicketEntity>,
    faqs: List<FaqEntity>,
    contactSettings: ContactSettingsEntity?,
    aiSettings: AiSupportSettingsEntity?,
    onBack: () -> Unit,
    onUpdateTicketStatus: (ticketId: String, newStatus: String, adminReply: String) -> Unit,
    onDeleteTicket: (ticketId: String) -> Unit,
    onAddOrUpdateFaq: (FaqEntity) -> Unit,
    onDeleteFaq: (faqId: String) -> Unit,
    onUpdateContactSettings: (ContactSettingsEntity) -> Unit,
    onUpdateAiSettings: (AiSupportSettingsEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tickets (${tickets.size})", "FAQs (${faqs.size})", "Contact Channels", "AI Settings")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
            .testTag("admin_help_center_screen")
    ) {
        // Top Header
        Surface(color = ArenaSurfaceDark, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Admin Help Center Management",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Manage Tickets, FAQs, Contact & AI Support",
                        color = CyberVolt,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = ArenaSurfaceDark,
            contentColor = CyberPrimary,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = CyberVolt
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTabIndex == index) CyberVolt else TextSecondary
                        )
                    }
                )
            }
        }

        // Content
        when (selectedTabIndex) {
            0 -> AdminTicketsTab(
                tickets = tickets,
                onUpdateTicket = onUpdateTicketStatus,
                onDeleteTicket = onDeleteTicket
            )
            1 -> AdminFaqsTab(
                faqs = faqs,
                onAddOrUpdateFaq = onAddOrUpdateFaq,
                onDeleteFaq = onDeleteFaq
            )
            2 -> AdminContactTab(
                contactSettings = contactSettings ?: ContactSettingsEntity(),
                onSave = onUpdateContactSettings
            )
            3 -> AdminAiSettingsTab(
                aiSettings = aiSettings ?: AiSupportSettingsEntity(),
                onSave = onUpdateAiSettings
            )
        }
    }
}

@Composable
fun AdminTicketsTab(
    tickets: List<SupportTicketEntity>,
    onUpdateTicket: (ticketId: String, newStatus: String, adminReply: String) -> Unit,
    onDeleteTicket: (ticketId: String) -> Unit
) {
    var ticketToRespond by remember { mutableStateOf<SupportTicketEntity?>(null) }

    if (tickets.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No support tickets submitted yet.", color = TextMuted, fontSize = 13.sp)
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tickets, key = { it.id }) { ticket ->
                AdminTicketCard(
                    ticket = ticket,
                    onRespondClick = { ticketToRespond = ticket },
                    onDeleteClick = { onDeleteTicket(ticket.id) }
                )
            }
        }
    }

    ticketToRespond?.let { ticket ->
        AdminReplyTicketDialog(
            ticket = ticket,
            onDismiss = { ticketToRespond = null },
            onSubmit = { newStatus, reply ->
                ticketToRespond = null
                onUpdateTicket(ticket.id, newStatus, reply)
            }
        )
    }
}

@Composable
fun AdminTicketCard(
    ticket: SupportTicketEntity,
    onRespondClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    val formattedDate = remember(ticket.created_at) { dateFormat.format(Date(ticket.created_at)) }

    val statusColor = when (ticket.status.lowercase()) {
        "open" -> NeonCyan
        "in progress" -> CyberVolt
        "resolved" -> CyberPrimary
        else -> TextMuted
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(14.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = statusColor.copy(alpha = 0.2f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, statusColor)
                    ) {
                        Text(
                            text = ticket.status.uppercase(),
                            color = statusColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(ticket.category, color = TextMuted, fontSize = 10.sp)
                }

                Text(formattedDate, color = TextMuted, fontSize = 10.sp)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = ticket.subject,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "From: ${ticket.user_name} (${ticket.user_email})",
                color = NeonCyan,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ArenaSurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = ticket.message,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }

            if (!ticket.admin_reply.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Admin Reply: ${ticket.admin_reply}",
                    color = CyberVolt,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = NeonRose,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Button(
                    onClick = onRespondClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reply / Update", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReplyTicketDialog(
    ticket: SupportTicketEntity,
    onDismiss: () -> Unit,
    onSubmit: (newStatus: String, adminReply: String) -> Unit
) {
    var status by remember { mutableStateOf(ticket.status) }
    var reply by remember { mutableStateOf(ticket.admin_reply ?: "") }
    var statusExpanded by remember { mutableStateOf(false) }

    val statusList = listOf("Open", "In Progress", "Resolved", "Closed")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Respond to Ticket",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ticket: ${ticket.subject}",
                    color = NeonCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                ExposedDropdownMenuBox(
                    expanded = statusExpanded,
                    onExpandedChange = { statusExpanded = it }
                ) {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status", color = TextMuted) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false },
                        modifier = Modifier.background(ArenaSurfaceCard)
                    ) {
                        statusList.forEach { s ->
                            DropdownMenuItem(
                                text = { Text(s, color = TextPrimary) },
                                onClick = {
                                    status = s
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reply,
                    onValueChange = { reply = it },
                    label = { Text("Admin Official Response", color = TextMuted) },
                    placeholder = { Text("Enter resolution details...", color = TextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(status, reply) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary)
            ) {
                Text("Save Response")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        },
        containerColor = ArenaSurfaceDark
    )
}

@Composable
fun AdminFaqsTab(
    faqs: List<FaqEntity>,
    onAddOrUpdateFaq: (FaqEntity) -> Unit,
    onDeleteFaq: (faqId: String) -> Unit
) {
    var faqToEdit by remember { mutableStateOf<FaqEntity?>(null) }
    var isAddingNew by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Knowledge Base FAQs (${faqs.size})",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Button(
                onClick = { isAddingNew = true },
                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add FAQ", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(faqs, key = { it.id }) { faq ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CyberPrimary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = faq.category,
                                    color = NeonCyan,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }

                            Row {
                                IconButton(onClick = { faqToEdit = faq }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = CyberVolt, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = { onDeleteFaq(faq.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = NeonRose, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Text(
                            text = faq.question,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = faq.answer,
                            color = TextSecondary,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
        }
    }

    if (isAddingNew || faqToEdit != null) {
        val initial = faqToEdit ?: FaqEntity(
            id = "faq_${UUID.randomUUID().toString().take(8)}",
            category = "Tournament",
            question = "",
            answer = "",
            order_num = faqs.size + 1,
            is_active = true
        )

        AdminEditFaqDialog(
            faq = initial,
            onDismiss = {
                isAddingNew = false
                faqToEdit = null
            },
            onSave = { savedFaq ->
                isAddingNew = false
                faqToEdit = null
                onAddOrUpdateFaq(savedFaq)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEditFaqDialog(
    faq: FaqEntity,
    onDismiss: () -> Unit,
    onSave: (FaqEntity) -> Unit
) {
    var category by remember { mutableStateOf(faq.category) }
    var question by remember { mutableStateOf(faq.question) }
    var answer by remember { mutableStateOf(faq.answer) }
    var isActive by remember { mutableStateOf(faq.is_active) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val categories = listOf("Tournament", "Payment", "Account", "Ranking", "Technical", "Games")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit FAQ", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        )
                    )

                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        modifier = Modifier.background(ArenaSurfaceCard)
                    ) {
                        categories.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c, color = TextPrimary) },
                                onClick = {
                                    category = c
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text("Question") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                OutlinedTextField(
                    value = answer,
                    onValueChange = { answer = it },
                    label = { Text("Answer") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Active in Help Center", color = TextPrimary, fontSize = 12.sp)
                    Switch(
                        checked = isActive,
                        onCheckedChange = { isActive = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberVolt)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (question.isNotBlank() && answer.isNotBlank()) {
                        onSave(faq.copy(category = category, question = question, answer = answer, is_active = isActive))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary)
            ) {
                Text("Save FAQ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        },
        containerColor = ArenaSurfaceDark
    )
}

@Composable
fun AdminContactTab(
    contactSettings: ContactSettingsEntity,
    onSave: (ContactSettingsEntity) -> Unit
) {
    var email by remember { mutableStateOf(contactSettings.support_email) }
    var facebook by remember { mutableStateOf(contactSettings.facebook_url) }
    var youtube by remember { mutableStateOf(contactSettings.youtube_url) }
    var discord by remember { mutableStateOf(contactSettings.discord_url) }
    var whatsapp by remember { mutableStateOf(contactSettings.whatsapp_url) }
    var messenger by remember { mutableStateOf(contactSettings.messenger_url) }
    var phone by remember { mutableStateOf(contactSettings.support_phone) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Contact Channels Configuration",
                color = CyberVolt,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "These official contact channels are displayed to players in the Help Center.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        item {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Support Email") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Helpline Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            OutlinedTextField(
                value = whatsapp,
                onValueChange = { whatsapp = it },
                label = { Text("WhatsApp Link (e.g. https://wa.me/...)") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            OutlinedTextField(
                value = facebook,
                onValueChange = { facebook = it },
                label = { Text("Facebook URL") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            OutlinedTextField(
                value = discord,
                onValueChange = { discord = it },
                label = { Text("Discord URL") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            OutlinedTextField(
                value = youtube,
                onValueChange = { youtube = it },
                label = { Text("YouTube URL") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            Button(
                onClick = {
                    onSave(
                        contactSettings.copy(
                            support_email = email.trim(),
                            facebook_url = facebook.trim(),
                            youtube_url = youtube.trim(),
                            discord_url = discord.trim(),
                            whatsapp_url = whatsapp.trim(),
                            messenger_url = messenger.trim(),
                            support_phone = phone.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Contact Settings", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AdminAiSettingsTab(
    aiSettings: AiSupportSettingsEntity,
    onSave: (AiSupportSettingsEntity) -> Unit
) {
    var isEnabled by remember { mutableStateOf(aiSettings.is_ai_enabled) }
    var welcomeMsg by remember { mutableStateOf(aiSettings.welcome_message) }
    var systemInstruction by remember { mutableStateOf(aiSettings.system_instruction) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "AI Support Bot Configuration",
                color = CyberVolt,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Configure the 24/7 AI Support bot behavior, initial greeting, and guardrails.",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable AI Support Bot",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEnabled) "Active: Floating button and chat bot are enabled" else "Disabled: Bot shows maintenance notice",
                            color = if (isEnabled) NeonCyan else TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { isEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = CyberVolt)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = welcomeMsg,
                onValueChange = { welcomeMsg = it },
                label = { Text("Initial AI Welcome Greeting") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            OutlinedTextField(
                value = systemInstruction,
                onValueChange = { systemInstruction = it },
                label = { Text("Custom System Prompt / Additional Rules") },
                placeholder = { Text("e.g. Always announce upcoming Free Fire Eid Tournament 2026", color = TextMuted) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = CyberPrimary,
                    unfocusedBorderColor = ArenaBorder
                )
            )
        }

        item {
            Button(
                onClick = {
                    onSave(
                        aiSettings.copy(
                            is_ai_enabled = isEnabled,
                            welcome_message = welcomeMsg.trim(),
                            system_instruction = systemInstruction.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberPrimary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save AI Settings", fontWeight = FontWeight.Bold)
            }
        }
    }
}
