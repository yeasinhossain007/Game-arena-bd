package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceDark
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

data class TeamMember(
    val id: String,
    val name: String,
    val bengaliName: String,
    val role: String,
    val roleBangla: String,
    val ign: String,
    val avatarUrl: String,
    val badgeColor: Color,
    val icon: ImageVector,
    val articleTitle: String,
    val articleSummary: String,
    val fullArticle: String,
    val responsibilities: List<String>,
    val experience: String,
    val favoriteGame: String
)

val DEFAULT_TEAM_MEMBERS = listOf(
    TeamMember(
        id = "yeasif",
        name = "Md. Yeasin Arafat (Yeasif)",
        bengaliName = "মো: ইয়াসিন আরাফাত (ইয়েসিফ)",
        role = "FOUNDER & CHIEF EXECUTIVE DIRECTOR",
        roleBangla = "প্রতিষ্ঠাতা ও প্রধান নির্বাহী পরিচালক",
        ign = "[YZ] Yeasif_PRO",
        avatarUrl = "https://images.unsplash.com/photo-1566492031773-4f4e44671857?w=400&auto=format&fit=crop&q=80",
        badgeColor = CyberVolt,
        icon = Icons.Default.MilitaryTech,
        articleTitle = "ভিষণ ও নেতৃত্ব: বাংলাদেশের সর্ববৃহৎ ই-স্পোর্টস প্ল্যাটফর্মের কারিগর",
        articleSummary = "বাংলাদেশের প্রতিটি প্রতিভাবান গেমারকে আন্তর্জাতিক মানের টুর্নামেন্ট সুবিধা, ন্যায্য প্রাইজমানি ও রিয়েল-টাইম রুম সরবরাহ করার দূরদর্শী পরিকল্পনা বাস্তবায়নকারী।",
        fullArticle = "মো: ইয়াসিন আরাফাত (ইয়েসিফ) YEASIF GAME ZONE এবং GameArena BD-এর মূল কর্ণধার। তৃণমূল স্তরের গেমারদের আর্থিক নিরাপত্তা ও পেশাদারিত্ব নিশ্চিত করতে তিনি এই অটোমেটেড প্ল্যাটফর্ম গড়ে তুলেছেন। তার নেতৃত্বে প্রতিদিন শত শত টুর্নামেন্ট স্বচ্ছভাবে পরিচালিত হচ্ছে এবং বিকাশ, নগদ ও রকেটের মাধ্যমে মাত্র কয়েক মিনিটে পুরস্কার বিতরণ নিশ্চিত করা হচ্ছে। তিনি বিশ্বাস করেন বাংলাদেশ থেকে বিশ্বের সেরা ই-স্পোর্টস স্কোয়াড গড়ে তোলা সম্ভব।",
        responsibilities = listOf(
            "সার্বিক প্ল্যাটফর্ম পলিসি ও কৌশলগত সিদ্ধান্ত গ্রহণ",
            "জাতীয় ও আন্তর্জাতিক স্পন্সরশিপ সমন্বয়",
            "ইনস্ট্যান্ট প্রাইজমানি ট্রানজ্যাকশন সিকিউরিটি সুপারভিশন",
            "ফেয়ার-প্লে এবং অ্যান্টি-চিট জিরো টলারেন্স ম্যানেজমেন্ট"
        ),
        experience = "৫+ বছর ই-স্পোর্টস ম্যানেজমেন্ট",
        favoriteGame = "Free Fire & PUBG Mobile"
    ),
    TeamMember(
        id = "tarek",
        name = "Tarek Hasan",
        bengaliName = "তারেক হাসান",
        role = "HEAD OF TOURNAMENT OPERATIONS",
        roleBangla = "টুর্নামেন্ট অপারেশন প্রধান ও চিফ রেফারি",
        ign = "[YZ] Phantom_Ref",
        avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=400&auto=format&fit=crop&q=80",
        badgeColor = NeonCyan,
        icon = Icons.Default.Shield,
        articleTitle = "ম্যাচ পরিচালনা ও অ্যান্টি-চিট সিকিউরিটি",
        articleSummary = "প্রতিটি ম্যাচের কাস্টম রুম আইডি ও পাসওয়ার্ড সঠিক সময়ে গেমারদের পৌঁছে দেওয়া এবং কোনো খেলোয়াড় যেন হ্যাক বা আনফেয়ার সুবিধা না পায় তা তদারকি করা।",
        fullArticle = "তারেক হাসান টুর্নামেন্ট লবি তৈরি, শিডিউলিং এবং ম্যাচ রেফারি দলের নেতৃত্ব দেন। তিনি প্রতিটি টুর্নামেন্টের স্ক্রিনশট ও পিওভি (POV) ভিডিও ভেরিফাই করে সঠিক রেজাল্ট শিট প্রস্তুত করেন। তার কঠোর অ্যান্টি-চিট নীতিমালার কারণে খেলোয়াড়রা ১০০% সুরক্ষিত ও স্বচ্ছ টুর্নামেন্ট অভিজ্ঞতা লাভ করে।",
        responsibilities = listOf(
            "লাইভ কাস্টম রুম তৈরি ও সময়মত পাসওয়ার্ড বিতরণ",
            "প্লেয়ার ডিসপ্যুট এবং রেজাল্ট কমপ্লেইন সমাধান",
            "স্ক্রিনশট ও ক্লিপ ভেরিফিকেশন টিম মনিটরিং",
            "রুলবুক আপডেট ও প্লেয়ার আচরণবিধি নিয়ন্ত্রণ"
        ),
        experience = "৪ বছর টুর্নামেন্ট ডিরেকশন",
        favoriteGame = "PUBG Mobile & Valorant"
    ),
    TeamMember(
        id = "nusrat",
        name = "Nusrat Jahan",
        bengaliName = "নুসরাত জাহান",
        role = "COMMUNITY LEAD & 24/7 SUPPORT",
        roleBangla = "কমিউনিটি প্রধান ও গ্রাহক সেবা সমন্বয়ক",
        ign = "[YZ] Nova_Angel",
        avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400&auto=format&fit=crop&q=80",
        badgeColor = NeonRose,
        icon = Icons.Default.HeadsetMic,
        articleTitle = "গেমার সাপোর্ট ও কমিউনিটি এনগেজমেন্ট",
        articleSummary = "২৪/৭ খেলোয়াড়দের যেকোনো সমস্যা, ডিপোজিট-উইথড্র সহায়তা এবং ফেসবুক/টেলিগ্রাম কমিউনিটিতে নিয়মিত টুর্নামেন্ট আপডেট প্রদান।",
        fullArticle = "নুসরাত জাহান গেমারদের সার্বক্ষণিক সহায়তা এবং প্ল্যাটফর্মের সক্রিয় কমিউনিটি ব্যবস্থাপনার দায়িত্বে রয়েছেন। ডিপোজিট ভেরিফিকেশন, টুর্নামেন্ট রেজিস্ট্রেশন সমস্যা এবং নতুন খেলোয়াড়দের গাইডলাইন প্রদানে তার দল নিরলস কাজ করে চলেছে। তার নেতৃত্বে আমাদের কমিউনিটিতে ৫০,০০০+ সক্রিয় গেমার যুক্ত হয়েছেন।",
        responsibilities = listOf(
            "২৪/৭ লাইভ চ্যাট ও টিকিট সমাধান তদারকি",
            "সোশ্যাল মিডিয়া ও ডিসকর্ড কমিউনিটি ইভেন্ট পরিচালনা",
            "প্লেয়ার ফিডব্যাক বিশ্লেষণ ও ফিচার ডেভেলপমেন্ট টিমকে অবহিতকরণ",
            "ভেরিফাইড প্লেয়ার অনবোর্ডিং সাপোর্ট"
        ),
        experience = "৩ বছর কমিউনিটি ম্যানেজমেন্ট",
        favoriteGame = "Mobile Legends & Free Fire"
    ),
    TeamMember(
        id = "tanvir",
        name = "Tanvir Ahmed",
        bengaliName = "তানভীর আহমেদ",
        role = "LEAD SYSTEMS & APP DEVELOPER",
        roleBangla = "প্রধান সফটওয়্যার ও সিস্টেম আর্কিটেক্ট",
        ign = "[YZ] Cyber_Dev",
        avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=400&auto=format&fit=crop&q=80",
        badgeColor = NeonAmber,
        icon = Icons.Default.Code,
        articleTitle = "সফটওয়্যার ডেভেলপমেন্ট ও রিয়েল-টাইম ইঞ্জিন",
        articleSummary = "রুম নোটিফিকেশন, ব্যাক-এন্ড ওয়ালেট লেনদেন ও ৬০ এফপিএস স্মুথ মোবাইল ইউজার এক্সপেরিয়েন্স নিশ্চিতকারী ডেভেলপার।",
        fullArticle = "তানভীর আহমেদ প্ল্যাটফর্মের সম্পূর্ণ মোবাইল অ্যাপ্লিকেশন আর্কিটেকচার, অটো-র‍্যাঙ্কিং সিস্টেম এবং রিয়েল-টাইম ডাটাবেস অপ্টিমাইজেশন পরিচালনা করেন। লো-এন্ড ফোনেও যাতে কোনো ল্যাগ ছাড়া টুর্নামেন্ট জয়েন এবং লাইভ স্কোর আপডেট দেখা যায়, তা তিনি আধুনিক প্রযুক্তির মাধ্যমে নিশ্চিত করেছেন।",
        responsibilities = listOf(
            "মোবাইল অ্যাপ ফ্রন্ট-এন্ড ও ব্যাক-এন্ড আর্কিটেকচার অপ্টিমাইজেশন",
            "রিয়েল-টাইম পুশ নোটিফিকেশন ও মেসেজিং ইঞ্জিন",
            "পেমেন্ট গেটওয়ে এপিআই ইন্টিগ্রেশন ও সিকিউরিটি প্যাচ",
            "ডাটাবেস এনক্রিপশন ও সাইবার সিকিউরিটি"
        ),
        experience = "৫+ বছর অ্যান্ড্রয়েড ও ফুলস্ট্যাক ডেভেলপমেন্ট",
        favoriteGame = "Valorant & Call of Duty"
    )
)

