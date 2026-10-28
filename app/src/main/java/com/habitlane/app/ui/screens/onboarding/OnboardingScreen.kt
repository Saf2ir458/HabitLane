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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitlane.app.ui.components.HabitLaneLogoBadge
import com.habitlane.app.ui.theme.DeepInk
import com.habitlane.app.ui.theme.PinchAmberSand
import com.habitlane.app.ui.theme.PinchCoralAccent
import com.habitlane.app.ui.theme.PinchSageEmerald
import com.habitlane.app.ui.theme.TextMutedSlate

private enum class AuthFlowStep {
    AUTH_SHEET,
    POST_LOGIN_SETUP
}

/**
 * Clean, sculptural Light-Mode Login & Account Creation experience (References: Image 4 & Image 5):
 *  - Museum-grade organic abstract art header canvas (warm coral-terracotta, golden sand,
 *    and sage-mint sculptural curves — no stickman figures).
 *  - Simple, airy pure-white curved sheet (`RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)`).
 *  - Outlined "Continue with Google" capsule button at the top (no Sign in with Apple).
 *  - Clean soft-gray rounded input fields (`#F4F5F8`) with inline validation checkmark and
 *    a dedicated split eye-visibility button next to the password input.
 *  - Softened charcoal primary pill button (`#1F2229`) and simple mode toggle.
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
    var currentStep by remember { mutableStateOf(AuthFlowStep.AUTH_SHEET) }
    var isCreateAccountMode by remember { mutableStateOf(true) }

    var emailOrUsername by remember {
        mutableStateOf(
            if (initialUserName.isNotBlank() && !initialUserName.equals("Andhika", ignoreCase = true)) {
                initialUserName
            } else {
                initialEmail
            }
        )
    }
    var firstName by remember {
        mutableStateOf(
            if (initialUserName.isNotBlank() && !initialUserName.equals("Andhika", ignoreCase = true)) {
                initialUserName.substringBefore(" ")
            } else {
                ""
            }
        )
    }
    var lastName by remember {
        mutableStateOf(
            if (initialUserName.contains(" ") && !initialUserName.equals("Andhika", ignoreCase = true)) {
                initialUserName.substringAfter(" ")
            } else {
                ""
            }
        )
    }
    var password by remember { mutableStateOf("habitlane2026") }
    var passwordVisible by remember { mutableStateOf(false) }
    var includeTemplates by remember { mutableStateOf(true) }

    val focusManager = LocalFocusManager.current

    fun resolveFinalFirstName(rawInput: String): String {
        if (firstName.isNotBlank()) {
            return firstName.trim().replaceFirstChar { it.uppercase() }
        }
        val cleaned = rawInput.trim()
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
            .background(Color(0xFFF6F7FA))
    ) {
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                fadeIn(animationSpec = tween(240)) togetherWith fadeOut(animationSpec = tween(200))
            },
            label = "authStepTransition"
        ) { step ->
            when (step) {
                AuthFlowStep.AUTH_SHEET -> {
                    ArtisticSimpleAuthScreen(
                        isCreateAccountMode = isCreateAccountMode,
                        onToggleMode = { isCreateAccountMode = !isCreateAccountMode },
                        firstName = firstName,
                        onFirstNameChange = { firstName = it },
                        lastName = lastName,
                        onLastNameChange = { lastName = it },
                        emailOrUsername = emailOrUsername,
                        onEmailOrUsernameChange = { emailOrUsername = it },
                        password = password,
                        onPasswordChange = { password = it },
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        includeTemplates = includeTemplates,
                        onSelectIncludeTemplates = { includeTemplates = it },
                        onGoogleContinue = {
                            focusManager.clearFocus()
                            currentStep = AuthFlowStep.POST_LOGIN_SETUP
                        },
                        onPrimarySubmit = {
                            focusManager.clearFocus()
                            currentStep = AuthFlowStep.POST_LOGIN_SETUP
                        }
                    )
                }

                AuthFlowStep.POST_LOGIN_SETUP -> {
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
 * Simple, high-craft Light-Mode Auth Screen inspired by Image 4 & Image 5:
 *  - Top organic abstract art header (coral-terracotta, golden sand, and sage-mint).
 *  - Overlapping pure-white curved sheet (`topStart = 34.dp, topEnd = 34.dp`).
 *  - Outlined "Sign in with Google" button + "or" divider.
 *  - Split First Name / Last Name row (in Create mode), Email/Name input, and
 *    split Password + Eye button row.
 *  - Starter Routines vs Clean Slate selector.
 *  - Full-width softened charcoal CTA button (`#1F2229`).
 */
