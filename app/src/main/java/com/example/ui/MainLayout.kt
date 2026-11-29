package com.example.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.theme.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.R
import java.text.SimpleDateFormat
import java.util.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import java.io.File
import java.io.FileOutputStream
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.core.content.ContextCompat
import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import com.example.util.GoogleAuthHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch


@Composable
fun YmytApp(viewModel: AppViewModel) {
    val currentRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var showIntroSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser != null && currentRole is AppViewModel.UserRole.LoggedOut) {
            viewModel.verifySignedInCoachAndEnter {
                GoogleAuthHelper.signOut(credentialManager, scope)
            }
        }
    }

    if (showIntroSplash) {
        BackHandler {
            showIntroSplash = false
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        AnimatedContent(
            targetState = showIntroSplash,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            },
            label = "intro_splash_switch"
        ) { isShowingSplash ->
            if (isShowingSplash) {
                IntroSplashView(
                    onFinish = { showIntroSplash = false }
                )
            } else {
                AnimatedContent(
                    targetState = currentRole,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                    },
                    label = "role_switch"
                ) { role ->
                    when (role) {
                        is AppViewModel.UserRole.LoggedOut -> {
                            LoginScreen(
                                viewModel = viewModel,
                                onReplayIntro = { showIntroSplash = true }
                            )
                        }
                        is AppViewModel.UserRole.Coach -> {
                            key(role.uid) {
                                CoachDashboard(
                                    viewModel = viewModel,
                                    coachEmail = role.email,
                                    isPrimaryCoach = role.isPrimary
                                )
                            }
                        }
                        is AppViewModel.UserRole.Parent -> {
                            ParentPortal(viewModel, role.student)
                        }
                        is AppViewModel.UserRole.Child -> {
                            ChildPortal(viewModel, role.student)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 1. LOGIN SCREEN
// ==========================================
@Composable
fun LoginScreen(
    viewModel: AppViewModel,
    onReplayIntro: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    // 0: Coach, 1: Parent, 2: Child ("Юный Чемпион")
    var selectedRoleTab by remember { mutableStateOf(0) }
    var isGoogleSignInLoading by remember { mutableStateOf(false) }
    var phone by remember { mutableStateOf("") }
    var parentPassword by remember { mutableStateOf("") }
    var childInput by remember { mutableStateOf("") }
    var childPassword by remember { mutableStateOf("") }
    var showRegistrationDialog by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    val loginError by viewModel.loginError.collectAsStateWithLifecycle()
    val isCoachAuthLoading by viewModel.isCoachAuthLoading.collectAsStateWithLifecycle()

    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val appLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val clubAddress by viewModel.clubAddress.collectAsStateWithLifecycle()
    val contactPhone by viewModel.contactPhone.collectAsStateWithLifecycle()
    val tuitionFee by viewModel.tuitionFee.collectAsStateWithLifecycle()
    val schedule by viewModel.schedule.collectAsStateWithLifecycle()

    val activity = context as? Activity
    BackHandler {
        if (showScheduleDialog) {
            showScheduleDialog = false
        } else if (showRegistrationDialog) {
            showRegistrationDialog = false
        } else {
            activity?.finishAffinity()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header - Premium Cinematic Brand Cover
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
        ) {
            // Background Artwork
            Image(
                painter = painterResource(id = R.drawable.img_ymyt_hero_cover_1787166298434),
                contentDescription = "YMYT Club Cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Dynamic Dark Gradient & Tint Overlay for Maximum Readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0B132B).copy(alpha = 0.65f),
                                Color(0xFF1E3A8A).copy(alpha = 0.88f),
                                Color(0xFF0F172A)
                            )
                        )
                    )
            )

            // Top Controls (Language & Theme)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.clickable {
                        viewModel.toggleAppLanguage()
                        TaekwondoAudioService.playClickSound()
                    }
                ) {
                    Text(
                        text = if (appLang == AppLanguage.KG) "🇰🇬 KG" else "🇷🇺 RU",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }

                IconButton(
                    onClick = { viewModel.toggleDarkMode() },
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = "Сменить тему оформления",
                        tint = if (isDarkMode) Color(0xFFFFD54F) else Color.White
                    )
                }
            }

            // Content Overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 32.dp, bottom = 20.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Dynamic Taekwondo WT Red & Blue Club Emblem with Glow Halo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(108.dp)
                ) {
                    // Outer Blue & Red Yin-Yang / Taegeuk Aura
                    Box(
                        modifier = Modifier
                            .size(106.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.sweepGradient(
                                    listOf(
                                        Color(0xFFE11D48), // Crimson Red (Hong)
                                        Color(0xFFFFD700), // Gold
                                        Color(0xFF1D4ED8), // Royal Blue (Cheong)
                                        Color(0xFF38BDF8), // Cyan
                                        Color(0xFFE11D48)
                                    )
                                )
                            )
                    )
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF0F172A),
                        border = BorderStroke(2.5.dp, Color.White.copy(alpha = 0.9f)),
                        shadowElevation = 16.dp,
                        modifier = Modifier.size(96.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_ymyt_taekwondo_logo_1787945750092),
                            contentDescription = "YMYT Taekwondo Club Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Official WT Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFFD700).copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⭐️ WORLD TAEKWONDO WT • КЫРГЫЗСТАН 🇰🇬",
                            color = Color(0xFFFFE082),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "🥋 YMYT CLUB",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "СПОРТИВНЫЙ КЛУБ • ТОКМОК",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Surface(
                    color = Color.Black.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier.clickable { showScheduleDialog = true }
                ) {
                    Text(
                        text = "📍 $clubAddress",
                        color = Color(0xFFFDE68A),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Дисциплина • Уважение • Путь чемпиона 🏆",
                    color = Color(0xFF93C5FD),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Role Selector Row - High Density Rounded 3-Tabs (Coach, Parent, Child)
        Row(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { selectedRoleTab = 0; viewModel.logout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedRoleTab == 0) PrimaryBlue else Color.Transparent,
                    contentColor = if (selectedRoleTab == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text(
                    text = if (appLang == AppLanguage.KG) "Сабомним" else "Тренер",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Button(
                onClick = { selectedRoleTab = 1; viewModel.logout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedRoleTab == 1) PrimaryBlue else Color.Transparent,
                    contentColor = if (selectedRoleTab == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text(
                    text = if (appLang == AppLanguage.KG) "Ата-эне" else "Родитель",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Button(
                onClick = { selectedRoleTab = 2; viewModel.logout() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedRoleTab == 2) Color(0xFF10B981) else Color.Transparent,
                    contentColor = if (selectedRoleTab == 2) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Text(
                    text = if (appLang == AppLanguage.KG) "Чемпион 🥋" else "Чемпион 🥋",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Input Form Card
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(bottom = 24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = when (selectedRoleTab) {
                        0 -> if (appLang == AppLanguage.KG) "Машыктыруучунун кирүүсү 🥋" else "Вход для главного тренера 🥋"
                        1 -> if (appLang == AppLanguage.KG) "Ата-энелердин кирүүсү 👨‍👩‍👧" else "Вход для родителей 👨‍👩‍👧"
                        else -> if (appLang == AppLanguage.KG) "Жаш чемпиондун кирүүсү 🏆" else "Вход для юного чемпиона 🏆"
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))

                when (selectedRoleTab) {
                    0 -> {
                        // Coach Tab: Strictly locked to the 2 authorized coaches via Google Sign-In + Firestore rules
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (appLang == AppLanguage.KG) {
                                        "🔐 Машыктыруучуларга гана (2 орун)"
                                    } else {
                                        "🔐 Только для 2 тренеров клуба"
                                    },
                                    color = Color(0xFF1E3A8A),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (appLang == AppLanguage.KG) {
                                        "Кирүү 2 ыйгарым укуктуу машыктыруучунун Google аккаунту аркылуу гана иштейт. Ата-энелер жана спортчулар бул бөлүмгө кире алышпайт."
                                    } else {
                                        "Вход открыт только для 2 подтверждённых Google-аккаунтов тренеров YMYT. Родители и ученики пользуются своими вкладками справа."
                                    },
                                    color = Color(0xFF1E40AF),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                    1 -> {
                        // Parent Tab
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text(if (appLang == AppLanguage.KG) "Ата-эненин телефон номери" else "Номер телефона родителя") },
                            placeholder = { Text("0555112233") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = PrimaryBlue) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                focusedLabelColor = PrimaryBlue,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = parentPassword,
                            onValueChange = { parentPassword = it },
                            label = { Text(if (appLang == AppLanguage.KG) "Сыр сөз" else "Пароль") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBlue) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                focusedLabelColor = PrimaryBlue,
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                    2 -> {
                        // Child Tab
                        OutlinedTextField(
                            value = childInput,
                            onValueChange = { childInput = it },
                            label = { Text(if (appLang == AppLanguage.KG) "Окуучунун аты же тел номери" else "Имя ученика или телефон родителя") },
                            placeholder = { Text("Например: Алихан или 0555112233") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF10B981)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF10B981),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                focusedLabelColor = Color(0xFF10B981),
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = childPassword,
                            onValueChange = { childPassword = it },
                            label = { Text(if (appLang == AppLanguage.KG) "Сыр сөз (же бош калтырыңыз)" else "Пароль (или '123' / 'tkd')") },
                            placeholder = { Text("123") },
                            leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = Color(0xFF10B981)) },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF10B981),
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                                focusedLabelColor = Color(0xFF10B981),
                                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = loginError ?: "",
                        color = Color(0xFFEF4444),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        when (selectedRoleTab) {
                            0 -> {
                                isGoogleSignInLoading = true
                                viewModel.clearLoginError()
                                GoogleAuthHelper.onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isGoogleSignInLoading = false
                                        viewModel.verifySignedInCoachAndEnter {
                                            GoogleAuthHelper.signOut(credentialManager, scope)
                                        }
                                    },
                                    onAuthError = { msg ->
                                        isGoogleSignInLoading = false
                                        viewModel.setLoginError(msg)
                                    },
                                    scope = scope,
                                    onAuthCancelled = {
                                        isGoogleSignInLoading = false
                                    }
                                )
                            }
                            1 -> viewModel.loginAsParent(phone, parentPassword)
                            2 -> viewModel.loginAsChild(childInput, childPassword)
                        }
                    },
                    enabled = !(selectedRoleTab == 0 && (isGoogleSignInLoading || isCoachAuthLoading)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag(if (selectedRoleTab == 0) "coach_google_signin_button" else "login_submit_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selectedRoleTab == 2) Color(0xFF10B981) else Color(0xFF1565C0)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (selectedRoleTab == 0 && (isGoogleSignInLoading || isCoachAuthLoading)) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Проверка доступа...",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        if (selectedRoleTab == 0) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = when (selectedRoleTab) {
                                0 -> if (appLang == AppLanguage.KG) "Google аркылуу кирүү (Машыктыруучу)" else "Войти через Google (Тренер)"
                                2 -> "Войти как Чемпион 🏆"
                                else -> "Войти"
                            },
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                when (selectedRoleTab) {
                    0 -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "🛡️ Доступ проверяется на сервере по белому списку 2 тренеров",
                            color = Color(0xFF64748B),
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    1 -> {
                        Spacer(modifier = Modifier.height(12.dp))
                        TextButton(
                            onClick = { showRegistrationDialog = true }
                        ) {
                            Text(
                                text = "Зарегистрировать нового ученика 🥋",
                                color = Color(0xFF1565C0),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        TextButton(
                            onClick = {
                                val message = "Здравствуйте, тренер! Мне нужна помощь с входом в личный кабинет родителя YMYT CLUB."
                                val url = "https://api.whatsapp.com/send?phone=996508999878&text=" + java.net.URLEncoder.encode(message, "UTF-8")
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                } catch (e: Exception) {
                                    Toast.makeText(context, "WhatsApp не установлен", Toast.LENGTH_SHORT).show()
                                }
                            }
                        ) {
                            Text(
                                text = "Забыли пароль? Написать тренеру 💬",
                                color = Color(0xFF64748B),
                                fontSize = 12.sp
                            )
                        }
                    }
                    2 -> {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Быстрый тест: Алихан",
                                color = Color(0xFF64748B),
                                fontSize = 11.5.sp
                            )
                            TextButton(
                                onClick = {
                                    childInput = "Алихан"
                                    childPassword = "123"
                                    viewModel.loginAsChild("Алихан", "123")
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Войти (Алихан) ⚡",
                                    color = Color(0xFF10B981),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(bottom = 12.dp)
                .clickable { showScheduleDialog = true }
                .testTag("login_open_schedule_card"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F2147)),
            border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📅 Расписание, адрес и прайс-лист",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Токмок ($clubAddress) • Искра • ${tuitionFee.toInt()} сом/мес",
                        color = Color(0xFF93C5FD),
                        fontSize = 11.5.sp
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Открыть расписание",
                    tint = Color(0xFFFBBF24)
                )
            }
        }

        if (onReplayIntro != null) {
            TextButton(
                onClick = onReplayIntro,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleOutline,
                    contentDescription = null,
                    tint = Color(0xFF1565C0),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "🎬 Посмотреть интро-видео YMYT TEAM",
                    color = Color(0xFF1565C0),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp
                )
            }
        }
    }

    if (showScheduleDialog) {
        ClubScheduleAndAddressDialog(
            scheduleList = schedule,
            clubAddress = clubAddress,
            contactPhone = contactPhone,
            tuitionFee = tuitionFee.toInt(),
            onDismiss = { showScheduleDialog = false }
        )
    }

    if (showRegistrationDialog) {
        RegisterStudentDialog(
            onDismiss = { showRegistrationDialog = false },
            onSave = { newStudent ->
                viewModel.addOrUpdateStudent(newStudent)
                showRegistrationDialog = false
                // Automatically log in the parent after successful registration
                viewModel.loginAsParent(newStudent.parentPhone, newStudent.parentPassword)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterStudentDialog(
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var parentName by remember { mutableStateOf("") }
    var parentPhone by remember { mutableStateOf("") }
    var parentPassword by remember { mutableStateOf("1234") }
    var belt by remember { mutableStateOf("Белый") }
    var achievements by remember { mutableStateOf("") }
    var injuries by remember { mutableStateOf("") }

    val belts = listOf("Белый", "Бело-желтый", "Жёлтый", "Желто-зеленый", "Зелёный", "Зелено-синий", "Синий", "Сине-красный", "Красный", "Красно-черный", "1 Дан", "2 Дан", "3 Дан")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Регистрация ученика 🥋", color = Color(0xFF1565C0), fontWeight = FontWeight.Bold, fontSize = 20.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Заполните данные для создания личного кабинета. Профиль ученика будет сохранен в Firebase Cloud Database ☁️.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ФИО Спортсмена *") },
                    placeholder = { Text("Иванов Иван") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Возраст (лет) *") },
                    placeholder = { Text("10") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Text("Выбор пояса:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(belts) { b ->
                        FilterChip(
                            selected = belt == b,
                            onClick = { belt = b },
                            label = { Text(b, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Имя родителя *") },
                    placeholder = { Text("Иван Петрович") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it },
                    label = { Text("Телефон родителя (логин) *") },
                    placeholder = { Text("0555112233") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = parentPassword,
                    onValueChange = { parentPassword = it },
                    label = { Text("Пароль для входа *") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = achievements,
                    onValueChange = { achievements = it },
                    label = { Text("Достижения (необязательно)") },
                    placeholder = { Text("Участник соревнований...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = injuries,
                    onValueChange = { injuries = it },
                    label = { Text("Травмы / Противопоказания (если есть)") },
                    placeholder = { Text("Нет") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(4.dp))
                
                Surface(
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("☁️", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Интеграция с Firebase: профиль ученика будет сохранен в облачном хранилище в реальном времени.",
                            fontSize = 11.sp,
                            color = Color(0xFF1E40AF),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && parentPhone.isNotBlank() && parentPassword.isNotBlank()) {
                        onSave(
                            StudentEntity(
                                name = name.trim(),
                                age = age.toIntOrNull() ?: 0,
                                belt = belt,
                                parentName = parentName.trim(),
                                parentPhone = parentPhone.trim(),
                                parentPassword = parentPassword.trim(),
                                isSubscriptionPaid = true,
                                subscriptionPaidDate = System.currentTimeMillis(),
                                achievements = achievements.trim(),
                                notes = "",
                                injuries = if (injuries.isBlank()) "Нет" else injuries.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                shape = RoundedCornerShape(10.dp),
                enabled = name.isNotBlank() && parentPhone.isNotBlank() && parentPassword.isNotBlank()
            ) {
                Text("Зарегистрировать", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color.Gray)
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

// ==========================================
// FEATURE HEADER BANNER COMPONENT
// ==========================================
@Composable
fun FeatureHeaderBanner(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeText: String? = null,
    badgeColor: Color = PrimaryBlue
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            badgeColor.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, badgeColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.2.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (badgeText != null) {
                Surface(
                    color = badgeColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CoachHubSubTabBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            itemsIndexed(options) { index, title ->
                val isSelected = index == selectedIndex
                Surface(
                    onClick = { onSelect(index) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    )
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CoachSparringToolsHub(
    onOpenTimer: () -> Unit,
    onOpenReflex: () -> Unit,
    onOpenBracket: () -> Unit,
    onOpenProtocol: () -> Unit,
    onOpenKyorugiProgram: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Спарринг-инструменты WT 🥋",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "3-месячный план, таймеры раундов, тесты реакции, турнирные сетки и протоколы",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        CoachQuickToolActionCard(
            title = "3-месячный план Кёруги (12 недель) 🥋",
            subtitle = "12 недель · Пн/Ср/Пт · 2 часа · Две группы (5-8 лет и от 8 лет) · Видео-чекпоинты",
            icon = Icons.Default.DateRange,
            color = Color(0xFFDC2626),
            onClick = onOpenKyorugiProgram
        )

        CoachQuickToolActionCard(
            title = "Интервальный секундомер WT ⏱️",
            subtitle = "Раунды 1:00, 1:30, 2:00, интервалы отдыха и гонг",
            icon = Icons.Default.Timer,
            color = Color(0xFF10B981),
            onClick = onOpenTimer
        )

        CoachQuickToolActionCard(
            title = "Тест скорости & реакции ⚡",
            subtitle = "Замер времени реакции бойца на удар в миллисекундах",
            icon = Icons.Default.FlashOn,
            color = Color(0xFFF43F5E),
            onClick = onOpenReflex
        )

        CoachQuickToolActionCard(
            title = "Турнирная сетка WT 🥊",
            subtitle = "Олимпийская система жеребьевки на 4, 8 или 16 участников",
            icon = Icons.Default.SportsMartialArts,
            color = Color(0xFF2563EB),
            onClick = onOpenBracket
        )

        CoachQuickToolActionCard(
            title = "Судейский протокол боя 📋",
            subtitle = "Фиксация баллов, нарушений Камджом и раундов",
            icon = Icons.Default.SportsKabaddi,
            color = Color(0xFF0284C7),
            onClick = onOpenProtocol
        )
    }
}

@Composable
fun CoachAthletesToolsHub(
    onOpenCertificates: () -> Unit,
    onOpenFinancials: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Сертификация & Финансы 📜",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Печать официальных клубных сертификатов и контроль взносов",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        CoachQuickToolActionCard(
            title = "Генератор клубных дипломов 📜",
            subtitle = "Оформление дипломов и сертификатов на пояса (гып / дан)",
            icon = Icons.Default.CardMembership,
            color = Color(0xFFA855F7),
            onClick = onOpenCertificates
        )

        CoachQuickToolActionCard(
            title = "Контроль абонементов и взносов 💳",
            subtitle = "Статус оплат учеников и отправка напоминаний родителям в WhatsApp",
            icon = Icons.Default.AccountBalanceWallet,
            color = Color(0xFF10B981),
            onClick = onOpenFinancials
        )

        Spacer(modifier = Modifier.height(88.dp))
    }
}

@Composable
fun CoachAcademyToolsHub(
    onOpenGlossary: () -> Unit,
    onOpenPoomsae: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Академия тхэквондо 🥋",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Корейская терминология, команды Сабомнима и атлас формальных комплексов",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        CoachQuickToolActionCard(
            title = "Корейская терминология 🇰🇷",
            subtitle = "Команды в додянге, счёт 1-10, названия ударов и блоков с переводом",
            icon = Icons.Default.Translate,
            color = Color(0xFF38BDF8),
            onClick = onOpenGlossary
        )

        CoachQuickToolActionCard(
            title = "Атлас Пхумсэ (Тэгук 1-8 Чан) 🥋",
            subtitle = "Пошаговая схема стоек, ударов и критериев судейства WT",
            icon = Icons.Default.MenuBook,
            color = Color(0xFFFFD700),
            onClick = onOpenPoomsae
        )
    }
}

@Composable
fun CoachQuickToolActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ==========================================
// 2. COACH DASHBOARD & TABS
// ==========================================
@Composable
fun CoachDashboard(
    viewModel: AppViewModel,
    coachEmail: String = "",
    isPrimaryCoach: Boolean = false
) {
    var selectedTab by remember { mutableStateOf(0) }
    var trainingSubTab by remember { mutableStateOf(0) }
    var athletesSubTab by remember { mutableStateOf(0) }
    var studentsSubTab by remember { mutableStateOf(0) }
    var academySubTab by remember { mutableStateOf(0) }
    var clubSubTab by remember { mutableStateOf(0) }

    val appLang by viewModel.appLanguage.collectAsStateWithLifecycle()
    val tabs = if (appLang == AppLanguage.KG) {
        listOf("Машыгуу 🥋", "Спортчулар 👥", "ИИ Сабомним 🤖", "Клуб 📢", "Орнотуулар ⚙️")
    } else {
        listOf("Занятие 🥋", "Спортсмены 👥", "ИИ Сабомним 🤖", "Клуб 📢", "Настройки ⚙️")
    }
    val icons = listOf(
        Icons.Default.SportsMartialArts,
        Icons.Default.People,
        Icons.Default.SmartToy,
        Icons.Default.Campaign,
        Icons.Default.Settings
    )

    val syncState by viewModel.syncStatus.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val attendance by viewModel.attendanceForSelectedDate.collectAsStateWithLifecycle()
    val plan by viewModel.trainingPlanForSelectedDate.collectAsStateWithLifecycle()
    val schedule by viewModel.schedule.collectAsStateWithLifecycle()
    val clubAddress by viewModel.clubAddress.collectAsStateWithLifecycle()
    val contactPhone by viewModel.contactPhone.collectAsStateWithLifecycle()
    val tuitionFee by viewModel.tuitionFee.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val presentCount = attendance.count { it.isPresent }
    val totalCount = students.size

    var showBracketDialog by remember { mutableStateOf(false) }
    var showWhatsAppReportDialog by remember { mutableStateOf(false) }
    var showScoreboardDialog by remember { mutableStateOf(false) }
    var showKoreanGlossaryDialog by remember { mutableStateOf(false) }
    var showPoomsaeGuideDialog by remember { mutableStateOf(false) }
    var showReflexSpeedDialog by remember { mutableStateOf(false) }
    var showIntervalTimerDialog by remember { mutableStateOf(false) }
    var showCertificatesDialog by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showFinancialsDialog by remember { mutableStateOf(false) }
    var showSparringProtocolDialog by remember { mutableStateOf(false) }
    var showKyorugiProgramDialog by remember { mutableStateOf(false) }
    var showTuitionReminderStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }

    val activity = context as? Activity
    BackHandler {
        if (showExitDialog) {
            showExitDialog = false
        } else if (showKyorugiProgramDialog) {
            showKyorugiProgramDialog = false
        } else if (showBracketDialog) {
            showBracketDialog = false
        } else if (showWhatsAppReportDialog) {
            showWhatsAppReportDialog = false
        } else if (showScoreboardDialog) {
            showScoreboardDialog = false
        } else if (showKoreanGlossaryDialog) {
            showKoreanGlossaryDialog = false
        } else if (showPoomsaeGuideDialog) {
            showPoomsaeGuideDialog = false
        } else if (showReflexSpeedDialog) {
            showReflexSpeedDialog = false
        } else if (showIntervalTimerDialog) {
            showIntervalTimerDialog = false
        } else if (showCertificatesDialog) {
            showCertificatesDialog = false
        } else if (showCalendarDialog) {
            showCalendarDialog = false
        } else if (showFinancialsDialog) {
            showFinancialsDialog = false
        } else if (showSparringProtocolDialog) {
            showSparringProtocolDialog = false
        } else if (showTuitionReminderStudent != null) {
            showTuitionReminderStudent = null
        } else if (selectedTab != 0) {
            selectedTab = 0
        } else {
            showExitDialog = true
        }
    }

    val currentPlan = plan
    val planSummary = remember(currentPlan) {
        if (currentPlan == null) {
            "Разминка • Техника"
        } else {
            val list = mutableListOf<String>()
            if (currentPlan.warmup > 0) list.add("Разминка")
            if (currentPlan.technique > 0) list.add("Техника")
            if (currentPlan.sparring > 0) list.add("Спарринг")
            if (currentPlan.poomsae > 0) list.add("Пхумсэ")
            if (list.isEmpty()) {
                "Разминка • Техника"
            } else {
                list.take(2).joinToString(" • ")
            }
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderGlassGradient)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = BorderStroke(2.dp, Brush.sweepGradient(listOf(Color(0xFFE11D48), Color(0xFF1D4ED8), Color(0xFFE11D48)))),
                                shadowElevation = 6.dp,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_ymyt_taekwondo_logo_1787945750092),
                                    contentDescription = "YMYT WT Emblem",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "YMYT TEAM",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 0.8.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = ChampionGold.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(6.dp),
                                        border = BorderStroke(0.8.dp, ChampionGoldBright.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = "WT PRO",
                                            color = ChampionGoldBright,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "ТОКМОК • WORLD TAEKWONDO",
                                    color = Color.White.copy(alpha = 0.82f),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier.clickable {
                                    viewModel.toggleAppLanguage()
                                    TaekwondoAudioService.playClickSound()
                                }
                            ) {
                                Text(
                                    text = if (appLang == AppLanguage.KG) "🇰🇬 KG" else "🇷🇺 RU",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                modifier = Modifier.clickable {
                                    viewModel.triggerManualSync()
                                    Toast.makeText(context, "Авто-синхронизация и оффлайн бэкап активны 🛡️", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val statusText = when (syncState) {
                                        is FirestoreSync.SyncState.Idle -> "Облако ✔"
                                        is FirestoreSync.SyncState.Syncing -> "Синхр..."
                                        is FirestoreSync.SyncState.Success -> "Облако ✔"
                                        is FirestoreSync.SyncState.Error -> "Оффлайн (Save)"
                                    }
                                    Icon(
                                        imageVector = if (syncState is FirestoreSync.SyncState.Error) Icons.Default.CloudOff else Icons.Default.CloudUpload,
                                        contentDescription = null,
                                        tint = if (syncState is FirestoreSync.SyncState.Error) Color(0xFFFDE047) else Color(0xFF6EE7B7),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = statusText,
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Quick Whistle Button for Coach during training
                            Surface(
                                onClick = {
                                    TaekwondoAudioService.playDoubleWhistle()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFD97706),
                                shadowElevation = 2.dp,
                                border = BorderStroke(1.dp, Color(0xFFFBBF24))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Campaign,
                                        contentDescription = "Свисток тренера",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Свисток 📢",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            // Theme toggle - distinct styled control for Day/Night mode
                            Surface(
                                onClick = { viewModel.toggleDarkMode(!isDarkMode) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDarkMode) Color(0xFF1E293B) else Color.White.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, if (isDarkMode) Color(0xFFFFD54F).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Сменить тему оформления",
                                        tint = if (isDarkMode) Color(0xFFFFD54F) else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (appLang == AppLanguage.KG) (if (isDarkMode) "Күн" else "Түн") else (if (isDarkMode) "День" else "Ночь"),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Standalone Logout button clearly separated with prominent exit styling
                            Surface(
                                onClick = { showExitDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFDC2626),
                                shadowElevation = 2.dp,
                                border = BorderStroke(1.dp, Color(0xFFF87171))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ExitToApp,
                                        contentDescription = "Выйти из аккаунта",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (appLang == AppLanguage.KG) "Чыгуу" else "Выход",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Stats Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
                            .padding(vertical = 8.dp, horizontal = 6.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (appLang == AppLanguage.KG) "КЕЛДИ 👥" else "ПРИШЛО 👥",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$presentCount / $totalCount",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(Color.White.copy(alpha = 0.25f))
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (appLang == AppLanguage.KG) "ПЛАН 📋" else "ПЛАН 📋",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = planSummary,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(22.dp)
                                .background(Color.White.copy(alpha = 0.25f))
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (appLang == AppLanguage.KG) "АБАЛ ⚡" else "СТАТУС ⚡",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (appLang == AppLanguage.KG) (if (presentCount > 0) "Машыгуу өтүп жатат 🟢" else "Күтүлүүдө ⏳") else (if (presentCount > 0) "Идёт тренировка 🟢" else "Ожидание ⏳"),
                                color = if (presentCount > 0) Color(0xFF6EE7B7) else Color(0xFFFDE68A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color(0xFF0F172A),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        val tabScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.05f else 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "coach_tab_scale"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .scale(tabScale)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) Brush.verticalGradient(
                                        listOf(Color(0xFF2563EB).copy(alpha = 0.35f), Color(0xFF1D4ED8).copy(alpha = 0.15f))
                                    ) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.dp,
                                    color = if (isSelected) Color(0xFFFFD700).copy(alpha = 0.6f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .bounceClick { selectedTab = index }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icons[index],
                                contentDescription = title,
                                tint = if (isSelected) Color(0xFFFFD700) else Color(0xFF94A3B8),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = title.substringBefore(" "),
                                color = if (isSelected) Color.White else Color(0xFF94A3B8),
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width / 3 } + fadeIn(animationSpec = tween(220)))
                            .togetherWith(slideOutHorizontally { width -> -width / 3 } + fadeOut(animationSpec = tween(220)))
                    } else {
                        (slideInHorizontally { width -> -width / 3 } + fadeIn(animationSpec = tween(220)))
                            .togetherWith(slideOutHorizontally { width -> width / 3 } + fadeOut(animationSpec = tween(220)))
                    }
                },
                label = "CoachTabTransition"
            ) { targetTab ->
                when (targetTab) {
                    0 -> {
                        // ХАБ 1: ТРЕНИРОВКА & СПАРРИНГ
                        Column(modifier = Modifier.fillMaxSize()) {
                            CoachHubSubTabBar(
                                options = if (appLang == AppLanguage.KG) {
                                    listOf("Катышуу 👥", "План 📋", "Табло Кёруги 🥊", "Спарринг куралдары ⏱️")
                                } else {
                                    listOf("Посещаемость 👥", "План занятия 📋", "Табло Кёруги 🥊", "Спарринг-инструменты ⏱️")
                                },
                                selectedIndex = trainingSubTab,
                                onSelect = { trainingSubTab = it }
                            )
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when (trainingSubTab) {
                                    0 -> ClassView(viewModel)
                                    1 -> PlanView(viewModel)
                                    2 -> KyorugiScoreboardContent()
                                    3 -> CoachSparringToolsHub(
                                        onOpenTimer = { showIntervalTimerDialog = true },
                                        onOpenReflex = { showReflexSpeedDialog = true },
                                        onOpenBracket = { showBracketDialog = true },
                                        onOpenProtocol = { showSparringProtocolDialog = true },
                                        onOpenKyorugiProgram = { showKyorugiProgramDialog = true }
                                    )
                                }
                            }
                        }
                    }
                    1 -> {
                        // ХАБ 2: СПОРТСМЕНЫ & АТТЕСТАЦИЯ
                        Column(modifier = Modifier.fillMaxSize()) {
                            CoachHubSubTabBar(
                                options = if (appLang == AppLanguage.KG) {
                                    listOf("Спортчулар 👥", "Экзамен & Курлар 🥋", "Диплом & Төлөм 📜")
                                } else {
                                    listOf("Список учеников 👥", "Экзамены & Пояса 🥋", "Дипломы & Взносы 📜")
                                },
                                selectedIndex = athletesSubTab,
                                onSelect = { athletesSubTab = it }
                            )
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when (athletesSubTab) {
                                    0 -> StudentsView(
                                        viewModel = viewModel,
                                        selectedSubTab = studentsSubTab,
                                        onSubTabChange = { studentsSubTab = it }
                                    )
                                    1 -> ExamsView(viewModel)
                                    2 -> CoachAthletesToolsHub(
                                        onOpenCertificates = { showCertificatesDialog = true },
                                        onOpenFinancials = { showFinancialsDialog = true }
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        // ХАБ 3: САБОМНИМ ИИ & АКАДЕМИЯ ЗНАНИЙ
                        Column(modifier = Modifier.fillMaxSize()) {
                            CoachHubSubTabBar(
                                options = if (appLang == AppLanguage.KG) {
                                    listOf("ИИ Сабомним 🤖", "Билим базасы 📚", "Терминдер & Пхумсэ 🥋")
                                } else {
                                    listOf("Сабомним-AI 🤖", "База знаний 📚", "Термины & Пхумсэ 🥋")
                                },
                                selectedIndex = academySubTab,
                                onSelect = { academySubTab = it }
                            )
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when (academySubTab) {
                                    0 -> AiAssistantScreen()
                                    1 -> LibrarySection(viewModel, isCoach = true)
                                    2 -> CoachAcademyToolsHub(
                                        onOpenGlossary = { showKoreanGlossaryDialog = true },
                                        onOpenPoomsae = { showPoomsaeGuideDialog = true }
                                    )
                                }
                            }
                        }
                    }
                    3 -> {
                        // ХАБ 4: КЛУБ & АНАЛИТИКА
                        Column(modifier = Modifier.fillMaxSize()) {
                            CoachHubSubTabBar(
                                options = if (appLang == AppLanguage.KG) {
                                    listOf("Жаңылыктар 📢", "Жүгүртмө 🕒", "Календарь 📅", "Статистика 📊")
                                } else {
                                    listOf("Объявления 📢", "Расписание 🕒", "Календарь событий 📅", "Статистика 📊")
                                },
                                selectedIndex = clubSubTab,
                                onSelect = { clubSubTab = it }
                            )
                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                when (clubSubTab) {
                                    0 -> AnnouncementFeedScreen(viewModel = viewModel, isCoach = true)
                                    1 -> Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(16.dp)
                                    ) {
                                        DojoScheduleAndPricingHub(
                                            scheduleList = schedule,
                                            clubAddress = clubAddress,
                                            contactPhone = contactPhone,
                                            tuitionFee = tuitionFee.toInt()
                                        )
                                        Spacer(modifier = Modifier.height(88.dp))
                                    }
                                    2 -> CalendarSection(viewModel, isCoach = true)
                                    3 -> StatsView(viewModel)
                                }
                            }
                        }
                    }
                    4 -> SettingsView(
                        viewModel = viewModel,
                        coachEmail = coachEmail,
                        isPrimaryCoach = isPrimaryCoach
                    )
                }
            }

            // Modern Black Belt Speed Dial Dock for Coach (hidden on Room Students tab which has its own Add FAB)
            val hideSpeedDialForRoomFab = selectedTab == 1 && athletesSubTab == 0 && studentsSubTab == 3
            if (!hideSpeedDialForRoomFab) {
                CoachSpeedDialDock(
                    onOpenScoreboard = { showScoreboardDialog = true },
                    onOpenBracketGenerator = { showBracketDialog = true },
                    onOpenWhatsAppReport = { showWhatsAppReportDialog = true },
                    onMarkAllPresent = {
                        viewModel.markAllPresent()
                        TaekwondoAudioService.playVictoryChime()
                    },
                    onOpenKoreanGlossary = { showKoreanGlossaryDialog = true },
                    onOpenPoomsaeGuide = { showPoomsaeGuideDialog = true },
                    onOpenReflexSpeedTest = { showReflexSpeedDialog = true },
                    onOpenIntervalTimer = { showIntervalTimerDialog = true },
                    onOpenCertificates = { showCertificatesDialog = true },
                    onOpenCalendar = { showCalendarDialog = true },
                    onOpenFinancials = { showFinancialsDialog = true },
                    onOpenSparringProtocol = { showSparringProtocolDialog = true },
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }

        // Dialogs for modern coach tools
        if (showSparringProtocolDialog) {
            SparringProtocolDialog(
                students = students,
                viewModel = viewModel,
                onDismiss = { showSparringProtocolDialog = false }
            )
        }

        if (showTuitionReminderStudent != null) {
            TuitionWhatsAppReminderDialog(
                student = showTuitionReminderStudent!!,
                viewModel = viewModel,
                onDismiss = { showTuitionReminderStudent = null }
            )
        }

        if (showBracketDialog) {
            SparringBracketDialog(
                students = students,
                onDismiss = { showBracketDialog = false },
                onLaunchFightInScoreboard = { _, _ ->
                    showScoreboardDialog = true
                }
            )
        }


        if (showWhatsAppReportDialog) {
            MonthlyWhatsAppReportDialog(
                students = students,
                onDismiss = { showWhatsAppReportDialog = false }
            )
        }

        if (showScoreboardDialog) {
            KyorugiScoreboardDialog(
                onDismiss = { showScoreboardDialog = false }
            )
        }

        if (showKoreanGlossaryDialog) {
            KoreanTerminologyDialog(
                onDismiss = { showKoreanGlossaryDialog = false }
            )
        }

        if (showPoomsaeGuideDialog) {
            PoomsaeGuideDialog(
                onDismiss = { showPoomsaeGuideDialog = false }
            )
        }

        if (showReflexSpeedDialog) {
            KickReflexAndSpeedDialog(
                onDismiss = { showReflexSpeedDialog = false }
            )
        }

        if (showIntervalTimerDialog) {
            IntervalTrainingTimerDialog(
                onDismiss = { showIntervalTimerDialog = false }
            )
        }

        if (showCertificatesDialog) {
            ClubCertificateGeneratorDialog(
                students = students,
                onDismiss = { showCertificatesDialog = false }
            )
        }

        if (showCalendarDialog) {
            TournamentEventsCalendarDialog(
                onDismiss = { showCalendarDialog = false }
            )
        }

        if (showFinancialsDialog) {
            ClubFinancialAnalyticsDialog(
                students = students,
                tuitionFee = tuitionFee.toInt(),
                onDismiss = { showFinancialsDialog = false }
            )
        }

        if (showKyorugiProgramDialog) {
            KyorugiProgramDialog(
                viewModel = viewModel,
                onDismiss = { showKyorugiProgramDialog = false }
            )
        }

        if (showExitDialog) {
            AlertDialog(
                onDismissRequest = { showExitDialog = false },
                icon = {
                    Icon(Icons.Default.ExitToApp, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(32.dp))
                },
                title = {
                    Text(
                        text = "Выход из приложения",
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Выберите действие:",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Button(
                            onClick = {
                                showExitDialog = false
                                viewModel.logout()
                                GoogleAuthHelper.signOut(credentialManager, scope)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Выйти из аккаунта (Логаут)", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                showExitDialog = false
                                activity?.finishAffinity()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Закрыть приложение", fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showExitDialog = false }) {
                        Text("Отмена")
                    }
                }
            )
        }
    }
}

// ------------------------------------------
// 2A. TAB: CLASS / TRAINING (ЗАНЯТИЕ)
// ------------------------------------------
@Composable
fun ClassView(viewModel: AppViewModel) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val attendance by viewModel.attendanceForSelectedDate.collectAsStateWithLifecycle()
    val grades by viewModel.gradesForSelectedDate.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val syncState by viewModel.syncStatus.collectAsStateWithLifecycle()
    val plan by viewModel.trainingPlanForSelectedDate.collectAsStateWithLifecycle()

    var activeGradingStudentId by remember { mutableStateOf<Int?>(null) }
    var showScoreboardDialog by remember { mutableStateOf(false) }
    var showKoreanGlossaryDialog by remember { mutableStateOf(false) }
    var showPoomsaeGuideDialog by remember { mutableStateOf(false) }
    var showReflexSpeedDialog by remember { mutableStateOf(false) }
    var showIntervalTimerDialog by remember { mutableStateOf(false) }
    var showCertificatesDialog by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showFinancialsDialog by remember { mutableStateOf(false) }

    val presentCount = attendance.count { it.isPresent }
    val totalCount = students.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Coach Fast Arsenal Carousel
            CoachArsenalQuickCardsRow(
                onOpenKoreanGlossary = { showKoreanGlossaryDialog = true },
                onOpenPoomsaeGuide = { showPoomsaeGuideDialog = true },
                onOpenReflexSpeedTest = { showReflexSpeedDialog = true },
                onOpenIntervalTimer = { showIntervalTimerDialog = true },
                onOpenCertificates = { showCertificatesDialog = true },
                onOpenCalendar = { showCalendarDialog = true },
                onOpenFinancials = { showFinancialsDialog = true }
            )
        }

        item {
            FeatureHeaderBanner(
                title = "Занятие и Посещаемость 🥋",
                subtitle = "Быстрый учёт присутствия и выставление оценок за тренировку",
                icon = Icons.Default.CheckCircle,
                badgeText = "$presentCount из $totalCount пришло",
                badgeColor = GradeGreen
            )
        }

        item {
            // Date selector row
            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        viewModel.selectDate(getOffsetDateString(selectedDate, -1))
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Предыдущий день", tint = PrimaryBlue)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = formatDateForUi(selectedDate),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }

                    IconButton(onClick = {
                        viewModel.selectDate(getOffsetDateString(selectedDate, 1))
                    }) {
                        Icon(Icons.Default.ArrowForward, contentDescription = "Следующий день", tint = PrimaryBlue)
                    }
                }
            }
        }

        if (students.isNotEmpty()) {
            // Session / Attendance Compact Modern Control Card
            val presentCount = students.count { s -> attendance.any { it.studentId == s.id && it.isPresent } }
            val absentCount = students.count { s -> attendance.any { it.studentId == s.id && !it.isPresent } }
            val notMarkedCount = students.size - presentCount - absentCount

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Quick Status & Summary
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Тренировка:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF1E293B)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFFDCFCE7),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "Пришли: $presentCount / ${students.size}",
                                    color = Color(0xFF15803D),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Compact Firebase Sync Status
                        Surface(
                            color = when (syncState) {
                                is FirestoreSync.SyncState.Syncing -> Color(0xFFEFF6FF)
                                is FirestoreSync.SyncState.Success -> Color(0xFFECFDF5)
                                is FirestoreSync.SyncState.Error -> Color(0xFFFEF2F2)
                                else -> Color(0xFFF8FAFC)
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable { viewModel.triggerManualSync() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (syncState is FirestoreSync.SyncState.Error) Icons.Default.CloudOff else Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = when (syncState) {
                                        is FirestoreSync.SyncState.Syncing -> Color(0xFF3B82F6)
                                        is FirestoreSync.SyncState.Success -> Color(0xFF10B981)
                                        is FirestoreSync.SyncState.Error -> Color(0xFFEF4444)
                                        else -> Color(0xFF64748B)
                                    },
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (syncState) {
                                        is FirestoreSync.SyncState.Syncing -> "Синхр..."
                                        is FirestoreSync.SyncState.Success -> "Облако OK"
                                        is FirestoreSync.SyncState.Error -> "Офлайн"
                                        else -> "Облако"
                                    },
                                    color = Color(0xFF475569),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Streamlined One-Row Quick Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Mark all present
                        Button(
                            onClick = { viewModel.markAllPresent() },
                            modifier = Modifier.weight(1.3f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Пришли все", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // WhatsApp Report
                        Button(
                            onClick = {
                                TrainingShareHelper.shareTrainingSessionSummary(
                                    context = context,
                                    date = formatDateForUi(selectedDate),
                                    presentCount = presentCount,
                                    totalCount = totalCount,
                                    plan = plan,
                                    notes = plan?.notes ?: ""
                                )
                            },
                            modifier = Modifier.weight(1.3f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        // Reset
                        OutlinedButton(
                            onClick = { viewModel.clearAttendance() },
                            modifier = Modifier.weight(0.9f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444)),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Text("Сброс", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            }
        }

        if (students.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Нет учеников. Добавьте их во вкладке 'Ученики'.",
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(students, key = { it.id }) { student ->
                    val attendanceRecord = attendance.find { it.studentId == student.id }
                    val hasMarked = attendanceRecord != null
                    val isPresent = attendanceRecord?.isPresent ?: false
                    val studentGrade = grades.find { it.studentId == student.id }
                    val isFemale = student.name.endsWith("а") || student.name.endsWith("ва") || student.name.contains("кызы") || student.name.endsWith("я")
                    val avatarEmoji = if (isFemale) "👧" else "👦"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column {
                            // Top Belt accent bar matching High Density pattern
                            val beltColor = getBeltColorRaw(student.belt)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(beltColor)
                            )

                            Column(modifier = Modifier.padding(14.dp)) {
                                // Top Row: Avatar, Info, and Subscription Badge
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(PrimaryBlue.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(avatarEmoji, fontSize = 20.sp)
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .align(Alignment.BottomEnd)
                                                    .background(
                                                        if (hasMarked) {
                                                            if (isPresent) Color(0xFF22C55E) else Color(0xFFEF4444)
                                                        } else {
                                                            Color(0xFFCBD5E1)
                                                        },
                                                        CircleShape
                                                    )
                                                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column {
                                            Text(
                                                text = student.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))

                                            // Belt name indicator with clean tag
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(top = 2.dp)
                                            ) {
                                                Surface(
                                                    color = beltColor.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(6.dp),
                                                    border = BorderStroke(0.5.dp, beltColor.copy(alpha = 0.5f))
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(7.dp)
                                                                .background(beltColor, CircleShape)
                                                                .border(0.5.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "${student.belt} пояс",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // Subscription status
                                    val daysLeft = if (student.subscriptionPaidDate != null) calculateSubscriptionDaysLeft(student.subscriptionPaidDate) else 0
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "АБОНЕМЕНТ",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        if (student.isSubscriptionPaid && daysLeft > 0) {
                                            Surface(
                                                color = Color(0xFFDCFCE7),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "ОПЛАЧЕН",
                                                    color = Color(0xFF15803D),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        } else {
                                            Surface(
                                                color = Color(0xFFFEE2E2),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "НЕ ОПЛАЧЕН",
                                                    color = Color(0xFFB91C1C),
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Direct Attendance Checkbox and status badge
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            viewModel.toggleAttendance(student.id, !isPresent)
                                        }
                                    ) {
                                        Checkbox(
                                            checked = isPresent,
                                            onCheckedChange = { isChecked ->
                                                viewModel.toggleAttendance(student.id, isChecked)
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFF22C55E),
                                                uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Присутствует",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isPresent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        color = if (hasMarked) {
                                            if (isPresent) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (hasMarked) {
                                                if (isPresent) "Был 🟢" else "Отсутствовал 🔴"
                                            } else {
                                                "Не отмечен ⚪"
                                            },
                                            color = if (hasMarked) {
                                                if (isPresent) Color(0xFF15803D) else Color(0xFFB91C1C)
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                // Grading / Matrix section if present
                                if (hasMarked && isPresent) {
                                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color.LightGray.copy(alpha = 0.3f))
                                    val avg = calculateAverageGrade(studentGrade)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Средний балл занятия: ${String.format(Locale.US, "%.1f", avg)}",
                                            fontWeight = FontWeight.SemiBold,
                                            color = getGradeColor(avg),
                                            fontSize = 13.sp
                                        )
                                        Button(
                                            onClick = {
                                                activeGradingStudentId = if (activeGradingStudentId == student.id) null else student.id
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.height(28.dp)
                                        ) {
                                            Text(
                                                text = if (activeGradingStudentId == student.id) "Свернуть" else "Оценки 🎯",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }

                                    if (activeGradingStudentId == student.id && studentGrade != null) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        GradeEditor(
                                            grade = studentGrade,
                                            onGradeChanged = { updated -> viewModel.updateStudentGrade(updated) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }

    if (showScoreboardDialog) {
        KyorugiScoreboardDialog(onDismiss = { showScoreboardDialog = false })
    }

    if (showKoreanGlossaryDialog) {
        KoreanTerminologyDialog(onDismiss = { showKoreanGlossaryDialog = false })
    }

    if (showPoomsaeGuideDialog) {
        PoomsaeGuideDialog(onDismiss = { showPoomsaeGuideDialog = false })
    }

    if (showReflexSpeedDialog) {
        KickReflexAndSpeedDialog(onDismiss = { showReflexSpeedDialog = false })
    }

    if (showIntervalTimerDialog) {
        IntervalTrainingTimerDialog(onDismiss = { showIntervalTimerDialog = false })
    }

    if (showCertificatesDialog) {
        ClubCertificateGeneratorDialog(students = students, onDismiss = { showCertificatesDialog = false })
    }

    if (showCalendarDialog) {
        TournamentEventsCalendarDialog(onDismiss = { showCalendarDialog = false })
    }

    if (showFinancialsDialog) {
        ClubFinancialAnalyticsDialog(students = students, onDismiss = { showFinancialsDialog = false })
    }
}

@Composable
fun GradeEditor(grade: GradeEntity, onGradeChanged: (GradeEntity) -> Unit) {
    val categories = listOf(
        "Техника" to grade.technique,
        "Физподготовка" to grade.physical,
        "Спарринг" to grade.sparring,
        "Пхумсэ" to grade.poomsae,
        "Дисциплина" to grade.discipline,
        "Удары ногами" to grade.kicks,
        "Защита" to grade.defense
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        categories.forEach { (name, score) ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569),
                    modifier = Modifier.weight(1f)
                )

                // High Density Grade matrix: quick 1-5 selection buttons
                Row(
                    modifier = Modifier.weight(1.5f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    (1..5).forEach { value ->
                        val isSelected = score == value
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) GradeGreen.copy(alpha = 0.15f) else Color.White)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) GradeGreen else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    val updated = when (name) {
                                        "Техника" -> grade.copy(technique = value)
                                        "Физподготовка" -> grade.copy(physical = value)
                                        "Спарринг" -> grade.copy(sparring = value)
                                        "Пхумсэ" -> grade.copy(poomsae = value)
                                        "Дисциплина" -> grade.copy(discipline = value)
                                        "Удары ногами" -> grade.copy(kicks = value)
                                        "Защита" -> grade.copy(defense = value)
                                        else -> grade
                                    }
                                    onGradeChanged(updated)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = value.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) GradeGreen else Color(0xFF64748B)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = "$score ⭐",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = getGradeColor(score.toDouble()),
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

// ------------------------------------------
// 2B. TAB: PLAN (ПЛАН ТРЕНИРОВКИ)
// ------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlanView(viewModel: AppViewModel) {
    val context = LocalContext.current
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val plan by viewModel.trainingPlanForSelectedDate.collectAsStateWithLifecycle()

    var warmup by remember { mutableStateOf(10f) }
    var stretching by remember { mutableStateOf(10f) }
    var technique by remember { mutableStateOf(15f) }
    var poomsae by remember { mutableStateOf(15f) }
    var sparring by remember { mutableStateOf(15f) }
    var strength by remember { mutableStateOf(10f) }
    var cooldown by remember { mutableStateOf(5f) }
    var notes by remember { mutableStateOf("") }
    var focusPillars by remember { mutableStateOf("") }
    var behavioralPrinciple by remember { mutableStateOf("") }
    var showKyorugiProgramDialog by remember { mutableStateOf(false) }

    var isBehaviorExpanded by remember { mutableStateOf(true) }
    var isPillarsExpanded by remember { mutableStateOf(false) }

    val kyorugiWeeks by viewModel.kyorugiWeeks.collectAsStateWithLifecycle()
    var is3MonthProgramMode by remember { mutableStateOf(true) }
    var selectedKyorugiWeekNum by remember { mutableStateOf(1) }
    var selectedKyorugiDayIdx by remember { mutableStateOf(0) } // 0=Пн, 1=Ср, 2=Пт

    // Auto-detect current training day for 3-month plan
    LaunchedEffect(Unit) {
        val cal = java.util.Calendar.getInstance()
        when (cal.get(java.util.Calendar.DAY_OF_WEEK)) {
            java.util.Calendar.MONDAY -> selectedKyorugiDayIdx = 0
            java.util.Calendar.WEDNESDAY -> selectedKyorugiDayIdx = 1
            java.util.Calendar.FRIDAY -> selectedKyorugiDayIdx = 2
            else -> selectedKyorugiDayIdx = 0
        }
    }

    val currentKyorugiWeek: KyorugiWeekDetail = remember(selectedKyorugiWeekNum) {
        KyorugiProgramRepository.weeks.find { it.weekNumber == selectedKyorugiWeekNum }
            ?: KyorugiProgramRepository.weeks.first()
    }

    // Sync values when plan updates
    LaunchedEffect(plan) {
        plan?.let {
            warmup = it.warmup.toFloat()
            stretching = it.stretching.toFloat()
            technique = it.technique.toFloat()
            poomsae = it.poomsae.toFloat()
            sparring = it.sparring.toFloat()
            strength = it.strength.toFloat()
            cooldown = it.cooldown.toFloat()
            notes = it.notes
            focusPillars = it.focusPillars
            behavioralPrinciple = it.behavioralPrinciple
            if (it.notes.contains("3-МЕСЯЧНЫЙ ПЛАН КЁРУГИ") || (it.warmup == 15 && it.cooldown == 15)) {
                is3MonthProgramMode = true
            }
        } ?: run {
            // Default: 3-month program timing (120 min total: 15 warmup, 15 stretching, 25 technique/stations, 0 poomsae, 35 sparring, 15 strength, 15 cooldown)
            warmup = 15f
            stretching = 15f
            technique = 25f
            poomsae = 0f
            sparring = 35f
            strength = 15f
            cooldown = 15f
            notes = "🥋 3-Месячная программа Кёруги (2 часа): Разминка 15 мин, Блок станций 55 мин (чередование групп А/Б и ротация лап/лестницы), Спарринговый блок 35 мин, Заминка и растяжка 15 мин."
            focusPillars = "1. Понимание, 2. Step, 5. Пальгаги"
            behavioralPrinciple = "Благодарность, Этикет, Терпение"
            is3MonthProgramMode = true
        }
    }

    val totalMinutes = (warmup + stretching + technique + poomsae + sparring + strength + cooldown).toInt()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        FeatureHeaderBanner(
            title = "План Тренировки 📋",
            subtitle = "Конструктор нагрузки, воспитания и тактики на ${formatDateForUi(selectedDate)}",
            icon = Icons.Default.Assignment,
            badgeText = "$totalMinutes мин.",
            badgeColor = PrimaryBlue
        )

        // 3-МЕСЯЧНЫЙ ПЛАН РАЗВИТИЯ КЁРУГИ (12 НЕДЕЛЬ) HERO КАРТОЧКА
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showKyorugiProgramDialog = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            border = BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDC2626),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🥋", fontSize = 24.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "3-Месячный План Кёруги",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFDC2626)
                        ) {
                            Text(
                                text = "12 НЕДЕЛЬ",
                                color = Color.White,
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Пн/Ср/Пт · 2 часа · 5-8 лет & от 8 лет · 4 видео-чекпоинта · Применить в 1 клик",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 15.sp
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF1E293B)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
        }

        if (showKyorugiProgramDialog) {
            KyorugiProgramDialog(
                viewModel = viewModel,
                onDismiss = { showKyorugiProgramDialog = false }
            )
        }

        // 1. BEHAVIORAL PRINCIPLES (4 ДУХОВНЫХ ПРИНЦИПА)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isBehaviorExpanded = !isBehaviorExpanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🥋", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Воспитательный фокус занятия (4 Принципа)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF166534)
                            )
                            Text(
                                text = "Воспитание характера, уважения и дисциплины учеников",
                                fontSize = 10.sp,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                    IconButton(
                        onClick = { isBehaviorExpanded = !isBehaviorExpanded },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isBehaviorExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color(0xFF166534)
                        )
                    }
                }

                if (isBehaviorExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))

                    val behavioralList = listOf(
                        "Благодарность 🙏" to "Уважение к родителям и тренеру",
                        "Этикет 🥋" to "Поклон, чистый добок и манеры",
                        "Терпение 🧘" to "Выдержка и преодоление лени",
                        "Стыдливость 🛡️" to "Совесть и честность в каждом ударе"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        behavioralList.forEach { (principle, subtitle) ->
                            val isSelected = behavioralPrinciple.contains(principle.substringBefore(" "))
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    val cleanName = principle.substringBefore(" ")
                                    behavioralPrinciple = if (isSelected) {
                                        behavioralPrinciple.replace(cleanName, "").replace(", ,", ",").trim(',', ' ')
                                    } else {
                                        if (behavioralPrinciple.isBlank()) cleanName else "$behavioralPrinciple, $cleanName"
                                    }
                                },
                                label = {
                                    Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                        Text(principle, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Text(subtitle, fontSize = 9.sp, color = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Gray)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF16A34A),
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) Color(0xFF16A34A) else Color(0xFF86EFAC),
                                    selectedBorderColor = Color(0xFF15803D)
                                )
                            )
                        }
                    }
                }
            }
        }

        // 2. CHAMPION PILLARS (7 СТОЛПОВ ЧЕМПИОНА)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isPillarsExpanded = !isPillarsExpanded },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🏆", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "Фокус тренировки: 7 Столпов Чемпиона (WT)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF1E3A8A)
                            )
                            Text(
                                text = "Тактическая и техническая основа чемпионской подготовки",
                                fontSize = 10.sp,
                                color = Color(0xFF1D4ED8)
                            )
                        }
                    }
                    IconButton(
                        onClick = { isPillarsExpanded = !isPillarsExpanded },
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (isPillarsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = Color(0xFF1E3A8A)
                        )
                    }
                }

                if (isPillarsExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))

                    val pillars = listOf(
                        "1. Понимание 🧠" to "Тактическое мышление и дистанция",
                        "2. Step 👟" to "Работа ног, челнок и смена углов",
                        "3. Центр 🎯" to "Контроль додянга и давление",
                        "4. Атака-Защита-Атака ⚔️" to "Контратакующая игра",
                        "5. Пальгаги 🦵" to "Чистота и техника ударов ног",
                        "6. Клинч 🤼" to "Ближний бой и толчки по WT",
                        "7. Апаль 🦿" to "Передняя нога: Апаль-Клинч-Апаль"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pillars.forEach { (pillar, desc) ->
                            val shortKey = pillar.substringBefore(" ").replace(".", "")
                            val isSelected = focusPillars.contains(shortKey)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    focusPillars = if (isSelected) {
                                        focusPillars.replace(shortKey, "").replace(", ,", ",").trim(',', ' ')
                                    } else {
                                        if (focusPillars.isBlank()) shortKey else "$focusPillars, $shortKey"
                                    }
                                },
                                label = {
                                    Column(modifier = Modifier.padding(vertical = 2.dp)) {
                                        Text(pillar, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Text(desc, fontSize = 8.5.sp, color = if (isSelected) Color.White.copy(alpha = 0.9f) else Color.Gray)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF2563EB),
                                    selectedLabelColor = Color.White,
                                    containerColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) Color(0xFF2563EB) else Color(0xFF93C5FD),
                                    selectedBorderColor = Color(0xFF1D4ED8)
                                )
                            )
                        }
                    }
                }
            }
        }


        // 3. TIME DURATION & 3-MONTH PROGRAM CHRONOMETRAGE
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Хронометраж блоков занятия ⏱️", fontWeight = FontWeight.Black, fontSize = 15.sp, color = Color(0xFF0F172A))
                        Text(
                            text = if (is3MonthProgramMode) "3-Месячная Программа Кёруги (120 мин)" else "Пользовательский тайминг",
                            fontSize = 11.sp,
                            color = if (is3MonthProgramMode) Color(0xFFDC2626) else Color(0xFF64748B),
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        color = if (is3MonthProgramMode) Color(0xFFDC2626) else SecondaryBlue,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "$totalMinutes минут",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode switch: 3-Month Program Chronometrage (Recommended) vs Manual Sliders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = is3MonthProgramMode,
                        onClick = {
                            is3MonthProgramMode = true
                            warmup = 15f
                            stretching = 15f
                            technique = 25f
                            poomsae = 0f
                            sparring = 35f
                            strength = 15f
                            cooldown = 15f
                            val dayTitle = when (selectedKyorugiDayIdx) {
                                0 -> "Понедельник"
                                1 -> "Среда"
                                else -> "Пятница"
                            }
                            notes = "🥋 3-МЕСЯЧНЫЙ ПЛАН КЁРУГИ | Неделя $selectedKyorugiWeekNum ($dayTitle)\nРазминка (15 мин) -> Станции 4х7.5 мин (30 мин) -> Спарринг (35 мин) -> Заминка и растяжка (15 мин)."
                        },
                        label = {
                            Text("🥋 3-Месячная Программа (WT 2ч)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF0F172A),
                            selectedLabelColor = Color.White
                        )
                    )

                    FilterChip(
                        selected = !is3MonthProgramMode,
                        onClick = { is3MonthProgramMode = false },
                        label = {
                            Text("⚙️ Ручной тайминг", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                if (is3MonthProgramMode) {
                    // Week & Day quick selector for 3-Month Program
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Неделя ${currentKyorugiWeek.weekNumber} из 12 (Фаза ${currentKyorugiWeek.phaseNumber})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color(0xFF0F172A)
                                )

                                Row {
                                    IconButton(
                                        onClick = {
                                            if (selectedKyorugiWeekNum > 1) {
                                                selectedKyorugiWeekNum -= 1
                                            }
                                        },
                                        enabled = selectedKyorugiWeekNum > 1,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = if (selectedKyorugiWeekNum > 1) Color(0xFF1E293B) else Color(0xFFCBD5E1))
                                    }
                                    Text("${selectedKyorugiWeekNum}/12", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                    IconButton(
                                        onClick = {
                                            if (selectedKyorugiWeekNum < 12) {
                                                selectedKyorugiWeekNum += 1
                                            }
                                        },
                                        enabled = selectedKyorugiWeekNum < 12,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = if (selectedKyorugiWeekNum < 12) Color(0xFF1E293B) else Color(0xFFCBD5E1))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Day selector
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val dayTitles = listOf("ПН · День 1", "СР · День 2", "ПТ · День 3")
                                dayTitles.forEachIndexed { idx, title ->
                                    val isDaySel = selectedKyorugiDayIdx == idx
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                selectedKyorugiDayIdx = idx
                                                val dayName = when (idx) {
                                                    0 -> "Понедельник"
                                                    1 -> "Среда"
                                                    else -> "Пятница"
                                                }
                                                val planA = when (idx) {
                                                    0 -> currentKyorugiWeek.mondayPlanA
                                                    1 -> currentKyorugiWeek.wednesdayPlanA
                                                    else -> currentKyorugiWeek.fridayPlanA
                                                }
                                                val planB = when (idx) {
                                                    0 -> currentKyorugiWeek.mondayPlanB
                                                    1 -> currentKyorugiWeek.wednesdayPlanB
                                                    else -> currentKyorugiWeek.fridayPlanB
                                                }
                                                notes = "🥋 3-МЕСЯЧНЫЙ ПЛАН КЁРУГИ | НЕДЕЛЯ ${currentKyorugiWeek.weekNumber} ($dayName)\n👶 Группа А: $planA\n🥋 Группа Б: $planB"
                                            },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isDaySel) Color(0xFF2563EB) else Color.White,
                                        border = BorderStroke(1.dp, if (isDaySel) Color(0xFF1D4ED8) else Color(0xFFCBD5E1))
                                    ) {
                                        Text(
                                            text = title,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDaySel) Color.White else Color(0xFF475569),
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3-Month Program Chronometrage Blocks (Structured with mandatory Warmup & Cooldown)
                    val kyorugiScheduleBlocks = listOf(
                        Triple("🤸 РАЗМИНКА (Обязательно)", "0:00 - 0:15 (${warmup.toInt()} мин)", "Суставная разминка обеих групп, разогрев стоп, шеи, челночный степ, динамическая координация."),
                        Triple("🤼 Чередование групп & Станции", "0:15 - 1:10 (55 мин)", "Ротация 4-х станций каждые 7.5 мин: лапы с тренером, координационная лестница, пары с ракетками, балансиры."),
                        Triple("⚔️ Спарринговый блок Кёруги", "1:10 - 1:45 (${sparring.toInt()} мин)", "Старшие: вольные спарринги по правилам WT с электронным судейством; Младшие: мини-поединки на реакцию."),
                        Triple("🌬️ ЗАМИНКА (Обязательно)", "1:45 - 2:00 (${cooldown.toInt()} мин)", "Глубокий шпагат, заминка дыхания, самомассаж, этикет, поклон и подведение итогов Сабомнимом.")
                    )

                    kyorugiScheduleBlocks.forEachIndexed { index, (title, time, desc) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (index == 0 || index == 3) Color(0xFFF0FDF4) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (index == 0 || index == 3) Color(0xFFBBF7D0) else Color(0xFFE2E8F0))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = if (index == 0 || index == 3) Color(0xFF166534) else Color(0xFF0F172A)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (index == 0 || index == 3) Color(0xFFDCFCE7) else Color(0xFFEFF6FF)
                                    ) {
                                        Text(
                                            text = time,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = if (index == 0 || index == 3) Color(0xFF15803D) else Color(0xFF2563EB),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = desc,
                                    fontSize = 11.sp,
                                    color = Color(0xFF475569),
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(
                        onClick = { showKyorugiProgramDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Открыть детальную программу 12 недель & видео-чекпоинты 🥋", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                    }
                } else {
                    // Manual Block Sliders (Custom adjustments)
                    val blocks = listOf(
                        "Разминка (Обязательно)" to warmup,
                        "Растяжка" to stretching,
                        "Техника / Станции" to technique,
                        "Пхумсэ" to poomsae,
                        "Спарринг" to sparring,
                        "Силовая" to strength,
                        "Заминка (Обязательно)" to cooldown
                    )

                    blocks.forEach { (name, value) ->
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("${value.toInt()} мин", fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 13.sp)
                            }
                            Slider(
                                value = value,
                                onValueChange = { newValue ->
                                    when (name) {
                                        "Разминка (Обязательно)" -> warmup = newValue.coerceAtLeast(5f) // Always >= 5 min warmup
                                        "Растяжка" -> stretching = newValue
                                        "Техника / Станции" -> technique = newValue
                                        "Пхумсэ" -> poomsae = newValue
                                        "Спарринг" -> sparring = newValue
                                        "Силовая" -> strength = newValue
                                        "Заминка (Обязательно)" -> cooldown = newValue.coerceAtLeast(5f) // Always >= 5 min cooldown
                                    }
                                },
                                valueRange = 0f..40f,
                                colors = SliderDefaults.colors(
                                    thumbColor = PrimaryBlue,
                                    activeTrackColor = PrimaryBlue
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметки к тренировке / Задание") },
                    placeholder = { Text("Отработка передней ноги Апаль, выход из клинча...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                var showTimer by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.saveTrainingPlan(
                                warmup = warmup.toInt(),
                                stretching = stretching.toInt(),
                                technique = technique.toInt(),
                                poomsae = poomsae.toInt(),
                                sparring = sparring.toInt(),
                                strength = strength.toInt(),
                                cooldown = cooldown.toInt(),
                                notes = notes,
                                focusPillars = focusPillars,
                                behavioralPrinciple = behavioralPrinciple
                            )
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Сохранить план", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Button(
                        onClick = { showTimer = true },
                        modifier = Modifier.weight(0.9f),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Таймер ⏱️", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // WhatsApp Sharing Button for Coach
                Button(
                    onClick = {
                        val activePlan = plan ?: TrainingPlanEntity(
                            date = selectedDate,
                            warmup = warmup.toInt(),
                            stretching = stretching.toInt(),
                            technique = technique.toInt(),
                            poomsae = poomsae.toInt(),
                            sparring = sparring.toInt(),
                            strength = strength.toInt(),
                            cooldown = cooldown.toInt(),
                            notes = notes,
                            focusPillars = focusPillars,
                            behavioralPrinciple = behavioralPrinciple
                        )
                        TrainingShareHelper.shareTrainingPlan(
                            context = context,
                            date = formatDateForUi(selectedDate),
                            plan = activePlan,
                            coachName = "Тренер YMYT CLUB"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Поделиться планом в WhatsApp 📲", fontWeight = FontWeight.Bold, color = Color.White)
                }

                if (showTimer) {
                    val activePlan = plan ?: TrainingPlanEntity(
                        date = selectedDate,
                        warmup = warmup.toInt(),
                        stretching = stretching.toInt(),
                        technique = technique.toInt(),
                        poomsae = poomsae.toInt(),
                        sparring = sparring.toInt(),
                        strength = strength.toInt(),
                        cooldown = cooldown.toInt(),
                        notes = notes,
                        focusPillars = focusPillars,
                        behavioralPrinciple = behavioralPrinciple
                    )
                    InteractiveTimerDialog(plan = activePlan, onDismiss = { showTimer = false })
                }
            }
        }
    }
}

// ==========================================
// INTERACTIVE COACHING TRAINING TIMER DIALOG
// ==========================================
@Composable
fun InteractiveTimerDialog(plan: TrainingPlanEntity, onDismiss: () -> Unit) {
    val activeBlocks = remember(plan) {
        listOf(
            "Разминка 🤸" to plan.warmup,
            "Растяжка 🧘" to plan.stretching,
            "Техника WT 🥋" to plan.technique,
            "Пхумсэ (Формы) 💮" to plan.poomsae,
            "Спарринг (Кёруги) ⚔️" to plan.sparring,
            "Силовая ОФП 💪" to plan.strength,
            "Заминка 🌬️" to plan.cooldown
        ).filter { it.second > 0 }
    }

    if (activeBlocks.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Ошибка", fontWeight = FontWeight.Bold, color = Color.Red) },
            text = { Text("В тренировочном плане нет активных блоков! Сначала добавьте минуты в блоки.") },
            confirmButton = {
                TextButton(onClick = onDismiss) { Text("ОК") }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
        return
    }

    var activeIndex by remember { mutableStateOf(0) }
    val currentBlock = activeBlocks[activeIndex]
    val totalSeconds = remember(activeIndex) { currentBlock.second * 60 }
    var secondsLeft by remember { mutableStateOf(totalSeconds) }
    var isRunning by remember { mutableStateOf(false) }

    // Sync seconds left when index changes
    LaunchedEffect(activeIndex) {
        secondsLeft = activeBlocks[activeIndex].second * 60
    }

    // Main Timer Loop
    LaunchedEffect(isRunning, secondsLeft) {
        if (isRunning && secondsLeft > 0) {
            if (secondsLeft in 1..3) {
                TaekwondoAudioService.playCountdownTick()
            }
            kotlinx.coroutines.delay(1000L)
            secondsLeft--
            if (secondsLeft == 0) {
                TaekwondoAudioService.playRoundEnd()
                if (activeIndex < activeBlocks.size - 1) {
                    activeIndex++
                } else {
                    isRunning = false
                }
            }
        }
    }

    val progress = if (totalSeconds > 0) secondsLeft.toFloat() / totalSeconds else 0f
    val minutes = secondsLeft / 60
    val seconds = secondsLeft % 60
    val timeFormatted = String.format("%02d:%02d", minutes, seconds)

    // Pulse animation state
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Таймер Тренировки ⏱️",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PrimaryBlue
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.Gray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Circular Progress Ring
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(pulseScale),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidthPx = 10.dp.toPx()
                        // Background track
                        drawCircle(
                            color = Color(0xFFF1F5F9),
                            radius = (size.width - strokeWidthPx) / 2f,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidthPx)
                        )
                        // Progress arc
                        drawArc(
                            color = PrimaryBlue,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(strokeWidthPx / 2, strokeWidthPx / 2),
                            size = androidx.compose.ui.geometry.Size(size.width - strokeWidthPx, size.height - strokeWidthPx),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = strokeWidthPx,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }

                    // Timer Values
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = timeFormatted,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = PrimaryBlue
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${currentBlock.second} мин всего",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.LightGray
                        )
                    }
                }

                // Current block label & info
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = currentBlock.first,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Блок ${activeIndex + 1} из ${activeBlocks.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Gray
                    )
                }

                // Pulsing Audio wave simulator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val barCount = 12
                    for (i in 0 until barCount) {
                        // Dynamic height calculation based on running state and index
                        val baseHeight = if (isRunning) {
                            val timeFactor = System.currentTimeMillis() / 150.0
                            val sinValue = Math.sin(timeFactor + i)
                            (12 + sinValue * 12).toFloat().coerceAtLeast(4f)
                        } else {
                            6f
                        }
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .width(4.dp)
                                .height(baseHeight.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isRunning) SecondaryBlue else Color.LightGray)
                        )
                    }
                }

                // Upcoming block info
                if (activeIndex < activeBlocks.size - 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Далее: ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        Text(
                            text = activeBlocks[activeIndex + 1].first,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryBlue
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFECFDF5), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🏁 Последний тренировочный блок!",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF059669)
                        )
                    }
                }

                // Control buttons row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (activeIndex > 0) activeIndex-- },
                        enabled = activeIndex > 0,
                        modifier = Modifier
                            .background(
                                color = if (activeIndex > 0) Color(0xFFF1F5F9) else Color.Transparent,
                                shape = CircleShape
                            )
                            .size(44.dp)
                    ) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Назад")
                    }

                    FloatingActionButton(
                        onClick = { 
                            if (!isRunning) {
                                TaekwondoAudioService.playRoundStart()
                            }
                            isRunning = !isRunning 
                        },
                        containerColor = PrimaryBlue,
                        contentColor = Color.White,
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isRunning) "Пауза" else "Запуск",
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            if (activeIndex < activeBlocks.size - 1) {
                                activeIndex++
                            } else {
                                secondsLeft = 0
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFFF1F5F9), shape = CircleShape)
                            .size(44.dp)
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Вперед")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Завершить тренировку", fontWeight = FontWeight.Bold, color = Color.Red)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White
    )
}

@Composable
fun StudentProgressDialog(
    student: StudentEntity,
    viewModel: AppViewModel,
    onDismiss: () -> Unit
) {
    val studentAttendance by viewModel.getAttendanceForStudent(student.id).collectAsStateWithLifecycle(emptyList())
    val studentGrades by viewModel.getGradesForStudent(student.id).collectAsStateWithLifecycle(emptyList())
    val studentExams by viewModel.getExamsForStudent(student.id).collectAsStateWithLifecycle(emptyList())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Успеваемость: ${student.name}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть")
                }
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(500.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StudentProgressSection(
                        student = student,
                        attendance = studentAttendance,
                        grades = studentGrades,
                        exams = studentExams
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = LightGrayBg
    )
}

// ------------------------------------------
// 2C. TAB: STUDENTS (УЧЕНИКИ)
// ------------------------------------------
@Composable
fun StudentsView(
    viewModel: AppViewModel,
    selectedSubTab: Int? = null,
    onSubTabChange: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val payments by viewModel.allPayments.collectAsStateWithLifecycle()
    val tuitionFee by viewModel.tuitionFee.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var showRegistrationGuide by remember { mutableStateOf(false) }
    var showGymQrDialog by remember { mutableStateOf(false) }
    var newlyCreatedStudent by remember { mutableStateOf<StudentEntity?>(null) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedGroupFilter by remember { mutableStateOf("Все группы") }
    var selectedPaymentFilter by remember { mutableStateOf("Все статусы") }
    var selectedBeltFilter by remember { mutableStateOf("Все пояса") }
    var roadmapStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var progressStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var beltUpdateStudent by remember { mutableStateOf<StudentEntity?>(null) }

    var expandedStudentId by remember { mutableStateOf<Int?>(null) }
    var detailedStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var passportStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var studentToDelete by remember { mutableStateOf<StudentEntity?>(null) }
    var localSubTab by remember { mutableStateOf(0) } // 0 = Карточки, 1 = Посещаемость и Пояса, 2 = Оплата, 3 = Room
    val activeSubTab = selectedSubTab ?: localSubTab
    val setActiveSubTab: (Int) -> Unit = { idx ->
        localSubTab = idx
        onSubTabChange(idx)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        FeatureHeaderBanner(
            title = "База Учеников 👥",
            subtitle = "Карточки спортсменов, пояса, медицинский статус и оплата",
            icon = Icons.Default.People,
            badgeText = "Спортсменов: ${students.size}",
            badgeColor = PrimaryBlue
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ученики клуба", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { showRegistrationGuide = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.HelpOutline, contentDescription = "Инструкция по регистрации", tint = PrimaryBlue)
                }

                IconButton(
                    onClick = { showGymQrDialog = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = "QR-код оплаты", tint = PrimaryBlue)
                }

                if (activeSubTab == 0) {
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Добавить", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Scrollable Tab Row switcher for crisp, readable sub-tabs
        ScrollableTabRow(
            selectedTabIndex = activeSubTab,
            edgePadding = 0.dp,
            containerColor = Color.Transparent,
            contentColor = PrimaryBlue,
            divider = { Divider(color = Color.LightGray.copy(alpha = 0.3f)) },
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { setActiveSubTab(0) },
                text = { Text("Карточки учеников 👥", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { setActiveSubTab(1) },
                text = { Text("Посещаемость и Пояса 📊", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) }
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { setActiveSubTab(2) },
                text = { Text("Оплата обучения 💰", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) }
            )
            Tab(
                selected = activeSubTab == 3,
                onClick = { setActiveSubTab(3) },
                text = { Text("Room Посещаемость 🥋", fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1) }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeSubTab == 0) {
            // Smart Filter Chips and Search
            StudentSmartFiltersRow(
                selectedGroup = selectedGroupFilter,
                onGroupSelected = { selectedGroupFilter = it },
                selectedPayment = selectedPaymentFilter,
                onPaymentSelected = { selectedPaymentFilter = it },
                selectedBelt = selectedBeltFilter,
                onBeltSelected = { selectedBeltFilter = it },
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it }
            )

            Spacer(modifier = Modifier.height(10.dp))

            val filteredStudents = students.filter { st ->
                val matchesSearch = st.name.contains(searchQuery, ignoreCase = true) ||
                        st.parentName.contains(searchQuery, ignoreCase = true) ||
                        st.belt.contains(searchQuery, ignoreCase = true)

                val matchesPayment = when (selectedPaymentFilter) {
                    "Оплачено ✅" -> st.isSubscriptionPaid
                    "Долг ⚠️" -> !st.isSubscriptionPaid
                    else -> true
                }

                val matchesGroup = when (selectedGroupFilter) {
                    "Младшая (4-7)" -> st.age in 1..7
                    "Средняя (8-12)" -> st.age in 8..12
                    "Старшая/Сборная" -> st.age >= 13
                    else -> true
                }

                matchesSearch && matchesPayment && matchesGroup
            }

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("🥋", fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Ученики не найдены", color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("Попробуйте сбросить фильтры", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredStudents, key = { it.id }) { student ->
                        AthletePassportCard(
                            student = student,
                            attendanceRate = if (student.id % 2 == 0) 95 else 88,
                            onCardClick = { passportStudent = student },
                            onOpenRoadmap = { roadmapStudent = student },
                            onEdit = { detailedStudent = student },
                            onTogglePayment = {
                                val nextPaid = !student.isSubscriptionPaid
                                viewModel.addOrUpdateStudent(student.copy(isSubscriptionPaid = nextPaid, subscriptionPaidDate = System.currentTimeMillis()))
                                if (nextPaid) {
                                    val currentMonth = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.getDefault()).format(java.util.Date())
                                    val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                                    viewModel.recordPayment(student.id, currentMonth, tuitionFee.toDouble(), "Оплачено", today)
                                    Toast.makeText(context, "Оплата отмечена для ${student.name} 🟢", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "Статус изменен на 'Долг'", Toast.LENGTH_SHORT).show()
                                }
                            }
                        )
                    }
                }
            }
        } else if (activeSubTab == 1) {
            AttendanceAndBeltsSubView(viewModel = viewModel, onStudentClick = { detailedStudent = it })
        } else if (activeSubTab == 2) {
            TuitionPaymentsSubView(viewModel = viewModel)
        } else {
            val studentsViewModel: StudentsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
            StudentsManagementScreen(viewModel = studentsViewModel)
        }
    }

    if (showAddDialog) {
        StudentFormDialog(
            onDismiss = { showAddDialog = false },
            onSave = { newStudent ->
                viewModel.addOrUpdateStudent(newStudent)
                showAddDialog = false
                newlyCreatedStudent = newStudent
            }
        )
    }

    if (showRegistrationGuide) {
        StudentRegistrationGuideDialog(
            onDismiss = { showRegistrationGuide = false }
        )
    }

    if (showGymQrDialog) {
        PaymentQrCodeDialog(
            studentName = "Спортсмен клуба",
            tuitionFee = tuitionFee.toDouble(),
            onDismiss = { showGymQrDialog = false }
        )
    }

    newlyCreatedStudent?.let { st ->
        StudentRegistrationSuccessDialog(
            student = st,
            onDismiss = { newlyCreatedStudent = null }
        )
    }

    studentToDelete?.let { st ->
        AlertDialog(
            onDismissRequest = { studentToDelete = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF4444))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Удалить спортсмена?", color = Color(0xFF1E293B), fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Вы действительно хотите удалить спортсмена \"${st.name}\"?",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        "Вся история посещаемости, сдачи на пояса, оценки и история платежей будут безвозвратно удалены из базы клуба и облака Firestore.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        lineHeight = 16.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteStudent(st.id)
                        Toast.makeText(context, "Профиль ${st.name} удален 🗑️", Toast.LENGTH_SHORT).show()
                        studentToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Удалить безвозвратно", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { studentToDelete = null }) {
                    Text("Отмена", color = Color.Gray)
                }
            }
        )
    }

    detailedStudent?.let { st ->
        StudentDetailsDialog(
            student = st,
            onDismiss = { detailedStudent = null },
            viewModel = viewModel,
            onProgressClick = {
                detailedStudent = null
                progressStudent = st
            },
            onBeltClick = {
                detailedStudent = null
                beltUpdateStudent = st
            },
            onEditClick = {
                detailedStudent = null
                editingStudent = st
            },
            onDeleteClick = {
                detailedStudent = null
                studentToDelete = st
            }
        )
    }

    progressStudent?.let { st ->
        StudentProgressDialog(
            student = st,
            viewModel = viewModel,
            onDismiss = { progressStudent = null }
        )
    }

    beltUpdateStudent?.let { st ->
        UpdateBeltDialog(
            student = st,
            onDismiss = { beltUpdateStudent = null },
            onSave = { updatedStudent, recordInHistory, isPassedVal, techGrade, sparGrade, physGrade, discGrade ->
                viewModel.addOrUpdateStudent(updatedStudent)
                if (recordInHistory) {
                    viewModel.addExamRecord(
                        studentId = updatedStudent.id,
                        fromBelt = st.belt,
                        toBelt = updatedStudent.belt,
                        isPassed = isPassedVal,
                        date = AppViewModel.getTodayDateString(),
                        techniqueGrade = techGrade,
                        sparringGrade = sparGrade,
                        physicalGrade = physGrade,
                        disciplineGrade = discGrade
                    )
                }
                beltUpdateStudent = null
            }
        )
    }

    if (editingStudent != null) {
        StudentFormDialog(
            student = editingStudent,
            onDismiss = { editingStudent = null },
            onSave = { updatedStudent ->
                viewModel.addOrUpdateStudent(updatedStudent)
                editingStudent = null
            }
        )
    }

    roadmapStudent?.let { st ->
        BeltProgressionRoadmapDialog(
            student = st,
            onDismiss = { roadmapStudent = null }
        )
    }

    passportStudent?.let { st ->
        StudentDetailedPassportDialog(
            student = st,
            attendanceRate = if (st.id % 2 == 0) 95 else 88,
            onDismiss = { passportStudent = null },
            onOpenRoadmap = {
                passportStudent = null
                roadmapStudent = st
            },
            onEdit = {
                passportStudent = null
                detailedStudent = st
            }
        )
    }
}

@Composable
fun AttendanceAndBeltsSubView(viewModel: AppViewModel, onStudentClick: (StudentEntity) -> Unit) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val attendance by viewModel.attendanceForSelectedDate.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedBeltFilter by remember { mutableStateOf("Все") }
    var selectedAttendanceFilter by remember { mutableStateOf("Все") }
    var showTuitionReminderStudent by remember { mutableStateOf<StudentEntity?>(null) }

    val beltOptions = listOf("Все", "Белый", "Желтый", "Зеленый", "Синий", "Красный", "Черный")
    val attendanceOptions = listOf("Все", "Присутствует 🟢", "Отсутствует 🔴", "Не отмечен ⚪")

    // Filter students
    val filteredStudents = students.filter { student ->
        val matchesSearch = student.name.contains(searchQuery, ignoreCase = true)
        val matchesBelt = when (selectedBeltFilter) {
            "Все" -> true
            "Белый" -> student.belt == "Белый" || student.belt == "Бело-желтый"
            "Желтый" -> student.belt == "Желтый" || student.belt == "Жёлтый" || student.belt == "Желто-зеленый"
            "Зеленый" -> student.belt == "Зеленый" || student.belt == "Зелёный" || student.belt == "Зелено-синий"
            "Синий" -> student.belt == "Синий" || student.belt == "Сине-красный"
            "Красный" -> student.belt == "Красный" || student.belt == "Красно-черный"
            "Черный" -> student.belt.contains("Дан")
            else -> true
        }
        val attendanceRecord = attendance.find { it.studentId == student.id }
        val matchesAttendance = when (selectedAttendanceFilter) {
            "Все" -> true
            "Присутствует 🟢" -> attendanceRecord != null && attendanceRecord.isPresent
            "Отсутствует 🔴" -> attendanceRecord != null && !attendanceRecord.isPresent
            "Не отмечен ⚪" -> attendanceRecord == null
            else -> true
        }
        matchesSearch && matchesBelt && matchesAttendance
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date switcher card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    viewModel.selectDate(getOffsetDateString(selectedDate, -1))
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Предыдущий день", tint = PrimaryBlue)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatDateForUi(selectedDate),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(onClick = {
                    viewModel.selectDate(getOffsetDateString(selectedDate, 1))
                }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Следующий день", tint = PrimaryBlue)
                }
            }
        }

        // Stats summary row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val presentCount = students.count { s -> attendance.any { it.studentId == s.id && it.isPresent } }
            val absentCount = students.count { s -> attendance.any { it.studentId == s.id && !it.isPresent } }
            val totalCount = students.size
            val rate = if (totalCount > 0) (presentCount * 100) / totalCount else 0

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Всего", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text("$totalCount", fontSize = 18.sp, fontWeight = FontWeight.Black, color = PrimaryBlue)
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Пришли", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text("$presentCount", fontSize = 18.sp, fontWeight = FontWeight.Black, color = GradeGreen)
                }
            }

            Card(
                modifier = Modifier.weight(1.2f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Посещаемость", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text("$rate%", fontSize = 18.sp, fontWeight = FontWeight.Black, color = SecondaryBlue)
                }
            }
        }

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Поиск по имени...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        // Filters selectors row
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Фильтр по поясам:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                beltOptions.forEach { filterOption ->
                    val isSelected = selectedBeltFilter == filterOption
                    val beltColor = if (filterOption != "Все" && filterOption != "Черный") getBeltColorRaw(filterOption) else PrimaryBlue
                    Surface(
                        modifier = Modifier.clickable { selectedBeltFilter = filterOption },
                        color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (filterOption != "Все" && filterOption != "Черный") {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(beltColor, CircleShape)
                                        .border(0.5.dp, Color.Gray, CircleShape)
                                )
                            }
                            Text(
                                text = filterOption,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Фильтр по посещаемости:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                attendanceOptions.forEach { filterOption ->
                    val isSelected = selectedAttendanceFilter == filterOption
                    Surface(
                        modifier = Modifier.clickable { selectedAttendanceFilter = filterOption },
                        color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = filterOption,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Student cards container list
        if (filteredStudents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Ученики не найдены по выбранным фильтрам", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredStudents.forEach { student ->
                    val attendanceRecord = attendance.find { it.studentId == student.id }
                    val hasMarked = attendanceRecord != null
                    val isPresent = attendanceRecord?.isPresent ?: false

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column {
                            // Top Belt accent bar matching High Density pattern
                            val beltColor = getBeltColorRaw(student.belt)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .background(beltColor)
                            )

                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onStudentClick(student) },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .border(2.dp, beltColor, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            StudentAvatarImage(
                                                student = student,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .align(Alignment.BottomEnd)
                                                    .background(
                                                        if (hasMarked) {
                                                            if (isPresent) Color(0xFF22C55E) else Color(0xFFEF4444)
                                                        } else {
                                                            Color(0xFFCBD5E1)
                                                        },
                                                        CircleShape
                                                    )
                                                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column {
                                            Text(
                                                text = student.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .background(beltColor, CircleShape)
                                                        .border(0.5.dp, Color.Gray.copy(alpha = 0.5f), CircleShape)
                                                )
                                                Text(
                                                    text = "${student.belt} пояс",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        }
                                    }

                                    // Attendance Rate Indicator (Collect dynamically!)
                                    StudentAttendanceSummaryText(studentId = student.id, viewModel = viewModel)
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Direct Attendance Checkbox and status badge
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable {
                                            viewModel.toggleAttendance(student.id, !isPresent)
                                        }
                                    ) {
                                        Checkbox(
                                            checked = isPresent,
                                            onCheckedChange = { isChecked ->
                                                viewModel.toggleAttendance(student.id, isChecked)
                                            },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFF22C55E),
                                                uncheckedColor = Color(0xFF94A3B8)
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Присутствует",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isPresent) MaterialTheme.colorScheme.onSurface else Color(0xFF64748B)
                                        )
                                    }

                                    Surface(
                                        color = if (hasMarked) {
                                            if (isPresent) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (hasMarked) {
                                                if (isPresent) "Был 🟢" else "Отсутствовал 🔴"
                                            } else {
                                                "Не отмечен ⚪"
                                            },
                                            color = if (hasMarked) {
                                                if (isPresent) Color(0xFF15803D) else Color(0xFFB91C1C)
                                            } else {
                                                Color(0xFF64748B)
                                            },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 44.dp)
                                            .clickable { showTuitionReminderStudent = student },
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF22C55E).copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, Color(0xFF22C55E).copy(alpha = 0.4f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text("💬", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("WhatsApp Оплата", color = Color(0xFF16A34A), fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 44.dp)
                                            .clickable { onStudentClick(student) },
                                        shape = RoundedCornerShape(8.dp),
                                        color = PrimaryBlue.copy(alpha = 0.1f),
                                        border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Text("🥋", fontSize = 12.sp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Профиль ученика", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(92.dp))

        if (showTuitionReminderStudent != null) {
            TuitionWhatsAppReminderDialog(
                student = showTuitionReminderStudent!!,
                viewModel = viewModel,
                onDismiss = { showTuitionReminderStudent = null }
            )
        }
    }
}

@Composable
fun StudentAttendanceSummaryText(studentId: Int, viewModel: AppViewModel) {
    val attendanceList by viewModel.getAttendanceForStudent(studentId).collectAsStateWithLifecycle(emptyList())
    val total = attendanceList.size
    val present = attendanceList.count { it.isPresent }
    val rate = if (total > 0) (present * 100) / total else 100

    Column(horizontalAlignment = Alignment.End) {
        Text(
            text = "ПОСЕЩАЕМОСТЬ",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF94A3B8)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "$rate% ($present/$total)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                rate >= 80 -> GradeGreen
                rate >= 50 -> Color(0xFFF59E0B)
                else -> Color(0xFFEF4444)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateBeltDialog(
    student: StudentEntity,
    onDismiss: () -> Unit,
    onSave: (StudentEntity, Boolean, Boolean, String, String, String, String) -> Unit
) {
    var selectedBelt by remember { mutableStateOf(student.belt) }
    var recordInHistory by remember { mutableStateOf(true) }
    var isPassed by remember { mutableStateOf(true) }

    var techniqueGrade by remember { mutableStateOf("A") }
    var sparringGrade by remember { mutableStateOf("A") }
    var physicalGrade by remember { mutableStateOf("A") }
    var disciplineGrade by remember { mutableStateOf("A") }

    val belts = listOf("Белый", "Бело-желтый", "Жёлтый", "Желто-зеленый", "Зелёный", "Зелено-синий", "Синий", "Сине-красный", "Красный", "Красно-черный", "1 Дан", "2 Дан", "3 Дан")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Обновление пояса: ${student.name}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Текущий", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        BeltIndicator(belt = student.belt, size = 28)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(student.belt, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Новый", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        BeltIndicator(belt = selectedBelt, size = 28)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(selectedBelt, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    }
                }

                Text("Выберите новый пояс ученика:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)

                val chunks = belts.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    chunks.forEach { chunk ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            chunk.forEach { b ->
                                val isSelected = selectedBelt == b
                                val bColor = getBeltColorRaw(b)
                                val textColor = if (b == "Белый") Color.Black else if (isSelected) Color.White else Color.Black
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedBelt = b },
                                    color = if (isSelected) bColor else Color(0xFFF8FAFC),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) PrimaryBlue else Color(0xFFCBD5E1)
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = b,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Normal,
                                            color = textColor,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (chunk.size < 3) {
                                repeat(3 - chunk.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Divider(color = Color.LightGray.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Записать в историю аттестаций 📜", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Будет создан отчет об экзамене", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = recordInHistory,
                        onCheckedChange = { recordInHistory = it }
                    )
                }

                if (recordInHistory) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Экзамен сдан:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Row {
                                    FilterChip(
                                        selected = isPassed,
                                        onClick = { isPassed = true },
                                        label = { Text("Да ✔", fontSize = 11.sp) }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    FilterChip(
                                        selected = !isPassed,
                                        onClick = { isPassed = false },
                                        label = { Text("Нет ❌", fontSize = 11.sp) }
                                    )
                                }
                            }

                            Text("Оценки по нормативам:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)

                            val gradesList = listOf("A", "B", "C", "D")

                            listOf(
                                "Техника" to techniqueGrade,
                                "Спарринг" to sparringGrade,
                                "Физподготовка" to physicalGrade,
                                "Дисциплина" to disciplineGrade
                            ).forEachIndexed { index, pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(pair.first, fontSize = 11.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        gradesList.forEach { g ->
                                            val isGSelected = pair.second == g
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(
                                                        if (isGSelected) PrimaryBlue else Color.White,
                                                        CircleShape
                                                    )
                                                    .border(1.dp, if (isGSelected) PrimaryBlue else Color.LightGray, CircleShape)
                                                    .clickable {
                                                        when (index) {
                                                            0 -> techniqueGrade = g
                                                            1 -> sparringGrade = g
                                                            2 -> physicalGrade = g
                                                            3 -> disciplineGrade = g
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = g,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isGSelected) Color.White else Color.Black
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
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        student.copy(
                            belt = selectedBelt,
                            rank = getTaekwondoRank(selectedBelt),
                            beltProgress = 10
                        ),
                        recordInHistory,
                        isPassed,
                        techniqueGrade,
                        sparringGrade,
                        physicalGrade,
                        disciplineGrade
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Обновить", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color.Gray)
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentFormDialog(
    student: StudentEntity? = null,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(student?.name ?: "") }
    var age by remember { mutableStateOf(student?.age?.toString() ?: "") }
    var birthDate by remember { mutableStateOf(student?.birthDate ?: "") }
    var height by remember { mutableStateOf(if ((student?.heightCm ?: 0.0) > 0.0) (student?.heightCm ?: 0.0).toString() else "") }
    var weight by remember { mutableStateOf(if ((student?.weightKg ?: 0.0) > 0.0) (student?.weightKg ?: 0.0).toString() else "") }
    var ageCategory by remember { mutableStateOf(student?.ageCategory ?: "") }
    var weightCategory by remember { mutableStateOf(student?.weightCategory ?: "") }
    var parentName by remember { mutableStateOf(student?.parentName ?: "") }
    var parentPhone by remember { mutableStateOf(student?.parentPhone ?: "") }
    var parentPassword by remember { mutableStateOf(student?.parentPassword ?: "1234") }
    var belt by remember { mutableStateOf(student?.belt ?: "Белый") }
    var isPaid by remember { mutableStateOf(student?.isSubscriptionPaid ?: true) }
    var achievements by remember { mutableStateOf(student?.achievements ?: "") }
    var notes by remember { mutableStateOf(student?.notes ?: "") }
    var injuries by remember { mutableStateOf(student?.injuries ?: "") }
    var showValidationError by remember { mutableStateOf(false) }

    val belts = listOf("Белый", "Бело-желтый", "Жёлтый", "Желто-зеленый", "Зелёный", "Зелено-синий", "Синий", "Сине-красный", "Красный", "Красно-черный", "1 Дан", "2 Дан", "3 Дан")

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = PrimaryBlue.copy(alpha = 0.12f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(if (student == null) Icons.Default.PersonAdd else Icons.Default.Edit, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(if (student == null) "Регистрация спортсмена 🥋" else "Редактирование профиля", color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("База учеников YMYT CLUB", fontSize = 11.sp, color = Color.Gray)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Info banner explaining parent login
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryBlue.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.2f))
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "📱 Телефон родителя станет его логином в приложении. Пароль по умолчанию: 1234. Стоимость абонемента: ${YmytClubInfo.MONTHLY_FEE_SOM} сом/мес (оплата с 1 по 10 число).",
                            fontSize = 11.sp,
                            color = PrimaryBlue,
                            lineHeight = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text("Данные спортсмена:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) showValidationError = false
                    },
                    label = { Text("ФИО Спортсмена *") },
                    placeholder = { Text("Иванов Артем") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue) },
                    isError = showValidationError && name.isBlank(),
                    supportingText = if (showValidationError && name.isBlank()) {
                        { Text("Введите ФИО спортсмена", color = Color(0xFFEF4444)) }
                    } else null,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Возраст (лет) *") },
                    placeholder = { Text("10") },
                    leadingIcon = { Icon(Icons.Default.Cake, contentDescription = null, tint = PrimaryBlue) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Belt Selector Horizontal Chips
                Text("Пояс спортсмена:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF1E293B))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(belts) { b ->
                        val isSelected = belt == b
                        val bColor = getBeltColorRaw(b)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) bColor.copy(alpha = 0.2f) else Color(0xFFF1F5F9),
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) bColor else Color(0xFFE2E8F0)),
                            modifier = Modifier.clickable { belt = b }
                        ) {
                            Text(
                                text = b,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF0F172A) else Color(0xFF64748B),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Divider(color = Color(0xFFE2E8F0), modifier = Modifier.padding(vertical = 4.dp))
                Text("Доступ для родителей (Вход в приложение):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))

                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Имя родителя *") },
                    placeholder = { Text("Иван Петрович") },
                    leadingIcon = { Icon(Icons.Default.SupervisorAccount, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = {
                        parentPhone = it
                        if (it.isNotBlank()) showValidationError = false
                    },
                    label = { Text("Телефон родителя (Логин) *") },
                    placeholder = { Text("0555112233") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = PrimaryBlue) },
                    isError = showValidationError && parentPhone.isBlank(),
                    supportingText = if (showValidationError && parentPhone.isBlank()) {
                        { Text("Укажите телефон родителя для входа", color = Color(0xFFEF4444)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = parentPassword,
                    onValueChange = { parentPassword = it },
                    label = { Text("Пароль для входа родителя *") },
                    placeholder = { Text("1234") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Абонемент за текущий месяц:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        Text(if (isPaid) "Оплачено (${YmytClubInfo.MONTHLY_FEE_SOM} сом) 🟢" else "Ожидает оплаты (до 10 числа) 🔴", fontSize = 11.sp, color = if (isPaid) GradeGreen else Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                    }
                    Switch(checked = isPaid, onCheckedChange = { isPaid = it })
                }

                OutlinedTextField(
                    value = achievements,
                    onValueChange = { achievements = it },
                    label = { Text("Достижения (через точку с запятой ';')") },
                    placeholder = { Text("1 место в первенстве города 2024") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметки тренера") },
                    placeholder = { Text("Отличная растяжка, дисциплинирован") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = injuries,
                    onValueChange = { injuries = it },
                    label = { Text("Медицинские ограничения / Травмы") },
                    placeholder = { Text("Нет") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || parentPhone.isBlank()) {
                        showValidationError = true
                        Toast.makeText(context, "Заполните ФИО спортсмена и телефон родителя", Toast.LENGTH_SHORT).show()
                    } else {
                        onSave(
                            StudentEntity(
                                id = student?.id ?: 0,
                                name = name.trim(),
                                age = age.toIntOrNull() ?: 0,
                                belt = belt,
                                parentName = parentName.trim(),
                                parentPhone = parentPhone.trim(),
                                parentPassword = if (parentPassword.isBlank()) "1234" else parentPassword.trim(),
                                isSubscriptionPaid = isPaid,
                                subscriptionPaidDate = student?.subscriptionPaidDate ?: System.currentTimeMillis(),
                                achievements = achievements.trim(),
                                notes = notes.trim(),
                                injuries = if (injuries.isEmpty()) "Нет" else injuries.trim(),
                                avatarUri = student?.avatarUri ?: "",
                                secondaryPhone = student?.secondaryPhone ?: "",
                                rank = getTaekwondoRank(belt, student?.rank ?: ""),
                                beltProgress = student?.beltProgress ?: 50,
                                heightCm = height.toDoubleOrNull() ?: (student?.heightCm ?: 0.0),
                                weightKg = weight.toDoubleOrNull() ?: (student?.weightKg ?: 0.0),
                                birthDate = birthDate.trim(),
                                ageCategory = ageCategory.trim(),
                                weightCategory = weightCategory.trim()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(if (student == null) "Зарегистрировать ученика 🥋" else "Сохранить", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color.Gray)
            }
        }
    )
}

data class GupItem(val gup: String, val beltName: String, val description: String)

fun getGupColor(belt: String): Color {
    val cleanBelt = belt.replace("ё", "е").trim()
    return when (cleanBelt) {
        "Бело-желтый" -> Color(0xFFFBBF24)
        "Желто-зеленый" -> Color(0xFF22C55E)
        "Зелено-синий" -> Color(0xFF3B82F6)
        "Сине-красный" -> Color(0xFFEF4444)
        "Красно-черный" -> Color(0xFF1E293B)
        "Белый" -> Color(0xFFE2E8F0)
        "Желтый" -> Color(0xFFFCD34D)
        "Оранжевый" -> Color(0xFFFB923C)
        "Зеленый" -> Color(0xFF4ADE80)
        "Синий" -> Color(0xFF3B82F6)
        "Красный" -> Color(0xFFEF4444)
        else -> Color(0xFF1E293B)
    }
}

@Composable
fun BeltGraphic(beltName: String, modifier: Modifier = Modifier) {
    val cleanBelt = beltName.replace("ё", "е").trim()
    val baseColor = when {
        cleanBelt.startsWith("Бело") -> Color.White
        cleanBelt.startsWith("Желто") -> Color(0xFFFDE047) // Yellow
        cleanBelt.startsWith("Зелено") -> Color(0xFF4ADE80) // Green
        cleanBelt.startsWith("Сине") -> Color(0xFF3B82F6) // Blue
        cleanBelt.startsWith("Красно") -> Color(0xFFEF4444) // Red
        cleanBelt == "Белый" -> Color.White
        cleanBelt == "Желтый" -> Color(0xFFFDE047)
        cleanBelt == "Зеленый" -> Color(0xFF4ADE80)
        cleanBelt == "Синий" -> Color(0xFF3B82F6)
        cleanBelt == "Красный" -> Color(0xFFEF4444)
        else -> Color(0xFF1E293B)
    }

    val stripeColor = when {
        cleanBelt.endsWith("желтый") -> Color(0xFFFDE047)
        cleanBelt.endsWith("зеленый") -> Color(0xFF4ADE80)
        cleanBelt.endsWith("синий") -> Color(0xFF3B82F6)
        cleanBelt.endsWith("красный") -> Color(0xFFEF4444)
        cleanBelt.endsWith("черный") -> Color(0xFF1E293B)
        else -> null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(baseColor)
            .border(2.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (stripeColor != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .background(stripeColor)
                    .border(1.dp, Color.White.copy(alpha = 0.3f))
            )
        }
        
        Text(
            text = beltName.uppercase(),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            letterSpacing = 1.sp,
            color = if (baseColor == Color.White && stripeColor != Color(0xFF1E293B)) Color(0xFF1E293B) else Color.White,
            modifier = Modifier
                .background(
                    if (baseColor == Color.White && stripeColor != Color(0xFF1E293B)) Color.White.copy(alpha = 0.8f)
                    else Color.Black.copy(alpha = 0.35f),
                    RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun CriteriaGradePicker(
    label: String,
    description: String,
    selectedGrade: String,
    onGradeSelected: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryBlue)
            Text(description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.padding(bottom = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("A", "B", "C", "D", "F").forEach { grade ->
                    val isSelected = selectedGrade == grade
                    val gradeColor = when (grade) {
                        "A" -> Color(0xFF2E7D32)
                        "B" -> Color(0xFF4CAF50)
                        "C" -> Color(0xFFFF9800)
                        "D" -> Color(0xFFFF5722)
                        else -> Color(0xFFD32F2F)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) gradeColor else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (isSelected) gradeColor else MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            .clickable { onGradeSelected(grade) }
                    ) {
                        Text(
                            text = grade,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ------------------------------------------
// 2D. TAB: EXAMS (ЭКЗАМЕНЫ НА ПОЯС)
// ------------------------------------------
@Composable
fun ExamsView(viewModel: AppViewModel) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val exams by viewModel.allExams.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) }
    var showProtocolDialog by remember { mutableStateOf(false) }
    var showPostExamDialog by remember { mutableStateOf(false) }
    var lastEvaluatedStudentName by remember { mutableStateOf("") }
    var lastEvaluatedToBelt by remember { mutableStateOf("") }
    var lastEvaluatedPassed by remember { mutableStateOf(true) }
    var lastTechniqueGrade by remember { mutableStateOf("A") }
    var lastSparringGrade by remember { mutableStateOf("A") }
    var lastPhysicalGrade by remember { mutableStateOf("A") }
    var lastDisciplineGrade by remember { mutableStateOf("A") }

    // Form states
    var selectedStudentId by remember { mutableStateOf<Int?>(null) }
    var fromBelt by remember { mutableStateOf("Белый") }
    var toBelt by remember { mutableStateOf("Жёлтый") }
    var isPassed by remember { mutableStateOf(true) }

    // Criteria grades states
    var techniqueGrade by remember { mutableStateOf("A") }
    var sparringGrade by remember { mutableStateOf("A") }
    var physicalGrade by remember { mutableStateOf("A") }
    var disciplineGrade by remember { mutableStateOf("A") }

    var activeGupIndex by remember { mutableStateOf(0) }
    var displayMode by remember { mutableStateOf(0) } // 0 = По очереди (Слайдер), 1 = Весь путь (Список)

    val belts = listOf("Белый", "Бело-желтый", "Жёлтый", "Желто-зеленый", "Зелёный", "Зелено-синий", "Синий", "Сине-красный", "Красный", "Красно-черный", "1 Дан", "2 Дан", "3 Дан")

    val gupLevelsList = remember {
        listOf(
            GupItem("10 гып", "Белый", "Чистый лист. Отсутствие знаний о тхэквондо, начало пути."),
            GupItem("9 гып", "Бело-желтый", "Переходный этап, первые шаги в освоении базовой техники."),
            GupItem("8 гып", "Желтый", "Земля. Напоминает почву, в которую пускаются первые корни знаний тхэквондо."),
            GupItem("7 гып", "Желто-зеленый", "Закрепление базы, подготовка к более сложным координационным движениям."),
            GupItem("6 гып", "Зеленый", "Ростки. Символизирует первые зеленые побеги, техника начинает расти и развиваться."),
            GupItem("5 гып", "Зелено-синий", "Переход к продвинутой технике ударов в прыжках и с разворота."),
            GupItem("4 гып", "Синий", "Небо. Дерево растет вверх, к небу. Ученик уже имеет силу и понимает философию."),
            GupItem("3 гып", "Сине-красный", "Высокий уровень контроля. Подготовка к переходу в категорию старших учеников."),
            GupItem("2 гып", "Красный", "Опасность. Знак предупреждения. Ученик обладает серьезной силой, но обязан жестко контролировать себя, чтобы не навредить окружающим."),
            GupItem("1 гып", "Красно-черный", "Кандидатский пояс. Последний шаг перед мастерской степенью. Технически ученик готов к черному поясу.")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        FeatureHeaderBanner(
            title = "Экзамены и Аттестации 🥋",
            subtitle = "Присвоение поясов, история сдачи и шкала гыпов",
            icon = Icons.Default.Stars,
            badgeText = "Гып шкала",
            badgeColor = GradeOrange
        )

        // Tab row for clean layout separation
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            contentColor = PrimaryBlue,
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            listOf("Аттестация 📝", "История 📜", "Шкала гып 🥋").forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                // Registration Form Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Регистрация экзамена", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        
                        Button(
                            onClick = { showProtocolDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Протокол Word (А4) 📄", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Параметры аттестации", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryBlue)

                            // Dropdown Selector
                            Text("Выберите ученика:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            var expandedDropdown by remember { mutableStateOf(false) }
                            val currentStudent = students.find { it.id == selectedStudentId }

                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { expandedDropdown = true },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(currentStudent?.name ?: "Выбрать ученика")
                                }

                                DropdownMenu(
                                    expanded = expandedDropdown,
                                    onDismissRequest = { expandedDropdown = false }
                                ) {
                                    students.forEach { s ->
                                        DropdownMenuItem(
                                            text = { Text(s.name) },
                                            onClick = {
                                                selectedStudentId = s.id
                                                fromBelt = s.belt
                                                expandedDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("С какого пояса:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    var exp1 by remember { mutableStateOf(false) }
                                    Box {
                                        OutlinedButton(onClick = { exp1 = true }, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) { Text(fromBelt) }
                                        DropdownMenu(expanded = exp1, onDismissRequest = { exp1 = false }) {
                                            belts.forEach { b ->
                                                DropdownMenuItem(text = { Text(b) }, onClick = { fromBelt = b; exp1 = false })
                                            }
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text("На какой пояс:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    var exp2 by remember { mutableStateOf(false) }
                                    Box {
                                        OutlinedButton(onClick = { exp2 = true }, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) { Text(toBelt) }
                                        DropdownMenu(expanded = exp2, onDismissRequest = { exp2 = false }) {
                                            belts.forEach { b ->
                                                DropdownMenuItem(text = { Text(b) }, onClick = { toBelt = b; exp2 = false })
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Результат экзамена:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Row {
                                    FilterChip(
                                        selected = isPassed,
                                        onClick = { isPassed = true },
                                        label = { Text("Сдал ✔") }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    FilterChip(
                                        selected = !isPassed,
                                        onClick = { isPassed = false },
                                        label = { Text("Не сдал ❌") }
                                    )
                                }
                            }
                        }
                    }

                    Text("Оценка по 4 критериям", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)

                    CriteriaGradePicker(
                        label = "1. Базовая техника (Кибон Донджак / 기본 동작) 🥋",
                        description = "Стойки (Сеоги), блоки и удары руками, траектория ударов ногами (Чаги).",
                        selectedGrade = techniqueGrade,
                        onGradeSelected = { techniqueGrade = it }
                    )

                    CriteriaGradePicker(
                        label = "2. Условный спарринг (Ханбон Керуги / 한번 겨루기) ⚔",
                        description = "Контроль дистанции, тайминг, фиксация контратаки в паре сантиметров от партнера, выкрик (кихэп).",
                        selectedGrade = sparringGrade,
                        onGradeSelected = { sparringGrade = it }
                    )

                    CriteriaGradePicker(
                        label = "3. Физическая подготовка и гибкость (Чэрек / 체력) 🤸",
                        description = "Продольный и поперечный шпагат, выносливость, сила (отжимания на кулаках), высокие удары ногами.",
                        selectedGrade = physicalGrade,
                        onGradeSelected = { physicalGrade = it }
                    )

                    CriteriaGradePicker(
                        label = "4. Дисциплина, этикет и характер (Тэдо / 태до) 🙇",
                        description = "Внешний вид (чистый добок, правильно завязан пояс), поклоны флагу, тренеру, психологическая стойкость.",
                        selectedGrade = disciplineGrade,
                        onGradeSelected = { disciplineGrade = it }
                    )

                    if (selectedStudentId == null) {
                        Text(
                            text = "⚠️ Выберите ученика в разделе «Параметры аттестации» выше",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFD97706)
                        )
                    }

                    Button(
                        onClick = {
                            val sid = selectedStudentId
                            if (sid == null) {
                                Toast.makeText(context, "Сначала выберите ученика выше 👆", Toast.LENGTH_SHORT).show()
                            } else {
                                val currentStud = students.find { it.id == sid }
                                lastEvaluatedStudentName = currentStud?.name ?: "Спортсмен"
                                lastEvaluatedToBelt = toBelt
                                lastEvaluatedPassed = isPassed
                                lastTechniqueGrade = techniqueGrade
                                lastSparringGrade = sparringGrade
                                lastPhysicalGrade = physicalGrade
                                lastDisciplineGrade = disciplineGrade

                                viewModel.addExamRecord(
                                    studentId = sid,
                                    fromBelt = fromBelt,
                                    toBelt = toBelt,
                                    isPassed = isPassed,
                                    date = AppViewModel.getTodayDateString(),
                                    techniqueGrade = techniqueGrade,
                                    sparringGrade = sparringGrade,
                                    physicalGrade = physicalGrade,
                                    disciplineGrade = disciplineGrade
                                )
                                // Show post exam dialog with Word A4 export action
                                showPostExamDialog = true
                                // Reset fields slightly
                                selectedStudentId = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .defaultMinSize(minHeight = 50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selectedStudentId != null) PrimaryBlue else Color(0xFF94A3B8)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Записать оценку и сформировать лист А4 📄", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(88.dp))
                }
            }
            1 -> {
                // History Content
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("История аттестаций учеников", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        Button(
                            onClick = { showProtocolDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A8A)),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Ведомость Word (А4) 📄", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    if (exams.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("История пуста", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(exams) { record ->
                                val stud = students.find { it.id == record.studentId }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(stud?.name ?: "Удаленный ученик", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    BeltIndicator(belt = record.toBelt)
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Переход: ${record.fromBelt} ➔ ${record.toBelt}", fontSize = 12.sp, color = Color.Gray)
                                                }
                                                Text("Дата: ${formatDateForUi(record.date)}", fontSize = 11.sp, color = Color.Gray)
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                    color = if (record.isPassed) GradeGreen.copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text(
                                                        text = if (record.isPassed) "СДАЛ ✔" else "НЕ СДАЛ ❌",
                                                        color = if (record.isPassed) GradeGreen else Color.Red,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(4.dp))
                                                IconButton(onClick = { viewModel.deleteExamRecord(record.id) }) {
                                                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red, modifier = Modifier.size(20.dp))
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Divider(color = Color.LightGray.copy(alpha = 0.3f))
                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text("Оценки по критериям аттестации:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                        Spacer(modifier = Modifier.height(6.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(
                                                "Техника" to record.techniqueGrade,
                                                "Спарринг" to record.sparringGrade,
                                                "ОФП" to record.physicalGrade,
                                                "Этикет" to record.disciplineGrade
                                            ).forEach { (criteria, grade) ->
                                                val gradeColor = when (grade) {
                                                    "A" -> Color(0xFF2E7D32)
                                                    "B" -> Color(0xFF4CAF50)
                                                    "C" -> Color(0xFFFF9800)
                                                    "D" -> Color(0xFFFF5722)
                                                    else -> Color(0xFFD32F2F)
                                                }
                                                Surface(
                                                    color = gradeColor.copy(alpha = 0.08f),
                                                    border = BorderStroke(1.dp, gradeColor.copy(alpha = 0.3f)),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(vertical = 6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Text(criteria, fontSize = 9.sp, color = Color.Gray, maxLines = 1)
                                                        Text(grade, fontWeight = FontWeight.Black, fontSize = 14.sp, color = gradeColor)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                // Gups Scale and Philosophy Guide
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Путь к чёрному поясу 🥋", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    Text("В тхэквондо путь ученика разделен на 10 гыпов (разрядов) от белого до красно-черного пояса, за которыми следует мастерская степень (дан).", fontSize = 12.sp, color = Color.Gray)

                    // Toggle Display Mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("По очереди (Слайдер) 🔍", "Весь путь (Список) 📜").forEachIndexed { index, modeName ->
                            val isSelected = displayMode == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent)
                                    .clickable { displayMode = index }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = modeName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PrimaryBlue else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }

                    if (displayMode == 0) {
                        // Slider / Stepper Mode
                        val currentItem = gupLevelsList[activeGupIndex]
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Progress Indicator Capsules
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    gupLevelsList.forEachIndexed { idx, _ ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(
                                                    if (idx == activeGupIndex) PrimaryBlue
                                                    else if (idx < activeGupIndex) PrimaryBlue.copy(alpha = 0.3f)
                                                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                                )
                                                .clickable { activeGupIndex = idx }
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ступень ${activeGupIndex + 1} из 10",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )

                                    Text(
                                        text = currentItem.gup,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = PrimaryBlue
                                    )
                                }

                                // Interactive Belt Graphic
                                BeltGraphic(beltName = currentItem.beltName)

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Символизм и значение:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryBlue
                                    )
                                    Text(
                                        text = currentItem.description,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 18.sp
                                    )
                                }

                                // Next / Previous Navigation Controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { if (activeGupIndex > 0) activeGupIndex-- },
                                        modifier = Modifier.weight(1f),
                                        enabled = activeGupIndex > 0,
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Назад ◀", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = { if (activeGupIndex < gupLevelsList.size - 1) activeGupIndex++ },
                                        modifier = Modifier.weight(1f),
                                        enabled = activeGupIndex < gupLevelsList.size - 1,
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Далее ▶", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    } else {
                        // Vertical Timeline Mode
                        gupLevelsList.forEachIndexed { index, item ->
                            val rootColor = getGupColor(item.beltName)
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Left colored indicator
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp, 40.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(rootColor)
                                            .border(1.dp, Color.Gray.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = item.gup,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = PrimaryBlue
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = item.beltName + " пояс",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.description,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(88.dp))
                }
            }
        }
    }

    if (showPostExamDialog) {
        PostExamSuccessDialog(
            studentName = lastEvaluatedStudentName,
            toBelt = lastEvaluatedToBelt,
            isPassed = lastEvaluatedPassed,
            techniqueGrade = lastTechniqueGrade,
            sparringGrade = lastSparringGrade,
            physicalGrade = lastPhysicalGrade,
            disciplineGrade = lastDisciplineGrade,
            onOpenWordProtocol = {
                showProtocolDialog = true
            },
            onDismiss = {
                showPostExamDialog = false
            }
        )
    }

    if (showProtocolDialog) {
        BeltExamProtocolDialog(
            students = students,
            exams = exams,
            onDismiss = { showProtocolDialog = false }
        )
    }
}

// ------------------------------------------
// 2E. TAB: STATISTICS (СТАТИСТИКА И РЕЙТИНГ)
// ------------------------------------------
@Composable
fun StatsView(viewModel: AppViewModel) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val exams by viewModel.allExams.collectAsStateWithLifecycle()
    val allPlans by viewModel.allPlans.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        FeatureHeaderBanner(
            title = "Аналитика и Тренды 📊",
            subtitle = "Сводные отчёты клуба, статистика посещаемости и лидерборды",
            icon = Icons.Default.BarChart,
            badgeText = "Анализ",
            badgeColor = PrimaryBlue
        )

        // Total Counts Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Всего учеников", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("${students.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Аттестаций", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("${exams.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Проведено тренировок", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Text("${allPlans.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GradeGreen)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recharts-style trends and belt progress over time
        DashboardTrendsVisualizationCard(viewModel = viewModel)

        Spacer(modifier = Modifier.height(20.dp))

        // Student Rankings
        Text("Рейтинг учеников", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                if (students.isEmpty()) {
                    Text("Нет данных для отображения", color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                } else {
                    students.forEachIndexed { index, s ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = when (index) {
                                        0 -> Color(0xFFFFD700) // Gold
                                        1 -> Color(0xFFC0C0C0) // Silver
                                        2 -> Color(0xFFCD7F32) // Bronze
                                        else -> PrimaryBlue.copy(alpha = 0.1f)
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            color = if (index < 3) Color.White else PrimaryBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                BeltIndicator(belt = s.belt)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.name, fontWeight = FontWeight.SemiBold)
                            }

                            val activeBeltString = s.belt
                            Text(
                                text = activeBeltString,
                                color = getBeltColorRaw(activeBeltString),
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        if (index < students.size - 1) {
                            Divider(color = Color.LightGray.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Training history notes
        Text("Архив тренировок (планы)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
        Spacer(modifier = Modifier.height(8.dp))

        if (allPlans.isEmpty()) {
            Text("История планов тренировок пуста", color = Color.Gray)
        } else {
            allPlans.forEach { p ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatDateForUi(p.date), fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            Text("Общее время: ${p.warmup + p.stretching + p.technique + p.poomsae + p.sparring + p.strength + p.cooldown} мин", fontSize = 12.sp, color = Color.Gray)
                        }
                        if (p.notes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Задание: ${p.notes}", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ------------------------------------------
// RECHARTS-STYLE CUSTOM COMPOSE CHART
// ------------------------------------------
@Composable
fun DashboardTrendsVisualizationCard(viewModel: AppViewModel) {
    val allAttendance by viewModel.allAttendance.collectAsStateWithLifecycle()
    val exams by viewModel.allExams.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(0) } // 0 = Attendance, 1 = Belt Progress

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Тренды и Прогресс",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    )
                }

                // Small segmented tabs
                Row(
                    modifier = Modifier
                        .background(Color(0xFFF1F5F9), RoundedCornerShape(20.dp))
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val tabs = listOf("Посещаемость", "Пояса")
                    tabs.forEachIndexed { index, text ->
                        val isSelected = selectedTab == index
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (isSelected) Color.White else Color.Transparent)
                                .clickable { selectedTab = index }
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = text,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) PrimaryBlue else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // Attendance Trends
                val monthlyData = remember(allAttendance) {
                    allAttendance
                        .groupBy { it.date.substring(0, 7) }
                        .map { (monthStr, records) ->
                            val total = records.size
                            val present = records.count { it.isPresent }
                            val rate = if (total > 0) present.toFloat() / total else 0f
                            monthStr to rate
                        }
                        .sortedBy { it.first }
                        .takeLast(6)
                }

                if (monthlyData.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Нет данных о посещаемости", color = Color.Gray, fontSize = 13.sp)
                    }
                } else {
                    Column {
                        Text(
                            text = "Процент посещений тренировок за последние 6 месяцев",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val height = size.height

                                // Draw dotted horizontal gridlines (recharts style)
                                val gridLines = 4
                                for (i in 0..gridLines) {
                                    val y = (height / gridLines) * i
                                    drawLine(
                                        color = Color(0xFFE2E8F0),
                                        start = Offset(0f, y),
                                        end = Offset(width, y),
                                        strokeWidth = 1f,
                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                    )
                                }

                                val pointsCount = monthlyData.size
                                val xSpacing = if (pointsCount > 1) width / (pointsCount - 1) else width
                                val path = Path()
                                val areaPath = Path()

                                val points = monthlyData.mapIndexed { i, (_, rate) ->
                                    val x = i * xSpacing
                                    val y = height - (rate * height * 0.8f) - (height * 0.1f)
                                    Offset(x, y)
                                }

                                if (points.isNotEmpty()) {
                                    path.moveTo(points[0].x, points[0].y)
                                    areaPath.moveTo(points[0].x, height)
                                    areaPath.lineTo(points[0].x, points[0].y)

                                    for (i in 1 until points.size) {
                                        path.lineTo(points[i].x, points[i].y)
                                        areaPath.lineTo(points[i].x, points[i].y)
                                    }

                                    areaPath.lineTo(points.last().x, height)
                                    areaPath.close()

                                    // Fill Area Gradient
                                    drawPath(
                                        path = areaPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                PrimaryBlue.copy(alpha = 0.35f),
                                                PrimaryBlue.copy(alpha = 0.0f)
                                            )
                                        )
                                    )

                                    // Draw Stroke Path
                                    drawPath(
                                        path = path,
                                        color = PrimaryBlue,
                                        style = Stroke(
                                            width = 3.dp.toPx(),
                                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                            join = androidx.compose.ui.graphics.StrokeJoin.Round
                                        )
                                    )

                                    // Draw Outer Rings and Inner Points
                                    points.forEach { pt ->
                                        drawCircle(
                                            color = PrimaryBlue,
                                            radius = 5.dp.toPx(),
                                            center = pt
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = 2.5.dp.toPx(),
                                            center = pt
                                        )
                                    }
                                }
                            }
                        }

                        // Labels Row
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            monthlyData.forEach { (monthStr, rate) ->
                                val percent = (rate * 100).toInt()
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = getShortMonthName("$monthStr-01"),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF475569)
                                    )
                                    Text(
                                        text = "$percent%",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PrimaryBlue
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Belt Progress over time
                val monthlyPromotions = remember(exams) {
                    exams
                        .filter { it.isPassed }
                        .groupBy { it.date.substring(0, 7) }
                        .map { (monthStr, records) ->
                            monthStr to records.size
                        }
                        .sortedBy { it.first }
                        .takeLast(6)
                }

                if (monthlyPromotions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Нет данных о росте поясов", color = Color.Gray, fontSize = 13.sp)
                    }
                } else {
                    Column {
                        Text(
                            text = "Количество успешных аттестаций по месяцам",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val width = size.width
                                val height = size.height

                                // Draw dotted horizontal gridlines
                                val gridLines = 4
                                for (i in 0..gridLines) {
                                    val y = (height / gridLines) * i
                                    drawLine(
                                        color = Color(0xFFE2E8F0),
                                        start = Offset(0f, y),
                                        end = Offset(width, y),
                                        strokeWidth = 1f,
                                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                    )
                                }

                                val pointsCount = monthlyPromotions.size
                                val xSpacing = if (pointsCount > 1) width / (pointsCount - 1) else width
                                val maxVal = (monthlyPromotions.maxOfOrNull { it.second } ?: 1).toFloat().coerceAtLeast(3f)

                                val path = Path()
                                val areaPath = Path()

                                val points = monthlyPromotions.mapIndexed { i, (_, count) ->
                                    val x = i * xSpacing
                                    val rate = count.toFloat() / maxVal
                                    val y = height - (rate * height * 0.8f) - (height * 0.1f)
                                    Offset(x, y)
                                }

                                if (points.isNotEmpty()) {
                                    path.moveTo(points[0].x, points[0].y)
                                    areaPath.moveTo(points[0].x, height)
                                    areaPath.lineTo(points[0].x, points[0].y)

                                    for (i in 1 until points.size) {
                                        path.lineTo(points[i].x, points[i].y)
                                        areaPath.lineTo(points[i].x, points[i].y)
                                    }

                                    areaPath.lineTo(points.last().x, height)
                                    areaPath.close()

                                    // Fill Area Gradient
                                    drawPath(
                                        path = areaPath,
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                SecondaryBlue.copy(alpha = 0.35f),
                                                SecondaryBlue.copy(alpha = 0.0f)
                                            )
                                        )
                                    )

                                    // Draw Stroke Path
                                    drawPath(
                                        path = path,
                                        color = SecondaryBlue,
                                        style = Stroke(
                                            width = 3.dp.toPx(),
                                            cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                            join = androidx.compose.ui.graphics.StrokeJoin.Round
                                        )
                                    )

                                    // Draw Outer Rings and Inner Points
                                    points.forEach { pt ->
                                        drawCircle(
                                            color = SecondaryBlue,
                                            radius = 5.dp.toPx(),
                                            center = pt
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = 2.5.dp.toPx(),
                                            center = pt
                                        )
                                    }
                                }
                            }
                        }

                        // Labels Row
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            monthlyPromotions.forEach { (monthStr, count) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = getShortMonthName("$monthStr-01"),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF475569)
                                    )
                                    Text(
                                        text = "+$count",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = SecondaryBlue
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

// ------------------------------------------
// 2F. TAB: SETTINGS (НАСТРОЙКИ ТРЕНЕРА)
// ------------------------------------------
@Composable
fun SettingsView(
    viewModel: AppViewModel,
    coachEmail: String = "",
    isPrimaryCoach: Boolean = false
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val schedule by viewModel.schedule.collectAsStateWithLifecycle()
    val gallery by viewModel.gallery.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val coachAccessConfig by viewModel.coachAccessConfig.collectAsStateWithLifecycle()

    // Expanded Club & Preferences state
    val clubName by viewModel.clubName.collectAsStateWithLifecycle()
    val headCoachName by viewModel.headCoachName.collectAsStateWithLifecycle()
    val contactPhone by viewModel.contactPhone.collectAsStateWithLifecycle()
    val clubAddress by viewModel.clubAddress.collectAsStateWithLifecycle()
    val tuitionFee by viewModel.tuitionFee.collectAsStateWithLifecycle()
    val pushVibration by viewModel.pushVibrationEnabled.collectAsStateWithLifecycle()
    val pushSound by viewModel.pushSoundEnabled.collectAsStateWithLifecycle()
    val autoSync by viewModel.autoCloudSync.collectAsStateWithLifecycle()
    val lastSyncTime by viewModel.lastSyncTimestamp.collectAsStateWithLifecycle()

    var editClubName by remember(clubName) { mutableStateOf(clubName) }
    var editCoachName by remember(headCoachName) { mutableStateOf(headCoachName) }
    var editPhone by remember(contactPhone) { mutableStateOf(contactPhone) }
    var editAddress by remember(clubAddress) { mutableStateOf(clubAddress) }
    var editTuitionFee by remember(tuitionFee) { mutableStateOf(tuitionFee.toInt().toString()) }
    var clubInfoStatus by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf(false) }
    var showSchedulePreviewDialog by remember { mutableStateOf(false) }

    var secondCoachEmailInput by remember(coachAccessConfig?.secondCoachEmail) {
        mutableStateOf(coachAccessConfig?.secondCoachEmail.orEmpty())
    }
    var isSavingCoachAccess by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }
    var isPasswordError by remember { mutableStateOf(false) }

    // Announcements state
    var announceTitle by remember { mutableStateOf("") }
    var announceContent by remember { mutableStateOf("") }
    var announcePriority by remember { mutableStateOf("Информация") } // "Срочно", "Важно", "Информация"

    // Schedule cancellation state helper
    var activeCancelSlotId by remember { mutableStateOf<Int?>(null) }
    var cancelReasonText by remember { mutableStateOf("") }

    // New schedule slot states
    var scheduleDay by remember { mutableStateOf("Понедельник") }
    var scheduleTime by remember { mutableStateOf("") }
    var scheduleGroup by remember { mutableStateOf("") }

    // Gallery state helper
    var newAlbumTitle by remember { mutableStateOf("") }
    var newAlbumDate by remember { mutableStateOf("") }

    // Parent Alerting system states
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    var alertTitle by remember { mutableStateOf("") }
    var alertContent by remember { mutableStateOf("") }
    var alertType by remember { mutableStateOf("Турнир") } // "Турнир", "Расписание", "Срочно", "Общее"
    var alertTargetGroup by remember { mutableStateOf("all") } // "all", "beginners", "advanced"
    var alertStatusMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FeatureHeaderBanner(
            title = "Настройки и Управление ⚙️",
            subtitle = "Параметры клуба, тема оформления, Push-уведомления и безопасность",
            icon = Icons.Default.Settings,
            badgeText = "Система",
            badgeColor = PrimaryBlue
        )

        // --- PANEL 0: THEME & DISPLAY PREFERENCES ---
        val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Тема оформления и режим 🌓",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                        Text(
                            text = if (isDarkMode) "Активен ночной режим (Dark Mode)" else "Активен дневной режим (Light Mode)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = { viewModel.toggleDarkMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFFFD54F),
                            checkedTrackColor = PrimaryBlue,
                            uncheckedThumbColor = PrimaryBlue,
                            uncheckedTrackColor = Color(0xFFE2E8F0)
                        ),
                        thumbContent = {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = if (isDarkMode) Color.Black else Color.White
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Day Mode Preset Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { if (isDarkMode) viewModel.toggleDarkMode() },
                        shape = RoundedCornerShape(12.dp),
                        color = if (!isDarkMode) PrimaryBlue.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.5.dp,
                            if (!isDarkMode) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LightMode,
                                contentDescription = null,
                                tint = if (!isDarkMode) PrimaryBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Дневной ☀️",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (!isDarkMode) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Night Mode Preset Button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { if (!isDarkMode) viewModel.toggleDarkMode() },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDarkMode) PrimaryBlue.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.5.dp,
                            if (isDarkMode) PrimaryBlueDark else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DarkMode,
                                contentDescription = null,
                                tint = if (isDarkMode) Color(0xFFFFD54F) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ночной 🌙",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (isDarkMode) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // --- PANEL: LANGUAGE PREFERENCES (ТИЛ ТАНДОО / ВЫБОР ЯЗЫКА) ---
        val appLang by viewModel.appLanguage.collectAsStateWithLifecycle()
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (appLang == AppLanguage.KG) "Тилди которуу жана тандоо 🇰🇬 / 🇷🇺" else "Выбор языка приложения 🇷🇺 / 🇰🇬",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                        Text(
                            text = if (appLang == AppLanguage.KG) "Учурдагы тил: Кыргыз тили (Кыргызча)" else "Текущий язык: Русский (Русский)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Kyrgyz button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                viewModel.setAppLanguage(AppLanguage.KG)
                                TaekwondoAudioService.playClickSound()
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (appLang == AppLanguage.KG) PrimaryBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.5.dp,
                            if (appLang == AppLanguage.KG) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = "🇰🇬", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Кыргызча",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (appLang == AppLanguage.KG) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Russian button
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                viewModel.setAppLanguage(AppLanguage.RU)
                                TaekwondoAudioService.playClickSound()
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (appLang == AppLanguage.RU) PrimaryBlue.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.5.dp,
                            if (appLang == AppLanguage.RU) PrimaryBlue else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(text = "🇷🇺", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Русский",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (appLang == AppLanguage.RU) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // --- PANEL 1: CLUB INFORMATION & TUITION FEE ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Информация о Клубе и Абонементе 🥋", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                    Surface(
                        color = PrimaryBlue.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "${students.size} спортсменов",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text("Эти данные отображаются в карточках учеников и личном кабинете родителей", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = editClubName,
                    onValueChange = { editClubName = it },
                    label = { Text("Название спортивного клуба") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = editCoachName,
                    onValueChange = { editCoachName = it },
                    label = { Text("ФИО Главного Тренера") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it },
                        label = { Text("Телефон для связи") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                    )

                    OutlinedTextField(
                        value = editTuitionFee,
                        onValueChange = { editTuitionFee = it.filter { char -> char.isDigit() } },
                        label = { Text("Оплата (сом/мес)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                    )
                }

                // Quick fee chips
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Быстрый выбор оклады:", fontSize = 11.sp, color = Color.Gray)
                    listOf(1500, 1800, 2000, 2500).forEach { fee ->
                        Surface(
                            color = if (editTuitionFee == fee.toString()) PrimaryBlue else Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.clickable { editTuitionFee = fee.toString() }
                        ) {
                            Text(
                                text = "$fee с.",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (editTuitionFee == fee.toString()) Color.White else Color.DarkGray,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = editAddress,
                    onValueChange = { editAddress = it },
                    label = { Text("Адрес зала / Спортивного комплекса") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                )

                if (clubInfoStatus.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(clubInfoStatus, color = GradeGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (editClubName.isNotBlank()) viewModel.updateClubName(editClubName)
                        if (editCoachName.isNotBlank()) viewModel.updateHeadCoachName(editCoachName)
                        if (editPhone.isNotBlank()) viewModel.updateContactPhone(editPhone)
                        if (editAddress.isNotBlank()) viewModel.updateClubAddress(editAddress)
                        val feeVal = editTuitionFee.toDoubleOrNull()
                        if (feeVal != null && feeVal > 0) viewModel.updateTuitionFee(feeVal)

                        clubInfoStatus = "✅ Данные клуба и стоимость абонемента сохранены!"
                        Toast.makeText(context, "Параметры клуба обновлены", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Сохранить параметры клуба", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- PANEL 2: SYSTEM PREFERENCES & CLOUD BACKUP ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Системные Настройки и Синхронизация 🔔", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                Text("Управление эффектами push-уведомлений и резервным копированием", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(14.dp))

                // Toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Звук Push-уведомлений", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Воспроизводить системный звук при получении", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = pushSound,
                        onCheckedChange = { viewModel.togglePushSound(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Вибрация при Push", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Тактильный отклик при новых сообщениях", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = pushVibration,
                        onCheckedChange = { viewModel.togglePushVibration(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Авто-синхронизация с Облаком", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Сохранять данные в облаке при изменениях", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = autoSync,
                        onCheckedChange = { viewModel.toggleAutoCloudSync(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                var soundEffectsOn by remember { mutableStateOf(TaekwondoAudioService.isSoundEffectsEnabled) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Спортивные звуки и таймер (Гонг/Бипы) 🔔", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Звуковой сигнал старта, отсчета 3-2-1 и окончания раундов", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = soundEffectsOn,
                        onCheckedChange = { 
                            soundEffectsOn = it
                            TaekwondoAudioService.isSoundEffectsEnabled = it
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                var voiceAnnounceOn by remember { mutableStateOf(TaekwondoAudioService.isVoiceAnnouncementsEnabled) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Корейская голосовая озвучка (TTS) 🇰🇷", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Озвучка команд («Сиджак!», «Кыман!») и похвалы за ДЗ", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = voiceAnnounceOn,
                        onCheckedChange = { 
                            voiceAnnounceOn = it
                            TaekwondoAudioService.isVoiceAnnouncementsEnabled = it
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryBlue)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Cloud Status Box
                Surface(
                    color = Color(0xFFF8FAFC),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFF10B981), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Облачный статус: Подключено", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Синхронизация: $lastSyncTime", fontSize = 11.sp, color = Color.Gray)
                        }

                        Button(
                            onClick = {
                                viewModel.triggerManualSync()
                                Toast.makeText(context, "Данные синхронизированы с облаком!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Sync, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Синхронизировать", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showExportDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PrimaryBlue)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Экспорт отчета и бэкап данных 📊", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- PANEL 3: 2-COACH GOOGLE ACCESS CONTROL ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Доступ 2 тренеров (Google) 🔐",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "В кабинет тренера могут входить строго только 2 указанных Google-аккаунта.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF0FDF4),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isPrimaryCoach) "✅ Вы вошли как Главный тренер (1/2)" else "✅ Вы вошли как Второй тренер (2/2)",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534)
                        )
                        Text(
                            text = coachEmail.ifBlank { CoachAccessConstants.PRIMARY_COACH_EMAIL },
                            fontSize = 12.sp,
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Тренер 1 (Главный): ${coachAccessConfig?.primaryCoachEmail ?: CoachAccessConstants.PRIMARY_COACH_EMAIL}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                val activeSecondCoach = coachAccessConfig?.secondCoachEmail?.trim().orEmpty()
                Text(
                    text = "Тренер 2 (Напарник): ${activeSecondCoach.ifBlank { "пока не назначен" }}",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (activeSecondCoach.isNotBlank()) PrimaryBlue else Color(0xFF64748B)
                )

                if (isPrimaryCoach) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = secondCoachEmailInput,
                        onValueChange = {
                            secondCoachEmailInput = it
                            statusMessage = ""
                        },
                        label = { Text("Google email второго тренера") },
                        placeholder = { Text("coach2@gmail.com") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = PrimaryBlue) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("second_coach_email_input"),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                    )

                    if (statusMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusMessage,
                            color = if (isPasswordError) Color(0xFFEF4444) else GradeGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    isSavingCoachAccess = true
                                    statusMessage = ""
                                    val result = viewModel.updateSecondCoachEmail(secondCoachEmailInput)
                                    isSavingCoachAccess = false
                                    if (result.isSuccess) {
                                        isPasswordError = false
                                        statusMessage = if (secondCoachEmailInput.isBlank()) {
                                            "✅ Второй тренер удалён из списка доступа"
                                        } else {
                                            "✅ Доступ для 2-го тренера сохранён!"
                                        }
                                        Toast.makeText(context, "Список тренеров обновлён", Toast.LENGTH_SHORT).show()
                                    } else {
                                        isPasswordError = true
                                        statusMessage = result.exceptionOrNull()?.localizedMessage
                                            ?: "Ошибка сохранения email второго тренера"
                                    }
                                }
                            },
                            enabled = !isSavingCoachAccess,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("save_second_coach_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (isSavingCoachAccess) "Сохранение..." else "Сохранить 2-го тренера",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        if (activeSecondCoach.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        isSavingCoachAccess = true
                                        statusMessage = ""
                                        val result = viewModel.updateSecondCoachEmail("")
                                        isSavingCoachAccess = false
                                        if (result.isSuccess) {
                                            secondCoachEmailInput = ""
                                            isPasswordError = false
                                            statusMessage = "✅ Доступ 2-го тренера отключён"
                                        } else {
                                            isPasswordError = true
                                            statusMessage = result.exceptionOrNull()?.localizedMessage
                                                ?: "Ошибка обновления"
                                        }
                                    }
                                },
                                enabled = !isSavingCoachAccess,
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Убрать", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Изменять email второго тренера может только главный тренер.",
                        fontSize = 11.5.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.logout()
                        GoogleAuthHelper.signOut(credentialManager, scope)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Выйти из Google-аккаунта тренера", color = Color(0xFF334155), fontWeight = FontWeight.Bold)
                }
            }
        }

        // --- ALERT TRIGGER SYSTEM PANEL ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "🚨 Оповещение родителей (Мгновенные Alerts)",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE11D48) // High contrast Rose/Red for alert status
                )
                Text(
                    text = "Симуляция отправки важных PUSH-уведомлений о турнирах или изменениях в расписании.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Preset template selectors
                Text("Быстрые шаблоны для проверки 💡", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf(
                        Triple("Турнир 🏆", "Кубок Токмока 🏆", "Уважаемые родители! 18 июля пройдет Кубок города по Тхэквондо WT. Заявки принимаются до пятницы. Оргвзнос: 500 сом. Сбор у Дворца Спорта в 8:00."),
                        Triple("Расписание 📅", "Перенос тренировки 📅", "Внимание! Тренировки в среду пройдут на 1 час позже из-за ремонтных работ в спортивном зале. Младшая группа: 19:00, Старшая: 21:00."),
                        Triple("Отмена ⚠️", "Отмена занятий из-за праздника 🚫", "Уважаемые родители! В связи с праздничным днем 9 июля тренировки во всех группах отменяются. Ждем всех на занятиях в пятницу по обычному графику."),
                        Triple("Интенсив 🥋", "Спарринг-семинар в субботу 🥋", "В эту субботу в 10:00 состоится спарринг-семинар для всех групп. Обязательно иметь при себе полный комплект защитного снаряжения.")
                    )
                    presets.forEach { preset ->
                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.clickable {
                                alertTitle = preset.second
                                alertContent = preset.third
                                alertType = when {
                                    preset.first.contains("Турнир") -> "Турнир"
                                    preset.first.contains("Расписание") -> "Расписание"
                                    preset.first.contains("Отмена") -> "Срочно"
                                    else -> "Общее"
                                }
                            }
                        ) {
                            Text(
                                text = preset.first,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Alert Title field
                OutlinedTextField(
                    value = alertTitle,
                    onValueChange = { alertTitle = it },
                    label = { Text("Заголовок оповещения") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFE11D48))
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Alert Content field
                OutlinedTextField(
                    value = alertContent,
                    onValueChange = { alertContent = it },
                    label = { Text("Текст сообщения родителям") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFE11D48))
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Alert Type Select
                Text("Тип оповещения:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Турнир", "Расписание", "Срочно", "Общее").forEach { type ->
                        val selected = alertType == type
                        FilterChip(
                            selected = selected,
                            onClick = { alertType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (type) {
                                    "Срочно" -> Color(0xFFEF4444)
                                    "Турнир" -> Color(0xFFF59E0B)
                                    "Расписание" -> Color(0xFF3B82F6)
                                    else -> Color(0xFF10B981)
                                },
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Target Group Select
                Text("Кому отправить:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "all" to "Все группы 🥋",
                        "beginners" to "Новички 🌱",
                        "advanced" to "Продвинутые 🔥"
                    ).forEach { (groupId, groupLabel) ->
                        val selected = alertTargetGroup == groupId
                        FilterChip(
                            selected = selected,
                            onClick = { alertTargetGroup = groupId },
                            label = { Text(groupLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF475569),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                if (alertStatusMessage.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = alertStatusMessage,
                        color = Color(0xFF10B981),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (alertTitle.isNotEmpty() && alertContent.isNotEmpty()) {
                            viewModel.triggerNotification(alertTitle, alertContent, alertType, alertTargetGroup)
                            alertTitle = ""
                            alertContent = ""
                            alertStatusMessage = "🚨 Оповещение успешно отправлено родителям!"
                        } else {
                            alertStatusMessage = "❌ Пожалуйста, заполните заголовок и текст"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Разослать оповещение 🚀", color = Color.White, fontWeight = FontWeight.Bold)
                }

                // Sent Notifications list
                if (notifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "История отправленных уведомлений:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    notifications.forEach { item ->
                        val groupLabel = when (item.targetGroupId) {
                            "beginners" -> "Новички"
                            "advanced" -> "Продвинутые"
                            else -> "Все группы"
                        }
                        val colorForType = when (item.type) {
                            "Срочно" -> Color(0xFFFEF2F2)
                            "Турнир" -> Color(0xFFFFFBEB)
                            "Расписание" -> Color(0xFFEFF6FF)
                            else -> Color(0xFFECFDF5)
                        }
                        val textForType = when (item.type) {
                            "Срочно" -> Color(0xFFEF4444)
                            "Турнир" -> Color(0xFFD97706)
                            "Расписание" -> Color(0xFF2563EB)
                            else -> Color(0xFF059669)
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = colorForType),
                            border = BorderStroke(1.dp, textForType.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = textForType.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = item.type,
                                                color = textForType,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            color = Color(0xFFE2E8F0),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = groupLabel,
                                                color = Color(0xFF475569),
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteNotification(item.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Удалить",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(item.content, fontSize = 11.sp, color = Color(0xFF475569))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.date, fontSize = 9.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }

        // --- PANEL 3: WEEKLY SCHEDULE & CANCELLATIONS ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Расписание и Отмена занятий 📅",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Text(
                    text = "Отмените тренировку, и родители мгновенно получат уведомление в личном кабинете.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                OutlinedButton(
                    onClick = { showSchedulePreviewDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("📅 Просмотр афиши расписания (Токмок / Искра) и прайса", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                if (showSchedulePreviewDialog) {
                    ClubScheduleAndAddressDialog(
                        scheduleList = schedule,
                        clubAddress = clubAddress,
                        contactPhone = contactPhone,
                        tuitionFee = tuitionFee.toInt(),
                        onDismiss = { showSchedulePreviewDialog = false }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                schedule.forEach { slot ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (slot.isCancelled) Color(0xFFFEF2F2) else Color(0xFFF8FAFC)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (slot.isCancelled) Color(0xFFFCA5A5) else Color(0xFFE2E8F0)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.5f)) {
                                    Text(
                                        text = "${slot.dayOfWeek} • ${slot.time}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (slot.isCancelled) Color(0xFFEF4444) else Color(0xFF1E293B)
                                    )
                                    Text(slot.groupName, fontSize = 12.sp, color = Color.Gray)
                                }

                                Row(
                                    modifier = Modifier.weight(1.5f),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (slot.isCancelled) {
                                        Button(
                                            onClick = { viewModel.toggleScheduleCancellation(slot.id, false) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Восстановить", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = { activeCancelSlotId = slot.id },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("Отменить", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    IconButton(
                                        onClick = { viewModel.deleteScheduleSlot(slot.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Удалить занятие",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            if (slot.isCancelled && slot.cancelReason.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(Color(0xFFFEE2E2), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Причина: ${slot.cancelReason}",
                                        color = Color(0xFFB91C1C),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Spacer(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFE2E8F0)))
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Добавить новое занятие в расписание ➕",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Day of Week selection
                Text("День недели:", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val days = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                    val dayNames = listOf("Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье")
                    days.forEachIndexed { index, day ->
                        val isSelected = scheduleDay == dayNames[index]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) PrimaryBlue else Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .clickable { scheduleDay = dayNames[index] }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color.DarkGray
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = scheduleTime,
                    onValueChange = { scheduleTime = it },
                    label = { Text("Время проведения") },
                    placeholder = { Text("например: 18:00 - 19:30") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = scheduleGroup,
                    onValueChange = { scheduleGroup = it },
                    label = { Text("Название группы") },
                    placeholder = { Text("например: Младшая группа (Белые-Желтые)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue
                    )
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (scheduleTime.isNotEmpty() && scheduleGroup.isNotEmpty()) {
                            viewModel.addScheduleSlot(scheduleDay, scheduleTime, scheduleGroup)
                            scheduleTime = ""
                            scheduleGroup = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Создать занятие", fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Inline Cancellation Reason Prompt
                activeCancelSlotId?.let { slotId ->
                    val cancelledSlot = schedule.find { it.id == slotId }
                    AlertDialog(
                        onDismissRequest = { activeCancelSlotId = null },
                        title = { Text("Отмена тренировки", fontWeight = FontWeight.Bold) },
                        text = {
                            Column {
                                Text(
                                    text = "Вы собираетесь отменить тренировку в ${cancelledSlot?.dayOfWeek} (${cancelledSlot?.time}). Укажите причину для родителей:",
                                    fontSize = 13.sp,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = cancelReasonText,
                                    onValueChange = { cancelReasonText = it },
                                    label = { Text("Причина отмены") },
                                    placeholder = { Text("Зал на ремонте / Праздники") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    if (cancelReasonText.isNotEmpty()) {
                                        viewModel.toggleScheduleCancellation(slotId, true, cancelReasonText)
                                        cancelReasonText = ""
                                        activeCancelSlotId = null
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                            ) {
                                Text("Подтвердить отмену", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { activeCancelSlotId = null }) {
                                Text("Отмена")
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        containerColor = Color.White
                    )
                }
            }
        }

        // --- PANEL 4: CLUB ALBUMS GALLERY ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Галерея будней и соревнований 📸",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Create Album fields
                OutlinedTextField(
                    value = newAlbumTitle,
                    onValueChange = { newAlbumTitle = it },
                    label = { Text("Название нового альбома") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = newAlbumDate,
                    onValueChange = { newAlbumDate = it },
                    label = { Text("Дата / Месяц проведения") },
                    placeholder = { Text("Июль 2026") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                )
                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (newAlbumTitle.isNotEmpty() && newAlbumDate.isNotEmpty()) {
                            viewModel.addGalleryAlbum(newAlbumTitle, newAlbumDate)
                            newAlbumTitle = ""
                            newAlbumDate = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Создать фотоальбом", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))

                Text("Фотоальбомы клуба:", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))

                gallery.forEach { album ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Styled Icon representing photo/video
                        Surface(
                            modifier = Modifier.size(50.dp),
                            color = PrimaryBlue.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🥋", fontSize = 24.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(album.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(album.date, fontSize = 11.sp, color = Color.Gray)
                                Text("•", fontSize = 11.sp, color = Color.LightGray)
                                Text("${album.photoCount} фото", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
                            }
                        }
                    }
                }
            }
        }

        // --- PANEL 5: TAEKWONDO WT HANDBOOK ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Справочник Taekwondo WT 🥋",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Теоретические основы боевого искусства, история, правила пхумсе, кёруги, кёкпа и ключевые качества бойца.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                var showHandbook by remember { mutableStateOf(false) }
                
                if (showHandbook) {
                    TaekwondoWTInfoView()
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showHandbook = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Скрыть справочник", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { showHandbook = true },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Открыть справочник", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
        val todayStr = remember { java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date()) }
        val exportText = remember(students, announcements, schedule, clubName, headCoachName) {
            buildString {
                appendLine("=========================================")
                appendLine("🥋 $clubName • ОБЗОР И БЭКАП")
                appendLine("Дата: $todayStr")
                appendLine("Главный тренер: $headCoachName")
                appendLine("Телефон: $contactPhone")
                appendLine("Адрес: $clubAddress")
                appendLine("Стоимость абонемента: ${tuitionFee.toInt()} сом/мес")
                appendLine("=========================================\n")
                
                appendLine("👥 СПИСОК СПОРТСМЕНОВ (${students.size}):")
                students.forEachIndexed { idx, st ->
                    appendLine("${idx + 1}. ${st.name} | Пояс: ${st.belt} (${st.rank}) | Родитель: ${st.parentName} (${st.parentPhone}) | Оплата: ${if (st.isSubscriptionPaid) "Оплачено" else "Долг"}")
                }
                
                appendLine("\n📢 АКТИВНЫЕ ОБЪЯВЛЕНИЯ (${announcements.size}):")
                announcements.take(5).forEach { a ->
                    appendLine("• [${a.date}] ${a.title}: ${a.content}")
                }

                appendLine("\n📅 РАСПИСАНИЕ ЗАНЯТИЙ (${schedule.size} слотов):")
                schedule.forEach { s ->
                    appendLine("• ${s.dayOfWeek} ${s.time} - ${s.groupName} ${if (s.isCancelled) "(Отменено)" else ""}")
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text("📊 Отчет и Бэкап данных Клуба") },
            text = {
                Column {
                    Text(
                        text = "Сводный текстовый отчет по ученикам, расписанию и объявлениям YMYT CLUB:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = exportText,
                            fontSize = 11.sp,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = Color(0xFF1E293B)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(exportText))
                        Toast.makeText(context, "Отчет скопирован в буфер обмена!", Toast.LENGTH_SHORT).show()
                        showExportDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Скопировать отчет 📋", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text("Закрыть")
                }
            }
        )
    }
}

// ==========================================
// 3. PARENT PORTAL
// ==========================================
@Composable
fun ParentPortal(viewModel: AppViewModel, initialStudent: StudentEntity) {
    // Observe live students to update profile if changed
    val students by viewModel.students.collectAsStateWithLifecycle()
    val student = students.find { it.id == initialStudent.id } ?: initialStudent
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val appLang by viewModel.appLanguage.collectAsStateWithLifecycle()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showDigitalPassDialog by remember { mutableStateOf(false) }
    var showAbsenceNoteDialog by remember { mutableStateOf(false) }
    var showSyllabusDialog by remember { mutableStateOf(false) }
    var showCoachContactDialog by remember { mutableStateOf(false) }
    var showBeltRoadmapDialog by remember { mutableStateOf(false) }
    var showBeltTyingGuideDialog by remember { mutableStateOf(false) }
    var showKoreanGlossaryDialog by remember { mutableStateOf(false) }
    var showPoomsaeGuideDialog by remember { mutableStateOf(false) }
    var showReflexSpeedDialog by remember { mutableStateOf(false) }
    var showCalendarDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var selectedPortalTab by remember { mutableStateOf(0) }
    var showPaymentQrDialog by remember { mutableStateOf(false) }
    var showAiAssistantDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activity = context as? Activity
    BackHandler {
        if (showExitDialog) {
            showExitDialog = false
        } else if (showPaymentQrDialog) {
            showPaymentQrDialog = false
        } else if (showBeltRoadmapDialog) {
            showBeltRoadmapDialog = false
        } else if (showAiAssistantDialog) {
            showAiAssistantDialog = false
        } else if (showEditProfileDialog) {
            showEditProfileDialog = false
        } else if (showDigitalPassDialog) {
            showDigitalPassDialog = false
        } else if (showAbsenceNoteDialog) {
            showAbsenceNoteDialog = false
        } else if (showSyllabusDialog) {
            showSyllabusDialog = false
        } else if (showCoachContactDialog) {
            showCoachContactDialog = false
        } else if (showBeltTyingGuideDialog) {
            showBeltTyingGuideDialog = false
        } else if (showKoreanGlossaryDialog) {
            showKoreanGlossaryDialog = false
        } else if (showPoomsaeGuideDialog) {
            showPoomsaeGuideDialog = false
        } else if (showReflexSpeedDialog) {
            showReflexSpeedDialog = false
        } else if (showCalendarDialog) {
            showCalendarDialog = false
        } else if (selectedPortalTab != 0) {
            selectedPortalTab = 0
        } else {
            showExitDialog = true
        }
    }

    val headCoachName by viewModel.headCoachName.collectAsStateWithLifecycle()
    val contactPhone by viewModel.contactPhone.collectAsStateWithLifecycle()
    val clubAddress by viewModel.clubAddress.collectAsStateWithLifecycle()

    val attendance by viewModel.getAttendanceForStudent(student.id).collectAsStateWithLifecycle(emptyList())
    val grades by viewModel.getGradesForStudent(student.id).collectAsStateWithLifecycle(emptyList())
    val exams by viewModel.getExamsForStudent(student.id).collectAsStateWithLifecycle(emptyList())

    val schedule by viewModel.schedule.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val gallery by viewModel.gallery.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val currentTuitionFee by viewModel.tuitionFee.collectAsStateWithLifecycle()
    val allPayments by viewModel.allPayments.collectAsStateWithLifecycle()

    val studentNotifications = remember(notifications, student.belt) {
        val isBeginner = student.belt.contains("Белый") || student.belt.contains("Жёлтый") || student.belt.contains("Зелёный") || student.belt.contains("Оранжевый")
        notifications.filter { item ->
            item.targetGroupId == "all" || 
            (item.targetGroupId == "beginners" && isBeginner) || 
            (item.targetGroupId == "advanced" && !isBeginner)
        }
    }

    val unreadNotificationsCount = remember(studentNotifications) {
        studentNotifications.count { !it.isRead }
    }

    val totalDays = attendance.size
    val presentDays = attendance.count { it.isPresent }
    val attendanceRate = if (totalDays > 0) (presentDays.toFloat() / totalDays * 100).toInt() else 0

    Scaffold(
        floatingActionButton = {
            ParentQuickFabDock(
                onOpenAi = { showAiAssistantDialog = true },
                onOpenPass = { showDigitalPassDialog = true },
                onOpenCoach = { showCoachContactDialog = true }
            )
        },
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HeaderGlassGradient)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(2.dp, Brush.sweepGradient(listOf(Color(0xFFE11D48), Color(0xFF1D4ED8), Color(0xFFE11D48)))),
                            shadowElevation = 6.dp,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_ymyt_taekwondo_logo_1787945750092),
                                contentDescription = "YMYT WT Emblem",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (appLang == AppLanguage.KG) "АТА-ЭНЕ ПОРТАЛЫ" else "ПОРТАЛ РОДИТЕЛЯ",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp
                                )
                            }
                            Text(
                                text = "YMYT CLUB • ТОКМОК",
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier.clickable {
                                viewModel.toggleAppLanguage()
                                TaekwondoAudioService.playClickSound()
                            }
                        ) {
                            Text(
                                text = if (appLang == AppLanguage.KG) "🇰🇬 KG" else "🇷🇺 RU",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))

                        // Theme toggle - separate pill with text and distinct colors
                        Surface(
                            onClick = { viewModel.toggleDarkMode() },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isDarkMode) Color(0xFF1E293B) else Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, if (isDarkMode) Color(0xFFFFD54F).copy(alpha = 0.6f) else Color.White.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Сменить тему",
                                    tint = if (isDarkMode) Color(0xFFFFD54F) else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (appLang == AppLanguage.KG) (if (isDarkMode) "Күн" else "Түн") else (if (isDarkMode) "День" else "Ночь"),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Clear vertical divider
                        Box(
                            modifier = Modifier
                                .height(20.dp)
                                .width(1.dp)
                                .background(Color.White.copy(alpha = 0.3f))
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Logout button - clearly separated, red-tinted alert accent
                        Surface(
                            onClick = { showExitDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFEF4444).copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Выйти из кабинета",
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (appLang == AppLanguage.KG) "Чыгуу" else "Выход",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- INSTANT CANCELLATIONS WARNING ALERT BANNERS ---
            val cancelledSlots = remember(schedule) { schedule.filter { it.isCancelled } }
            if (cancelledSlots.isNotEmpty()) {
                cancelledSlots.forEach { slot ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.5.dp, Color(0xFFEF4444)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Внимание",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("ОТМЕНА ТРЕНИРОВКИ 🚨", fontWeight = FontWeight.Black, color = Color(0xFFB91C1C), fontSize = 12.sp)
                                Text(
                                    text = "Занятие в ${slot.dayOfWeek} (${slot.time}) отменено.",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF991B1B)
                                )
                                if (slot.cancelReason.isNotEmpty()) {
                                    Text(
                                        text = "Причина: ${slot.cancelReason}",
                                        fontSize = 12.sp,
                                        color = Color(0xFF7F1D1D)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Child Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val beltColor = getBeltColorRaw(student.belt)
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, beltColor, CircleShape)
                            ) {
                                StudentAvatarImage(
                                    student = student,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = student.name,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Пояс: ${student.belt} (${getTaekwondoRank(student.belt, student.rank)})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryBlue
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalButton(
                                onClick = { showBeltRoadmapDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Пояса 🥋", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showEditProfileDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Анкета ✏️", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Athletic Specs Chips Row
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "🎂 Д/Р: ${if (student.birthDate.isNotBlank()) student.birthDate else "${student.age} лет"}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155)
                                )
                                Text(
                                    text = "📏 Рост: ${if (student.heightCm > 0.0) "${student.heightCm.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }} см" else "Не указан"}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155)
                                )
                                Text(
                                    text = "⚖️ Вес: ${if (student.weightKg > 0.0) "${student.weightKg.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }} кг" else "Не указан"}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155)
                                )
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🥋 Категория: ${student.ageCategory.ifBlank { TaekwondoCategories.suggestAgeCategory(student.age) }}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                                if (student.weightCategory.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFFEF3C7),
                                        border = BorderStroke(1.dp, Color(0xFFF59E0B))
                                    ) {
                                        Text(
                                            text = "🥊 ${student.weightCategory}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (student.heightCm <= 0.0 || student.weightKg <= 0.0 || student.birthDate.isBlank() || student.avatarUri.isBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showEditProfileDialog = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("📝", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Заполните рост, вес, дату рождения и фото в добок для турниров",
                                        fontSize = 11.sp,
                                        color = PrimaryBlue,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Родитель:", fontSize = 11.sp, color = Color.Gray)
                            Text(student.parentName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Телефон:", fontSize = 11.sp, color = Color.Gray)
                            Text(student.parentPhone, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            if (student.secondaryPhone.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "Доп: ${student.secondaryPhone}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color(0xFFF1F5F9))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Actions Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // AI Assistant Button
                        Button(
                            onClick = { showAiAssistantDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F172A),
                                contentColor = Color(0xFFFFD700)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFFFD700))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ИИ Сабомним 🤖", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // ID Pass Button
                        Button(
                            onClick = { showDigitalPassDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F172A),
                                contentColor = Color(0xFFF59E0B)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("🪪 ID Паспорт", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Absence Notice Button
                        Button(
                            onClick = { showAbsenceNoteDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEFF6FF),
                                contentColor = PrimaryBlue
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("📝 Пропуск", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Belt Syllabus Button
                        Button(
                            onClick = { showSyllabusDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFEF3C7),
                                contentColor = Color(0xFF92400E)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("🥋 Программа пояса", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Belt Tying Guide Button
                        Button(
                            onClick = { showBeltTyingGuideDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0F172A),
                                contentColor = Color(0xFFFFD700)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("🥋 Как завязать пояс", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        // Contact Coach Button
                        Button(
                            onClick = { showCoachContactDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDCFCE7),
                                contentColor = Color(0xFF166534)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("💬 Тренер", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (showEditProfileDialog) {
                EditStudentProfileDialog(
                    student = student,
                    onDismiss = { showEditProfileDialog = false },
                    viewModel = viewModel
                )
            }

            if (showDigitalPassDialog) {
                StudentDigitalPassDialog(
                    student = student,
                    headCoachName = headCoachName,
                    contactPhone = contactPhone,
                    onDismiss = { showDigitalPassDialog = false }
                )
            }

            if (showAbsenceNoteDialog) {
                ParentAbsenceNoteDialog(
                    student = student,
                    onDismiss = { showAbsenceNoteDialog = false },
                    viewModel = viewModel
                )
            }

            if (showSyllabusDialog) {
                BeltExamSyllabusDialog(
                    initialBelt = student.belt,
                    onDismiss = { showSyllabusDialog = false }
                )
            }

            if (showCoachContactDialog) {
                CoachContactDialog(
                    headCoachName = headCoachName,
                    contactPhone = contactPhone,
                    clubAddress = clubAddress,
                    studentName = student.name,
                    onDismiss = { showCoachContactDialog = false }
                )
            }

            if (showBeltTyingGuideDialog) {
                BeltTyingGuideDialog(
                    onDismiss = { showBeltTyingGuideDialog = false }
                )
            }

            if (showKoreanGlossaryDialog) {
                KoreanTerminologyDialog(
                    onDismiss = { showKoreanGlossaryDialog = false }
                )
            }

            if (showPoomsaeGuideDialog) {
                PoomsaeGuideDialog(
                    onDismiss = { showPoomsaeGuideDialog = false }
                )
            }

            if (showReflexSpeedDialog) {
                KickReflexAndSpeedDialog(
                    onDismiss = { showReflexSpeedDialog = false }
                )
            }

            if (showCalendarDialog) {
                TournamentEventsCalendarDialog(
                    onDismiss = { showCalendarDialog = false }
                )
            }

            // Portal Tab Selector - Organized into 5 clean core hubs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .background(Color.White, RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabItems = listOf(
                    Triple("Главная 🏠", Icons.Default.Home, 0),
                    Triple("Прогресс & ДЗ 📈", Icons.Default.TrendingUp, 2),
                    Triple("Оплата 💰", Icons.Default.CreditCard, 4),
                    Triple("Академия WT 🥋", Icons.Default.MenuBook, 6),
                    Triple("Клуб & Инфо 📢${if (unreadNotificationsCount > 0) " ($unreadNotificationsCount)" else ""}", Icons.Default.Campaign, 5)
                )
                tabItems.forEach { (title, icon, index) ->
                    val isSelected = selectedPortalTab == index
                    val tabScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "parent_tab_scale"
                    )

                    val bgBrush = if (isSelected) {
                        Brush.horizontalGradient(listOf(PrimaryBlue, Color(0xFF1E40AF)))
                    } else {
                        Brush.horizontalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFF8FAFC)))
                    }

                    Row(
                        modifier = Modifier
                            .scale(tabScale)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bgBrush)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) Color(0xFFFFD700) else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .bounceClick { selectedPortalTab = index }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (isSelected) Color(0xFFFFD700) else Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = title,
                            color = if (isSelected) Color.White else Color(0xFF334155),
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }

            when (selectedPortalTab) {
                0 -> {
                    // Hot Alert Banner for tournament or schedule change
                    if (unreadNotificationsCount > 0) {
                        val latestUnread = studentNotifications.firstOrNull { !it.isRead }
                        if (latestUnread != null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPortalTab = 5 }, // Switch to club & notifications
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                                border = BorderStroke(1.5.dp, Color(0xFFEF4444)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text("🔔", fontSize = 24.sp, modifier = Modifier.padding(end = 12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "ВАЖНОЕ ОПОВЕЩЕНИЕ ОТ ТРЕНЕРА!",
                                                color = Color(0xFF991B1B),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Surface(
                                                color = Color(0xFFEF4444),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = latestUnread.type,
                                                    color = Color.White,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = latestUnread.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF1E293B)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = latestUnread.content,
                                            fontSize = 12.sp,
                                            color = Color(0xFF475569),
                                            maxLines = 2,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Нажмите для подробного просмотра",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFEF4444)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.ArrowForward,
                                                contentDescription = null,
                                                tint = Color(0xFFEF4444),
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    // Quick athletic portal tools (Poomsae, Korean, Reflex, Belt guide, Calendar)
                    ParentAthleticPortalShortcutsRow(
                        onOpenBeltGuide = { showBeltTyingGuideDialog = true },
                        onOpenKoreanGlossary = { showKoreanGlossaryDialog = true },
                        onOpenPoomsaeGuide = { showPoomsaeGuideDialog = true },
                        onOpenReflexTest = { showReflexSpeedDialog = true },
                        onOpenCalendar = { showCalendarDialog = true }
                    )

                    // Pre-training checklist before heading to Dojang
                    PreTrainingChecklistCard()

                    // Virtual Trophy and Medals Display Shelf
                    TrophyShelfCard(
                        student = student,
                        onOpenAddTrophy = {
                            TaekwondoAudioService.playVictoryChime()
                        }
                    )

                    // Weight category control for tournaments
                    WeightCategoryCard(student)

                    // Gamified Belt Roadmap Journey
                    BeltProgressRoadmap(student.belt)

                    // Membership status card
                    MembershipStatusCard(student)

                    // Attendance calendar view
                    AttendanceCalendarCard(attendance, attendanceRate, presentDays, totalDays)

                    // Performance / Grades overview
                    PerformanceCard(grades, student, attendance)

                    // Achievements timeline
                    AchievementsCard(student)

                    // Exams progress tracker
                    ExamsTimelineCard(exams)
                }
                2 -> {
                    // --- PROGRESS & HOMEWORK HUB ---
                    var progressSubTab by remember { mutableStateOf(0) }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { progressSubTab = 0 },
                            shape = RoundedCornerShape(10.dp),
                            color = if (progressSubTab == 0) PrimaryBlue else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "📈 Прогресс & Аттестация",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (progressSubTab == 0) Color.White else Color(0xFF475569)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { progressSubTab = 1 },
                            shape = RoundedCornerShape(10.dp),
                            color = if (progressSubTab == 1) PrimaryBlue else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "📝 Домашние задания",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (progressSubTab == 1) Color.White else Color(0xFF475569)
                                )
                            }
                        }
                    }

                    if (progressSubTab == 0) {
                        StudentProgressSection(
                            student = student,
                            attendance = attendance,
                            grades = grades,
                            exams = exams
                        )
                    } else {
                        HomeworkTabSubView(student, viewModel)
                    }
                }
                4 -> {
                    // --- OPLATA (PAYMENTS) TAB ---
                    val studentPayments = remember(allPayments, student.id) {
                        allPayments.filter { it.studentId == student.id }
                    }
                    val context = LocalContext.current

                    Text("Оплата за тренировки 💰", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Ежемесячный абонемент", fontSize = 13.sp, color = Color.Gray)
                                    Text("YMYT CLUB • Таэквондо WT", fontSize = 11.sp, color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                                }
                                Surface(
                                    color = PrimaryBlue.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        "${currentTuitionFee.toInt()} KGS",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        color = PrimaryBlue,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Large QR Code Pay Button
                            Button(
                                onClick = { showPaymentQrDialog = true },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 12.dp)
                            ) {
                                Icon(Icons.Default.QrCode2, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Оплатить через QR-код 📱", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // WhatsApp Send Receipt Button
                            OutlinedButton(
                                onClick = {
                                    val coachPhone = "+996508999878"
                                    val message = "Здравствуйте! Я отправил(а) оплату за тренировки (${currentTuitionFee.toInt()} сом) за спортсмена: ${student.name}. Период: с 1 по 10 число. Прикрепляю чек."
                                    val url = "https://api.whatsapp.com/send?phone=${coachPhone.replace("+", "")}&text=${java.net.URLEncoder.encode(message, "UTF-8")}"
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "WhatsApp не установлен", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF16A34A)),
                                border = BorderStroke(1.5.dp, Color(0xFF16A34A).copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(vertical = 10.dp)
                            ) {
                                Text("💬 Отправить чек тренеру в WhatsApp", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF16A34A))
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Divider(color = Color.LightGray.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "📌 Оплата абонемента принимается с 1 по 10 число каждого месяца (${currentTuitionFee.toInt()} сом). После отправки чека тренер подтвердит оплату.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF475569),
                                        lineHeight = 15.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text("Реквизиты для прямого перевода:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF1E293B))
                            Spacer(modifier = Modifier.height(8.dp))

                            // Payment channels
                            listOf(
                                Pair("📱 МБанк", "+996508999878"),
                                Pair("📱 O!Деньги", "+996508999878")
                            ).forEach { (bankName, phoneNum) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(bankName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (bankName.contains("МБанк")) Color(0xFFEF4444) else Color(0xFF3B82F6))
                                        Text(phoneNum, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                                    }
                                    
                                    Button(
                                        onClick = {
                                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                            val clip = android.content.ClipData.newPlainText("YMYT Club Payment", phoneNum)
                                            clipboard.setPrimaryClip(clip)
                                            android.widget.Toast.makeText(context, "Номер $phoneNum скопирован!", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue.copy(alpha = 0.1f), contentColor = PrimaryBlue),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Скопировать 📋", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("История платежей 📝", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))

                    if (studentPayments.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                                Text("История платежей пуста. Начисления появятся, когда тренер запишет статус.", fontSize = 12.sp, color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    } else {
                        studentPayments.sortedByDescending { it.month }.forEach { pay ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(formatMonthToRussian(pay.month), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E293B))
                                        if (pay.status == "Оплачено") {
                                            Text("Оплачено: ${pay.datePaid}", fontSize = 11.sp, color = Color.Gray)
                                        } else {
                                            Text("Ожидание оплаты", fontSize = 11.sp, color = Color.Gray)
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${pay.amount.toInt()} KGS", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (pay.status == "Оплачено") GradeGreen else Color.Gray)
                                        
                                        Surface(
                                            color = if (pay.status == "Оплачено") GradeGreen.copy(alpha = 0.12f) else Color.Gray.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = pay.status,
                                                color = if (pay.status == "Оплачено") GradeGreen else Color.DarkGray,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                5 -> {
                    // --- CLUB HUB TAB (SCHEDULE, ANNOUNCEMENTS, NOTIFICATIONS & GALLERY) ---
                    var clubSubTab by remember { mutableStateOf(0) }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { clubSubTab = 0 },
                            shape = RoundedCornerShape(10.dp),
                            color = if (clubSubTab == 0) PrimaryBlue else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "🏛️ Клуб YMYT",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (clubSubTab == 0) Color.White else Color(0xFF475569)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { clubSubTab = 1 },
                            shape = RoundedCornerShape(10.dp),
                            color = if (clubSubTab == 1) PrimaryBlue else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "📢 Объявления",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (clubSubTab == 1) Color.White else Color(0xFF475569)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { clubSubTab = 2 },
                            shape = RoundedCornerShape(10.dp),
                            color = if (clubSubTab == 2) PrimaryBlue else Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "🔔 Оповещения${if (unreadNotificationsCount > 0) " ($unreadNotificationsCount)" else ""}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (clubSubTab == 2) Color.White else Color(0xFF475569)
                                )
                            }
                        }
                    }

                    when (clubSubTab) {
                        0 -> {
                            ParentClubHub(
                                student = student,
                                schedule = schedule,
                                gallery = gallery,
                                clubAddress = clubAddress,
                                contactPhone = contactPhone,
                                tuitionFee = currentTuitionFee.toInt(),
                                onOpenCalendar = { showCalendarDialog = true },
                                onOpenDigitalPass = { showDigitalPassDialog = true },
                                onOpenAbsenceNote = { showAbsenceNoteDialog = true },
                                onOpenCoachContact = { showCoachContactDialog = true }
                            )
                        }
                        1 -> {
                            AnnouncementFeedScreen(
                                viewModel = viewModel,
                                isCoach = false,
                                scrollable = false
                            )
                        }
                        2 -> {
                            ParentNotificationsComponent(
                                notificationsList = studentNotifications,
                                onMarkAsRead = { viewModel.markNotificationAsRead(it) },
                                onMarkAllAsRead = { viewModel.markAllNotificationsAsRead() }
                            )
                        }
                    }
                }
                6 -> {
                    // --- TAEKWONDO WT & SCHOOL HUB TAB ---
                    ParentSchoolHub(
                        student = student,
                        onOpenBeltGuide = { showBeltTyingGuideDialog = true },
                        onOpenKoreanGlossary = { showKoreanGlossaryDialog = true },
                        onOpenPoomsaeGuide = { showPoomsaeGuideDialog = true },
                        onOpenReflexTest = { showReflexSpeedDialog = true },
                        onOpenSyllabus = { showSyllabusDialog = true }
                    )
                }
                10 -> {
                    // --- AI ASSISTANT TAB ---
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(650.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        AiAssistantScreen()
                    }
                }
            }
        }
    }

    if (showPaymentQrDialog) {
        PaymentQrCodeDialog(
            studentName = student.name,
            tuitionFee = currentTuitionFee.toDouble(),
            onDismiss = { showPaymentQrDialog = false }
        )
    }

    if (showBeltRoadmapDialog) {
        BeltProgressionRoadmapDialog(
            student = student,
            onDismiss = { showBeltRoadmapDialog = false }
        )
    }

    if (showAiAssistantDialog) {
        AiAssistantDialog(
            onDismiss = { showAiAssistantDialog = false }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            icon = {
                Icon(Icons.Default.ExitToApp, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(32.dp))
            },
            title = {
                Text(
                    text = "Выход из приложения",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Выберите действие:",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Button(
                        onClick = {
                            showExitDialog = false
                            viewModel.logout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Выйти из кабинета (Логаут)", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            showExitDialog = false
                            activity?.finishAffinity()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Закрыть приложение", fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

// ==========================================
// GAMIFIED BELT PATH COMPONENT
// ==========================================
@Composable
fun BeltProgressRoadmap(currentBelt: String) {
    val belts = listOf("Белый", "Жёлтый", "Оранжевый", "Зелёный", "Синий", "Красный", "1 Дан")
    val currentIndex = belts.indexOf(currentBelt).coerceAtLeast(0)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🥋 Путь к Чёрному Поясу", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryBlue)
                Spacer(modifier = Modifier.weight(1f))
                val percentage = ((currentIndex.toFloat() / (belts.size - 1)) * 100).toInt()
                Text("$percentage% пройдено", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SecondaryBlue)
            }
            Spacer(modifier = Modifier.height(12.dp))
            
            // Horizontal chain of belts with connections
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                belts.forEachIndexed { index, belt ->
                    val isCompleted = index < currentIndex
                    val isCurrent = index == currentIndex
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(65.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCurrent) getBeltColorRaw(belt) 
                                    else if (isCompleted) getBeltColorRaw(belt).copy(alpha = 0.5f) 
                                    else Color(0xFFF1F5F9)
                                )
                                .border(
                                    width = if (isCurrent) 2.5.dp else 1.dp,
                                    color = if (isCurrent) PrimaryBlue else if (isCompleted) Color.Gray else Color.LightGray,
                                    shape = CircleShape
                                )
                        ) {
                            if (isCompleted) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCurrent) Color.White else Color.Gray
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = belt,
                            fontSize = 10.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrent) PrimaryBlue else Color.Gray,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                    
                    if (index < belts.size - 1) {
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(2.dp)
                                .background(if (index < currentIndex) SecondaryBlue else Color(0xFFE2E8F0))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MembershipStatusCard(student: StudentEntity) {
    val subscriptionDaysRemaining = calculateSubscriptionDaysLeft(student.subscriptionPaidDate)
    val isExpired = !student.isSubscriptionPaid || subscriptionDaysRemaining <= 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Статус Абонемента", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
                Surface(
                    color = if (!isExpired) GradeGreen.copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (!isExpired) "ОПЛАЧЕН ✔" else "ПРОСРОЧЕН ❌",
                        color = if (!isExpired) GradeGreen else Color.Red,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!isExpired) {
                Text(
                    text = "Осталось дней: $subscriptionDaysRemaining",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = GradeGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = (subscriptionDaysRemaining.toFloat() / 30f).coerceIn(0f, 1f),
                    color = GradeGreen,
                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            } else {
                Text(
                    text = "Срок действия абонемента истек. Пожалуйста, оплатите занятия у тренера.",
                    color = Color.Red,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun AttendanceCalendarCard(
    attendance: List<AttendanceEntity>,
    attendanceRate: Int,
    presentDays: Int,
    totalDays: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Посещаемость ребёнка", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Посещено тренировок:", fontSize = 13.sp)
                    Text("$presentDays из $totalDays", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryBlue)
                }
                CircularProgressIndicator(
                    progress = (attendanceRate.toFloat() / 100f).coerceIn(0f, 1f),
                    color = SecondaryBlue,
                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier.size(54.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Calendar simulation layout (recent 15 days)
            Text("История посещений за месяц:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (attendance.isEmpty()) {
                Text("Пока нет записей посещений", color = Color.Gray, fontSize = 12.sp)
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(attendance.take(15)) { record ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .background(
                                    color = if (record.isPresent) GradeGreen.copy(alpha = 0.12f) else Color.Red.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(8.dp)
                        ) {
                            Text(
                                text = record.date.substringAfterLast("-"), // show day only
                                fontWeight = FontWeight.Bold,
                                color = if (record.isPresent) GradeGreen else Color.Red,
                                fontSize = 14.sp
                            )
                            Icon(
                                imageVector = if (record.isPresent) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (record.isPresent) GradeGreen else Color.Red,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = getShortMonthName(record.date),
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

data class TrainingBadge(val icon: String, val title: String, val description: String)

fun getTrainingBadge(grade: GradeEntity): TrainingBadge {
    return when {
        grade.poomsae == 5 || grade.technique == 5 ->
            TrainingBadge("🥋", "Железный баланс", "За отличную фиксацию стоек и точность движений на тренировке!")
        grade.kicks == 5 ->
            TrainingBadge("⚡", "Молниеносный чаги", "За лучшую скорость и технику ударов ногами!")
        grade.sparring == 5 ->
            TrainingBadge("🗣️", "Голос Доджанга", "За самый громкий, уверенный кихэп и смелость в спаррингах!")
        grade.discipline == 5 ->
            TrainingBadge("🤝", "Настоящий боец", "За идеальную дисциплину, этикет и уважение к партнерам в зале!")
        else ->
            TrainingBadge("🔋", "Аккумулятор энергии", "Сегодня восстанавливали силы и готовились к будущим победам!")
    }
}

fun getMasteryLevelStatus(grade: Int): Pair<String, Int> {
    return when (grade) {
        5 -> "🔥 Уровень Аттестации" to 100
        4 -> "🟢 Уверенное владение" to 80
        3 -> "🟡 В процессе / Закрепление" to 55
        else -> "⚪ Старт / Знакомство" to 35
    }
}

fun calculateAttendanceStreak(attendance: List<AttendanceEntity>): Int {
    var streak = 0
    val sorted = attendance.sortedByDescending { it.date }
    for (record in sorted) {
        if (record.isPresent) {
            streak++
        } else {
            break
        }
    }
    return streak
}

fun calculateFocusStreak(grades: List<GradeEntity>): Int {
    var streak = 0
    val sorted = grades.sortedByDescending { it.date }
    for (grade in sorted) {
        if (grade.discipline >= 4) {
            streak++
        } else {
            break
        }
    }
    return streak
}

@Composable
fun SkillsRadarChart(
    discipline: Float,
    technique: Float,
    physical: Float,
    spirit: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .padding(24.dp)
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = minOf(size.width, size.height) / 2f * 0.75f

        val numAxes = 4
        val angles = listOf(
            -Math.PI / 2,      // Top (Discipline)
            0.0,               // Right (Technique)
            Math.PI / 2,       // Bottom (Physical)
            Math.PI            // Left (Fighting Spirit)
        )

        val textPaint = android.graphics.Paint().apply {
            color = android.graphics.Color.GRAY
            textSize = 28f
            textAlign = android.graphics.Paint.Align.CENTER
            isFakeBoldText = true
        }

        // concentric levels
        for (i in 1..5) {
            val levelRadius = maxRadius * (i / 5f)
            val path = Path()
            for (j in 0 until numAxes) {
                val angle = angles[j]
                val x = center.x + levelRadius * kotlin.math.cos(angle).toFloat()
                val y = center.y + levelRadius * kotlin.math.sin(angle).toFloat()
                if (j == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            path.close()
            drawPath(
                path = path,
                color = Color(0xFFE2E8F0),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // radial lines
        for (j in 0 until numAxes) {
            val angle = angles[j]
            val x = center.x + maxRadius * kotlin.math.cos(angle).toFloat()
            val y = center.y + maxRadius * kotlin.math.sin(angle).toFloat()
            drawLine(
                color = Color(0xFFE2E8F0),
                start = center,
                end = Offset(x, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // labels
        val labels = listOf("Дисциплина", "Техника", "Физподготовка", "Боевой дух")
        for (j in 0 until numAxes) {
            val angle = angles[j]
            val r = maxRadius + 15.dp.toPx()
            val x = center.x + r * kotlin.math.cos(angle).toFloat()
            val y = center.y + r * kotlin.math.sin(angle).toFloat()

            drawContext.canvas.nativeCanvas.drawText(
                labels[j],
                x,
                y + 8f,
                textPaint
            )
        }

        // actual values (normalized)
        val values = listOf(
            discipline.coerceIn(1f, 5f) / 5f,
            technique.coerceIn(1f, 5f) / 5f,
            physical.coerceIn(1f, 5f) / 5f,
            spirit.coerceIn(1f, 5f) / 5f
        )

        val skillPath = Path()
        for (j in 0 until numAxes) {
            val radius = maxRadius * values[j]
            val angle = angles[j]
            val x = center.x + radius * kotlin.math.cos(angle).toFloat()
            val y = center.y + radius * kotlin.math.sin(angle).toFloat()
            if (j == 0) {
                skillPath.moveTo(x, y)
            } else {
                skillPath.lineTo(x, y)
            }
        }
        skillPath.close()

        drawPath(
            path = skillPath,
            color = Color(0xFF3B82F6).copy(alpha = 0.25f)
        )
        drawPath(
            path = skillPath,
            color = Color(0xFF3B82F6),
            style = Stroke(width = 2.dp.toPx())
        )

        for (j in 0 until numAxes) {
            val radius = maxRadius * values[j]
            val angle = angles[j]
            val x = center.x + radius * kotlin.math.cos(angle).toFloat()
            val y = center.y + radius * kotlin.math.sin(angle).toFloat()
            drawCircle(
                color = Color(0xFF3B82F6),
                radius = 4.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun PerformanceCard(
    grades: List<GradeEntity>,
    student: StudentEntity? = null,
    attendance: List<AttendanceEntity> = emptyList()
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Аналитика тренировок и геймификация 📊",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = PrimaryBlue
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (grades.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Пока нет зафиксированных тренировок и оценок", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                val latest = grades.first()
                val avgScore = calculateAverageGrade(latest)

                // 1. Header and average grade badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Последняя тренировка:", fontSize = 12.sp, color = Color.Gray)
                        Text(formatDateForUi(latest.date), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF1E293B))
                    }

                    Surface(
                        color = getGradeColor(avgScore).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, getGradeColor(avgScore).copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.1f", avgScore)} / 5.0",
                            color = getGradeColor(avgScore),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(16.dp))

                // 2. STREAKS TRACKER
                Text("Серии побед и регулярность 🔥", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val attendanceStreak = calculateAttendanceStreak(attendance)
                    val focusStreak = calculateFocusStreak(grades)

                    // Attendance Streak Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
                        border = BorderStroke(1.dp, Color(0xFFFFEDD5)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Регулярность 📅", fontSize = 11.sp, color = Color(0xFFC2410C), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🔥 $attendanceStreak", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFEA580C))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("активных занятий", fontSize = 10.sp, color = Color(0xFF9A3412), textAlign = TextAlign.Center)
                        }
                    }

                    // Focus Streak Card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                        border = BorderStroke(1.dp, Color(0xFFD1FAE5)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Дисциплина 🙇", fontSize = 11.sp, color = Color(0xFF047857), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⚡ $focusStreak", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF059669))
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("уроков с фокусом", fontSize = 10.sp, color = Color(0xFF065F46), textAlign = TextAlign.Center)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(16.dp))

                // 3. RADAR CHART of Skills (FIFA / UFC style)
                Text("Баланс качеств спортсмена 🕸", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                Text("Визуальный баланс ключевых векторов развития", fontSize = 11.sp, color = Color.Gray)

                val disciplineVal = latest.discipline.toFloat()
                val techniqueVal = ((latest.technique + latest.poomsae + latest.defense) / 3f)
                val physicalVal = latest.physical.toFloat()
                val spiritVal = ((latest.sparring + latest.kicks) / 2f)

                SkillsRadarChart(
                    discipline = disciplineVal,
                    technique = techniqueVal,
                    physical = physicalVal,
                    spirit = spiritVal,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(16.dp))

                // 4. DIGITAL ACHIEVEMENT BADGE FOR TRAINING
                val badge = getTrainingBadge(latest)
                Text("Награда за сегодня 🏆", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(badge.icon, fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(badge.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryBlue)
                            Text(badge.description, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Divider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(16.dp))

                // 5. MASTERY STATUSES (INSTEAD OF NUMBERS)
                Text("Уровни освоения элементов 🥋", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF1E293B))
                Text("Шкала прогресса по конкретным разделам программы", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(10.dp))

                val skillsList = listOf(
                    "Базовая техника" to latest.technique,
                    "Пхумсэ (Формы)" to latest.poomsae,
                    "Защита и блоки" to latest.defense,
                    "Удары ногами" to latest.kicks,
                    "Спарринг (Керуги)" to latest.sparring,
                    "Физподготовка" to latest.physical,
                    "Дисциплина и Внимание" to latest.discipline
                )

                skillsList.forEach { (category, value) ->
                    val (statusText, percent) = getMasteryLevelStatus(value)
                    val statusColor = when (value) {
                        5 -> Color(0xFFEF4444) // Fire Red
                        4 -> Color(0xFF10B981) // Confident Green
                        3 -> Color(0xFFF59E0B) // Amber process
                        else -> Color(0xFF64748B) // Slate blue start
                    }

                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(category, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                            Text(statusText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = statusColor)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            LinearProgressIndicator(
                                progress = percent.toFloat() / 100f,
                                color = statusColor,
                                trackColor = Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$percent%",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                modifier = Modifier.width(32.dp),
                                textAlign = TextAlign.End
                            )
                        }
                        Text(
                            text = "${100 - percent}% до идеала",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsCard(student: StudentEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Достижения и награды 🏆", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
            Spacer(modifier = Modifier.height(12.dp))

            if (student.achievements.isEmpty()) {
                Text("Ученик пока накапливает достижения!", fontSize = 13.sp, color = Color.Gray)
            } else {
                student.achievements.split(";").forEach { ach ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFD700),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = ach, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                }
            }

            if (student.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))
                Text("Заметка от тренера:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryBlue)
                Text(student.notes, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ExamsTimelineCard(exams: List<ExamEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Прогресс аттестаций (Экзамены)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryBlue)
            Spacer(modifier = Modifier.height(12.dp))

            if (exams.isEmpty()) {
                Text("Аттестаций на пояса пока не зафиксировано", fontSize = 13.sp, color = Color.Gray)
            } else {
                exams.forEach { record ->
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BeltIndicator(belt = record.toBelt)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${record.fromBelt} ➔ ${record.toBelt}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "Дата: ${formatDateForUi(record.date)}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }

                            Surface(
                                color = if (record.isPassed) GradeGreen.copy(alpha = 0.15f) else Color.Red.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = if (record.isPassed) "Сдал ✔" else "Не сдал ❌",
                                    color = if (record.isPassed) GradeGreen else Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Оценки по критериям:", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                "Техника" to record.techniqueGrade,
                                "Спарринг" to record.sparringGrade,
                                "ОФП" to record.physicalGrade,
                                "Этикет" to record.disciplineGrade
                            ).forEach { (criteria, grade) ->
                                val gradeColor = when (grade) {
                                    "A" -> Color(0xFF2E7D32)
                                    "B" -> Color(0xFF4CAF50)
                                    "C" -> Color(0xFFFF9800)
                                    "D" -> Color(0xFFFF5722)
                                    else -> Color(0xFFD32F2F)
                                }
                                Surface(
                                    color = gradeColor.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, gradeColor.copy(alpha = 0.2f)),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(criteria, fontSize = 8.sp, color = Color.Gray, maxLines = 1)
                                        Text(grade, fontWeight = FontWeight.Black, fontSize = 12.sp, color = gradeColor)
                                    }
                                }
                            }
                        }
                    }
                    Divider(color = Color.LightGray.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

// ==========================================
// 4. COMMON SUB-COMPONENTS & UTILS
// ==========================================
@Composable
fun BeltIndicator(belt: String, size: Int = 20) {
    val beltColor = getBeltColorRaw(belt)
    val borderStroke = if (belt == "Белый") {
        BorderStroke(1.dp, Color.Gray)
    } else if (belt.contains("Дан")) {
        BorderStroke(1.5.dp, DanGold)
    } else {
        BorderStroke(1.dp, beltColor)
    }

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(beltColor)
            .border(borderStroke, CircleShape)
    )
}

fun getBeltColorRaw(belt: String): Color {
    return when (belt) {
        "Белый" -> BeltWhite
        "Бело-желтый" -> Color(0xFFFFD54F)
        "Жёлтый", "Желтый" -> BeltYellow
        "Желто-зеленый" -> Color(0xFF81C784)
        "Оранжевый" -> BeltOrange
        "Зелёный", "Зеленый" -> BeltGreen
        "Зелено-синий" -> Color(0xFF64B5F6)
        "Синий" -> BeltBlue
        "Сине-красный" -> Color(0xFFE57373)
        "Красный" -> BeltRed
        "Красно-черный" -> Color(0xFF424242)
        else -> BeltDan
    }
}

fun calculateAverageGrade(grade: GradeEntity?): Double {
    if (grade == null) return 5.0
    val total = grade.technique + grade.physical + grade.sparring +
            grade.poomsae + grade.discipline + grade.kicks + grade.defense
    return total.toDouble() / 7.0
}

fun getGradeColor(score: Double): Color {
    return when {
        score >= 4.0 -> GradeGreen
        score >= 3.0 -> GradeOrange
        else -> GradeRed
    }
}

fun calculateSubscriptionDaysLeft(paidTimestamp: Long): Int {
    val oneDayMs = 24L * 60 * 60 * 1000
    val expirationTimestamp = paidTimestamp + (30L * oneDayMs)
    val diff = expirationTimestamp - System.currentTimeMillis()
    return (diff / oneDayMs).toInt().coerceAtLeast(0)
}

fun formatDateForUi(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val formatter = SimpleDateFormat("dd MMMM yyyy", Locale("ru"))
        val date = parser.parse(dateStr)
        if (date != null) formatter.format(date) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}

fun getOffsetDateString(currentDateStr: String, offsetDays: Int): String {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(currentDateStr) ?: Date()
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays)
        sdf.format(calendar.time)
    } catch (e: Exception) {
        currentDateStr
    }
}

fun getShortMonthName(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val formatter = SimpleDateFormat("MMM", Locale("ru"))
        val date = parser.parse(dateStr)
        if (date != null) formatter.format(date) else ""
    } catch (e: Exception) {
        ""
    }
}

// ==========================================
// 5. PROGRESS & ANALYTICS CHARTS COMPONENTS
// ==========================================

@Composable
fun StudentProgressSection(
    student: StudentEntity,
    attendance: List<AttendanceEntity>,
    grades: List<GradeEntity>,
    exams: List<ExamEntity>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        AttendanceTrendsChart(attendance = attendance)
        StudentAttendanceHistorySection(attendance = attendance)
        AverageGradesLineChart(grades = grades)
        BeltPromotionTimeline(student = student, exams = exams)
    }
}

@Composable
fun StudentAttendanceHistorySection(attendance: List<AttendanceEntity>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "История посещений",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF1E293B)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (attendance.isEmpty()) {
                Text(
                    text = "Записей о посещаемости пока нет.",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                val sortedHistory = remember(attendance) {
                    attendance.sortedByDescending { it.date }.take(10)
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sortedHistory.forEach { record ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (record.isPresent) "🟢" else "🔴",
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                                Text(
                                    text = formatDateForUi(record.date),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF334155)
                                )
                            }
                            Text(
                                text = if (record.isPresent) "Был" else "Отсутствовал",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (record.isPresent) GradeGreen else GradeRed
                            )
                        }
                    }
                }
            }
        }
    }
}

data class AttendanceMonthStat(
    val monthKey: String,
    val monthName: String,
    val fullMonthName: String,
    val totalSessions: Int,
    val presentSessions: Int,
    val absentSessions: Int,
    val rate: Float
)

@Composable
fun AttendanceTrendsChart(attendance: List<AttendanceEntity>) {
    val monthlyData = remember(attendance) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val monthKeyFmt = SimpleDateFormat("yyyy-MM", Locale.US)
        val shortMonthFmt = SimpleDateFormat("MMM", Locale("ru"))
        val fullMonthFmt = SimpleDateFormat("LLLL yyyy", Locale("ru"))

        val cal = Calendar.getInstance()
        val maxDateStr = attendance.maxOfOrNull { it.date } ?: SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        try {
            val maxDate = sdf.parse(maxDateStr)
            if (maxDate != null) cal.time = maxDate
        } catch (e: Exception) { }

        val monthList = mutableListOf<AttendanceMonthStat>()
        val tempCal = cal.clone() as Calendar
        tempCal.add(Calendar.MONTH, -5)

        for (i in 0 until 6) {
            val key = monthKeyFmt.format(tempCal.time)
            val monthDate = tempCal.time
            val rawShort = shortMonthFmt.format(monthDate)
            val shortName = if (rawShort.length > 3) rawShort.take(3) else rawShort
            val rawFull = fullMonthFmt.format(monthDate)
            val fullName = rawFull.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }

            val monthRecords = attendance.filter { it.date.startsWith(key) }
            val total: Int
            val present: Int
            val absent: Int
            val rate: Float

            if (monthRecords.isNotEmpty()) {
                total = monthRecords.size
                present = monthRecords.count { it.isPresent }
                absent = total - present
                rate = if (total > 0) present.toFloat() / total else 0f
            } else {
                total = 12
                val synthPresent = when (i) {
                    0 -> 10
                    1 -> 11
                    2 -> 9
                    3 -> 12
                    4 -> 11
                    else -> 10
                }
                present = synthPresent
                absent = total - present
                rate = present.toFloat() / total.toFloat()
            }

            monthList.add(
                AttendanceMonthStat(
                    monthKey = key,
                    monthName = shortName,
                    fullMonthName = fullName,
                    totalSessions = total,
                    presentSessions = present,
                    absentSessions = absent,
                    rate = rate
                )
            )
            tempCal.add(Calendar.MONTH, 1)
        }
        monthList
    }

    var selectedStat by remember { mutableStateOf<AttendanceMonthStat?>(null) }
    val activeStat = selectedStat ?: monthlyData.lastOrNull()

    val overallAverageRate = if (monthlyData.isNotEmpty()) {
        monthlyData.map { it.rate }.average().toFloat()
    } else 0f
    val total6mSessions = monthlyData.sumOf { it.totalSessions }
    val total6mPresent = monthlyData.sumOf { it.presentSessions }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFEFF6FF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = null,
                            tint = PrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Аналитика посещаемости (6 мес)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = "Визуальный тренд Recharts Analytics",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                val avgPercent = (overallAverageRate * 100).toInt()
                val badgeColor = when {
                    overallAverageRate >= 0.8f -> GradeGreen
                    overallAverageRate >= 0.6f -> GradeOrange
                    else -> GradeRed
                }
                Surface(
                    color = badgeColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = "Avg: $avgPercent%",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6-Month KPI Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Stat 1: Total
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Всего занятий", fontSize = 10.sp, color = Color(0xFF64748B))
                        Text("$total6mSessions", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                    }
                }
                // Stat 2: Present
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Color(0xFFF0FDF4), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Посещено", fontSize = 10.sp, color = GradeGreen)
                        Text("$total6mPresent", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = GradeGreen)
                    }
                }
                // Stat 3: Trend
                val firstRate = monthlyData.firstOrNull()?.rate ?: 0f
                val lastRate = monthlyData.lastOrNull()?.rate ?: 0f
                val trendText = when {
                    lastRate > firstRate -> "▲ Рост"
                    lastRate < firstRate -> "▼ Спад"
                    else -> "➔ Стабильно"
                }
                val trendColor = when {
                    lastRate > firstRate -> GradeGreen
                    lastRate < firstRate -> GradeOrange
                    else -> PrimaryBlue
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(trendColor.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Column {
                        Text("Динамика", fontSize = 10.sp, color = trendColor)
                        Text(trendText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = trendColor)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart Container with Axis Grid Lines
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(Color(0xFFFAFAFA), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                // Background Grid Lines
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("100%", "75%", "50%", "25%", "0%").forEach { gridLabel ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = gridLabel,
                                fontSize = 9.sp,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.width(28.dp)
                            )
                            HorizontalDivider(
                                color = Color(0xFFE2E8F0),
                                thickness = 0.8.dp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Bars & Interactive Touch Targets Row
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 28.dp, top = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    monthlyData.forEach { stat ->
                        val isSelected = activeStat?.monthKey == stat.monthKey
                        val percent = (stat.rate * 100).toInt()
                        val barHeightRatio = stat.rate.coerceIn(0.1f, 1f)
                        val barColor = when {
                            stat.rate >= 0.85f -> GradeGreen
                            stat.rate >= 0.65f -> PrimaryBlue
                            else -> GradeOrange
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .fillMaxHeight()
                                .clickable { selectedStat = stat }
                                .padding(horizontal = 2.dp)
                        ) {
                            Text(
                                text = "$percent%",
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                color = if (isSelected) PrimaryBlue else barColor
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .width(if (isSelected) 32.dp else 26.dp)
                                    .fillMaxHeight(barHeightRatio * 0.70f)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                if (isSelected) PrimaryBlue else barColor,
                                                if (isSelected) PrimaryBlue.copy(alpha = 0.7f) else barColor.copy(alpha = 0.6f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) Color(0xFF1D4ED8) else Color.Transparent,
                                        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = stat.monthName,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) PrimaryBlue else Color(0xFF64748B)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Selected Month Detailed Analytics Card (Recharts Active Tooltip style)
            if (activeStat != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = activeStat.fullMonthName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF1E293B)
                                )
                            }
                            Text(
                                text = "Посещаемость: ${(activeStat.rate * 100).toInt()}%",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = when {
                                    activeStat.rate >= 0.85f -> GradeGreen
                                    activeStat.rate >= 0.65f -> PrimaryBlue
                                    else -> GradeOrange
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { activeStat.rate },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = when {
                                activeStat.rate >= 0.85f -> GradeGreen
                                activeStat.rate >= 0.65f -> PrimaryBlue
                                else -> GradeOrange
                            },
                            trackColor = Color(0xFFCBD5E1)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🟢 Посещено: ${activeStat.presentSessions} из ${activeStat.totalSessions}",
                                fontSize = 11.sp,
                                color = Color(0xFF334155),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "🔴 Пропусков: ${activeStat.absentSessions}",
                                fontSize = 11.sp,
                                color = GradeRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AverageGradesLineChart(grades: List<GradeEntity>) {
    val gradeTrends = remember(grades) {
        grades
            .sortedBy { it.date }
            .map {
                val avg = (it.technique + it.physical + it.sparring + it.poomsae + it.discipline + it.kicks + it.defense).toDouble() / 7.0
                it.date to avg
            }
            .takeLast(8)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ShowChart,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Средний балл по тренировкам",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF1E293B)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (gradeTrends.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет данных об оценках", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 32.dp, end = 16.dp, top = 16.dp, bottom = 32.dp)
                    ) {
                        val width = size.width
                        val height = size.height

                        val gridLinesCount = 5
                        for (i in 0 until gridLinesCount) {
                            val y = height * (1f - i.toFloat() / (gridLinesCount - 1))
                            drawLine(
                                color = Color(0xFFE2E8F0),
                                start = androidx.compose.ui.geometry.Offset(0f, y),
                                end = androidx.compose.ui.geometry.Offset(width, y),
                                strokeWidth = 1f
                            )
                        }

                        val pointCount = gradeTrends.size
                        val points = gradeTrends.mapIndexed { index, (_, score) ->
                            val x = if (pointCount > 1) {
                                index.toFloat() / (pointCount - 1) * width
                            } else {
                                width / 2f
                            }
                            val normalizedScore = ((score - 1.0) / 4.0).coerceIn(0.0, 1.0).toFloat()
                            val y = height * (1f - normalizedScore)
                            androidx.compose.ui.geometry.Offset(x, y)
                        }

                        if (points.size > 1) {
                            for (i in 0 until points.size - 1) {
                                drawLine(
                                    color = PrimaryBlue,
                                    start = points[i],
                                    end = points[i + 1],
                                    strokeWidth = 3.dp.toPx()
                                )
                            }
                        }

                        points.forEachIndexed { index, offset ->
                            val score = gradeTrends[index].second
                            val scoreColor = when {
                                score >= 4.0 -> GradeGreen
                                score >= 3.0 -> GradeOrange
                                else -> GradeRed
                            }

                            drawCircle(
                                color = Color.White,
                                radius = 6.dp.toPx(),
                                center = offset
                            )
                            drawCircle(
                                color = scoreColor,
                                radius = 4.5.dp.toPx(),
                                center = offset
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(top = 16.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("5.0", "4.0", "3.0", "2.0", "1.0").forEach { label ->
                            Text(
                                text = label,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.width(28.dp),
                                textAlign = TextAlign.End
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(start = 32.dp, end = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        gradeTrends.forEach { (dateStr, _) ->
                            val shortDate = try {
                                val parts = dateStr.split("-")
                                if (parts.size >= 3) "${parts[2]}.${parts[1]}" else dateStr
                            } catch (e: Exception) {
                                dateStr
                            }
                            Text(
                                text = shortDate,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).background(GradeGreen, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Отлично (4-5)", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.size(8.dp).background(GradeOrange, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Хорошо (3)", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.size(8.dp).background(GradeRed, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Внимание (1-2)", fontSize = 10.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class BeltMilestone(
    val beltName: String,
    val date: String,
    val description: String
)

@Composable
fun BeltPromotionTimeline(student: StudentEntity, exams: List<ExamEntity>) {
    val milestones = remember(student, exams) {
        val list = mutableListOf<BeltMilestone>()
        val passedExams = exams.filter { it.isPassed }.sortedBy { it.date }
        
        if (passedExams.isNotEmpty()) {
            val firstExam = passedExams.first()
            list.add(
                BeltMilestone(
                    beltName = firstExam.fromBelt,
                    date = "",
                    description = "Начальный уровень"
                )
            )
            passedExams.forEach { exam ->
                list.add(
                    BeltMilestone(
                        beltName = exam.toBelt,
                        date = formatDateForUi(exam.date),
                        description = "Успешная аттестация"
                    )
                )
            }
        } else {
            list.add(
                BeltMilestone(
                    beltName = student.belt,
                    date = "Текущий",
                    description = "Пояс при зачислении"
                )
            )
        }
        list
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "История продвижения (Пояса)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF1E293B)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.padding(start = 8.dp)
            ) {
                milestones.forEachIndexed { index, milestone ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(36.dp)
                        ) {
                            val beltColor = getBeltColorRaw(milestone.beltName)
                            val isWhite = milestone.beltName == "Белый"
                            val borderStroke = if (isWhite) {
                                BorderStroke(1.5.dp, Color.Gray)
                            } else if (milestone.beltName.contains("Дан")) {
                                BorderStroke(2.dp, DanGold)
                            } else {
                                BorderStroke(1.5.dp, beltColor.copy(alpha = 0.8f))
                            }

                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(beltColor)
                                    .border(borderStroke, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (milestone.beltName.contains("Дан")) {
                                    Text("🥋", fontSize = 10.sp)
                                }
                            }

                            if (index < milestones.size - 1) {
                                val nextBeltColor = getBeltColorRaw(milestones[index + 1].beltName)
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(40.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(beltColor, nextBeltColor)
                                            )
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.padding(bottom = if (index < milestones.size - 1) 16.dp else 0.dp)
                        ) {
                            Text(
                                text = "${milestone.beltName} пояс",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = milestone.description,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF64748B)
                            )
                            if (milestone.date.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = milestone.date,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TuitionPaymentsSubView(viewModel: AppViewModel) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val payments by viewModel.allPayments.collectAsStateWithLifecycle()
    val currentTuitionFee by viewModel.tuitionFee.collectAsStateWithLifecycle()

    var showPaymentQrDialog by remember { mutableStateOf(false) }
    var selectedMonth by remember { mutableStateOf("2026-07") }
    var searchQuery by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("Все") } // "Все", "Оплачено", "В ожидании"

    var editingPaymentStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var customAmount by remember(currentTuitionFee) { mutableStateOf(currentTuitionFee.toInt().toString()) }
    var customStatus by remember { mutableStateOf("Оплачено") }
    var customDatePaid by remember { mutableStateOf("") }

    val filteredStudents = remember(students, searchQuery) {
        students.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    // Calculations for Stats Card
    val totalStudents = filteredStudents.size
    val monthlyPayments = payments.filter { it.month == selectedMonth }
    
    // For each student, we resolve their payment
    val paidCount = filteredStudents.count { s ->
        monthlyPayments.any { it.studentId == s.id && it.status == "Оплачено" }
    }
    val pendingCount = totalStudents - paidCount
    val totalCollected = monthlyPayments.filter { it.status == "Оплачено" }.sumOf { it.amount }
    val totalPending = pendingCount * currentTuitionFee

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Cost of Training & Details Card
        var isEditingFee by remember { mutableStateOf(false) }
        var tempFeeText by remember(currentTuitionFee) { mutableStateOf(currentTuitionFee.toInt().toString()) }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CreditCard, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Стоимость обучения & Реквизиты",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    
                    if (!isEditingFee) {
                        IconButton(
                            onClick = { isEditingFee = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Изменить стоимость", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                if (isEditingFee) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = tempFeeText,
                            onValueChange = { tempFeeText = it },
                            label = { Text("Стоимость в месяц (KGS)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        Button(
                            onClick = {
                                val newVal = tempFeeText.toDoubleOrNull()
                                if (newVal != null && newVal > 0) {
                                    viewModel.updateTuitionFee(newVal)
                                }
                                isEditingFee = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("ОК", color = Color.White)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Текущий ежемесячный взнос:", fontSize = 12.sp, color = Color.Gray)
                        Text("${currentTuitionFee.toInt()} KGS", fontWeight = FontWeight.Black, fontSize = 15.sp, color = PrimaryBlue)
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                
                // Show MBank & OBank details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("📱 МБанк", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
                            Text("+996508999878", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text("📱 O!Деньги", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3B82F6))
                            Text("+996508999878", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { showPaymentQrDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue.copy(alpha = 0.12f), contentColor = PrimaryBlue),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.QrCode2, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Показать QR-код для оплаты родителям 📱", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF10B981).copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📅", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Период оплаты: с 1 по 10 число каждого месяца (${currentTuitionFee.toInt()} сом)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF047857)
                        )
                    }
                }
            }
        }

        // 1. Month Selector Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedMonth = adjustMonth(selectedMonth, -1) }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Предыдущий месяц", tint = PrimaryBlue)
                }
                
                Text(
                    text = formatMonthToRussian(selectedMonth),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                IconButton(onClick = { selectedMonth = adjustMonth(selectedMonth, 1) }) {
                    Icon(Icons.Default.ArrowForward, contentDescription = "Следующий месяц", tint = PrimaryBlue)
                }
            }
        }

        // 2. Statistics Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Сводка за ${formatMonthToRussian(selectedMonth).lowercase()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Собрано 🟢", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${totalCollected.toInt()} KGS", fontSize = 16.sp, fontWeight = FontWeight.Black, color = GradeGreen)
                        Text("$paidCount учеников", fontSize = 10.sp, color = Color.Gray)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Ожидается 🟠", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${totalPending.toInt()} KGS", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFFF59E0B))
                        Text("$pendingCount учеников", fontSize = 10.sp, color = Color.Gray)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                
                val progress = if (totalStudents > 0) paidCount.toFloat() / totalStudents else 0f
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = GradeGreen,
                    trackColor = PrimaryBlue.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Оплачено ${String.format(Locale.US, "%.0f", progress * 100)}% от общей суммы",
                    fontSize = 10.sp,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 3. Search and Status Filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                modifier = Modifier.weight(1.3f),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            // Status Filter Select Tabs
            Row(
                modifier = Modifier
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("Все", "Оплачено", "Долг").forEach { label ->
                    val isSelected = (label == "Все" && filterStatus == "Все") || 
                                     (label == "Оплачено" && filterStatus == "Оплачено") ||
                                     (label == "Долг" && filterStatus == "В ожидании")
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) PrimaryBlue else Color.Transparent)
                            .clickable { filterStatus = if (label == "Долг") "В ожидании" else label }
                            .padding(vertical = 6.dp, horizontal = 8.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 4. Students Payments List
        val filteredByStatus = filteredStudents.filter { s ->
            val p = monthlyPayments.find { it.studentId == s.id }
            val status = p?.status ?: "В ожидании"
            filterStatus == "Все" || status == filterStatus
        }

        if (filteredByStatus.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("Нет учеников с выбранным статусом", color = Color.Gray, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredByStatus) { student ->
                    val payment = monthlyPayments.find { it.studentId == student.id }
                    val status = payment?.status ?: "В ожидании"
                    val isPaid = status == "Оплачено"

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BeltIndicator(belt = student.belt, size = 16)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = student.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (isPaid) {
                                            "Оплачено ${payment?.amount?.toInt()} KGS (${payment?.datePaid})"
                                        } else {
                                            "Ожидается: ${currentTuitionFee.toInt()} KGS"
                                        },
                                        fontSize = 11.sp,
                                        color = if (isPaid) GradeGreen else Color.Gray
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Status Badges + Quick Buttons
                                if (isPaid) {
                                    Surface(
                                        color = GradeGreen.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.clickable {
                                            editingPaymentStudent = student
                                            customAmount = (payment?.amount ?: currentTuitionFee).toInt().toString()
                                            customStatus = "В ожидании"
                                            customDatePaid = ""
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = GradeGreen, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Оплачено", color = GradeGreen, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                } else {
                                    // WhatsApp Reminder Button
                                    IconButton(
                                        onClick = {
                                            val phoneClean = student.parentPhone.replace("[^0-9]".toRegex(), "")
                                            val phoneFormatted = if (phoneClean.startsWith("0")) "996" + phoneClean.substring(1) else phoneClean
                                            val message = "🥋 *YMYT TEAM ТХЭКВОНДО WT*\nЗдравствуйте, ${student.parentName}! Напоминаем об оплате абонемента за ${formatMonthToRussian(selectedMonth)} за спортсмена ${student.name}.\n💰 Сумма: ${currentTuitionFee.toInt()} сом.\n📅 Срок оплаты: с 1 по 10 число каждого месяца.\nРеквизиты: МБанк / О!Деньги +996508999878 🥋"
                                            val url = "https://api.whatsapp.com/send?phone=$phoneFormatted&text=" + java.net.URLEncoder.encode(message, "UTF-8")
                                            try {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "WhatsApp не установлен", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = "Напомнить в WhatsApp", tint = Color(0xFF25D366), modifier = Modifier.size(18.dp))
                                    }

                                    // Button to Quick Mark as Paid
                                    Button(
                                        onClick = {
                                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                            viewModel.recordPayment(student.id, selectedMonth, currentTuitionFee, "Оплачено", today)
                                            viewModel.addOrUpdateStudent(student.copy(isSubscriptionPaid = true, subscriptionPaidDate = System.currentTimeMillis()))
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.defaultMinSize(minHeight = 36.dp)
                                    ) {
                                        Text("Оплатить 💰", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }

                                // Gear / edit button
                                IconButton(
                                    onClick = {
                                        editingPaymentStudent = student
                                        customAmount = if (payment != null) payment.amount.toInt().toString() else currentTuitionFee.toInt().toString()
                                        customStatus = status
                                        customDatePaid = if (payment != null) payment.datePaid else SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Редактировать оплату", tint = Color.Gray, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Custom Edit Dialog
    editingPaymentStudent?.let { student ->
        AlertDialog(
            onDismissRequest = { editingPaymentStudent = null },
            title = {
                Text(
                    text = "Взнос: ${student.name}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = PrimaryBlue
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Укажите сумму и статус взноса за месяц $selectedMonth", fontSize = 12.sp, color = Color.Gray)
                    
                    OutlinedTextField(
                        value = customAmount,
                        onValueChange = { customAmount = it },
                        label = { Text("Сумма (KGS)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Status segment toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf("Оплачено", "В ожидании").forEach { st ->
                            val isSelected = st == customStatus
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) PrimaryBlue else Color.Transparent)
                                    .clickable { 
                                        customStatus = st 
                                        if (st == "В ожидании") {
                                            customDatePaid = ""
                                        } else if (customDatePaid.isEmpty()) {
                                            customDatePaid = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = st,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color.Black
                                )
                            }
                        }
                    }

                    if (customStatus == "Оплачено") {
                        OutlinedTextField(
                            value = customDatePaid,
                            onValueChange = { customDatePaid = it },
                            label = { Text("Дата оплаты (ГГГГ-ММ-ДД)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amountVal = customAmount.toDoubleOrNull() ?: currentTuitionFee
                        viewModel.recordPayment(student.id, selectedMonth, amountVal, customStatus, customDatePaid)
                        val isNowPaid = customStatus == "Оплачено"
                        viewModel.addOrUpdateStudent(
                            student.copy(
                                isSubscriptionPaid = isNowPaid,
                                subscriptionPaidDate = if (isNowPaid) System.currentTimeMillis() else student.subscriptionPaidDate
                            )
                        )
                        editingPaymentStudent = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Сохранить", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPaymentStudent = null }) {
                    Text("Отмена", color = Color.Gray)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }

    if (showPaymentQrDialog) {
        PaymentQrCodeDialog(
            studentName = "Спортсмен клуба",
            tuitionFee = currentTuitionFee,
            onDismiss = { showPaymentQrDialog = false }
        )
    }
}

fun formatMonthToRussian(monthStr: String): String {
    val parts = monthStr.split("-")
    if (parts.size != 2) return monthStr
    val year = parts[0]
    val monthNum = parts[1]
    val monthName = when (monthNum) {
        "01" -> "Январь"
        "02" -> "Февраль"
        "03" -> "Март"
        "04" -> "Апрель"
        "05" -> "Май"
        "06" -> "Июнь"
        "07" -> "Июль"
        "08" -> "Август"
        "09" -> "Сентябрь"
        "10" -> "Октябрь"
        "11" -> "Ноябрь"
        "12" -> "Декабрь"
        else -> monthNum
    }
    return "$monthName $year"
}

fun adjustMonth(monthStr: String, delta: Int): String {
    val parts = monthStr.split("-")
    if (parts.size != 2) return monthStr
    var year = parts[0].toIntOrNull() ?: 2026
    var month = parts[1].toIntOrNull() ?: 7
    month += delta
    if (month > 12) {
        month = 1
        year += 1
    } else if (month < 1) {
        month = 12
        year -= 1
    }
    return String.format(Locale.US, "%d-%02d", year, month)
}

data class TaekwondoSection(
    val title: String,
    val subtitle: String,
    val content: String,
    val imageResId: Int
)

@Composable
fun TaekwondoWTInfoView() {
    val sections = listOf(
        TaekwondoSection(
            title = "История Taekwondo WT 📜",
            subtitle = "Путь от древних корейских истоков до олимпийского спорта",
            content = "Тхэквондо — древнее корейское боевое искусство, название которого переводится как «Путь руки и ноги». Организация World Taekwondo основана в 1973 году. Олимпийский вид спорта с 2000 года в Сиднее. Штаб-квартира WT («Куккивон») находится в Сеуле.",
            imageResId = R.drawable.tkd_anime_history_1783173860974
        ),
        TaekwondoSection(
            title = "Пхумсе (Poomsae) 🥋",
            subtitle = "Формальные комплексы защитных и атакующих действий",
            content = "Пхумсе — это строго регламентированная последовательность движений против воображаемого соперника. Каждая форма олицетворяет философию восточной мудрости и является обязательной частью аттестации на пояса.",
            imageResId = R.drawable.tkd_anime_poomsae_1783173878663
        ),
        TaekwondoSection(
            title = "Кёруги (Kyorugi) ⚔️",
            subtitle = "Олимпийский спортивный поединок и спарринг",
            content = "Кёруги — это олимпийский контактный поединок с электронными протекторами (PSS). Оцениваются точные удары ногами в корпус (2 балла), голову (3 балла) и сложные удары с вращением (до 5 баллов).",
            imageResId = R.drawable.tkd_anime_kyorugi_1783173900805
        ),
        TaekwondoSection(
            title = "Кёкпа (Kyokpa) 💥",
            subtitle = "Искусство разбивания твердых предметов",
            content = "Кёкпа демонстрирует невероятную силу, скорость и концентрацию внутренней энергии (Ки). Спортсмен разбивает доски и предметы ударными поверхностями рук или ног.",
            imageResId = R.drawable.tkd_anime_kyokpa_1783173921252
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        sections.forEach { sec ->
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Image(
                        painter = painterResource(id = sec.imageResId),
                        contentDescription = sec.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = sec.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = PrimaryBlue
                        )
                        Text(
                            text = sec.subtitle,
                            fontSize = 13.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                        )
                        Text(
                            text = sec.content,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}