@Composable
fun TeamMembersSection(
    modifier: Modifier = Modifier,
    onContactSupportClick: () -> Unit = {}
) {
    var expandedMemberId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp)
            .testTag("section_team_members")
    ) {
        // Section Header with Glowing Esports Accent
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(CyberPrimary, NeonCyan))
                        )
                        .border(1.dp, CyberVolt, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = "Team Icon",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "OUR LEADERSHIP TEAM",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CyberVolt.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CORE CREW",
                                color = CyberVolt,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = "আমাদের টিম মেম্বার ও তাদের বিস্তারিত বিবরণ",
                        color = NeonCyan,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Brief introductory manifesto
        Text(
            text = "YEASIF GAME ZONE এবং GameArena BD একটি অভিজ্ঞ, ডেডিকেটেড এবং প্রো-ইস্পোর্টস টিম দ্বারা পরিচালিত। টুর্নামেন্ট লবি থেকে শুরু করে ইনস্ট্যান্ট পেমেন্ট—সবকিছু সুষ্ঠুভাবে পরিচালনা করতে আমাদের টিম মেম্বাররা ২৪/৭ সক্রিয়।",
            color = TextSecondary,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Team Member Cards with Image on Left & Article/Details on Right
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DEFAULT_TEAM_MEMBERS.forEach { member ->
                val isExpanded = expandedMemberId == member.id

                TeamMemberCard(
                    member = member,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        expandedMemberId = if (isExpanded) null else member.id
                    }
                )
            }
        }
    }
}