@Composable
private fun ArtisticSimpleAuthScreen(
    isCreateAccountMode: Boolean,
    onToggleMode: () -> Unit,
    firstName: String,
    onFirstNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    emailOrUsername: String,
    onEmailOrUsernameChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    includeTemplates: Boolean,
    onSelectIncludeTemplates: (Boolean) -> Unit,
    onGoogleContinue: () -> Unit,
    onPrimarySubmit: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FA))
    ) {
        // 1. Top Sculptural Organic Art Header (~280.dp height)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .align(Alignment.TopCenter)
        ) {
            SculpturalOrganicArtCanvas(
                modifier = Modifier.fillMaxSize()
            )

            // Centered Brand Badge + Headline inside the Organic Art Header (Image 4)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 24.dp, start = 24.dp, end = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HabitLaneLogoBadge(size = 18.dp, cornerRadius = 6.dp)
                        Text(
                            text = "HabitLane",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = if (isCreateAccountMode) "Create an\naccount" else "Welcome\nback",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 31.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2. Overlapping Pure-White Curved Sheet (Image 4)
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 204.dp),
            shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
            color = Color.White,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 26.dp)
                    .padding(top = 28.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Outlined "Sign in with Google" Capsule Button (Image 4 — No Apple Login)
                Surface(
                    onClick = onGoogleContinue,
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE3E6ED)),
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
                        GoogleLogoBadge(modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Sign in with Google",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepInk
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 2. Minimal "or" Divider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFECEEF3)
                    )
                    Text(
                        text = "or",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedSlate
                        )
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = Color(0xFFECEEF3)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // 3. Split First Name | Last Name Row in Create Account mode (Image 4)
                AnimatedVisibility(
                    visible = isCreateAccountMode,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SoftModernTextField(
                                value = firstName,
                                onValueChange = onFirstNameChange,
                                placeholder = "First Name",
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    bottomStart = 20.dp,
                                    topEnd = 8.dp,
                                    bottomEnd = 8.dp
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            SoftModernTextField(
                                value = lastName,
                                onValueChange = onLastNameChange,
                                placeholder = "Last Name",
                                shape = RoundedCornerShape(
                                    topStart = 8.dp,
                                    bottomStart = 8.dp,
                                    topEnd = 20.dp,
                                    bottomEnd = 20.dp
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                // 4. Email / Username Field (Preserves onboarding_name_input testTag + validation badge from Image 5)
                val hasValidInput = emailOrUsername.trim().length >= 2
                SoftModernTextField(
                    value = emailOrUsername,
                    onValueChange = onEmailOrUsernameChange,
                    placeholder = if (isCreateAccountMode) "Email or first name" else "Email address",
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_name_input"),
                    trailingIcon = if (hasValidInput) {
                        {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(PinchSageEmerald.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Valid",
                                    tint = PinchSageEmerald,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 5. Split Password Input + Dedicated Eye Button (Image 4)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SoftModernTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        placeholder = "Password",
                        shape = RoundedCornerShape(
                            topStart = 20.dp,
                            bottomStart = 20.dp,
                            topEnd = 8.dp,
                            bottomEnd = 8.dp
                        ),
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onPrimarySubmit() }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    // Dedicated Separated Eye Toggle Tile (Image 4)
                    Surface(
                        onClick = onTogglePasswordVisible,
                        shape = RoundedCornerShape(
                            topStart = 8.dp,
                            bottomStart = 8.dp,
                            topEnd = 20.dp,
                            bottomEnd = 20.dp
                        ),
                        color = Color(0xFFF3F4F7),
                        modifier = Modifier
                            .width(56.dp)
                            .fillMaxHeight()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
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
                                tint = Color(0xFF686E7A),
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 6. Clean Workspace Mode Pills (Preserves testTags)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkspaceModeMiniPill(
                        label = "Starter Routines",
                        isSelected = includeTemplates,
                        onClick = { onSelectIncludeTemplates(true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_templates_option")
                    )
                    WorkspaceModeMiniPill(
                        label = "Clean Slate",
                        isSelected = !includeTemplates,
                        onClick = { onSelectIncludeTemplates(false) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboarding_clean_slate_option")
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 7. Primary Softened Charcoal Capsule CTA Button (Image 4 — Preserves onboarding_continue_button testTag)
                Button(
                    onClick = onPrimarySubmit,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepInk,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 0.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_continue_button")
                ) {
                    Text(
                        text = if (isCreateAccountMode) "Create account" else "Sign in",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 8. Subtle Privacy & Terms Caption (Image 4)
                Text(
                    text = "Your tasks, routines, and medications stay private and synced to your personal workspace.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        color = TextMutedSlate
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 9. Bottom Mode Switcher ("Have an account? Log in here" — Image 4)
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToggleMode() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isCreateAccountMode) {
                            "Have an account? "
                        } else {
                            "Don't have an account? "
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = DeepInk
                        )
                    )
                    Text(
                        text = if (isCreateAccountMode) "Log in here" else "Create one",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepInk,
                            textDecoration = TextDecoration.Underline
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SoftModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    shape: RoundedCornerShape,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Surface(
        modifier = modifier.height(54.dp),
        shape = shape,
        color = Color(0xFFF3F4F7)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = TextStyle(
                            fontSize = 14.sp,
                            color = Color(0xFF8C929E),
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
                        fontSize = 14.5.sp,
                        color = DeepInk,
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
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color(0xFFFEF3EE) else Color(0xFFF3F4F7),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) PinchCoralAccent.copy(alpha = 0.45f) else Color.Transparent
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = PinchCoralAccent,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color(0xFFC85A38) else TextMutedSlate
                )
            )
        }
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
 * Sculptural Organic Abstract Art Header Canvas (directly inspired by Image 4 & Image 5):
 * Warm terracotta-coral backdrop (`#E27856`) with overlapping golden-sand (`#DCBF71`)
 * and sage-mint (`#56B985`) sculptural organic curves and a subtle silk sheen.
 */
@Composable
private fun SculpturalOrganicArtCanvas(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "organicArtDrift")
    val drift by infiniteTransition.animateFloat(
        initialValue = -0.02f,
        targetValue = 0.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Warm Terracotta-Coral Sculptural Base (Image 4)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE78260),
                    Color(0xFFDE714E),
                    Color(0xFFD56643)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // 2. Soft Specular Sunlight Glow in Upper Center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.18f),
                    PinchAmberSand.copy(alpha = 0.10f),
                    Color.Transparent
                ),
                center = Offset(w * (0.52f + drift), h * 0.22f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * (0.52f + drift), h * 0.22f)
        )

        // 3. Left Sculptural Golden-Sand Organic Lobe (Image 4 left curve)
        val goldenLobePath = Path().apply {
            moveTo(0f, h * 0.22f)
            cubicTo(
                w * (0.24f + drift), h * 0.28f,
                w * (0.34f + drift), h * 0.58f,
                w * 0.26f, h
            )
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = goldenLobePath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE2C675),
                    Color(0xFFD3B462)
                ),
                start = Offset(0f, h * 0.22f),
                end = Offset(w * 0.30f, h)
            )
        )

        // 4. Right Sculptural Sage-Mint Organic Lobe (Image 4 right curve)
        val sageLobePath = Path().apply {
            moveTo(w, h * 0.38f)
            cubicTo(
                w * (0.76f - drift), h * 0.42f,
                w * (0.64f - drift), h * 0.66f,
                w * 0.60f, h
            )
            lineTo(w, h)
            close()
        }
        drawPath(
            path = sageLobePath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF66C592),
                    Color(0xFF4CA879)
                ),
                start = Offset(w, h * 0.38f),
                end = Offset(w * 0.62f, h)
            )
        )

        // 5. Fine Architectural Contour Ribbon (Image 5 layered wave elegance)
        val contourWavePath = Path().apply {
            moveTo(0f, h * 0.14f)
            cubicTo(
                w * 0.32f, h * 0.04f,
                w * 0.68f, h * 0.32f,
                w, h * 0.18f
            )
        }
        drawPath(
            path = contourWavePath,
            color = Color.White.copy(alpha = 0.16f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
