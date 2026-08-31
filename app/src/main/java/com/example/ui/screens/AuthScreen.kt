package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ProfileEntity
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaDarkBg
import com.example.ui.theme.ArenaSurfaceCard
import com.example.ui.theme.ArenaSurfaceDark
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.ImmersiveLilac
import com.example.ui.theme.ImmersivePinkBadge
import com.example.ui.theme.ImmersivePurpleDark
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonRose
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    authMode: String, // "login", "register", "otp", "forgot_password"
    errorMessage: String?,
    isLoading: Boolean,
    otpBannerMessage: String?,
    generatedOtp: String,
    allProfiles: List<ProfileEntity>,
    onSetAuthMode: (String) -> Unit,
    onLogin: (identifier: String, pass: String) -> Unit,
    onRegister: (displayName: String, username: String, email: String, phone: String?, pass: String, confirmPass: String) -> Unit,
    onSendOtp: (phone: String) -> Unit,
    onVerifyOtp: (phone: String, otp: String) -> Unit,
    onResetPassword: (identifier: String, newPass: String, confirmPass: String) -> Unit,
    onDismissOtpBanner: () -> Unit,
    onDemoLogin: (userId: String) -> Unit
) {
    // Form States
    var loginIdentifier by remember { mutableStateOf("mdyeasinarafathossain11@gmail.com") }
    var loginPassword by remember { mutableStateOf("123456") }
    var showLoginPassword by remember { mutableStateOf(false) }

    var regDisplayName by remember { mutableStateOf("Md Yeasin Arafat Hossain") }
    var regUsername by remember { mutableStateOf("yeasin_arafat") }
    var regEmail by remember { mutableStateOf("mdyeasinarafathossain11@gmail.com") }
    var regPhone by remember { mutableStateOf("+8801885110787") }
    var regPassword by remember { mutableStateOf("123456") }
    var regConfirmPassword by remember { mutableStateOf("123456") }
    var showRegPassword by remember { mutableStateOf(false) }

    var otpPhone by remember { mutableStateOf("+8801885110787") }
    var otpCodeInput by remember { mutableStateOf("") }
    var otpCooldown by remember { mutableIntStateOf(0) }

    var forgotIdentifier by remember { mutableStateOf("") }
    var forgotNewPassword by remember { mutableStateOf("") }
    var forgotConfirmPassword by remember { mutableStateOf("") }
    var showForgotPass by remember { mutableStateOf(false) }

    // Countdown effect for OTP resend
    LaunchedEffect(otpCooldown) {
        if (otpCooldown > 0) {
            delay(1000L)
            otpCooldown -= 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaDarkBg)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 60.dp)
        ) {
            // Hero Brand Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF2C1654),
                                    ArenaDarkBg
                                )
                            )
                        )
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Bangladesh Flag Badge & Platform Crest
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(ArenaSurfaceElevated)
                                .border(1.dp, ArenaBorder, RoundedCornerShape(20.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("🇧🇩", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "OFFICIAL BANGLADESH ESPORTS",
                                color = ImmersiveLilac,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Logo Icon
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(ImmersivePurpleDark, ImmersiveLilac)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = "GameArena Logo",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "GAMEARENA BD",
                            color = TextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Tournaments • Digital Esports Passports • Instant BDT Payouts",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Simulated SMS Push Notification Banner
            item {
                AnimatedVisibility(
                    visible = otpBannerMessage != null,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    if (otpBannerMessage != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .clickable {
                                    if (generatedOtp.isNotBlank()) {
                                        otpCodeInput = generatedOtp
                                    }
                                }
                                .testTag("banner_simulated_sms"),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A2F)),
                            border = BorderStroke(1.dp, NeonEmerald),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PhoneAndroid,
                                    contentDescription = "SMS Received",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "NEW SMS: GameArena BD",
                                        color = NeonEmerald,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = otpBannerMessage,
                                        color = TextPrimary,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Tap here to auto-fill OTP ($generatedOtp)",
                                        color = NeonCyan,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                IconButton(
                                    onClick = onDismissOtpBanner,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss",
                                        tint = TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Error Banner
            item {
                AnimatedVisibility(
                    visible = errorMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (errorMessage != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp)
                                .testTag("banner_auth_error"),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF3B1E22)),
                            border = BorderStroke(1.dp, NeonRose),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ErrorOutline,
                                    contentDescription = "Error",
                                    tint = NeonRose,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = errorMessage,
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Main Auth Container Box
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    colors = CardDefaults.cardColors(containerColor = ArenaSurfaceCard),
                    border = BorderStroke(1.dp, ArenaBorder),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Navigation Tabs (Login / Register / Phone OTP)
                        val tabIndex = when (authMode) {
                            "login" -> 0
                            "register" -> 1
                            "otp" -> 2
                            else -> 0
                        }

                        if (authMode != "forgot_password") {
                            TabRow(
                                selectedTabIndex = tabIndex,
                                containerColor = Color.Transparent,
                                contentColor = ImmersiveLilac,
                                divider = { HorizontalDivider(color = ArenaBorder) },
                                indicator = { tabPositions ->
                                    TabRowDefaults.SecondaryIndicator(
                                        Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                                        color = ImmersiveLilac,
                                        height = 3.dp
                                    )
                                }
                            ) {
                                Tab(
                                    selected = authMode == "login",
                                    onClick = { onSetAuthMode("login") },
                                    modifier = Modifier.testTag("auth_tab_login"),
                                    text = {
                                        Text(
                                            "Login",
                                            fontWeight = if (authMode == "login") FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    }
                                )
                                Tab(
                                    selected = authMode == "register",
                                    onClick = { onSetAuthMode("register") },
                                    modifier = Modifier.testTag("auth_tab_register"),
                                    text = {
                                        Text(
                                            "Register",
                                            fontWeight = if (authMode == "register") FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    }
                                )
                                Tab(
                                    selected = authMode == "otp",
                                    onClick = { onSetAuthMode("otp") },
                                    modifier = Modifier.testTag("auth_tab_otp"),
                                    text = {
                                        Text(
                                            "Phone OTP",
                                            fontWeight = if (authMode == "otp") FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp
                                        )
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // VIEW 1: LOGIN MODE
                        if (authMode == "login") {
                            Text(
                                text = "Sign In to Player Account",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Enter your Email, Username, or Bangladesh Phone",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Identifier Field
                            OutlinedTextField(
                                value = loginIdentifier,
                                onValueChange = { loginIdentifier = it },
                                label = { Text("Email, @Username, or Phone") },
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = ImmersiveLilac)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_login_identifier"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Password Field
                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it },
                                label = { Text("Password") },
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = ImmersiveLilac)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                        Icon(
                                            imageVector = if (showLoginPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = "Toggle password visibility",
                                            tint = TextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_login_password"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    onLogin(loginIdentifier, loginPassword)
                                }),
                                colors = outlinedTextFieldColors()
                            )

                            // Forgot Password Link
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { onSetAuthMode("forgot_password") },
                                    modifier = Modifier.testTag("btn_forgot_password")
                                ) {
                                    Text(
                                        text = "Forgot Password?",
                                        color = NeonCyan,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Sign In Button
                            Button(
                                onClick = { onLogin(loginIdentifier, loginPassword) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_submit_login"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ImmersiveLilac,
                                    contentColor = Color(0xFF2C1654)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF2C1654),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sign In to Arena",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // VIEW 2: REGISTER MODE
                        else if (authMode == "register") {
                            Text(
                                text = "Create Gamer Profile",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Register with Email & Password for Bangladesh Tournaments",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Full Name / Display Name
                            OutlinedTextField(
                                value = regDisplayName,
                                onValueChange = { regDisplayName = it },
                                label = { Text("Display Name / Full Name") },
                                placeholder = { Text("e.g. Arafat Hossain") },
                                leadingIcon = {
                                    Icon(Icons.Default.Badge, contentDescription = null, tint = ImmersiveLilac)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_reg_display_name"),
                                singleLine = true,
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Unique Username
                            val cleanUsername = regUsername.trim().lowercase().replace("@", "")
                            OutlinedTextField(
                                value = regUsername,
                                onValueChange = { regUsername = it.replace(" ", "_") },
                                label = { Text("Unique Username") },
                                placeholder = { Text("e.g. arafat_bd") },
                                leadingIcon = {
                                    Text("@", color = ImmersiveLilac, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.padding(start = 12.dp))
                                },
                                trailingIcon = {
                                    if (cleanUsername.length >= 3) {
                                        val isTaken = allProfiles.any { it.username.equals(cleanUsername, ignoreCase = true) }
                                        if (isTaken) {
                                            Text("TAKEN", color = NeonRose, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp))
                                        } else {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 8.dp)) {
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Available", tint = NeonEmerald, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("FREE", color = NeonEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_reg_username"),
                                singleLine = true,
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Email
                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it },
                                label = { Text("Email Address") },
                                placeholder = { Text("gamer@example.com") },
                                leadingIcon = {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = ImmersiveLilac)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_reg_email"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Phone (+880)
                            OutlinedTextField(
                                value = regPhone,
                                onValueChange = { regPhone = it },
                                label = { Text("Mobile Number (Bangladesh)") },
                                placeholder = { Text("+88017xxxxxxxx") },
                                leadingIcon = {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = ImmersiveLilac)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_reg_phone"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Password
                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it },
                                label = { Text("Password (min 6 chars)") },
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = ImmersiveLilac)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                        Icon(
                                            imageVector = if (showRegPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = null,
                                            tint = TextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_reg_password"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Confirm Password
                            OutlinedTextField(
                                value = regConfirmPassword,
                                onValueChange = { regConfirmPassword = it },
                                label = { Text("Confirm Password") },
                                leadingIcon = {
                                    Icon(Icons.Default.Key, contentDescription = null, tint = ImmersiveLilac)
                                },
                                visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_reg_confirm_password"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Auto-generated ID badge info
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ArenaSurfaceElevated)
                                    .padding(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Shield, contentDescription = null, tint = NeonEmerald, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "A unique Esports Player ID (e.g. GA-BDxxx) will be assigned automatically.",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Submit Registration Button
                            Button(
                                onClick = {
                                    onRegister(
                                        regDisplayName,
                                        regUsername,
                                        regEmail,
                                        regPhone,
                                        regPassword,
                                        regConfirmPassword
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_submit_register"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ImmersiveLilac,
                                    contentColor = Color(0xFF2C1654)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF2C1654),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Create Esports Account",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // VIEW 3: PHONE OTP AUTHENTICATION
                        else if (authMode == "otp") {
                            Text(
                                text = "Instant Phone / SMS Login",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Receive a 6-digit OTP code to verify your Bangladesh phone",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Phone Field with Send OTP button
                            OutlinedTextField(
                                value = otpPhone,
                                onValueChange = { otpPhone = it },
                                label = { Text("Phone Number (+880)") },
                                leadingIcon = {
                                    Icon(Icons.Default.Phone, contentDescription = null, tint = ImmersiveLilac)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_otp_phone"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (otpCooldown > 0) "Resend available in ${otpCooldown}s" else "Standard BD SMS carrier rates apply",
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )

                                OutlinedButton(
                                    onClick = {
                                        onSendOtp(otpPhone)
                                        otpCooldown = 60
                                    },
                                    enabled = otpCooldown == 0 && otpPhone.isNotBlank(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonCyan),
                                    border = BorderStroke(1.dp, if (otpCooldown == 0) NeonCyan else ArenaBorder),
                                    modifier = Modifier.testTag("btn_send_otp")
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (generatedOtp.isNotBlank()) "Resend OTP" else "Send OTP",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // 6-digit OTP Code Input
                            OutlinedTextField(
                                value = otpCodeInput,
                                onValueChange = {
                                    if (it.length <= 6) otpCodeInput = it
                                },
                                label = { Text("6-Digit Verification Code") },
                                placeholder = { Text("e.g. 784920") },
                                leadingIcon = {
                                    Icon(Icons.Default.Key, contentDescription = null, tint = NeonEmerald)
                                },
                                trailingIcon = {
                                    if (generatedOtp.isNotBlank() && otpCodeInput != generatedOtp) {
                                        TextButton(onClick = { otpCodeInput = generatedOtp }) {
                                            Text("Auto-fill", color = NeonCyan, fontSize = 11.sp)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_otp_code"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            // Verify Button
                            Button(
                                onClick = { onVerifyOtp(otpPhone, otpCodeInput) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_verify_otp"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonEmerald,
                                    contentColor = Color(0xFF003919)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isLoading && otpCodeInput.length == 6
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF003919),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Verify OTP & Enter Arena",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // VIEW 4: FORGOT PASSWORD
                        else if (authMode == "forgot_password") {
                            Text(
                                text = "Reset Password",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Enter your Email or Username to set a new password",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = forgotIdentifier,
                                onValueChange = { forgotIdentifier = it },
                                label = { Text("Email, @Username, or Phone") },
                                leadingIcon = {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = ImmersiveLilac)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_forgot_identifier"),
                                singleLine = true,
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = forgotNewPassword,
                                onValueChange = { forgotNewPassword = it },
                                label = { Text("New Password (min 6 chars)") },
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = ImmersiveLilac)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showForgotPass = !showForgotPass }) {
                                        Icon(
                                            imageVector = if (showForgotPass) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                            contentDescription = null,
                                            tint = TextMuted
                                        )
                                    }
                                },
                                visualTransformation = if (showForgotPass) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_forgot_new_pass"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = forgotConfirmPassword,
                                onValueChange = { forgotConfirmPassword = it },
                                label = { Text("Confirm New Password") },
                                leadingIcon = {
                                    Icon(Icons.Default.Key, contentDescription = null, tint = ImmersiveLilac)
                                },
                                visualTransformation = if (showForgotPass) VisualTransformation.None else PasswordVisualTransformation(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_forgot_confirm_pass"),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                colors = outlinedTextFieldColors()
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = {
                                    onResetPassword(forgotIdentifier, forgotNewPassword, forgotConfirmPassword)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("btn_submit_reset_pass"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ImmersiveLilac,
                                    contentColor = Color(0xFF2C1654)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color(0xFF2C1654),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "Update Password",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            TextButton(
                                onClick = { onSetAuthMode("login") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("btn_back_to_login")
                            ) {
                                Text("Back to Sign In", color = TextSecondary, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Quick Demo Accounts Switcher (1-Tap instant access)
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "DEMO ESPORTS PROFILES (1-TAP TEST SIGN IN)",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = ArenaSurfaceDark),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ArenaBorder)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            allProfiles.take(4).forEachIndexed { idx, prof ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onDemoLogin(prof.id) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(ImmersivePurpleDark),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = (prof.display_name ?: prof.username).take(1).uppercase(),
                                                color = ImmersiveLilac,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = prof.display_name ?: prof.username,
                                                color = TextPrimary,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${prof.player_id} • @${prof.username} • 🇧🇩",
                                                color = TextMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = { onDemoLogin(prof.id) },
                                        shape = RoundedCornerShape(6.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ImmersiveLilac),
                                        border = BorderStroke(1.dp, ArenaBorder)
                                    ) {
                                        Text("Log In", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                if (idx < 3) {
                                    HorizontalDivider(
                                        color = ArenaBorder.copy(alpha = 0.4f),
                                        modifier = Modifier.padding(vertical = 2.dp)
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
private fun outlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ImmersiveLilac,
    unfocusedBorderColor = ArenaBorder,
    focusedLabelColor = ImmersiveLilac,
    unfocusedLabelColor = TextMuted,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = ImmersiveLilac,
    focusedContainerColor = ArenaSurfaceElevated,
    unfocusedContainerColor = ArenaSurfaceCard
)
