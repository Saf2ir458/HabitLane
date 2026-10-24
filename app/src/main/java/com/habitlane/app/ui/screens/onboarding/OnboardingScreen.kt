package com.habitlane.app.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.components.HabitLaneLogoBadge
import com.habitlane.app.ui.theme.ElectricIndigo
import com.habitlane.app.ui.theme.VividEmerald

private enum class AuthShowcaseStep {
    HERO_WELCOME,
    HERO_AUTH_CHOICE,
    LOGIN_SHEET,
    POST_LOGIN_SETUP
}

/**
 * Award-winning Login & Post-Sign-In Personalization Setup flow:
 *  - Screen 1 (HERO_WELCOME): Full-bleed editorial golden-hour hero with overlapping badge pill,
 *    "OWN BEYOND THE DAY" stacked display headline, pager dots, and white capsule "Continue" CTA.
 *  - Screen 2 (HERO_AUTH_CHOICE): Full-bleed editorial hero with "PLAN. FOCUS. REPEAT." stacked
 *    display headline and dual white capsule buttons ("Login with Email Address" & "Continue with Phone Number").
 *  - Screen 3 (LOGIN_SHEET - Default Landing View): Top editorial hero banner + floating die-cut sticker
 *    HabitLane wordmark straddling the curved white bottom sheet, "Welcome Back!", borderless soft-gray
 *    pill inputs, "Forgot Password?", primary pill "Login" CTA, "Login with Google" & "Login with Apple"
 *    social pills, and "Don't have an account? Register here" mode toggle.
 *  - Screen 4 (POST_LOGIN_SETUP): 3-step tactile personalization wizard inspired by `image_bc21df28.png`
 *    (Step 1: Focus Archetype with custom illustrated mascots; Step 2: Profile & Rhythm table card;
 *    Step 3: Multi-select Goals with gold active rows & green toggle switches).
 */
