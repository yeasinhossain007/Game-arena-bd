package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BankAccountEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.WalletEntity
import com.example.data.model.WalletTransactionEntity
import com.example.data.payment.PaymentResult
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.GameArenaViewModel
import com.example.ui.viewmodel.ScreenNav
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WalletScreen(
    viewModel: GameArenaViewModel,
    modifier: Modifier = Modifier
) {
    val wallet by viewModel.userWallet.collectAsState()
    val transactions by viewModel.userWalletTransactions.collectAsState()
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val bankAccounts by viewModel.userBankAccounts.collectAsState()
    val isSandboxMode by viewModel.isSandboxMode.collectAsState()
    val activePaymentResult by viewModel.activePaymentResult.collectAsState()
    val isActionInProgress by viewModel.isPaymentActionInProgress.collectAsState()

    val balance = wallet?.balance ?: 0.0
    val pendingBalance = wallet?.pending_balance ?: 0.0

    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showAddBankDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }

    val filterOptions = listOf("All", "Prize Payouts", "Deposits", "Withdrawals", "Entry Fees")

    val filteredTransactions = transactions.filter { tx ->
        when (selectedFilter) {
            "Prize Payouts" -> tx.type == "PRIZE_PAYOUT" || tx.type == "BONUS"
            "Deposits" -> tx.type == "DEPOSIT"
            "Withdrawals" -> tx.type == "WITHDRAWAL"
            "Entry Fees" -> tx.type == "TOURNAMENT_ENTRY"
            else -> true
        }
    }

    val clipboardManager: ClipboardManager = LocalClipboardManager.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
            .testTag("wallet_screen"),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // --- 1. Top Bar & Mode Pill ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "GameArena BD Wallet",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Verified Esports Escrow & Prize Ledger",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    // Admin / Gateway Management Button
                    OutlinedButton(
                        onClick = { viewModel.navigateTo(ScreenNav.AdminPayment) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonGreen),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("admin_payment_button")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gateways", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Environment Mode Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSandboxMode) Color(0xFF1B2E4B) else Color(0xFF1E2D1E))
                        .border(
                            1.dp,
                            if (isSandboxMode) Color(0xFF42A5F5) else Color(0xFF388E3C),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isSandboxMode) Icons.Default.Science else Icons.Default.Security,
                        contentDescription = null,
                        tint = if (isSandboxMode) Color(0xFF90CAF9) else NeonGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isSandboxMode) "Sandbox Mode (Testnet Simulation)" else "Production Live Gateway (Real BDT Payments)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isSandboxMode) Color(0xFF90CAF9) else NeonGreen
                    )
                }
            }
        }

        // --- 2. Balance Master Card ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("wallet_balance_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1A1A2E),
                                    Color(0xFF16213E),
                                    Color(0xFF0F3460)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                colors = listOf(NeonCyan.copy(alpha = 0.5f), CyberVolt.copy(alpha = 0.3f))
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(NeonCyan.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = NeonCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "AVAILABLE BALANCE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        letterSpacing = 1.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Bangladesh Taka (BDT)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }

                            // Security Badge
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NeonEmerald.copy(alpha = 0.15f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = NeonEmerald,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "256-Bit Escrow",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonEmerald,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large Balance Display
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "৳",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = CyberVolt
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.getDefault(), "%,.2f", balance),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        }

                        if (pendingBalance > 0) {
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Pending Payout: ৳${String.format(Locale.getDefault(), "%,.2f", pendingBalance)} held in escrow",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonAmber
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Action Buttons: Deposit & Withdraw
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { showDepositDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("deposit_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CyberVolt,
                                    contentColor = Color.Black
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Deposit",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Button(
                                onClick = { showWithdrawDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("withdraw_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ArenaSurfaceElevated,
                                    contentColor = TextPrimary
                                ),
                                border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = null,
                                        tint = NeonRose,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Withdraw",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 3. Supported Bangladesh Payment Providers ---
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Payment Gateways & MFS",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${paymentMethods.filter { it.is_enabled }.size} Available",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(paymentMethods) { method ->
                        val isConfiguredOrSandbox = method.is_configured || isSandboxMode
                        Card(
                            modifier = Modifier
                                .width(170.dp)
                                .clickable { showDepositDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isConfiguredOrSandbox) ArenaBorder else Color(0xFF4A2525)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (method.slug) {
                                                    "bkash" -> Color(0xFFE2136E).copy(alpha = 0.2f)
                                                    "nagad" -> Color(0xFFF7941D).copy(alpha = 0.2f)
                                                    "rocket" -> Color(0xFF8C3494).copy(alpha = 0.2f)
                                                    "cellfin" -> Color(0xFF00897B).copy(alpha = 0.2f)
                                                    "bank_transfer" -> Color(0xFF1565C0).copy(alpha = 0.2f)
                                                    else -> NeonCyan.copy(alpha = 0.2f)
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (method.slug) {
                                                "bank_transfer" -> Icons.Default.AccountBalance
                                                "card_gateway" -> Icons.Default.Payment
                                                else -> Icons.Default.PhoneAndroid
                                            },
                                            contentDescription = null,
                                            tint = when (method.slug) {
                                                "bkash" -> Color(0xFFE2136E)
                                                "nagad" -> Color(0xFFF7941D)
                                                "rocket" -> Color(0xFFBA68C8)
                                                "cellfin" -> Color(0xFF4DB6AC)
                                                "bank_transfer" -> Color(0xFF64B5F6)
                                                else -> NeonCyan
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    // Config status pill
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (isConfiguredOrSandbox) Color(0xFF1B5E20) else Color(0xFF5A1E1E)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isConfiguredOrSandbox) "READY" else "KEY NEEDED",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = if (isConfiguredOrSandbox) NeonGreen else Color(0xFFFF8A80)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = method.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Fee: ${method.fee_percent}% • ৳${method.min_amount.toInt()}+",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 4. Linked Bank Accounts Section ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Linked Bank Accounts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    TextButton(onClick = { showAddBankDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = NeonGreen)
                        Spacer(Modifier.width(4.dp))
                        Text("Add Account", color = NeonGreen, style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (bankAccounts.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().border(1.dp, ArenaBorder, RoundedCornerShape(12.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color.Gray)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("No bank accounts linked yet", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                Text("Link your City Bank, BRAC, or EBL account for direct NPSB payouts.", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bankAccounts.forEach { bank ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().border(1.dp, ArenaBorder, RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF1565C0).copy(alpha = 0.2f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(bank.bank_name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("${bank.account_holder_name} • A/C: ${bank.account_number.takeLast(4).padStart(bank.account_number.length, '*')}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            Text("Branch: ${bank.branch_name} • Routing: ${bank.routing_number}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deleteBankAccount(bank.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF5252), modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 5. Ledger Filter Chips ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Financial Transaction Ledger",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${filteredTransactions.size} Records",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterOptions) { option ->
                        val isSelected = selectedFilter == option
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedFilter = option },
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) CyberVolt else ArenaSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) CyberVolt else ArenaBorder
                            )
                        ) {
                            Text(
                                text = option,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.Black else TextSecondary
                            )
                        }
                    }
                }
            }
        }

        // --- 6. Transaction Items List ---
        if (filteredTransactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No transactions found",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "Join tournaments or deposit funds to view ledger activity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }
        } else {
            items(filteredTransactions, key = { it.id }) { tx ->
                val isPositive = tx.amount > 0
                val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("ledger_item_${tx.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Transaction Icon
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    when (tx.type) {
                                        "PRIZE_PAYOUT", "BONUS" -> NeonAmber.copy(alpha = 0.15f)
                                        "DEPOSIT" -> NeonEmerald.copy(alpha = 0.15f)
                                        "WITHDRAWAL" -> NeonRose.copy(alpha = 0.15f)
                                        "TOURNAMENT_ENTRY" -> CyberPrimary.copy(alpha = 0.15f)
                                        else -> NeonCyan.copy(alpha = 0.15f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (tx.type) {
                                    "PRIZE_PAYOUT", "BONUS" -> Icons.Default.EmojiEvents
                                    "DEPOSIT" -> Icons.Default.ArrowDownward
                                    "WITHDRAWAL" -> Icons.Default.ArrowUpward
                                    "TOURNAMENT_ENTRY" -> Icons.Default.SportsEsports
                                    else -> Icons.Default.AccountBalanceWallet
                                },
                                contentDescription = null,
                                tint = when (tx.type) {
                                    "PRIZE_PAYOUT", "BONUS" -> NeonAmber
                                    "DEPOSIT" -> NeonEmerald
                                    "WITHDRAWAL" -> NeonRose
                                    "TOURNAMENT_ENTRY" -> CyberPrimary
                                    else -> NeonCyan
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        // Description and Details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.description.ifBlank { tx.type },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Ref: ${tx.reference_id} • ${dateFormat.format(Date(tx.created_at))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "Bal: ৳${tx.balance_before.toInt()} ➔ ৳${tx.balance_after.toInt()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }

                        // Amount
                        Text(
                            text = "${if (isPositive) "+৳" else "-৳"}${Math.abs(tx.amount).toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isPositive) NeonEmerald else NeonRose
                        )
                    }
                }
            }
        }
    }

    // ==========================================
    // DEPOSIT DIALOG (REAL PAYMENT INITIATION)
    // ==========================================
    if (showDepositDialog) {
        DepositFlowDialog(
            paymentMethods = paymentMethods.filter { it.is_enabled },
            isSandboxMode = isSandboxMode,
            isActionInProgress = isActionInProgress,
            onDismiss = { showDepositDialog = false },
            onInitiateDeposit = { methodSlug, amount, phone ->
                viewModel.initiateDepositPayment(methodSlug, amount, phone)
                showDepositDialog = false
            }
        )
    }

    // ==========================================
    // ACTIVE PAYMENT ACTION / PROOF DIALOG
    // ==========================================
    if (activePaymentResult != null) {
        ActivePaymentActionDialog(
            result = activePaymentResult!!,
            isSandboxMode = isSandboxMode,
            isActionInProgress = isActionInProgress,
            onDismiss = { viewModel.clearActivePaymentResult() },
            onVerifyPayment = { internalTxId, providerTxId ->
                viewModel.verifyPayment(internalTxId, providerTxId)
            },
            onSubmitProof = { internalTxId, senderAccount, txRef, notes ->
                viewModel.submitPaymentProof(internalTxId, senderAccount, txRef, notes)
            }
        )
    }

    // ==========================================
    // WITHDRAWAL DIALOG (REAL ESCROW DISBURSEMENT)
    // ==========================================
    if (showWithdrawDialog) {
        WithdrawFlowDialog(
            availableBalance = balance,
            bankAccounts = bankAccounts,
            isActionInProgress = isActionInProgress,
            onDismiss = { showWithdrawDialog = false },
            onSubmitWithdrawal = { amount, method, destination, holderName ->
                viewModel.submitWithdrawal(amount, method, destination, holderName)
                showWithdrawDialog = false
            }
        )
    }

    // ==========================================
    // ADD BANK ACCOUNT DIALOG
    // ==========================================
    if (showAddBankDialog) {
        AddBankAccountDialog(
            onDismiss = { showAddBankDialog = false },
            onAddBank = { bankName, holderName, accNo, routingNo, branch ->
                viewModel.addBankAccount(bankName, holderName, accNo, routingNo, branch)
                showAddBankDialog = false
            }
        )
    }
}

// --- Sub-Dialogs ---

@Composable
fun DepositFlowDialog(
    paymentMethods: List<PaymentMethodEntity>,
    isSandboxMode: Boolean,
    isActionInProgress: Boolean,
    onDismiss: () -> Unit,
    onInitiateDeposit: (methodSlug: String, amount: Double, phone: String?) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(paymentMethods.firstOrNull()) }
    var amountText by remember { mutableStateOf("500") }
    var phoneText by remember { mutableStateOf("01885110787") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val presetAmounts = listOf("100", "250", "500", "1000", "2500")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = CyberVolt)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Deposit Funds",
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Method Selector
                Text("Select Payment Gateway", style = MaterialTheme.typography.labelMedium, color = TextSecondary)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(paymentMethods) { method ->
                        val isSelected = selectedMethod?.id == method.id
                        val isConfiguredOrSandbox = method.is_configured || isSandboxMode

                        Card(
                            modifier = Modifier
                                .width(120.dp)
                                .clickable { selectedMethod = method },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF1E2D1E) else Color(0xFF1F1F1F)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isSelected) NeonGreen else Color(0xFF333333)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    method.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) NeonGreen else Color.White
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    if (isConfiguredOrSandbox) "Ready" else "Unconfigured",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp,
                                    color = if (isConfiguredOrSandbox) Color(0xFF81C784) else Color(0xFFFF8A80)
                                )
                            }
                        }
                    }
                }

                val currentMethod = selectedMethod
                if (currentMethod != null && !currentMethod.is_configured && !isSandboxMode) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3B1515)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFFF8A80), modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Payment gateway not configured. Live merchant keys are required on server.",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFCDD2)
                            )
                        }
                    }
                }

                // Amount
                Text("Deposit Amount (BDT)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    prefix = { Text("৳ ", color = CyberVolt, fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberVolt,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_field")
                )

                // Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetAmounts.forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (amountText == preset) CyberVolt.copy(alpha = 0.2f) else ArenaSurfaceCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (amountText == preset) CyberVolt else ArenaBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { amountText = preset }
                        ) {
                            Text(
                                text = "৳$preset",
                                modifier = Modifier.padding(vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (amountText == preset) CyberVolt else TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                // Phone / Customer Account Number
                Text("Sender Mobile / Account Number", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                OutlinedTextField(
                    value = phoneText,
                    onValueChange = { phoneText = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    placeholder = { Text("01885110787") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberVolt,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("deposit_phone_field")
                )

                if (errorMessage != null) {
                    Text(errorMessage!!, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF5252))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    val method = selectedMethod
                    if (method == null) {
                        errorMessage = "Please select a payment method."
                        return@Button
                    }
                    if (amount < method.min_amount) {
                        errorMessage = "Minimum deposit for ${method.name} is ৳${method.min_amount.toInt()}."
                        return@Button
                    }
                    onInitiateDeposit(method.slug, amount, phoneText.trim())
                },
                enabled = !isActionInProgress,
                colors = ButtonDefaults.buttonColors(containerColor = CyberVolt, contentColor = Color.Black),
                modifier = Modifier.testTag("confirm_deposit_initiate")
            ) {
                if (isActionInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black)
                } else {
                    Text("Proceed to Checkout", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextPrimary)
            }
        },
        containerColor = Color(0xFF1A1A1A)
    )
}

@Composable
fun ActivePaymentActionDialog(
    result: PaymentResult,
    isSandboxMode: Boolean,
    isActionInProgress: Boolean,
    onDismiss: () -> Unit,
    onVerifyPayment: (internalTxId: String, providerTxId: String?) -> Unit,
    onSubmitProof: (internalTxId: String, senderAccount: String, txRef: String, notes: String?) -> Unit
) {
    val clipboardManager: ClipboardManager = LocalClipboardManager.current
    var inputTxRef by remember { mutableStateOf("") }
    var inputSenderAcc by remember { mutableStateOf("01885110787") }
    var inputNotes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (result) {
                        is PaymentResult.RequiresAction -> Icons.Default.Launch
                        is PaymentResult.NotConfigured -> Icons.Default.Warning
                        is PaymentResult.Success -> Icons.Default.CheckCircle
                        is PaymentResult.Failure -> Icons.Default.Warning
                    },
                    contentDescription = null,
                    tint = when (result) {
                        is PaymentResult.RequiresAction -> NeonCyan
                        is PaymentResult.NotConfigured -> Color(0xFFFF8A80)
                        is PaymentResult.Success -> NeonGreen
                        is PaymentResult.Failure -> Color(0xFFFF5252)
                    }
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    when (result) {
                        is PaymentResult.RequiresAction -> "Complete Payment"
                        is PaymentResult.NotConfigured -> "Gateway Unconfigured"
                        is PaymentResult.Success -> "Deposit Initiated"
                        is PaymentResult.Failure -> "Payment Failed"
                    },
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (result) {
                    is PaymentResult.RequiresAction -> {
                        // Instructions
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF141E28)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    "Payment Instructions",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NeonCyan
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    result.paymentInstructions ?: "Please complete payment via mobile banking or gateway.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE0E0E0)
                                )
                            }
                        }

                        // Internal Reference
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Transaction Reference", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    result.internalTransactionId,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberVolt
                                )
                            }
                            IconButton(onClick = {
                                clipboardManager.setText(AnnotatedString(result.internalTransactionId))
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = CyberVolt, modifier = Modifier.size(18.dp))
                            }
                        }

                        // Form for manual confirmation / proof
                        Text("Confirm Transaction Details", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
                        OutlinedTextField(
                            value = inputSenderAcc,
                            onValueChange = { inputSenderAcc = it },
                            label = { Text("Sender Mobile / A/C") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = inputTxRef,
                            onValueChange = { inputTxRef = it },
                            label = { Text("TrxID / Bank Deposit Ref") },
                            placeholder = { Text("e.g. 9J12K8LA or Deposit Slip #") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("trx_ref_input")
                        )
                    }

                    is PaymentResult.NotConfigured -> {
                        Text(
                            result.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFFCDD2)
                        )
                        Text(
                            "To test payment flows safely, turn on 'Sandbox Mode' in the top bar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                    }

                    is PaymentResult.Success -> {
                        Text(
                            "Payment of ৳${result.amount.toInt()} has been verified and added to your wallet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonGreen
                        )
                    }

                    is PaymentResult.Failure -> {
                        Text(
                            result.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFF8A80)
                        )
                    }
                }
            }
        },
        confirmButton = {
            when (result) {
                is PaymentResult.RequiresAction -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (inputTxRef.isNotBlank()) {
                                    onSubmitProof(
                                        result.internalTransactionId,
                                        inputSenderAcc,
                                        inputTxRef,
                                        inputNotes
                                    )
                                } else {
                                    onVerifyPayment(result.internalTransactionId, null)
                                }
                            },
                            enabled = !isActionInProgress,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black),
                            modifier = Modifier.testTag("submit_verify_payment_button")
                        ) {
                            Text("Confirm & Verify", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                else -> {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = ArenaSurfaceElevated)
                    ) {
                        Text("Close", color = TextPrimary)
                    }
                }
            }
        },
        dismissButton = {
            if (result is PaymentResult.RequiresAction) {
                OutlinedButton(onClick = onDismiss) {
                    Text("Cancel", color = TextPrimary)
                }
            }
        },
        containerColor = Color(0xFF1E1E1E)
    )
}

