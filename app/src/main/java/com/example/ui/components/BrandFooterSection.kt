package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.BrandSettingsEntity

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BrandFooterSection(
    brandSettings: BrandSettingsEntity?,
    onNavigate: (String) -> Unit,
    onOpenAiChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = brandSettings ?: BrandSettingsEntity()

    val infiniteTransition = rememberInfiniteTransition(label = "neonGlow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 28.dp, bottom = 100.dp), // extra bottom padding for floating navigation
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Decorative neon divider
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF00E5FF).copy(alpha = 0.5f),
                            Color(0xFF00E676).copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )

        Spacer(modifier = Modifier.height(36.dp))

        // 1. BRAND IMAGE / LOGO
        Box(
            modifier = Modifier
                .size(110.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = Color(0xFF00E5FF).copy(alpha = glowAlpha),
                    spotColor = Color(0xFF00E5FF)
                )
                .clip(RoundedCornerShape(26.dp))
                .border(
                    BorderStroke(
                        2.dp,
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF00E5FF),
                                Color(0xFF00E676).copy(alpha = 0.6f),
                                Color(0xFF1E293B)
                            )
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .background(Color(0xFF0B132B).copy(alpha = 0.9f)),
            contentAlignment = Alignment.Center
        ) {
            if (settings.brand_image_url.isNotBlank()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(settings.brand_image_url)
                        .crossfade(true)
                        .build(),
                    contentDescription = "GameArena BD Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Fallback to official generated asset
                androidx.compose.foundation.Image(
                    painter = painterResource(id = R.drawable.gamearena_icon_1786986973056),
                    contentDescription = "GameArena BD Official Badge",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. BRAND NAME
        Text(
            text = settings.brand_name.ifBlank { "GAMEARENA BD" },
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
                fontFamily = FontFamily.SansSerif
            ),
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 4. SHORT TAGLINE (Neon/Gradient)
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = Color(0xFF00E5FF).copy(alpha = 0.12f),
            border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = glowAlpha))
        ) {
            Text(
                text = settings.tagline.ifBlank { "PLAY • COMPETE • WIN • CONNECT" },
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                ),
                color = Color(0xFF00E5FF),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. BRAND CAPTION (Bengali Brand Manifesto)
        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = settings.main_caption,
                style = MaterialTheme.typography.bodyLarge.copy(
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = Color(0xFFE2E8F0),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = settings.description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    lineHeight = 22.sp
                ),
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // 5. WHAT WE DO (4 Small Premium Cards)
        Text(
            text = "WHAT WE DO",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            ),
            color = Color(0xFF64748B),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeaturePillarCard(
                    icon = Icons.Default.SportsEsports,
                    iconTint = Color(0xFF00E5FF),
                    title = "TOURNAMENTS",
                    description = "Competitive gaming tournaments",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("tournaments") }
                )
                FeaturePillarCard(
                    icon = Icons.Default.EmojiEvents,
                    iconTint = Color(0xFFFFB703),
                    title = "COMPETE",
                    description = "Compete with other players",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("games") }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FeaturePillarCard(
                    icon = Icons.Default.Leaderboard,
                    iconTint = Color(0xFF00E676),
                    title = "RANKINGS",
                    description = "Track your gaming performance",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("leaderboard") }
                )
                FeaturePillarCard(
                    icon = Icons.Default.Groups,
                    iconTint = Color(0xFFBD00FF),
                    title = "COMMUNITY",
                    description = "Connect with fellow gamers",
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("home") }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 6. SOCIAL LINKS
        val activeSocials = mutableListOf<Triple<String, String, Color>>()
        if (settings.facebook_url.isNotBlank()) activeSocials.add(Triple("Facebook", settings.facebook_url, Color(0xFF1877F2)))
        if (settings.youtube_url.isNotBlank()) activeSocials.add(Triple("YouTube", settings.youtube_url, Color(0xFFFF0000)))
        if (settings.discord_url.isNotBlank()) activeSocials.add(Triple("Discord", settings.discord_url, Color(0xFF5865F2)))
        if (settings.other_social_url.isNotBlank()) {
            activeSocials.add(Triple(settings.other_social_name.ifBlank { "Social" }, settings.other_social_url, Color(0xFF0088CC)))
        }

        if (activeSocials.isNotEmpty()) {
            Text(
                text = "Follow GameArena BD",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeSocials.forEach { (name, url, color) ->
                    SocialButton(
                        name = name,
                        color = color,
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                android.util.Log.e("BrandFooter", "Error opening social link: ${e.message}")
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // 7. CONTACT / SUPPORT
        Card(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF111C33).copy(alpha = 0.85f)
            ),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF1E293B))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Need Help?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "আমাদের সাথে যোগাযোগ করুন",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF00E5FF)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onOpenAiChat,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E5FF),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI Support", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { onNavigate("help") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Help Center", fontSize = 12.sp)
                    }

                    OutlinedButton(
                        onClick = { onNavigate("help") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color(0xFF334155)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.HeadsetMic, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Contact Us", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // 8. FOOTER NAVIGATION & LEGAL
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(0.9f),
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "GAMEARENA BD",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            ),
            color = Color.White
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick links
        Text(
            text = "Quick Links",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF64748B)
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FooterLink("Home") { onNavigate("home") }
            FooterLink("Games") { onNavigate("games") }
            FooterLink("Tournaments") { onNavigate("tournaments") }
            FooterLink("Rankings") { onNavigate("leaderboard") }
            FooterLink("Profile") { onNavigate("profile") }
            FooterLink("Shop") { onNavigate("shop") }
            FooterLink("Support") { onNavigate("help") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Legal links
        Text(
            text = "Legal & Guidelines",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF64748B)
        )
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FooterLink("Terms & Conditions") { onNavigate("help") }
            FooterLink("Privacy Policy") { onNavigate("help") }
            FooterLink("Community Guidelines") { onNavigate("help") }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Copyright text
        Text(
            text = settings.footer_copyright.ifBlank { "© 2026 GameArena BD. All rights reserved." },
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FeaturePillarCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF0F172A).copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF1E293B))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8),
                maxLines = 2
            )
        }
    }
}