@Composable
fun OnboardingScreen(
    initialUserName: String = "",
    initialEmail: String = "",
    onCompleteSetupWizard: (
        finalName: String,
        archetype: String,
        focusDurationMinutes: Int,
        dailyTaskGoal: Int,
        wakeUpTime: String,
        includeRoutineTemplates: Boolean,
        initialMedicines: List<SetupMedicineDraft>
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onCompleteOnboarding: (firstName: String, includeRoutineTemplates: Boolean) -> Unit
) {
    var currentStep by remember { mutableStateOf(AuthShowcaseStep.LOGIN_SHEET) }
    var isRegisterMode by remember { mutableStateOf(false) }

    var emailOrUsername by remember {
        mutableStateOf(
            if (initialUserName.isNotBlank() && !initialUserName.equals("Andhika", ignoreCase = true)) {
                initialUserName
            } else {
                initialEmail
            }
        )
    }
    var displayName by remember {
        mutableStateOf(
            if (initialUserName.isNotBlank() && !initialUserName.equals("Andhika", ignoreCase = true)) {
                initialUserName
            } else {
                ""
            }
        )
    }
    var password by remember { mutableStateOf("habitlane2025") }
    var passwordVisible by remember { mutableStateOf(false) }
    var includeTemplates by remember { mutableStateOf(true) }
    var statusBannerText by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current

    fun resolveFinalFirstName(rawInput: String): String {
        val cleaned = rawInput.trim()
        if (isRegisterMode && displayName.isNotBlank()) {
            return displayName.trim()
        }
        if (cleaned.isBlank() || cleaned.contains("andhika", ignoreCase = true)) return ""
        if (cleaned.contains("@")) {
            val localPart = cleaned.substringBefore("@")
            return if (localPart.isNotBlank()) {
                localPart
                    .replace(".", " ")
                    .replace("_", " ")
                    .split(" ")
                    .firstOrNull()
                    ?.replaceFirstChar { it.uppercase() }
                    ?: ""
            } else {
                ""
            }
        }
        return cleaned.replaceFirstChar { it.uppercase() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121316))
    ) {
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(220))
            },
            label = "authStepTransition"
        ) { step ->
            when (step) {
                AuthShowcaseStep.HERO_WELCOME -> {
                    HeroWelcomeShowcaseScreen(
                        onSkipToLogin = { currentStep = AuthShowcaseStep.LOGIN_SHEET },
                        onContinue = { currentStep = AuthShowcaseStep.HERO_AUTH_CHOICE }
                    )
                }

                AuthShowcaseStep.HERO_AUTH_CHOICE -> {
                    HeroAuthChoiceShowcaseScreen(
                        onBack = { currentStep = AuthShowcaseStep.HERO_WELCOME },
                        onLoginWithEmail = {
                            isRegisterMode = false
                            currentStep = AuthShowcaseStep.LOGIN_SHEET
                        },
                        onContinueWithPhone = {
                            currentStep = AuthShowcaseStep.POST_LOGIN_SETUP
                        }
                    )
                }

                AuthShowcaseStep.LOGIN_SHEET -> {
                    SignatureLoginSheetScreen(
                        emailOrUsername = emailOrUsername,
                        onEmailOrUsernameChange = {
                            emailOrUsername = it
                            statusBannerText = null
                        },
                        displayName = displayName,
                        onDisplayNameChange = { displayName = it },
                        password = password,
                        onPasswordChange = {
                            password = it
                            statusBannerText = null
                        },
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        isRegisterMode = isRegisterMode,
                        onToggleRegisterMode = {
                            isRegisterMode = !isRegisterMode
                            statusBannerText = null
                        },
                        includeTemplates = includeTemplates,
                        onSelectIncludeTemplates = { includeTemplates = it },
                        statusBannerText = statusBannerText,
                        onForgotPassword = {
                            statusBannerText = "Password reset link sent to ${emailOrUsername.ifBlank { "your email" }}"
                        },
                        onOpenHeroTour = {
                            focusManager.clearFocus()
                            currentStep = AuthShowcaseStep.HERO_WELCOME
                        },
                        onPrimarySubmit = {
                            focusManager.clearFocus()
                            currentStep = AuthShowcaseStep.POST_LOGIN_SETUP
                        },
                        onGoogleLogin = {
                            focusManager.clearFocus()
                            currentStep = AuthShowcaseStep.POST_LOGIN_SETUP
                        },
                        onAppleLogin = {
                            focusManager.clearFocus()
                            currentStep = AuthShowcaseStep.POST_LOGIN_SETUP
                        }
                    )
                }

                AuthShowcaseStep.POST_LOGIN_SETUP -> {
                    PostSignInSetupWizard(
                        initialName = resolveFinalFirstName(emailOrUsername),
                        onCompleteSetup = { finalName, archetype, focusDurationMins, dailyGoal, wakeUp, seedTemplates, initialMedicines ->
                            onCompleteSetupWizard(
                                finalName,
                                archetype,
                                focusDurationMins,
                                dailyGoal,
                                wakeUp,
                                seedTemplates,
                                initialMedicines
                            )
                            onCompleteOnboarding(finalName, seedTemplates || includeTemplates)
                        }
                    )
                }
            }
        }
    }
}

/**
 * Screen 3 (Center Screen in the reference image):
 * Top ~26% golden-hour editorial athletic photography header + back button,
 * floating white die-cut sticker brand wordmark straddling the curved white sheet,
 * "Welcome Back!" title, soft-gray capsule inputs, "Forgot Password?",
 * full-width capsule Login CTA, Google & Apple social login pills, and Register toggle.
 */
