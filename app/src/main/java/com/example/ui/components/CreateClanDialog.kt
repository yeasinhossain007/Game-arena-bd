package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.ArenaCyan
import com.example.ui.theme.ArenaDarkCard
import com.example.ui.theme.ArenaDarkSurface
import com.example.ui.theme.ArenaGold
import com.example.ui.theme.ArenaOrange
import com.example.ui.theme.ArenaTextMuted
import com.example.ui.theme.ArenaTextPrimary

data class GameOption(val id: String, val name: String, val icon: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateClanDialog(
    onDismiss: () -> rational_unit,
    onCreateClan: (name: String, tag: String, description: String, gameId: String, gameName: String, joinPolicy: String) -> Unit
) {
    var clanName by remember { mutableStateOf("") }
    var clanTag by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var joinPolicy by remember { mutableStateOf("REQUEST") } // OPEN, REQUEST, INVITE_ONLY

    val games = remember {
        listOf(
            GameOption("free-fire", "Free Fire MAX", "🔥"),
            GameOption("pubg-mobile", "PUBG Mobile", "🪖"),
            GameOption("valorant", "Valorant", "🎯"),
            GameOption("mlbb", "Mobile Legends", "⚔️"),
            GameOption("codm", "Call of Duty: M", "💥"),
            GameOption("e-football", "eFootball", "⚽")
        )
    }
    var selectedGame by remember { mutableStateOf(games[0]) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("create_clan_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = ArenaDarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaCyan.copy(alpha = 0.4f)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(ArenaGold, ArenaOrange))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Clan",
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Create Esports Clan",
                                color = ArenaTextPrimary,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Form your competitive squad",
                                color = ArenaTextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = ArenaTextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Clan Name Field
                OutlinedTextField(
                    value = clanName,
                    onValueChange = { clanName = it },
                    label = { Text("Clan / Team Name") },
                    placeholder = { Text("e.g. Apex Predators") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clan_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArenaCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedLabelColor = ArenaCyan,
                        unfocusedLabelColor = ArenaTextMuted,
                        focusedTextColor = ArenaTextPrimary,
                        unfocusedTextColor = ArenaTextPrimary,
                        cursorColor = ArenaCyan
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Clan Tag Field
                OutlinedTextField(
                    value = clanTag,
                    onValueChange = {
                        if (it.length <= 5) clanTag = it.uppercase()
                    },
                    label = { Text("Clan Tag (2-5 Characters)") },
                    placeholder = { Text("e.g. APX") },
                    singleLine = true,
                    supportingText = { Text("Displayed in tournaments as [${clanTag.ifBlank { "TAG" }}]") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clan_tag_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArenaGold,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedLabelColor = ArenaGold,
                        unfocusedLabelColor = ArenaTextMuted,
                        focusedTextColor = ArenaTextPrimary,
                        unfocusedTextColor = ArenaTextPrimary,
                        cursorColor = ArenaGold
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Select Game Category
                Text(
                    text = "Primary Esports Title",
                    color = ArenaTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    games.forEach { game ->
                        val isSelected = selectedGame.id == game.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedGame = game },
                            label = { Text("${game.icon} ${game.name}", fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ArenaCyan.copy(alpha = 0.25f),
                                selectedLabelColor = ArenaCyan,
                                containerColor = ArenaDarkCard,
                                labelColor = ArenaTextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = Color.White.copy(alpha = 0.1f),
                                selectedBorderColor = ArenaCyan
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Join Policy
                Text(
                    text = "Membership Policy",
                    color = ArenaTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("REQUEST" to "Approval Required", "OPEN" to "Open to All").forEach { (policy, label) ->
                        val isSelected = joinPolicy == policy
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ArenaGold.copy(alpha = 0.2f) else ArenaDarkCard)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) ArenaGold else Color.White.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { joinPolicy = policy }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) ArenaGold else ArenaTextMuted,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Description Field
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Clan Description / Rules") },
                    placeholder = { Text("Tell players about your squad requirements...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ArenaCyan,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedLabelColor = ArenaCyan,
                        unfocusedLabelColor = ArenaTextMuted,
                        focusedTextColor = ArenaTextPrimary,
                        unfocusedTextColor = ArenaTextPrimary,
                        cursorColor = ArenaCyan
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage ?: "",
                        color = Color(0xFFFF5252),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ArenaTextMuted)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (clanName.trim().length < 3) {
                                errorMessage = "Clan name must be at least 3 characters"
                                return@Button
                            }
                            if (clanTag.trim().length < 2) {
                                errorMessage = "Clan tag must be 2 to 5 characters"
                                return@Button
                            }
                            errorMessage = null
                            onCreateClan(
                                clanName.trim(),
                                clanTag.trim().uppercase(),
                                description.trim().ifBlank { "Competitive esports clan on GameArena BD" },
                                selectedGame.id,
                                selectedGame.name,
                                joinPolicy
                            )
                        },
                        modifier = Modifier.testTag("submit_create_clan_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ArenaCyan,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Create Clan", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
typealias rational_unit = Unit