@Composable
fun TeamMemberCard(
    member: TeamMember,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(
                1.dp,
                Brush.horizontalGradient(
                    listOf(
                        member.badgeColor.copy(alpha = 0.5f),
                        ArenaBorder.copy(alpha = 0.7f),
                        ArenaSurfaceElevated
                    )
                ),
                RoundedCornerShape(18.dp)
            )
            .animateContentSize()
            .testTag("team_card_${member.id}"),
        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            member.badgeColor.copy(alpha = 0.05f),
                            ArenaSurfaceCard,
                            ArenaSurfaceDark
                        )
                    )
                )
                .padding(14.dp)
        ) {
            // Main Top Section: Image/Avatar (Left) + Name, Role, IGN & Summary (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                // 1. Picture / Avatar Column with Cyber Ring & Online Status
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(8.dp, RoundedCornerShape(18.dp), spotColor = member.badgeColor)
                            .clip(RoundedCornerShape(18.dp))
                            .background(ArenaSurfaceElevated)
                            .border(2.dp, member.badgeColor, RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = member.avatarUrl,
                            contentDescription = "${member.name} Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )

                        // Online Verification Icon in Corner
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(NeonEmerald)
                                .border(1.5.dp, ArenaDarkBg, CircleShape)
                        )
                    }

                    // Callsign / IGN Badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF0E1322),
                        border = BorderStroke(0.8.dp, member.badgeColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = member.ign,
                            color = member.badgeColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // 2. Article / Details Column (Right)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Role Badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = member.icon,
                            contentDescription = null,
                            tint = member.badgeColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = member.role,
                            color = member.badgeColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Full English & Bengali Names
                    Text(
                        text = member.name,
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = member.bengaliName,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    // Article Title & Article Summary
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "📝 ${member.articleTitle}",
                        color = NeonCyan,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 15.sp
                    )

                    Text(
                        text = member.articleSummary,
                        color = TextMuted,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = if (isExpanded) 10 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Expand / Collapse Full Article Toggle Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleExpand() }
                    .background(ArenaSurfaceElevated.copy(alpha = 0.5f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isExpanded) "বিবরণ সংক্ষেপ করুন (Close Bio)" else "পুরো আর্টিকেল ও দায়িত্বসমূহ পড়ুন (Read Full Bio & Duties)",
                    color = member.badgeColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = member.badgeColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Expanded Full Article Content & Responsibilities
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = ArenaBorder.copy(alpha = 0.5f))

                    Text(
                        text = "সম্পূর্ণ বিবরণ (Full Overview):",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = member.fullArticle,
                        color = TextSecondary,
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "মূল দায়িত্ব ও কার্যক্রম (Key Responsibilities):",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    member.responsibilities.forEach { duty ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = member.badgeColor,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(13.dp)
                            )
                            Text(
                                text = duty,
                                color = TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Meta Tags (Experience & Fav Game)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ArenaSurfaceDark,
                            border = BorderStroke(0.7.dp, ArenaBorder)
                        ) {
                            Text(
                                text = "🏆 ${member.experience}",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ArenaSurfaceDark,
                            border = BorderStroke(0.7.dp, ArenaBorder)
                        ) {
                            Text(
                                text = "🎮 ${member.favoriteGame}",
                                color = TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