@Composable
private fun SignatureLoginSheetScreen(
    emailOrUsername: String,
    onEmailOrUsernameChange: (String) -> Unit,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    isRegisterMode: Boolean,
    onToggleRegisterMode: () -> Unit,
    includeTemplates: Boolean,
    onSelectIncludeTemplates: (Boolean) -> Unit,
    statusBannerText: String?,
    onForgotPassword: () -> Unit,
    onOpenHeroTour: () -> Unit,
    onPrimarySubmit: () -> Unit,
    onGoogleLogin: () -> Unit,
    onAppleLogin: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141619))
    ) {
        // 1. Top Editorial Hero Photography Canvas (~300.dp height)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .align(Alignment.TopCenter)
        ) {
            EditorialAthleticHeroBackground(
                modifier = Modifier.fillMaxSize(),
                variant = 1
            )

            // Top Navigation Bar (Back arrow + Preview Intro pill)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Top-left Back Arrow Button (matches reference image)
                Surface(
                    onClick = onOpenHeroTour,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Preview Welcome Tour",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Subtle "Intro Tour" pill on top right
                Surface(
                    onClick = onOpenHeroTour,
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Intro Tour",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }

        // 2. Overlapping Curved White Sheet + Floating Sticker Logo
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 212.dp)
        ) {
            // Rounded White Sheet Surface
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                color = Color.White,
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 26.dp)
                        .padding(top = 42.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Title ("Welcome Back!" or "Create Your Lane")
                    Text(
                        text = if (isRegisterMode) "Create Your Lane" else "Welcome Back!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.6).sp,
                            color = Color(0xFF18181B)
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2-line muted subtitle matching Playora reference
                    Text(
                        text = if (isRegisterMode) {
                            "Set up your personal profile and daily focus lane\nto start building unstoppable momentum"
                        } else {
                            "To stay connected with us please login with your\npersonal info and daily focus credentials"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = Color(0xFF8E8E93),
                            fontWeight = FontWeight.Normal
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Optional First Name pill when in Register mode
                    AnimatedVisibility(
                        visible = isRegisterMode,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            SoftPillTextField(
                                value = displayName,
                                onValueChange = onDisplayNameChange,
                                placeholder = "Your first name (e.g. Ahmed)",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = Color(0xFF8E8E93),
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                )
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }

                    // Pill Field 1: Email / Username (Preserves onboarding_name_input testTag)
                    SoftPillTextField(
                        value = emailOrUsername,
                        onValueChange = onEmailOrUsernameChange,
                        placeholder = "andhikagonzales@gmail.com",
                        modifier = Modifier.testTag("onboarding_name_input"),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pill Field 2: Password with visibility toggle
                    SoftPillTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        placeholder = "••••••••••••••••",
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = onTogglePasswordVisible,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Default.VisibilityOff
                                    } else {
                                        Icons.Default.Visibility
                                    },
                                    contentDescription = if (passwordVisible) {
                                        "Hide password"
                                    } else {
                                        "Show password"
                                    },
                                    tint = Color(0xFF8E8E93),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onPrimarySubmit() }
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Right-aligned "Forgot Password?" row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Subtle workspace starter mode toggle chips (keeps testTags accessible)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WorkspaceModeMiniPill(
                                label = "Starter Routines",
                                isSelected = includeTemplates,
                                onClick = { onSelectIncludeTemplates(true) },
                                modifier = Modifier.testTag("onboarding_templates_option")
                            )
                            WorkspaceModeMiniPill(
                                label = "Clean Slate",
                                isSelected = !includeTemplates,
                                onClick = { onSelectIncludeTemplates(false) },
                                modifier = Modifier.testTag("onboarding_clean_slate_option")
                            )
                        }

                        Text(
                            text = "Forgot Password?",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF636366)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onForgotPassword() }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }

                    // Feedback banner if "Forgot Password?" was tapped
                    AnimatedVisibility(visible = statusBannerText != null) {
                        statusBannerText?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ElectricIndigo.copy(alpha = 0.10f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ElectricIndigo
                                    ),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Primary Pill CTA Button ("Login" / "Create Account")
                    Button(
                        onClick = onPrimarySubmit,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricIndigo,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 6.dp,
                            pressedElevation = 2.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("onboarding_continue_button")
                    ) {
                        Text(
                            text = if (isRegisterMode) "Create Account" else "Login",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Social Login Pill 1: Login with Google
                    SocialAuthPillButton(
                        text = "Login with Google",
                        onClick = onGoogleLogin,
                        leadingIcon = {
                            GoogleLogoBadge(modifier = Modifier.size(18.dp))
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Social Login Pill 2: Login with Apple
                    SocialAuthPillButton(
                        text = "Login with Apple",
                        onClick = onAppleLogin,
                        leadingIcon = {
                            AppleLogoBadge(modifier = Modifier.size(18.dp))
                        }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Bottom Footer: "Don't have an account? Register here"
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleRegisterMode() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isRegisterMode) {
                                "Already have an account? "
                            } else {
                                "Don't have an account? "
                            },
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                color = Color(0xFF8E8E93)
                            )
                        )
                        Text(
                            text = if (isRegisterMode) "Login here" else "Register here",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF18181B)
                            )
                        )
                    }
                }
            }

            // Floating Die-Cut Sticker Brand Wordmark straddling the top edge of the white sheet
            FloatingStickerBrandLogo(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-26).dp)
            )
        }
    }
}

