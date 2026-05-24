package com.tualiado.app.ui.screens.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.tualiado.app.ui.components.TaMonogram
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*
import java.util.concurrent.TimeUnit

@Composable
fun OtpVerifyScreen(
    phone: String,
    verificationId: String,
    navController: NavController,
    viewModel: OtpVerifyViewModel = hiltViewModel(),
) {
    val uiState    by viewModel.uiState.collectAsStateWithLifecycle()
    val timer      by viewModel.timerSeconds.collectAsStateWithLifecycle()
    val canResend  by viewModel.canResend.collectAsStateWithLifecycle()
    val activity   = LocalContext.current as Activity
    val focusRequester = remember { FocusRequester() }

    // Seed the initial verificationId into the ViewModel
    LaunchedEffect(Unit) {
        viewModel.initVerificationId(verificationId)
        focusRequester.requestFocus()
    }

    // Auto-submit when 6 digits entered
    LaunchedEffect(viewModel.code) {
        if (viewModel.code.length == 6 && uiState is OtpUiState.Idle) {
            viewModel.verify()
        }
    }

    // Navigate on success
    LaunchedEffect(uiState) {
        if (uiState is OtpUiState.Success) {
            navController.navigate(Screen.ProfileSetup.route) {
                popUpTo(Screen.PhoneAuth.route) { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        // ── Cabecera teal ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary))),
        ) {
            IconButton(
                onClick  = { navController.popBackStack() },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .statusBarsPadding(),
            ) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Atrás",
                    tint               = SurfaceWhite,
                )
            }

            Column(
                modifier            = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TaMonogram(size = 64.dp, cornerRadius = 16.dp, onDark = true)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Verificación",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SurfaceWhite,
                )
            }
        }

        // ── Cuerpo ────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Ingresa el código",
                style = MaterialTheme.typography.headlineMedium,
                color = CarbonText,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(8.dp))

            val maskedPhone = maskPhone(phone)
            Text(
                "Enviamos un SMS con 6 dígitos al $maskedPhone",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(Modifier.height(32.dp))

            // ── 6 digit boxes + hidden field ──────────────────────────────────
            Box(contentAlignment = Alignment.Center) {
                // Hidden input that captures text
                BasicTextField(
                    value         = viewModel.code,
                    onValueChange = {
                        viewModel.clearError()
                        viewModel.onCodeChanged(it)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    cursorBrush     = SolidColor(TealPrimary),
                    modifier        = Modifier
                        .size(1.dp)
                        .focusRequester(focusRequester),
                )

                // Visible digit boxes
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    repeat(6) { index ->
                        val digit       = viewModel.code.getOrNull(index)?.toString() ?: ""
                        val isFocused   = index == viewModel.code.length
                        val isError     = uiState is OtpUiState.Error
                        val borderColor = when {
                            isError   -> ErrorRed
                            isFocused -> TealPrimary
                            digit.isNotEmpty() -> TealPrimary.copy(alpha = 0.5f)
                            else      -> DividerGray
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(width = 44.dp, height = 56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceWhite)
                                .border(
                                    width = if (isFocused || isError) 2.dp else 1.5.dp,
                                    color = borderColor,
                                    shape = RoundedCornerShape(12.dp),
                                ),
                        ) {
                            Text(
                                text  = digit,
                                style = TextStyle(
                                    fontFamily = PoppinsFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize   = 22.sp,
                                    color      = CarbonText,
                                    textAlign  = TextAlign.Center,
                                ),
                            )
                        }
                    }
                }
            }

            // Error message
            if (uiState is OtpUiState.Error) {
                Spacer(Modifier.height(12.dp))
                Text(
                    (uiState as OtpUiState.Error).message,
                    style    = MaterialTheme.typography.bodySmall,
                    color    = ErrorRed,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Verificar button ──────────────────────────────────────────────
            Button(
                onClick  = { viewModel.verify() },
                enabled  = viewModel.code.length == 6 && uiState !is OtpUiState.Verifying,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape  = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor         = TealPrimary,
                    contentColor           = SurfaceWhite,
                    disabledContainerColor = TealDisabled,
                    disabledContentColor   = SurfaceWhite,
                ),
            ) {
                if (uiState is OtpUiState.Verifying) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(20.dp),
                        color       = SurfaceWhite,
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Text(
                        "Verificar",
                        style = MaterialTheme.typography.labelLarge,
                        color = SurfaceWhite,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Timer / Reenviar ──────────────────────────────────────────────
            if (canResend) {
                TextButton(
                    onClick = {
                        viewModel.resend {
                            resendVerificationCode(activity, phone, viewModel)
                        }
                    },
                ) {
                    Text(
                        "Reenviar código",
                        style = MaterialTheme.typography.labelLarge,
                        color = TealPrimary,
                    )
                }
            } else {
                Text(
                    "Reenviar código en 0:${timer.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextHint,
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                "¿No recibiste el SMS? Revisa que el número sea correcto.",
                style     = MaterialTheme.typography.bodySmall,
                color     = TextHint,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun maskPhone(phone: String): String {
    if (phone.length < 7) return phone
    val visible = phone.takeLast(4)
    val masked  = "X".repeat(phone.length - 4)
    return "+593 ${(masked + visible).chunked(4).joinToString(" ")}"
}

private fun resendVerificationCode(
    activity: Activity,
    phone: String,
    viewModel: OtpVerifyViewModel,
) {
    val builder = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
        .setPhoneNumber("+593${phone.trimStart('0')}")
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(c: com.google.firebase.auth.PhoneAuthCredential) {
                FirebaseAuth.getInstance().signInWithCredential(c)
            }
            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {}
            override fun onCodeSent(newId: String, token: PhoneAuthProvider.ForceResendingToken) {
                PhoneAuthTokenHolder.resendToken = token
                viewModel.updateVerificationId(newId)
            }
        })

    PhoneAuthTokenHolder.resendToken?.let { builder.setForceResendingToken(it) }
    PhoneAuthProvider.verifyPhoneNumber(builder.build())
}