@Composable
private fun SocialButton(
    name: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(100.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = Modifier.height(36.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                Icons.Default.OpenInNew,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
private fun FooterLink(
    text: String,
    onClick: () -> Unit
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
        color = Color(0xFF94A3B8),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    )
}

@Composable
fun AdminBrandSettingsDialog(
    currentSettings: BrandSettingsEntity?,
    onDismiss: () -> Unit,
    onSave: (BrandSettingsEntity) -> Unit
) {
    var caption by remember { mutableStateOf(currentSettings?.main_caption ?: "") }
    var description by remember { mutableStateOf(currentSettings?.description ?: "") }
    var bannerText by remember { mutableStateOf(currentSettings?.banner_text ?: "") }
    var discordUrl by remember { mutableStateOf(currentSettings?.discord_url ?: "") }
    var facebookUrl by remember { mutableStateOf(currentSettings?.facebook_url ?: "") }
    var youtubeUrl by remember { mutableStateOf(currentSettings?.youtube_url ?: "") }
    var whatsappUrl by remember { mutableStateOf(currentSettings?.whatsapp_url ?: "") }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "⚙️ Brand & Footer Settings",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )

                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Bengali Brand Caption") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Brand Mission Description") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = bannerText,
                    onValueChange = { bannerText = it },
                    label = { Text("Top Banner Tagline") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = facebookUrl,
                    onValueChange = { facebookUrl = it },
                    label = { Text("Facebook Community URL") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                OutlinedTextField(
                    value = discordUrl,
                    onValueChange = { discordUrl = it },
                    label = { Text("Discord Guild URL") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF00E5FF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color(0xFF94A3B8))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val updated = (currentSettings ?: BrandSettingsEntity()).copy(
                                main_caption = caption,
                                description = description,
                                banner_text = bannerText,
                                facebook_url = facebookUrl,
                                discord_url = discordUrl,
                                youtube_url = youtubeUrl,
                                whatsapp_url = whatsappUrl,
                                updated_at = System.currentTimeMillis()
                            )
                            onSave(updated)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
                    ) {
                        Text("Save Settings", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