/**
 * Floating die-cut white sticker wordmark ("HabitLane" + warm sunset orange logo badge)
 * that straddles the top curve of the white login sheet, directly inspired by the
 * Playora sticker wordmark in the reference design.
 */
@Composable
private fun FloatingStickerBrandLogo(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(50),
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.25f)
            ),
        shape = RoundedCornerShape(50),
        color = Color.White,
        border = BorderStroke(3.dp, Color.White)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HabitLaneLogoBadge(size = 28.dp)
            Text(
                text = "HabitLane",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    letterSpacing = (-0.8).sp,
                    color = ElectricIndigo
                )
            )
        }
    }
}

/**
 * Borderless soft-gray capsule input field (#F4F4F6) matching the Playora Login reference.
 */
@Composable
private fun SoftPillTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(50),
        color = Color(0xFFF4F4F6)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(12.dp))
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = Color(0xFF9CA3AF),
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        color = Color(0xFF18181B),
                        fontWeight = FontWeight.Medium
                    ),
                    visualTransformation = visualTransformation,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingIcon()
            }
        }
    }
}

@Composable
private fun WorkspaceModeMiniPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = if (isSelected) ElectricIndigo.copy(alpha = 0.12f) else Color(0xFFF4F4F6),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) ElectricIndigo.copy(alpha = 0.45f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = ElectricIndigo,
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) ElectricIndigo else Color(0xFF71717A)
                )
            )
        }
    }
}

@Composable
private fun SocialAuthPillButton(
    text: String,
    onClick: () -> Unit,
    leadingIcon: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color(0xFFF4F4F6),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon()
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF18181B)
                )
            )
        }
    }
}

/**
 * Screen 1 (Left Screen in the reference image):
 * Full-bleed editorial background, top-right "Skip", overlapping 3-badge pill +
 * "BUILD YOUR DAILY FLOW", bold stacked white display headline "OWN\nBEYOND\nTHE DAY",
 * subtitle, pager indicator, and white capsule "Continue" button.
 */
@Composable
private fun HeroWelcomeShowcaseScreen(
    onSkipToLogin: () -> Unit,
    onContinue: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        EditorialAthleticHeroBackground(
            modifier = Modifier.fillMaxSize(),
            variant = 0
        )

        // Top-right Skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "Skip",
                style = MaterialTheme.typography.titleSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onSkipToLogin() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // Bottom Editorial Typography & White Capsule CTA
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Overlapping 3-Avatar Badge Pill + Uppercase Label
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy((-8).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AvatarCircleBadge(color = ElectricIndigo, text = "⚡")
                    AvatarCircleBadge(color = Color(0xFF2563EB), text = "🎯")
                    AvatarCircleBadge(color = VividEmerald, text = "✓")
                }
                Text(
                    text = "MASTER YOUR DAILY RHYTHM",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        fontSize = 10.5.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bold stacked display headline ("PLAY BEYOND THE GAME" -> "OWN BEYOND THE DAY")
            Text(
                text = "OWN\nBEYOND\nTHE DAY",
                style = MaterialTheme.typography.displayMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 46.sp,
                    lineHeight = 46.sp,
                    letterSpacing = (-1.2).sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Lock in your morning top-3, run distraction-free focus timers,\nand keep every medication and ritual in effortless sync.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Pager Indicator [ ▬ • • ]
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f))
                )
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.45f))
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Full-width Crisp White Capsule "Continue" Button
            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF18181B)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Continue",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                )
            }
        }
    }
}

