package com.chroma.studio.ui.screens

import android.Manifest
import android.app.Activity
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.content.PermissionChecker
import coil.compose.AsyncImage
import com.chroma.studio.R
import com.chroma.studio.data.DiscoverRepository
import com.chroma.studio.data.SavedAccount
import com.chroma.studio.data.SavedAccountManager
import com.chroma.studio.data.SupabaseClient
import com.chroma.studio.model.UserProfile
import com.chroma.studio.ui.components.AppleBorderlessPill
import com.chroma.studio.ui.components.AppleSheetGrabberHeader
import com.chroma.studio.ui.components.AppleSheetHairlineDivider
import com.chroma.studio.ui.components.GlassTextButton
import com.chroma.studio.ui.components.OscellionGalleryLayout
import com.chroma.studio.ui.components.OscellionLoadingSpinner
import com.chroma.studio.ui.components.OscellionLogo
import com.chroma.studio.ui.components.getDefaultAvatarDrawableRes
import com.chroma.studio.ui.theme.LocalOscellionColors
import com.chroma.studio.utils.ImageUtils
import com.chroma.studio.utils.compressImageToUnder50KB
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.*
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// ─── Password Validation ──────────────────────────────────
data class PasswordStrength(
    val hasMinLength: Boolean = false,
    val hasMaxLength: Boolean = true,
    val hasUppercase: Boolean = false,
    val hasLowercase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSpecial: Boolean = false
) {
    val isValid get() = hasMinLength && hasMaxLength && hasUppercase && hasLowercase && hasDigit && hasSpecial
}

fun checkPasswordStrength(password: String): PasswordStrength = PasswordStrength(
    hasMinLength = password.length >= 8,
    hasMaxLength = password.length <= 24,
    hasUppercase = password.any { it.isUpperCase() },
    hasLowercase = password.any { it.isLowerCase() },
    hasDigit = password.any { it.isDigit() },
    hasSpecial = password.any { !it.isLetterOrDigit() }
)

// ─── Avatar Upload (Aggressively Compressed < 25KB for Supabase Free Tier) ─────────────────────────
suspend fun uploadAvatarToSupabase(uid: String, imageBytes: ByteArray): String? {
    return try {
        val compressedBytes = ImageUtils.compressAvatarBytesForSupabase(imageBytes) ?: imageBytes
        val bucket = SupabaseClient.client.storage["avatars"]
        val path = "$uid/avatar.jpg"
        bucket.upload(path, compressedBytes, upsert = true)
        bucket.publicUrl(path)
    } catch (e: Exception) {
        Log.e("AvatarUpload", "Upload failed", e)
        null
    }
}

enum class AuthStep {
    INITIAL,
    GOOGLE_MATCH,
    LOGIN_MISSING_AVATAR,
    SIGNUP_USERNAME,
    SIGNUP_NAME,
    SIGNUP_DOB,
    SIGNUP_GENDER,
    SIGNUP_AVATAR,
    SIGNUP_INTERESTS
}

private enum class InitialAuthTab {
    SIGN_IN,
    CREATE_ACCOUNT
}

// ─── Samsung OneUI Components ─────────────────────────

@Composable
fun CupertinoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
    isError: Boolean = false,
    enabled: Boolean = true
) {
    val colors = LocalOscellionColors.current
    val fieldBg = if (colors.isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = colors.textMuted.copy(alpha = 0.65f), fontSize = 15.sp) },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(18.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF0381FE),
            unfocusedBorderColor = Color.Transparent,
            errorBorderColor = colors.error,
            focusedTextColor = colors.textMain,
            unfocusedTextColor = colors.textMain,
            disabledTextColor = colors.textMuted,
            cursorColor = Color(0xFF0381FE),
            focusedContainerColor = fieldBg,
            unfocusedContainerColor = fieldBg,
            errorContainerColor = fieldBg
        ),
        singleLine = singleLine,
        isError = isError,
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation
    )
}

@Composable
fun CupertinoPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = Color(0xFF0381FE),
    content: @Composable RowScope.() -> Unit
) {
    // Samsung OneUI full pill button (52dp height, 26dp radius)
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(
                if (enabled && !isLoading) containerColor
                else containerColor.copy(alpha = 0.38f)
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                OscellionLoadingSpinner(Modifier.size(20.dp), color = Color.White)
            } else {
                content()
            }
        }
    }
}

@Composable
fun CupertinoPrimaryButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = Color(0xFF0381FE)
) {
    CupertinoPrimaryButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isLoading = isLoading,
        containerColor = containerColor
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.2).sp
        )
    }
}

