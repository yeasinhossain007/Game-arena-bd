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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CyberPrimary
import com.example.ui.theme.CyberVolt
import com.example.ui.theme.ImmersiveLilac
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class FeatureItem(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WhatWeDoSection(
    modifier: Modifier = Modifier
) {
    val features = listOf(
        FeatureItem(
            title = "TOURNAMENTS",
            description = "Join daily & weekly esports tournaments for Free Fire, PUBG Mobile, MLBB & Valorant.",
            icon = Icons.Default.SportsEsports,
            accentColor = CyberPrimary
        ),
        FeatureItem(
            title = "COMPETE & WIN",
            description = "Challenge rival Bangladesh squads, demonstrate your mechanical skills, and win real BDT prize pools.",
            icon = Icons.Default.EmojiEvents,
            accentColor = NeonAmber
        ),
        FeatureItem(
            title = "NATIONAL RANKINGS",
            description = "Track official stats, total match wins, KD ratios, and seasonal leaderboards.",
            icon = Icons.Default.Leaderboard,
            accentColor = NeonCyan
        ),
        FeatureItem(
            title = "ACTIVE COMMUNITY",
            description = "Engage in live tournament comments, discuss match meta, and connect with teammates.",
            icon = Icons.Default.Groups,
            accentColor = ImmersiveLilac
        ),
        FeatureItem(
            title = "LIVE MATCH HUB",
            description = "Live room credentials release, match countdowns, and automated dispute management.",
            icon = Icons.Default.FlashOn,
            accentColor = CyberVolt
        ),
        FeatureItem(
            title = "INSTANT UPDATES",
            description = "Receive instant broadcast notices, slot availability reminders, and direct wallet credits.",
            icon = Icons.Default.Campaign,
            accentColor = NeonEmerald
        )
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .background(CyberPrimary, RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "WHY GAMEARENA BD?",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "The premier esports infrastructure built for Bangladeshi gamers",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            features.chunked(2).forEach { rowFeatures ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowFeatures.forEach { feature ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(130.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = ArenaSurfaceElevated),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(feature.accentColor.copy(alpha = 0.15f))
                                            .border(1.dp, feature.accentColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = feature.icon,
                                            contentDescription = null,
                                            tint = feature.accentColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Column {
                                    Text(
                                        text = feature.title,
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = feature.description,
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp,
                                        maxLines = 3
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

@Composable
fun AboutSection(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(
                1.dp,
                Brush.horizontalGradient(listOf(CyberPrimary.copy(alpha = 0.4f), ArenaBorder)),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CyberPrimary)
                        .border(1.dp, CyberVolt.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "ABOUT GAMEARENA BD",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Bangladesh's Esports Hub",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "GameArena BD is a dedicated competitive gaming platform built to empower Bangladeshi esports players, tournament organizers, and gaming squads. We provide automated room management, transparent prize pool disbursements via verified local payment providers, and official national leaderboards.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("🇧🇩 100% Localized", "🛡️ Anti-Cheat & POV", "⚡ Instant BDT Payouts").forEach { badge ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(ArenaSurfaceElevated)
                            .border(1.dp, ArenaBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badge,
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumFooter(
    onNavigate: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        color = ArenaDarkBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, ArenaBorder.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Logo & Slogan
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(CyberPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GA",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "GameArena BD",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Where Champions are Forged",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Links Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Nav column
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("QUICK LINKS", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    listOf("Home", "Games", "Tournaments", "Rankings", "Wallet").forEach { link ->
                        Text(
                            text = link,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { onNavigate(link.lowercase()) }
                        )
                    }
                }

                // Legal column
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("LEGAL & RULES", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    listOf("Terms of Service", "Privacy Policy", "Fair Play Policy", "Dispute Resolution").forEach { link ->
                        Text(
                            text = link,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Social / Community column
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("COMMUNITY", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    listOf("Facebook Group", "YouTube Live", "Discord Server", "Support Desk").forEach { link ->
                        Text(
                            text = link,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ArenaBorder.copy(alpha = 0.6f))
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Copyright & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "© 2026 GameArena BD. All rights reserved.",
                    color = TextMuted,
                    fontSize = 10.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(NeonEmerald)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "System Operational",
                        color = NeonEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