/**
 * Screen 2 (Right Screen in the reference image):
 * Full-bleed editorial background with stacked headline "PLAN.\nFOCUS.\nREPEAT."
 * and two white capsule buttons ("Login with Email Address" & "Continue with Phone Number").
 */
@Composable
private fun HeroAuthChoiceShowcaseScreen(
    onBack: () -> Unit,
    onLoginWithEmail: () -> Unit,
    onContinueWithPhone: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        EditorialAthleticHeroBackground(
            modifier = Modifier.fillMaxSize(),
            variant = 2
        )

        // Top-left Back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 26.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((-8).dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvatarCircleBadge(color = ElectricIndigo, text = "🔥")
                AvatarCircleBadge(color = Color(0xFF0EA5E9), text = "⏱")
                AvatarCircleBadge(color = VividEmerald, text = "💊")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "JOIN THE FLOW COMMUNITY",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    fontSize = 10.5.sp
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "PLAN.\nFOCUS.\nREPEAT.",
                style = MaterialTheme.typography.displayMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 46.sp,
                    lineHeight = 46.sp,
                    letterSpacing = (-1.2).sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Connect your schedule, protect your deep work hours,\nand build habits that stick for life.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Button 1: Login with Email Address
            Button(
                onClick = onLoginWithEmail,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF18181B)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = Color(0xFF18181B),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Login with Email Address",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Button 2: Continue with Phone Number / Instant Pass
            Button(
                onClick = onContinueWithPhone,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF18181B)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = Color(0xFF18181B),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Continue with Phone Number",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF18181B)
                    )
                )
            }
        }
    }
}

@Composable
private fun AvatarCircleBadge(
    color: Color,
    text: String
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Multi-color Google 'G' vector logo drawn cleanly in Compose Canvas.
 */
@Composable
private fun GoogleLogoBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.22f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        // Blue right arc + crossbar
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 58f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width * 0.92f, size.height * 0.5f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Butt
        )
    }
}

/**
 * Crisp minimalist Apple emblem drawn cleanly in Compose Canvas.
 */
@Composable
private fun AppleLogoBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Left & right lobes + leaf silhouette
        drawCircle(
            color = Color(0xFF18181B),
            radius = w * 0.28f,
            center = Offset(w * 0.38f, h * 0.58f)
        )
        drawCircle(
            color = Color(0xFF18181B),
            radius = w * 0.28f,
            center = Offset(w * 0.62f, h * 0.58f)
        )
        // Top leaf
        val leafPath = Path().apply {
            moveTo(w * 0.50f, h * 0.26f)
            quadraticTo(w * 0.54f, h * 0.08f, w * 0.70f, h * 0.08f)
            quadraticTo(w * 0.66f, h * 0.26f, w * 0.50f, h * 0.26f)
            close()
        }
        drawPath(path = leafPath, color = Color(0xFF18181B))
    }
}

/**
 * Rich, atmospheric golden-hour architectural & athletic hero canvas inspired by the Playora
 * photography backdrops (sunlit concrete colonnades, warm sunset orange & amber light shafts,
 * dynamic architectural perspective lines, and deep editorial vignette).
 */