@Composable
fun CupertinoSecondaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    content: @Composable RowScope.() -> Unit
) {
    val colors = LocalOscellionColors.current
    val shape = RoundedCornerShape(26.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(shape)
            .background(
                if (colors.isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

@Composable
private fun OneUICardGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalOscellionColors.current
    val cardBg = if (colors.isDark) Color(0xFF1C1C1E) else Color.White
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = cardBg,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            content = content
        )
    }
}

// ─── Main Samsung OneUI Login & Onboarding Screen ─────────────────────────

@OptIn(ExperimentalAnimationApi::class, ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onCancel: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalOscellionColors.current
    val scope = rememberCoroutineScope()
    var currentStep by remember { mutableStateOf(AuthStep.INITIAL) }
    var initialTab by remember { mutableStateOf(InitialAuthTab.SIGN_IN) }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val discoverRepo = remember { DiscoverRepository.getInstance() }
    var savedAccounts by remember { mutableStateOf(SavedAccountManager.getSavedAccounts(context)) }

    // Shared State
    var googleUser by remember { mutableStateOf<FirebaseUser?>(null) }
    var matchedProfile by remember { mutableStateOf<UserProfile?>(null) }

    // Email / Password State
    var emailInput by remember { mutableStateOf("") }
    var loginUsernameInput by remember { mutableStateOf("") }
    var loginPasswordInput by remember { mutableStateOf("") }
    var loginPasswordVisible by remember { mutableStateOf(false) }

    // Signup State
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var signupPasswordVisible by remember { mutableStateOf(false) }
    var isUsernameAvailable by remember { mutableStateOf<Boolean?>(null) }
    var isCheckingUsername by remember { mutableStateOf(false) }
    var usernameSuggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var displayNameInput by remember { mutableStateOf("") }
    var selectedInterests by remember { mutableStateOf(setOf<String>()) }
    var selectedDobMillis by remember { mutableStateOf<Long?>(null) }
    var showDobPicker by remember { mutableStateOf(false) }
    var selectedGender by remember { mutableStateOf("") }
    var selectedAvatarUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAvatarBytes by remember { mutableStateOf<ByteArray?>(null) }
    var showOscellionAvatarGallery by remember { mutableStateOf(false) }

    val passwordStrength = remember(passwordInput) { checkPasswordStrength(passwordInput) }

    val interestOptions = listOf(
        "Procedural Shaders", "Flash Reels",
        "Creativity & Art", "UI/UX Design",
        "Photography", "3D & Motion",
        "Music & Audio", "Generative Code",
        "Typography", "Digital Fashion",
        "Architecture", "Visual Storytelling"
    )
    val genderOptions = listOf("Male", "Female", "Non-binary", "Prefer not to say")

    // Camera setup with runtime permission
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && cameraImageUri != null) {
            selectedAvatarUri = cameraImageUri
            scope.launch { selectedAvatarBytes = compressImageToUnder50KB(context, cameraImageUri!!) }
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val tmpFile = File(context.cacheDir, "avatar_tmp.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", tmpFile)
            cameraImageUri = uri
            cameraLauncher.launch(uri)
        } else {
            errorMessage = "Camera permission denied. Please enable it in Settings."
        }
    }

    fun launchCamera() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PermissionChecker.PERMISSION_GRANTED) {
            val tmpFile = File(context.cacheDir, "avatar_tmp.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", tmpFile)
            cameraImageUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Google Auth Launcher
    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            scope.launch {
                isLoading = true
                errorMessage = null
                try {
                    val account = task.await()
                    val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                    val authResult = FirebaseAuth.getInstance().signInWithCredential(credential).await()
                    val user = authResult.user
                    if (user != null) {
                        val profile = discoverRepo.getUserProfile(user.uid)
                        if (profile != null) {
                            SavedAccountManager.saveFromProfile(context, profile, user.email)
                            matchedProfile = profile
                            currentStep = AuthStep.GOOGLE_MATCH
                        } else {
                            googleUser = user
                            val baseName = user.email?.substringBefore("@")?.filter { it.isLetterOrDigit() }?.lowercase() ?: ""
                            usernameInput = baseName
                            displayNameInput = user.displayName ?: ""
                            if (user.photoUrl != null) {
                                selectedAvatarUri = user.photoUrl
                            }
                            currentStep = AuthStep.SIGNUP_USERNAME
                        }
                    } else {
                        errorMessage = "Sign-in failed: No user found"
                    }
                } catch (e: Exception) {
                    errorMessage = e.message ?: "Google Sign-In failed"
                } finally {
                    isLoading = false
                }
            }
        } else {
            isLoading = false
        }
    }

    fun loginWithGoogle() {
        isLoading = true
        errorMessage = null
        try {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail().build()
            val client = GoogleSignIn.getClient(context, gso)
            client.signOut().addOnCompleteListener { googleLauncher.launch(client.signInIntent) }
        } catch (e: Exception) {
            isLoading = false
            errorMessage = "Google Sign-In initialization failed: ${e.message}"
        }
    }

    fun submitEmailAuth() {
        val trimmedEmail = emailInput.trim()
        val pwd = if (initialTab == InitialAuthTab.SIGN_IN) loginPasswordInput else passwordInput
        if (trimmedEmail.isBlank() || !trimmedEmail.contains("@")) {
            errorMessage = "Please enter a valid email address."
            return
        }
        if (pwd.length < 6) {
            errorMessage = "Password must be at least 6 characters."
            return
        }
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                val auth = FirebaseAuth.getInstance()
                val result = if (initialTab == InitialAuthTab.SIGN_IN) {
                    auth.signInWithEmailAndPassword(trimmedEmail, pwd).await()
                } else {
                    auth.createUserWithEmailAndPassword(trimmedEmail, pwd).await()
                }
                val user = result.user
                if (user != null) {
                    val profile = discoverRepo.getUserProfile(user.uid)
                    if (profile != null) {
                        SavedAccountManager.saveFromProfile(context, profile, user.email)
                        onLoginSuccess()
                    } else {
                        googleUser = user
                        val baseName = trimmedEmail.substringBefore("@").filter { it.isLetterOrDigit() }.lowercase()
                        usernameInput = baseName
                        displayNameInput = user.displayName ?: baseName.replaceFirstChar { it.uppercase() }
                        currentStep = AuthStep.SIGNUP_USERNAME
                    }
                }
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Authentication failed. Please check your credentials."
            } finally {
                isLoading = false
            }
        }
    }

    // Username availability debounce & suggestions
    LaunchedEffect(usernameInput) {
        if (usernameInput.length >= 3) {
            isCheckingUsername = true
            isUsernameAvailable = null
            usernameSuggestions = emptyList()
            delay(380)
            val isAvail = discoverRepo.checkUsernameAvailable(usernameInput)
            isUsernameAvailable = isAvail
            if (!isAvail) {
                usernameSuggestions = discoverRepo.suggestAvailableUsernames(usernameInput)
            }
            isCheckingUsername = false
        } else if (usernameInput.isNotEmpty()) {
            isUsernameAvailable = false
            usernameSuggestions = emptyList()
        } else {
            isUsernameAvailable = null
            usernameSuggestions = emptyList()
        }
    }

    fun completeLogin(profile: UserProfile?) {
        if (profile != null) {
            val email = googleUser?.email ?: FirebaseAuth.getInstance().currentUser?.email
            SavedAccountManager.saveFromProfile(context, profile, email)
            if (profile.avatarUrl.isBlank()) {
                matchedProfile = profile
                currentStep = AuthStep.LOGIN_MISSING_AVATAR
            } else {
                onLoginSuccess()
            }
        } else {
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null) {
                googleUser = user
                val baseName = user.email?.substringBefore("@")?.filter { it.isLetterOrDigit() }?.lowercase() ?: ""
                usernameInput = baseName
                displayNameInput = user.displayName ?: ""
                currentStep = AuthStep.SIGNUP_USERNAME
            } else {
                errorMessage = "Sign-in failed: No user found"
            }
        }
    }

    fun handleBack() {
        errorMessage = null
        when (currentStep) {
            AuthStep.INITIAL -> onCancel()
            AuthStep.GOOGLE_MATCH -> {
                FirebaseAuth.getInstance().signOut()
                currentStep = AuthStep.INITIAL
                matchedProfile = null
            }
            AuthStep.LOGIN_MISSING_AVATAR -> {
                FirebaseAuth.getInstance().signOut()
                currentStep = AuthStep.INITIAL
            }
            AuthStep.SIGNUP_USERNAME -> {
                FirebaseAuth.getInstance().signOut()
                currentStep = AuthStep.INITIAL
                selectedAvatarUri = null
                selectedAvatarBytes = null
            }
            AuthStep.SIGNUP_NAME -> currentStep = AuthStep.SIGNUP_USERNAME
            AuthStep.SIGNUP_DOB -> currentStep = AuthStep.SIGNUP_NAME
            AuthStep.SIGNUP_GENDER -> currentStep = AuthStep.SIGNUP_DOB
            AuthStep.SIGNUP_AVATAR -> currentStep = AuthStep.SIGNUP_GENDER
            AuthStep.SIGNUP_INTERESTS -> currentStep = AuthStep.SIGNUP_AVATAR
        }
    }

    val maxDobMillis = remember {
        Calendar.getInstance().apply { add(Calendar.YEAR, -13) }.timeInMillis
    }

    val totalSignupSteps = 6
    val currentSignupIndex = when (currentStep) {
        AuthStep.SIGNUP_USERNAME -> 1
        AuthStep.SIGNUP_NAME -> 2
        AuthStep.SIGNUP_DOB -> 3
        AuthStep.SIGNUP_GENDER -> 4
        AuthStep.SIGNUP_AVATAR -> 5
        AuthStep.SIGNUP_INTERESTS -> 6
        else -> 0
    }

    val oneUiBackground = if (colors.isDark) Color(0xFF000000) else Color(0xFFF2F2F7)
    val oneUiAccent = Color(0xFF0381FE)

    // Samsung OneUI Viewing Area Title & Subtitle per step
    val (viewingTitle, viewingSubtitle) = when (currentStep) {
        AuthStep.INITIAL -> if (savedAccounts.isNotEmpty()) {
            "Welcome back to\nOscellion Studio" to "Procedural Shaders • Flash Reels • Creator Community"
        } else {
            "Welcome to\nOscellion Studio" to "Procedural Shaders • Flash Reels • Creator Community"
        }
        AuthStep.GOOGLE_MATCH -> "Account Found" to "We matched an Oscellion Studio profile linked to your Google account."
        AuthStep.LOGIN_MISSING_AVATAR -> "Profile Photo" to "Add a recognizable avatar for your Oscellion Studio profile."
        AuthStep.SIGNUP_USERNAME -> "Choose Your Handle" to "Step 1 of 6 • Pick a unique @username for your studio identity."
        AuthStep.SIGNUP_NAME -> "Your Creator Name" to "Step 2 of 6 • Shown on your shader works, Flash Reels, and profile."
        AuthStep.SIGNUP_DOB -> "Your Birthday" to "Step 3 of 6 • Helps verify age eligibility and protect your account."
        AuthStep.SIGNUP_GENDER -> "Personalize Profile" to "Step 4 of 6 • Sets your default Oscellion Studio avatar styling."
        AuthStep.SIGNUP_AVATAR -> "Studio Avatar" to "Step 5 of 6 • Choose a photo from Oscellion Gallery or capture a new one."
        AuthStep.SIGNUP_INTERESTS -> "Curate Your Feed" to "Step 6 of 6 • Pick creative topics to tailor your Discovery feed."
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(oneUiBackground)
    ) {
        Scaffold(
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (currentStep == AuthStep.INITIAL) {
                        AppleBorderlessPill(
                            text = "Explore as Guest",
                            selected = false,
                            onClick = onLoginSuccess,
                            unselectedBgColor = if (colors.isDark) Color(0xFF1C1C1E) else Color.White,
                            unselectedTextColor = colors.textMain
                        )
                        IconButton(
                            onClick = onCancel,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (colors.isDark) Color(0xFF1C1C1E) else Color.White)
                        ) {
                            Icon(Lucide.X, contentDescription = "Close", tint = colors.textMain, modifier = Modifier.size(18.dp))
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (colors.isDark) Color(0xFF1C1C1E) else Color.White)
                                .clickable { handleBack() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Icon(Lucide.ChevronLeft, contentDescription = "Back", tint = oneUiAccent, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Back", color = oneUiAccent, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                        }

                        if (currentSignupIndex > 0) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 1..totalSignupSteps) {
                                    val active = i <= currentSignupIndex
                                    Box(
                                        modifier = Modifier
                                            .width(if (i == currentSignupIndex) 22.dp else 7.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(if (active) oneUiAccent else colors.textMuted.copy(alpha = 0.25f))
                                            .animateContentSize()
                                    )
                                }
                            }
                        } else {
                            Spacer(Modifier.width(40.dp))
                        }
                    }
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ════════════════════════════════════════════════════════════════
                // SAMSUNG OneUI UPPER VIEWING AREA (~38% visual proportion)
                // Ergonomic top viewing header designed for effortless reading
                // ════════════════════════════════════════════════════════════════
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, bottom = 24.dp, start = 8.dp, end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = if (colors.isDark) {
                                        listOf(Color(0xFF1C1C1E), Color(0xFF2C2C2E))
                                    } else {
                                        listOf(Color.White, Color(0xFFE5F1FF))
                                    }
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        OscellionLogo(
                            size = 46.dp,
                            outerColor = if (colors.isDark) Color.White else Color(0xFF111827),
                            innerColor = oneUiAccent
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = viewingTitle,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.textMain,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.6).sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = viewingSubtitle,
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp,
                        color = colors.textMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }

                // ════════════════════════════════════════════════════════════════
                // SAMSUNG OneUI LOWER INTERACTION AREA (~62% reachability zone)
                // Grouped inside 26.dp rounded OneUI squircle containers
                // ════════════════════════════════════════════════════════════════
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        slideInHorizontally(initialOffsetX = { it / 3 }) + fadeIn() togetherWith
                                slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut()
                    },
                    label = "OneUIAuthSteps"
                ) { step ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        when (step) {
                            // ════════════════════════════════════════════════
                            // INITIAL — Samsung OneUI Welcome & Sign-In
                            // ════════════════════════════════════════════════
                            AuthStep.INITIAL -> {
                                // 1. Saved Accounts Group (if present on device)
                                if (savedAccounts.isNotEmpty()) {
                                    OneUICardGroup {
                                        Text(
                                            text = "Saved Accounts on Device",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textMuted,
                                            modifier = Modifier.padding(bottom = 10.dp)
                                        )
                                        savedAccounts.forEachIndexed { idx, account ->
                                            val defaultAvatarRes = getDefaultAvatarDrawableRes(account.gender)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .clickable { loginWithGoogle() }
                                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(CircleShape)
                                                        .background(oneUiAccent.copy(alpha = 0.12f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (account.avatarUrl.isNotBlank()) {
                                                        AsyncImage(
                                                            model = account.avatarUrl,
                                                            contentDescription = account.displayName,
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    } else if (defaultAvatarRes != null) {
                                                        Image(
                                                            painter = painterResource(defaultAvatarRes),
                                                            contentDescription = account.displayName,
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    } else {
                                                        Icon(Lucide.User, null, tint = oneUiAccent, modifier = Modifier.size(20.dp))
                                                    }
                                                }

                                                Spacer(Modifier.width(12.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = account.displayName,
                                                        fontSize = 15.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colors.textMain,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "@${account.username}",
                                                        fontSize = 13.sp,
                                                        color = colors.textMuted,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                IconButton(
                                                    onClick = {
                                                        SavedAccountManager.removeAccount(context, account.uid)
                                                        savedAccounts = SavedAccountManager.getSavedAccounts(context)
                                                    },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Lucide.X,
                                                        contentDescription = "Remove account",
                                                        tint = colors.textMuted.copy(alpha = 0.6f),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                            if (idx < savedAccounts.lastIndex) {
                                                AppleSheetHairlineDivider(startIndent = 56.dp)
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                }

                                // 2. Main OneUI Interaction Squircle Card
                                OneUICardGroup {
                                    // Borderless Apple/OneUI Segmented Pill Switcher
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(CircleShape)
                                            .background(if (colors.isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7))
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AppleBorderlessPill(
                                            text = "Sign In",
                                            selected = initialTab == InitialAuthTab.SIGN_IN,
                                            onClick = {
                                                initialTab = InitialAuthTab.SIGN_IN
                                                errorMessage = null
                                            },
                                            modifier = Modifier.weight(1f),
                                            selectedBgColor = oneUiAccent,
                                            unselectedBgColor = Color.Transparent
                                        )
                                        AppleBorderlessPill(
                                            text = "Create Account",
                                            selected = initialTab == InitialAuthTab.CREATE_ACCOUNT,
                                            onClick = {
                                                initialTab = InitialAuthTab.CREATE_ACCOUNT
                                                errorMessage = null
                                            },
                                            modifier = Modifier.weight(1f),
                                            selectedBgColor = oneUiAccent,
                                            unselectedBgColor = Color.Transparent
                                        )
                                    }

                                    Spacer(Modifier.height(18.dp))

                                    CupertinoTextField(
                                        value = emailInput,
                                        onValueChange = { emailInput = it },
                                        placeholder = "Email address (e.g. creator@oscellion.studio)",
                                        leadingIcon = {
                                            Icon(Lucide.Mail, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(18.dp))
                                        }
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    val currentPwd = if (initialTab == InitialAuthTab.SIGN_IN) loginPasswordInput else passwordInput
                                    val currentPwdVisible = if (initialTab == InitialAuthTab.SIGN_IN) loginPasswordVisible else signupPasswordVisible

                                    CupertinoTextField(
                                        value = currentPwd,
                                        onValueChange = {
                                            if (initialTab == InitialAuthTab.SIGN_IN) loginPasswordInput = it
                                            else passwordInput = it
                                        },
                                        placeholder = if (initialTab == InitialAuthTab.SIGN_IN) "Password" else "Create password (min 8 chars)",
                                        leadingIcon = {
                                            Icon(Lucide.Lock, contentDescription = null, tint = colors.textMuted, modifier = Modifier.size(18.dp))
                                        },
                                        trailingIcon = {
                                            IconButton(
                                                onClick = {
                                                    if (initialTab == InitialAuthTab.SIGN_IN) loginPasswordVisible = !loginPasswordVisible
                                                    else signupPasswordVisible = !signupPasswordVisible
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (currentPwdVisible) Lucide.EyeOff else Lucide.Eye,
                                                    contentDescription = "Toggle password visibility",
                                                    tint = colors.textMuted,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        },
                                        visualTransformation = if (currentPwdVisible) VisualTransformation.None else PasswordVisualTransformation()
                                    )

                                    if (initialTab == InitialAuthTab.CREATE_ACCOUNT && passwordInput.isNotEmpty()) {
                                        Spacer(Modifier.height(10.dp))
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            CupertinoPasswordRule("8–24 characters", passwordStrength.hasMinLength && passwordStrength.hasMaxLength)
                                            CupertinoPasswordRule("Uppercase & lowercase letters", passwordStrength.hasUppercase && passwordStrength.hasLowercase)
                                            CupertinoPasswordRule("At least one number", passwordStrength.hasDigit)
                                        }
                                    }

                                    if (errorMessage != null) {
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = errorMessage!!,
                                            color = colors.error,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    Spacer(Modifier.height(16.dp))

                                    CupertinoPrimaryButton(
                                        onClick = { submitEmailAuth() },
                                        isLoading = isLoading,
                                        text = if (initialTab == InitialAuthTab.SIGN_IN) "Sign In with Email" else "Continue with Email"
                                    )

                                    Spacer(Modifier.height(16.dp))
                                    AppleSheetHairlineDivider()
                                    Spacer(Modifier.height(16.dp))

                                    // Google Sign-In OneUI Pill Button
                                    CupertinoSecondaryButton(
                                        onClick = { loginWithGoogle() },
                                        isLoading = isLoading
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_google_logo),
                                            contentDescription = "Google",
                                            modifier = Modifier.size(20.dp),
                                            tint = Color.Unspecified
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            text = "Continue with Google",
                                            color = colors.textMain,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    // Guest Mode OneUI Pill Button
                                    CupertinoSecondaryButton(
                                        onClick = onLoginSuccess,
                                        enabled = !isLoading
                                    ) {
                                        Icon(
                                            imageVector = Lucide.Sparkles,
                                            contentDescription = "Guest Mode",
                                            modifier = Modifier.size(18.dp),
                                            tint = oneUiAccent
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "Continue as Guest",
                                            color = colors.textMain,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Spacer(Modifier.height(14.dp))

                                // Studio Highlights Card (Genuine Oscellion Studio capabilities)
                                OneUICardGroup {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(oneUiAccent.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Lucide.Layers, null, tint = oneUiAccent, modifier = Modifier.size(19.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text("Procedural Shader Canvas", fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = colors.textMain)
                                            Text("Real-time multi-layer AGSL gradients & exports", fontSize = 12.5.sp, color = colors.textMuted)
                                        }
                                    }

                                    Spacer(Modifier.height(12.dp))
                                    AppleSheetHairlineDivider(startIndent = 50.dp)
                                    Spacer(Modifier.height(12.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFBF5AF2).copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Lucide.Film, null, tint = Color(0xFFBF5AF2), modifier = Modifier.size(19.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text("Flash Reels & Creator Feed", fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = colors.textMain)
                                            Text("Remix live works, share reels, and collaborate", fontSize = 12.5.sp, color = colors.textMuted)
                                        }
                                    }

                                    Spacer(Modifier.height(12.dp))
                                    AppleSheetHairlineDivider(startIndent = 50.dp)
                                    Spacer(Modifier.height(12.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFF30D158).copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Lucide.ShieldCheck, null, tint = Color(0xFF30D158), modifier = Modifier.size(19.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text("Encrypted Studio Messaging", fontWeight = FontWeight.SemiBold, fontSize = 14.5.sp, color = colors.textMain)
                                            Text("Direct messages, ephemeral notes, and voice rooms", fontSize = 12.5.sp, color = colors.textMuted)
                                        }
                                    }
                                }

                                Spacer(Modifier.height(18.dp))
                                Text(
                                    text = "By continuing, you agree to Oscellion Studio's Terms of Service and Privacy Policy.",
                                    fontSize = 12.sp,
                                    color = colors.textMuted.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }

                            // ════════════════════════════════════════════════
                            // GOOGLE_MATCH — Existing Account Match
                            // ════════════════════════════════════════════════
                            AuthStep.GOOGLE_MATCH -> {
                                matchedProfile?.let { profile ->
                                    OneUICardGroup {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(92.dp)
                                                    .clip(CircleShape)
                                                    .border(2.dp, oneUiAccent.copy(alpha = 0.6f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (profile.avatarUrl.isNotBlank()) {
                                                    AsyncImage(profile.avatarUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                                } else {
                                                    Icon(Lucide.User, null, tint = colors.textMuted, modifier = Modifier.size(42.dp))
                                                }
                                            }
                                            Spacer(Modifier.height(14.dp))
                                            Text(profile.displayName, color = colors.textMain, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                            Text("@${profile.username}", color = colors.textMuted, fontSize = 14.5.sp)

                                            Spacer(Modifier.height(26.dp))
                                            CupertinoPrimaryButton(
                                                onClick = { completeLogin(profile) },
                                                text = "Continue as ${profile.displayName}"
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            GlassTextButton(onClick = {
                                                FirebaseAuth.getInstance().signOut()
                                                currentStep = AuthStep.INITIAL
                                                matchedProfile = null
                                            }) {
                                                Text("Switch to a different account", color = oneUiAccent, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }

                            // ════════════════════════════════════════════════
                            // LOGIN_MISSING_AVATAR
                            // ════════════════════════════════════════════════
                            AuthStep.LOGIN_MISSING_AVATAR -> {
                                OneUICardGroup {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CupertinoAvatarPickerStep(
                                            title = "Set Studio Photo",
                                            subtitle = "Choose a photo from Oscellion Gallery or capture a new one.",
                                            selectedUri = selectedAvatarUri,
                                            gender = selectedGender,
                                            onGallery = { showOscellionAvatarGallery = true },
                                            onCamera = { launchCamera() }
                                        )
                                        Spacer(Modifier.height(28.dp))
                                        CupertinoPrimaryButton(
                                            onClick = {
                                                scope.launch {
                                                    isLoading = true
                                                    try {
                                                        val uid = FirebaseAuth.getInstance().currentUser?.uid
                                                        if (uid != null && selectedAvatarUri != null) {
                                                            val uploadedUrl = if (selectedAvatarBytes != null) {
                                                                uploadAvatarToSupabase(uid, selectedAvatarBytes!!)
                                                            } else null
                                                            val finalUrl = uploadedUrl ?: selectedAvatarUri.toString()
                                                            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                                                .collection("users").document(uid)
                                                                .update("avatarUrl", finalUrl).await()
                                                        }
                                                        onLoginSuccess()
                                                    } catch (_: Exception) {
                                                        onLoginSuccess()
                                                    } finally { isLoading = false }
                                                }
                                            },
                                            isLoading = isLoading,
                                            text = if (selectedAvatarUri == null) "Skip for Now" else "Save & Continue"
                                        )
                                    }
                                }
                            }

                            // ════════════════════════════════════════════════
                            // SIGNUP_USERNAME — Step 1: Choose Username
                            // ════════════════════════════════════════════════
                            AuthStep.SIGNUP_USERNAME -> {
                                OneUICardGroup {
                                    CupertinoTextField(
                                        value = usernameInput,
                                        onValueChange = {
                                            val filtered = it.filter { c -> c.isLetterOrDigit() || c == '_' }.lowercase()
                                            if (filtered.length <= 30) usernameInput = filtered
                                        },
                                        placeholder = "username",
                                        leadingIcon = { Icon(Lucide.AtSign, null, tint = colors.textMuted, modifier = Modifier.size(18.dp)) },
                                        trailingIcon = {
                                            when {
                                                isCheckingUsername -> OscellionLoadingSpinner(Modifier.size(16.dp), color = oneUiAccent, strokeWidth = 2.dp)
                                                isUsernameAvailable == true -> Icon(Lucide.Check, null, tint = Color(0xFF34C759), modifier = Modifier.size(18.dp))
                                                isUsernameAvailable == false -> Icon(Lucide.X, null, tint = colors.error, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    )

                                    if (isUsernameAvailable == false && usernameInput.length >= 3) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Handle already taken", color = colors.error, fontSize = 12.5.sp)
                                            Text(
                                                text = "Sign In instead",
                                                color = oneUiAccent,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.clickable {
                                                    loginUsernameInput = usernameInput
                                                    handleBack()
                                                }
                                            )
                                        }

                                        if (usernameSuggestions.isNotEmpty()) {
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                text = "Available suggestions:",
                                                color = colors.textMuted,
                                                fontSize = 12.sp,
                                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp)
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                usernameSuggestions.forEach { suggestion ->
                                                    AppleBorderlessPill(
                                                        text = "@$suggestion",
                                                        selected = false,
                                                        onClick = { usernameInput = suggestion }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (errorMessage != null) {
                                        Spacer(Modifier.height(12.dp))
                                        Text(errorMessage!!, color = colors.error, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                    }

                                    Spacer(Modifier.height(24.dp))

                                    CupertinoPrimaryButton(
                                        onClick = {
                                            if (displayNameInput.isBlank() && !googleUser?.displayName.isNullOrBlank()) {
                                                displayNameInput = googleUser?.displayName ?: ""
                                            }
                                            if (selectedAvatarUri == null && googleUser?.photoUrl != null) {
                                                selectedAvatarUri = googleUser?.photoUrl
                                            }
                                            currentStep = AuthStep.SIGNUP_NAME
                                        },
                                        isLoading = isLoading,
                                        text = "Continue",
                                        enabled = isUsernameAvailable == true
                                    )
                                }
                            }

                            // ════════════════════════════════════════════════
                            // SIGNUP_NAME — Step 2: Display Name
                            // ════════════════════════════════════════════════
                            AuthStep.SIGNUP_NAME -> {
                                OneUICardGroup {
                                    CupertinoTextField(
                                        value = displayNameInput,
                                        onValueChange = { if (it.length <= 50) displayNameInput = it },
                                        placeholder = "Full Name (e.g. Alex Rivera)",
                                        leadingIcon = { Icon(Lucide.User, null, tint = colors.textMuted, modifier = Modifier.size(18.dp)) }
                                    )

                                    Spacer(Modifier.height(24.dp))
                                    CupertinoPrimaryButton(
                                        onClick = { currentStep = AuthStep.SIGNUP_DOB },
                                        text = "Continue",
                                        enabled = displayNameInput.isNotBlank()
                                    )
                                }
                            }

                            // ════════════════════════════════════════════════
                            // SIGNUP_DOB — Step 3: Date of Birth
                            // ════════════════════════════════════════════════
                            AuthStep.SIGNUP_DOB -> {
                                val dobFormatter = remember { SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()) }
                                val dobDisplay = selectedDobMillis?.let { dobFormatter.format(Date(it)) }

                                OneUICardGroup {
                                    Surface(
                                        onClick = { showDobPicker = true },
                                        modifier = Modifier.fillMaxWidth().height(54.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (colors.isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Lucide.Calendar, null, tint = oneUiAccent, modifier = Modifier.size(20.dp))
                                                Spacer(Modifier.width(12.dp))
                                                Text(
                                                    text = dobDisplay ?: "Select Date of Birth",
                                                    fontSize = 15.5.sp,
                                                    color = if (dobDisplay != null) colors.textMain else colors.textMuted.copy(alpha = 0.65f),
                                                    fontWeight = if (dobDisplay != null) FontWeight.SemiBold else FontWeight.Normal
                                                )
                                            }
                                            Icon(Lucide.ChevronRight, null, tint = colors.textMuted.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                                    ) {
                                        Icon(Lucide.Info, null, tint = oneUiAccent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "You must be at least 13 years old to use Oscellion Studio.",
                                            fontSize = 12.5.sp,
                                            color = colors.textMuted,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Spacer(Modifier.height(24.dp))
                                    CupertinoPrimaryButton(
                                        onClick = { currentStep = AuthStep.SIGNUP_GENDER },
                                        text = "Continue",
                                        enabled = selectedDobMillis != null
                                    )
                                }

                                if (showDobPicker) {
                                    val dpState = rememberDatePickerState(
                                        initialSelectedDateMillis = selectedDobMillis ?: maxDobMillis,
                                        selectableDates = object : SelectableDates {
                                            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= maxDobMillis
                                            override fun isSelectableYear(year: Int): Boolean {
                                                val minYear = Calendar.getInstance().apply { add(Calendar.YEAR, -13) }.get(Calendar.YEAR)
                                                return year <= minYear
                                            }
                                        }
                                    )
                                    DatePickerDialog(
                                        onDismissRequest = { showDobPicker = false },
                                        confirmButton = {
                                            TextButton(
                                                onClick = {
                                                    selectedDobMillis = dpState.selectedDateMillis
                                                    showDobPicker = false
                                                },
                                                enabled = dpState.selectedDateMillis != null
                                            ) {
                                                Text("Done", color = oneUiAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(onClick = { showDobPicker = false }) {
                                                Text("Cancel", color = colors.textMuted, fontSize = 16.sp)
                                            }
                                        }
                                    ) {
                                        DatePicker(
                                            state = dpState,
                                            title = { Text("Select Date of Birth", modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp), fontWeight = FontWeight.Bold) }
                                        )
                                    }
                                }
                            }

                            // ════════════════════════════════════════════════
                            // SIGNUP_GENDER — Step 4: Gender Selection
                            // ════════════════════════════════════════════════
                            AuthStep.SIGNUP_GENDER -> {
                                OneUICardGroup {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(if (colors.isDark) Color(0xFF2C2C2E) else Color(0xFFF2F2F7))
                                    ) {
                                        genderOptions.forEachIndexed { idx, gender ->
                                            val isSelected = selectedGender == gender
                                            val (iconRes, iconVector) = when (gender) {
                                                "Male" -> Pair(R.drawable.ic_gender_male, null)
                                                "Female" -> Pair(R.drawable.ic_gender_female, null)
                                                "Non-binary" -> Pair(null, Lucide.Heart)
                                                else -> Pair(null, Lucide.EyeOff)
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(52.dp)
                                                    .clickable { selectedGender = gender }
                                                    .padding(horizontal = 16.dp)
                                            ) {
                                                if (iconRes != null) {
                                                    Icon(painterResource(iconRes), contentDescription = null, tint = if (isSelected) oneUiAccent else colors.textMuted, modifier = Modifier.size(18.dp))
                                                } else if (iconVector != null) {
                                                    Icon(iconVector, contentDescription = null, tint = if (isSelected) oneUiAccent else colors.textMuted, modifier = Modifier.size(18.dp))
                                                }
                                                Spacer(Modifier.width(14.dp))
                                                Text(
                                                    text = gender,
                                                    fontSize = 15.5.sp,
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                    color = if (isSelected) oneUiAccent else colors.textMain
                                                )
                                                Spacer(Modifier.weight(1f))
                                                if (isSelected) {
                                                    Icon(Lucide.Check, null, tint = oneUiAccent, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                            if (idx < genderOptions.lastIndex) {
                                                AppleSheetHairlineDivider(startIndent = 48.dp)
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(24.dp))
                                    CupertinoPrimaryButton(
                                        onClick = { currentStep = AuthStep.SIGNUP_AVATAR },
                                        text = "Continue",
                                        enabled = selectedGender.isNotEmpty()
                                    )
                                }
                            }

                            // ════════════════════════════════════════════════
                            // SIGNUP_AVATAR — Step 5: Avatar Picker
                            // ════════════════════════════════════════════════
                            AuthStep.SIGNUP_AVATAR -> {
                                OneUICardGroup {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CupertinoAvatarPickerStep(
                                            title = "Choose Studio Avatar",
                                            subtitle = "Pick from Oscellion Gallery, take a photo, or keep your default avatar.",
                                            selectedUri = selectedAvatarUri,
                                            gender = selectedGender,
                                            onGallery = { showOscellionAvatarGallery = true },
                                            onCamera = { launchCamera() }
                                        )
                                        Spacer(Modifier.height(28.dp))
                                        CupertinoPrimaryButton(
                                            onClick = { currentStep = AuthStep.SIGNUP_INTERESTS },
                                            text = if (selectedAvatarUri == null && selectedGender.isNotBlank()) "Keep Default & Continue" else if (selectedAvatarUri == null) "Skip for Now" else "Continue"
                                        )
                                    }
                                }
                            }

                            // ════════════════════════════════════════════════
                            // SIGNUP_INTERESTS — Step 6: Categories (Borderless Apple Pills)
                            // ════════════════════════════════════════════════
                            AuthStep.SIGNUP_INTERESTS -> {
                                OneUICardGroup {
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        interestOptions.forEach { interest ->
                                            val isSelected = selectedInterests.contains(interest)
                                            AppleBorderlessPill(
                                                text = interest,
                                                selected = isSelected,
                                                onClick = {
                                                    val s = selectedInterests.toMutableSet()
                                                    if (isSelected) s.remove(interest) else s.add(interest)
                                                    selectedInterests = s
                                                },
                                                leadingIcon = if (isSelected) Lucide.Check else null,
                                                selectedBgColor = oneUiAccent
                                            )
                                        }
                                    }

                                    if (errorMessage != null) {
                                        Spacer(Modifier.height(12.dp))
                                        Text(errorMessage!!, color = colors.error, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                    }

                                    Spacer(Modifier.height(26.dp))

                                    CupertinoPrimaryButton(
                                        onClick = {
                                            scope.launch {
                                                isLoading = true
                                                errorMessage = null
                                                try {
                                                    val uid = googleUser?.uid ?: FirebaseAuth.getInstance().currentUser?.uid
                                                    if (uid == null) {
                                                        errorMessage = "Authentication session expired. Please sign in again."
                                                        return@launch
                                                    }
                                                    var avatarUrl = ""
                                                    if (selectedAvatarBytes != null) {
                                                        avatarUrl = uploadAvatarToSupabase(uid, selectedAvatarBytes!!)
                                                            ?: selectedAvatarUri?.toString()
                                                            ?: ""
                                                    } else if (selectedAvatarUri != null) {
                                                        avatarUrl = selectedAvatarUri.toString()
                                                    }
                                                    val success = discoverRepo.registerDetailedUser(
                                                        uid = uid,
                                                        displayName = displayNameInput.trim(),
                                                        username = usernameInput.trim().lowercase(),
                                                        dob = selectedDobMillis,
                                                        avatarUrl = avatarUrl,
                                                        interests = selectedInterests.toList(),
                                                        gender = selectedGender,
                                                        agreedToTermsAt = System.currentTimeMillis()
                                                    )
                                                    if (success) {
                                                        onLoginSuccess()
                                                    } else {
                                                        errorMessage = "Failed to create profile. Please try again."
                                                    }
                                                } catch (e: Exception) {
                                                    errorMessage = "Error: ${e.message}"
                                                } finally { isLoading = false }
                                            }
                                        },
                                        isLoading = isLoading,
                                        text = "Create Studio Profile & Launch",
                                        enabled = selectedInterests.isNotEmpty()
                                    )

                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        text = "By creating a profile, you agree to Oscellion Studio's Terms of Service and Privacy Policy.",
                                        fontSize = 12.sp,
                                        color = colors.textMuted.copy(alpha = 0.65f),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                            }
                        } // end when

                        Spacer(Modifier.height(36.dp))
                    }
                }
            }
        }

        // Global Unified OscellionGallery Bottom Sheet for Avatar Selection
        if (showOscellionAvatarGallery) {
            ModalBottomSheet(
                onDismissRequest = { showOscellionAvatarGallery = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = if (colors.isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
                dragHandle = null
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.88f)
                ) {
                    AppleSheetGrabberHeader(
                        title = "Choose Profile Photo",
                        subtitle = "Select an image from Oscellion Gallery"
                    )
                    OscellionGalleryLayout(
                        layoutMode = com.chroma.studio.ui.components.GalleryLayoutMode.BOTTOM_SHEET,
                        title = "Choose Profile Photo",
                        badgeText = "Oscellion",
                        maxSelection = 1,
                        allowedMediaFilter = com.chroma.studio.ui.components.GalleryMediaTypeFilter.PHOTOS,
                        showCameraTile = true,
                        showCaptionInput = false,
                        onLaunchCamera = {
                            showOscellionAvatarGallery = false
                            launchCamera()
                        },
                        onPhotosSelected = { uris ->
                            showOscellionAvatarGallery = false
                            val picked = uris.firstOrNull()
                            if (picked != null) {
                                selectedAvatarUri = picked
                                scope.launch {
                                    selectedAvatarBytes = compressImageToUnder50KB(context, picked)
                                }
                            }
                        },
                        onClose = { showOscellionAvatarGallery = false }
                    )
                }
            }
        }
    }
}

// ─── Avatar Picker Step with Apple Action Sheet + Hairline Dividers ───────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CupertinoAvatarPickerStep(
    title: String,
    subtitle: String,
    selectedUri: Uri?,
    gender: String? = null,
    onGallery: () -> Unit,
    onCamera: () -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    val colors = LocalOscellionColors.current
    val defaultAvatarRes = remember(gender) { getDefaultAvatarDrawableRes(gender) }

    Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textMain, textAlign = TextAlign.Center, letterSpacing = (-0.4).sp)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, color = colors.textMuted, fontSize = 13.5.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(horizontal = 12.dp))
    Spacer(Modifier.height(24.dp))

    Box(
        modifier = Modifier
            .size(132.dp)
            .clip(CircleShape)
            .border(2.dp, Color(0xFF0381FE).copy(alpha = 0.45f), CircleShape)
            .clickable { showSheet = true },
        contentAlignment = Alignment.Center
    ) {
        if (selectedUri != null) {
            AsyncImage(selectedUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else if (defaultAvatarRes != null) {
            Image(
                painter = painterResource(id = defaultAvatarRes),
                contentDescription = "$gender Avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Lucide.Camera, null, tint = colors.textMuted.copy(alpha = 0.6f), modifier = Modifier.size(34.dp))
                Spacer(Modifier.height(4.dp))
                Text("Add Photo", fontSize = 12.sp, color = colors.textMuted)
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(34.dp)
                .clip(CircleShape)
                .background(Color(0xFF0381FE))
                .border(2.dp, if (colors.isDark) Color(0xFF1C1C1E) else Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Lucide.Pencil, null, tint = Color.White, modifier = Modifier.size(15.dp))
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            containerColor = if (colors.isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7),
            dragHandle = null
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 20.dp)
            ) {
                AppleSheetGrabberHeader(
                    title = "Profile Photo",
                    subtitle = "Choose from Oscellion Gallery or capture a new photo"
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (colors.isDark) Color(0xFF2C2C2E) else Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSheet = false; onGallery() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Lucide.Image, null, tint = Color(0xFF0381FE), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Choose from Oscellion Gallery", color = colors.textMain, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
                    }
                    AppleSheetHairlineDivider(startIndent = 48.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showSheet = false; onCamera() }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Lucide.Camera, null, tint = Color(0xFF0381FE), modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Take Photo with Camera", color = colors.textMain, fontSize = 15.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

// ─── Password Rule Checklist Item ──────────────────────

@Composable
fun CupertinoPasswordRule(label: String, met: Boolean) {
    val colors = LocalOscellionColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Lucide.CircleCheck else Lucide.Circle,
            contentDescription = null,
            tint = if (met) Color(0xFF34C759) else colors.textMuted.copy(alpha = 0.35f),
            modifier = Modifier.size(15.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = if (met) colors.textMain else colors.textMuted.copy(alpha = 0.5f),
            fontWeight = if (met) FontWeight.Medium else FontWeight.Normal
        )
    }
}