@Composable
fun WithdrawFlowDialog(
    availableBalance: Double,
    bankAccounts: List<BankAccountEntity>,
    isActionInProgress: Boolean,
    onDismiss: () -> Unit,
    onSubmitWithdrawal: (amount: Double, method: String, destination: String, holderName: String?) -> Unit
) {
    val methods = listOf("bKash", "Nagad", "Rocket", "Upay", "CellFin", "Bank Transfer")
    var selectedMethod by remember { mutableStateOf(methods.first()) }
    var amountText by remember { mutableStateOf("500") }
    var destinationAccount by remember { mutableStateOf("01885110787") }
    var accountHolderName by remember { mutableStateOf("Md Yeasin Arafat Hossain") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = NeonRose)
                Spacer(Modifier.width(8.dp))
                Text("Withdraw Funds", fontWeight = FontWeight.Bold, color = TextPrimary)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Available for Payout: ৳${String.format(Locale.getDefault(), "%,.2f", availableBalance)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = CyberVolt
                )

                // Method Selector
                Text("Payout Method", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(methods) { method ->
                        val isSelected = selectedMethod == method
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) NeonRose.copy(alpha = 0.2f) else ArenaSurfaceCard,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) NeonRose else ArenaBorder),
                            modifier = Modifier
                                .clickable { selectedMethod = method }
                        ) {
                            Text(
                                method,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) NeonRose else TextSecondary
                            )
                        }
                    }
                }

                // If Bank Transfer, allow selecting from saved accounts
                if (selectedMethod == "Bank Transfer" && bankAccounts.isNotEmpty()) {
                    Text("Select Linked Bank Account", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    bankAccounts.forEach { bank ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    destinationAccount = "${bank.bank_name} - ${bank.account_number}"
                                    accountHolderName = bank.account_holder_name
                                },
                            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFF64B5F6), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(bank.bank_name, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text("A/C: ${bank.account_number} (${bank.account_holder_name})", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }

                // Amount
                Text("Withdrawal Amount (Min ৳100)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        errorMessage = null
                    },
                    prefix = { Text("৳ ", color = NeonRose, fontWeight = FontWeight.Bold) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRose,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_field")
                )

                // Destination Account
                Text("Destination Number / A/C", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                OutlinedTextField(
                    value = destinationAccount,
                    onValueChange = { destinationAccount = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonRose,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_destination_field")
                )

                if (errorMessage != null) {
                    Text(errorMessage!!, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF5252))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (amount < 100) {
                        errorMessage = "Minimum withdrawal is ৳100."
                        return@Button
                    }
                    if (amount > availableBalance) {
                        errorMessage = "Insufficient available balance (৳${availableBalance.toInt()})."
                        return@Button
                    }
                    if (destinationAccount.isBlank()) {
                        errorMessage = "Please enter destination account number."
                        return@Button
                    }
                    onSubmitWithdrawal(amount, selectedMethod, destinationAccount.trim(), accountHolderName.trim())
                },
                enabled = !isActionInProgress,
                colors = ButtonDefaults.buttonColors(containerColor = NeonRose, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_withdraw_button")
            ) {
                if (isActionInProgress) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White)
                } else {
                    Text("Request Payout", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextPrimary)
            }
        },
        containerColor = Color(0xFF1E1E1E)
    )
}