@Composable
private fun EditorialAthleticHeroBackground(
    modifier: Modifier = Modifier,
    variant: Int = 1
) {
    val infiniteTransition = rememberInfiniteTransition(label = "heroSunGlow")
    val sunPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sunPulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Base Sky & Architectural Warm Sunset Gradient
        val skyColors = when (variant) {
            0 -> listOf(
                Color(0xFF233228),
                Color(0xFF475B43),
                Color(0xFFC86D3B),
                Color(0xFF1A1918)
            )
            2 -> listOf(
                Color(0xFF28201C),
                Color(0xFF7C4728),
                Color(0xFFE07A3C),
                Color(0xFF141518)
            )
            else -> listOf(
                Color(0xFF2C362B),
                Color(0xFF6B6E4B),
                Color(0xFFD96B32),
                Color(0xFF18181B)
            )
        }

        drawRect(
            brush = Brush.verticalGradient(
                colors = skyColors,
                startY = 0f,
                endY = h
            )
        )

        // 2. Warm Golden-Hour Sunburst Radial Glow
        val sunCenter = Offset(
            x = if (variant == 2) w * 0.28f else w * 0.72f,
            y = h * 0.26f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFB36B).copy(alpha = 0.72f),
                    Color(0xFFFF6B2B).copy(alpha = 0.36f),
                    Color.Transparent
                ),
                center = sunCenter,
                radius = w * 0.78f * sunPulse
            ),
            radius = w * 0.78f * sunPulse,
            center = sunCenter
        )

        // 3. Architectural Sunlit Concrete Colonnade / Diagonal Light Shafts
        for (i in 0..5) {
            val startX = w * (-0.15f + i * 0.26f)
            val beamPath = Path().apply {
                moveTo(startX, 0f)
                lineTo(startX + w * 0.14f, 0f)
                lineTo(startX + w * 0.42f, h * 0.75f)
                lineTo(startX + w * 0.24f, h * 0.75f)
                close()
            }
            drawPath(
                path = beamPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFD8A8).copy(alpha = 0.14f),
                        Color(0xFFFF6B2B).copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = h * 0.75f
                )
            )
        }

        // 4. Perspective Running Lane Lines (HabitLane architectural signature)
        val horizonY = h * 0.48f
        val vanishingX = w * 0.52f
        for (lane in -3..3) {
            drawLine(
                color = Color.White.copy(alpha = 0.11f),
                start = Offset(vanishingX + lane * 18f, horizonY),
                end = Offset(vanishingX + lane * 220f, h),
                strokeWidth = 2.dp.toPx()
            )
        }

        // 5. Stylized Editorial Athlete / Motion Silhouettes with Long Golden Shadow
        val runnerX = w * 0.48f
        val runnerY = h * 0.34f

        // Long dramatic cast shadow on the sunlit track
        val shadowPath = Path().apply {
            moveTo(runnerX - 18f, runnerY + 55f)
            lineTo(runnerX + 26f, runnerY + 55f)
            lineTo(runnerX - 160f, runnerY + 185f)
            lineTo(runnerX - 210f, runnerY + 165f)
            close()
        }
        drawPath(
            path = shadowPath,
            color = Color(0xFF0E1013).copy(alpha = 0.42f)
        )

        // Crisp athletic silhouette accent
        drawCircle(
            color = Color(0xFF16181D).copy(alpha = 0.85f),
            radius = 13.dp.toPx(),
            center = Offset(runnerX, runnerY - 26.dp.toPx())
        )
        drawRoundRect(
            color = Color(0xFF16181D).copy(alpha = 0.88f),
            topLeft = Offset(runnerX - 14.dp.toPx(), runnerY - 10.dp.toPx()),
            size = Size(28.dp.toPx(), 48.dp.toPx()),
            cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
        )

        // 6. Editorial Bottom Vignette Scrim for high-contrast white typography & sheet contrast
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Black.copy(alpha = 0.18f),
                    Color.Transparent,
                    Color(0xFF0F1115).copy(alpha = if (variant == 1) 0.55f else 0.88f),
                    Color(0xFF0B0C0E).copy(alpha = if (variant == 1) 0.72f else 0.96f)
                ),
                startY = 0f,
                endY = h
            )
        )
    }
}
