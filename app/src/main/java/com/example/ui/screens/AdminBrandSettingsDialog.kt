package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrandingWatermark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.BrandSettingsEntity

@Composable
fun AdminBrandSettingsDialog(
    currentSettings: BrandSettingsEntity?,
    onDismiss: () -> Unit,
    onSave: (BrandSettingsEntity) -> Unit
) {
    val initial = currentSettings ?: BrandSettingsEntity()

    var brandName by remember(initial) { mutableStateOf(initial.brand_name) }
    var brandImageUrl by remember(initial) { mutableStateOf(initial.brand_image_url) }
    var mainCaption by remember(initial) { mutableStateOf(initial.main_caption) }
    var description by remember(initial) { mutableStateOf(initial.description) }
    var tagline by remember(initial) { mutableStateOf(initial.tagline) }
    var facebookUrl by remember(initial) { mutableStateOf(initial.facebook_url) }
    var youtubeUrl by remember(initial) { mutableStateOf(initial.youtube_url) }
    var discordUrl by remember(initial) { mutableStateOf(initial.discord_url) }
    var otherSocialName by remember(initial) { mutableStateOf(initial.other_social_name) }
    var otherSocialUrl by remember(initial) { mutableStateOf(initial.other_social_url) }
    var footerCopyright by remember(initial) { mutableStateOf(initial.footer_copyright) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0F172A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.BrandingWatermark,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Brand & Footer Settings",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF94A3B8))
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF1E293B))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Customize the official branding, caption, tagline, social links, and footer information displayed on the home page.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF94A3B8)
                    )

                    // 1. Brand Identity
                    OutlinedTextField(
                        value = brandName,
                        onValueChange = { brandName = it },
                        label = { Text("Brand Name / Heading") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    OutlinedTextField(
                        value = brandImageUrl,
                        onValueChange = { brandImageUrl = it },
                        label = { Text("Brand Image / Logo URL (Optional)") },
                        placeholder = { Text("Leave empty to use official GameArena BD logo") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    OutlinedTextField(
                        value = tagline,
                        onValueChange = { tagline = it },
                        label = { Text("Short Tagline (e.g. PLAY • COMPETE • WIN)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    // 2. Captions
                    OutlinedTextField(
                        value = mainCaption,
                        onValueChange = { mainCaption = it },
                        label = { Text("Main Bengali Caption") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Brand Description / Mission") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    // 3. Social Media Links
                    Text(
                        text = "Official Social Links",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF00E5FF)
                    )

                    OutlinedTextField(
                        value = facebookUrl,
                        onValueChange = { facebookUrl = it },
                        label = { Text("Facebook URL") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    OutlinedTextField(
                        value = youtubeUrl,
                        onValueChange = { youtubeUrl = it },
                        label = { Text("YouTube URL") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    OutlinedTextField(
                        value = discordUrl,
                        onValueChange = { discordUrl = it },
                        label = { Text("Discord URL") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = otherSocialName,
                            onValueChange = { otherSocialName = it },
                            label = { Text("Other Platform Name") },
                            modifier = Modifier.weight(1f),
                            colors = outlinedFieldColors()
                        )
                        OutlinedTextField(
                            value = otherSocialUrl,
                            onValueChange = { otherSocialUrl = it },
                            label = { Text("Platform URL") },
                            modifier = Modifier.weight(1.5f),
                            colors = outlinedFieldColors()
                        )
                    }

                    // 4. Footer Copyright
                    OutlinedTextField(
                        value = footerCopyright,
                        onValueChange = { footerCopyright = it },
                        label = { Text("Footer Copyright Text") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = {
                            val updated = initial.copy(
                                brand_name = brandName.trim(),
                                brand_image_url = brandImageUrl.trim(),
                                main_caption = mainCaption.trim(),
                                description = description.trim(),
                                tagline = tagline.trim(),
                                facebook_url = facebookUrl.trim(),
                                youtube_url = youtubeUrl.trim(),
                                discord_url = discordUrl.trim(),
                                other_social_name = otherSocialName.trim(),
                                other_social_url = otherSocialUrl.trim(),
                                footer_copyright = footerCopyright.trim()
                            )
                            onSave(updated)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Brand Settings", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color(0xFF00E5FF),
    unfocusedBorderColor = Color(0xFF334155),
    focusedLabelColor = Color(0xFF00E5FF),
    unfocusedLabelColor = Color(0xFF94A3B8),
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White
)