@Composable
fun AddBankAccountDialog(
    onDismiss: () -> Unit,
    onAddBank: (bankName: String, holderName: String, accNo: String, routingNo: String, branch: String) -> Unit
) {
    var bankName by remember { mutableStateOf("The City Bank Limited") }
    var holderName by remember { mutableStateOf("Md Yeasin Arafat Hossain") }
    var accNo by remember { mutableStateOf("") }
    var routingNo by remember { mutableStateOf("225261895") }
    var branch by remember { mutableStateOf("Gulshan, Dhaka") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Link Bank Account", fontWeight = FontWeight.Bold, color = TextPrimary) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = bankName,
                    onValueChange = { bankName = it },
                    label = { Text("Bank Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it },
                    label = { Text("Account Holder Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = accNo,
                    onValueChange = { accNo = it },
                    label = { Text("Account Number") },
                    placeholder = { Text("1502938475001") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("bank_account_number_input")
                )
                OutlinedTextField(
                    value = routingNo,
                    onValueChange = { routingNo = it },
                    label = { Text("9-Digit Routing Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = branch,
                    onValueChange = { branch = it },
                    label = { Text("Branch Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (accNo.isNotBlank() && bankName.isNotBlank() && holderName.isNotBlank()) {
                        onAddBank(bankName, holderName, accNo, routingNo, branch)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen, contentColor = Color.Black)
            ) {
                Text("Link Account", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel", color = TextPrimary)
            }
        },
        containerColor = Color(0xFF1E1E1E)
    )
}
