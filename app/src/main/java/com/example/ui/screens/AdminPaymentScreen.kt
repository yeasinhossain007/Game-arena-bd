package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PaymentGatewayLogEntity
import com.example.data.model.PaymentMethodEntity
import com.example.data.model.PaymentProofEntity
import com.example.data.model.WalletTransactionEntity
import com.example.data.model.WithdrawalRequestEntity
import com.example.ui.theme.NeonGreen
import com.example.ui.viewmodel.GameArenaViewModel
import com.example.ui.viewmodel.ScreenNav
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPaymentScreen(
    viewModel: GameArenaViewModel,
    modifier: Modifier = Modifier
) {
    val isSandboxMode by viewModel.isSandboxMode.collectAsState()
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val pendingProofs by viewModel.pendingProofs.collectAsState()
    val pendingWithdrawals by viewModel.pendingWithdrawals.collectAsState()
    val allTransactions by viewModel.allWalletTransactions.collectAsState()
    val gatewayLogs by viewModel.gatewayLogs.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Gateways & APIs", "Proofs (${pendingProofs.size})", "Payouts (${pendingWithdrawals.size})", "Ledger", "Logs")

    var rejectDialogProof by remember { mutableStateOf<PaymentProofEntity?>(null) }
    var rejectProofReason by remember { mutableStateOf("") }

    var rejectDialogWithdrawal by remember { mutableStateOf<WithdrawalRequestEntity?>(null) }
    var rejectWithdrawalReason by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Payment Control Center",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            "GameArena BD Escrow & Gateway Management",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF9E9E9E)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.navigateTo(ScreenNav.Wallet) },
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    // Sandbox toggle switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSandboxMode) Color(0xFF1E3A5F) else Color(0xFF242424))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = if (isSandboxMode) Color(0xFF64B5F6) else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (isSandboxMode) "Sandbox" else "Live",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSandboxMode) Color(0xFF64B5F6) else Color.LightGray
                        )
                        Spacer(Modifier.width(6.dp))
                        Switch(
                            checked = isSandboxMode,
                            onCheckedChange = { viewModel.setSandboxMode(it) },
                            modifier = Modifier.size(32.dp).testTag("sandbox_mode_toggle"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF64B5F6),
                                checkedTrackColor = Color(0xFF0D47A1),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color(0xFF333333)
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF121212)
                )
            )
        },
        containerColor = Color(0xFF0F0F0F),
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Row
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = Color(0xFF181818),
                contentColor = NeonGreen
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedTabIndex == index) NeonGreen else Color.Gray
                            )
                        }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> GatewaysConfigTab(
                    paymentMethods = paymentMethods,
                    viewModel = viewModel,
                    isSandboxMode = isSandboxMode
                )
                1 -> PendingProofsTab(
                    proofs = pendingProofs,
                    onApprove = { viewModel.adminApproveProof(it.id) },
                    onReject = { rejectDialogProof = it }
                )
                2 -> PendingWithdrawalsTab(
                    withdrawals = pendingWithdrawals,
                    onApprove = { viewModel.adminApproveWithdrawal(it.id) },
                    onReject = { rejectDialogWithdrawal = it }
                )
                3 -> MasterLedgerTab(transactions = allTransactions)
                4 -> GatewayLogsTab(logs = gatewayLogs)
            }
        }
    }

    // Rejection Dialog for Proofs
    if (rejectDialogProof != null) {
        val proof = rejectDialogProof!!
        AlertDialog(
            onDismissRequest = { rejectDialogProof = null },
            title = { Text("Reject Deposit Proof", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Sender: ${proof.sender_account}\nRef: ${proof.transaction_reference}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = rejectProofReason,
                        onValueChange = { rejectProofReason = it },
                        label = { Text("Rejection Reason") },
                        placeholder = { Text("e.g. Transaction ID not found in bank statement") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF5252),
                            focusedLabelColor = Color(0xFFFF5252),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adminRejectProof(proof.id, rejectProofReason.ifBlank { "Invalid transaction reference" })
                        rejectDialogProof = null
                        rejectProofReason = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) {
                    Text("Confirm Rejection", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { rejectDialogProof = null }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = Color(0xFF1E1E1E)
        )
    }

    // Rejection Dialog for Withdrawals
    if (rejectDialogWithdrawal != null) {
        val wdr = rejectDialogWithdrawal!!
        AlertDialog(
            onDismissRequest = { rejectDialogWithdrawal = null },
            title = { Text("Reject Withdrawal Request", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(
                        "Amount: ৳${wdr.amount.toInt()} to ${wdr.payout_method} (${wdr.destination_account})\nFunds will be refunded back to player wallet balance.",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = rejectWithdrawalReason,
                        onValueChange = { rejectWithdrawalReason = it },
                        label = { Text("Reason for Rejection") },
                        placeholder = { Text("e.g. Account name mismatch, KYC required") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFFF5252),
                            focusedLabelColor = Color(0xFFFF5252),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adminRejectWithdrawal(wdr.id, rejectWithdrawalReason.ifBlank { "Rejected by compliance" })
                        rejectDialogWithdrawal = null
                        rejectWithdrawalReason = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                ) {
                    Text("Reject & Refund", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { rejectDialogWithdrawal = null }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = Color(0xFF1E1E1E)
        )
    }
}

@Composable
fun GatewaysConfigTab(
    paymentMethods: List<PaymentMethodEntity>,
    viewModel: GameArenaViewModel,
    isSandboxMode: Boolean
) {
    val configInfos = remember { viewModel.getProviderConfigs() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E261E)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF2E4C2E), RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Production Security Policy",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            "API secrets & merchant keys are securely stored server-side. Providers without live credentials automatically reject payment creation in Live Mode.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFA5D6A7)
                        )
                    }
                }
            }
        }

        items(paymentMethods) { method ->
            val config = configInfos.find { it.providerType.name.equals(method.provider_type, ignoreCase = true) }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181818)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    method.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (method.is_configured) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        if (method.is_configured) "CONFIGURED" else "KEYS REQUIRED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                "Slug: ${method.slug} • Type: ${method.provider_type}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        // Enable / Disable switch
                        Switch(
                            checked = method.is_enabled,
                            onCheckedChange = { viewModel.adminTogglePaymentMethod(method.id, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NeonGreen,
                                checkedTrackColor = Color(0xFF1B5E20)
                            )
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Details
                    Text(
                        "Limits: ৳${method.min_amount.toInt()} - ৳${method.max_amount.toInt()} | Fee: ${method.fee_percent}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray
                    )
                    if (config != null) {
                        Text(
                            "Merchant ID: ${config.merchantIdMasked}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF81D4FA)
                        )
                        Text(
                            "Webhook: ${config.webhookEndpoint}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = Color.Gray
                        )
                        if (config.requiredCredentials.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Required Env Keys: ${config.requiredCredentials.joinToString(", ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFCC80)
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.adminToggleMethodConfig(method.id, !method.is_configured) },
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (method.is_configured) Color(0xFFFF8A80) else NeonGreen
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (method.is_configured) "Revoke Keys" else "Simulate Live Credentials",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingProofsTab(
    proofs: List<PaymentProofEntity>,
    onApprove: (PaymentProofEntity) -> Unit,
    onReject: (PaymentProofEntity) -> Unit
) {
    if (proofs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("All deposit proofs are cleared!", color = Color.White, fontWeight = FontWeight.Bold)
                Text("No manual verification pending.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(proofs) { proof ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF333333), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Deposit Ref: ${proof.transaction_reference}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE65100))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    "PENDING VERIFICATION",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("Player ID: ${proof.user_id}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        Text("Sender Account: ${proof.sender_account}", style = MaterialTheme.typography.bodySmall, color = Color(0xFF81D4FA))
                        if (!proof.notes.isNullOrBlank()) {
                            Text("Note: ${proof.notes}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onApprove(proof) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve & Credit")
                            }
                            Button(
                                onClick = { onReject(proof) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingWithdrawalsTab(
    withdrawals: List<WithdrawalRequestEntity>,
    onApprove: (WithdrawalRequestEntity) -> Unit,
    onReject: (WithdrawalRequestEntity) -> Unit
) {
    if (withdrawals.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("No pending withdrawal requests", color = Color.White, fontWeight = FontWeight.Bold)
                Text("All player payouts are up to date.", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(withdrawals) { wdr ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF333333), RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "৳${wdr.amount.toInt()} via ${wdr.payout_method}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "Net: ৳${wdr.net_amount.toInt()} (Fee: ৳${wdr.fee_amount.toInt()})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF81D4FA)
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        Text("Destination: ${wdr.destination_account}", style = MaterialTheme.typography.bodySmall, color = Color.White)
                        if (!wdr.account_holder_name.isNullOrBlank()) {
                            Text("A/C Name: ${wdr.account_holder_name}", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                        }
                        Text("Player: ${wdr.user_id} | Status: ${wdr.status.uppercase()}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)

                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onApprove(wdr) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Dispatch Payout")
                            }
                            Button(
                                onClick = { onReject(wdr) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject & Refund")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MasterLedgerTab(transactions: List<WalletTransactionEntity>) {
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Immutable Financial Ledger (${transactions.size} Records)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        items(transactions) { tx ->
            val isCredit = tx.amount > 0
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF242424), RoundedCornerShape(8.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isCredit) Color(0xFF1B5E20) else Color(0xFF37474F)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isCredit) "+" else "-",
                            fontWeight = FontWeight.Bold,
                            color = if (isCredit) NeonGreen else Color.White,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tx.description.ifBlank { tx.type },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            "Bal: ৳${tx.balance_before.toInt()} ➔ ৳${tx.balance_after.toInt()} • User: ${tx.user_id}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Text(
                            "Idempotency: ${tx.idempotency_key} • ${dateFormat.format(Date(tx.created_at))}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFF757575)
                        )
                    }

                    Text(
                        "${if (isCredit) "+৳" else "-৳"}${Math.abs(tx.amount).toInt()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isCredit) NeonGreen else Color(0xFFFF5252)
                    )
                }
            }
        }
    }
}

@Composable
fun GatewayLogsTab(logs: List<PaymentGatewayLogEntity>) {
    val dateFormat = remember { SimpleDateFormat("hh:mm:ss a", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(logs) { log ->
            val isSuccess = log.status == "SUCCESS"
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141414)),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF222222), RoundedCornerShape(6.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "[${log.provider.uppercase()}] ${log.action}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSuccess) NeonGreen else Color(0xFFFF5252)
                        )
                        Text(
                            "${log.http_status} • ${dateFormat.format(Date(log.timestamp))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "REQ: ${log.request_payload_sanitized}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color.LightGray
                    )
                    Text(
                        "RES: ${log.response_payload_sanitized}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = if (isSuccess) Color(0xFF81C784) else Color(0xFFE57373)
                    )
                }
            }
        }
    }
}
