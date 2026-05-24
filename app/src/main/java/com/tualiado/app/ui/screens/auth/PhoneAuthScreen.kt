package com.tualiado.app.ui.screens.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.tualiado.app.BuildConfig
import com.tualiado.app.ui.components.TaMonogram
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@Composable
fun PhoneAuthScreen(
    navController: NavController,
    viewModel: PhoneAuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current as Activity
    val scope    = rememberCoroutineScope()

    LaunchedEffect(uiState) {
        when (val s = uiState) {
            is PhoneAuthUiState.CodeSent     -> navController.navigate(
                Screen.OtpVerify.createRoute(s.phone, s.verificationId)
            )
            is PhoneAuthUiState.AutoVerified -> signInWithPhoneCredential(s.credential, navController, viewModel)
            is PhoneAuthUiState.GoogleSuccess -> navController.navigate(Screen.ProfileSetup.route) {
                popUpTo(Screen.PhoneAuth.route) { inclusive = true }
            }
            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        // ── Cabecera con gradiente teal ───────────────────────────────────────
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
                    "Tualiado",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SurfaceWhite,
                )
            }
        }

        // ── Formulario ────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp),
        ) {
            Text(
                "Ingresa tu número\nde celular",
                style = MaterialTheme.typography.headlineMedium,
                color = CarbonText,
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Te enviaremos un SMS con tu código de verificación.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value         = viewModel.phone,
                onValueChange = viewModel::onPhoneChanged,
                label         = { Text("Número de celular") },
                leadingIcon   = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier          = Modifier.padding(start = 12.dp),
                    ) {
                        Text("🇪🇨", fontSize = 18.sp)
                        Spacer(Modifier.width(4.dp))
                        Text("+593", style = MaterialTheme.typography.bodyMedium, color = CarbonText)
                        Spacer(Modifier.width(8.dp))
                        VerticalDivider(modifier = Modifier.height(24.dp), color = DividerGray)
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine      = true,
                isError         = uiState is PhoneAuthUiState.Error,
                supportingText  = {
                    when (val s = uiState) {
                        is PhoneAuthUiState.Error -> Text(s.message, color = ErrorRed)
                        else                      -> Text("Ej: 0991234567", color = TextHint)
                    }
                },
                shape  = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))

            // ── Enviar código SMS ─────────────────────────────────────────────
            Button(
                onClick  = {
                    viewModel.clearError()
                    viewModel.setSending()
                    sendVerificationCode(activity, viewModel)
                },
                enabled  = viewModel.isPhoneValid &&
                           uiState !is PhoneAuthUiState.Sending &&
                           uiState !is PhoneAuthUiState.GoogleSigning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor         = TealPrimary,
                    contentColor           = SurfaceWhite,
                    disabledContainerColor = TealDisabled,
                    disabledContentColor   = SurfaceWhite,
                ),
            ) {
                if (uiState is PhoneAuthUiState.Sending) {
                    CircularProgressIndicator(
                        modifier    = Modifier.size(20.dp),
                        color       = SurfaceWhite,
                        strokeWidth = 2.5.dp,
                    )
                } else {
                    Text(
                        "Enviar código",
                        style = MaterialTheme.typography.labelLarge,
                        color = SurfaceWhite,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Divider "o" ───────────────────────────────────────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier          = Modifier.fillMaxWidth(),
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = DividerGray)
                Text(
                    "  o continúa con  ",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextHint,
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = DividerGray)
            }

            Spacer(Modifier.height(16.dp))

            // ── Google Sign-In ────────────────────────────────────────────────
            GoogleSignInButton(
                isLoading = uiState is PhoneAuthUiState.GoogleSigning,
                enabled   = uiState !is PhoneAuthUiState.Sending &&
                            uiState !is PhoneAuthUiState.GoogleSigning,
                onClick   = {
                    viewModel.setGoogleSigning()
                    scope.launch {
                        handleGoogleSignIn(activity, viewModel)
                    }
                },
            )

            Spacer(Modifier.weight(1f))

            Text(
                "Al continuar aceptas nuestros Términos de Servicio y Política de Privacidad.",
                style     = MaterialTheme.typography.bodySmall,
                color     = TextHint,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ── Google Sign-In button ─────────────────────────────────────────────────────

@Composable
private fun GoogleSignInButton(isLoading: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceWhite)
            .border(1.5.dp, DividerGray, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier    = Modifier.size(20.dp),
                color       = TealPrimary,
                strokeWidth = 2.5.dp,
            )
        } else {
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                // Letra "G" coloreada como logotipo de Google
                Text(
                    "G",
                    style    = MaterialTheme.typography.titleMedium,
                    color    = Color(0xFF4285F4),
                    fontSize = 20.sp,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Continuar con Google",
                    style = MaterialTheme.typography.labelLarge,
                    color = CarbonText,
                )
            }
        }
    }
}

// ── Google Sign-In handler ────────────────────────────────────────────────────

private suspend fun handleGoogleSignIn(activity: Activity, viewModel: PhoneAuthViewModel) {
    if (BuildConfig.GOOGLE_WEB_CLIENT_ID.isBlank()) {
        viewModel.onError("Google Sign-In no está configurado. Agrega GOOGLE_WEB_CLIENT_ID en local.properties.")
        return
    }
    val credentialManager = CredentialManager.create(activity)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    try {
        val result       = credentialManager.getCredential(activity, request)
        val googleIdToken = GoogleIdTokenCredential.createFrom(result.credential.data).idToken
        val firebaseCred = GoogleAuthProvider.getCredential(googleIdToken, null)
        FirebaseAuth.getInstance().signInWithCredential(firebaseCred)
            .addOnSuccessListener { authResult ->
                authResult.user?.let { viewModel.onGoogleSignInSuccess(it) }
                    ?: viewModel.onError("No se pudo obtener el usuario de Google.")
            }
            .addOnFailureListener { e ->
                viewModel.onError(e.message ?: "Error autenticando con Google.")
            }
    } catch (e: GetCredentialCancellationException) {
        viewModel.clearError()
    } catch (e: GetCredentialException) {
        viewModel.onError(e.message ?: "Error con Google Sign-In.")
    }
}

// ── Phone SMS flow ────────────────────────────────────────────────────────────

private fun sendVerificationCode(activity: Activity, viewModel: PhoneAuthViewModel) {
    val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
        .setPhoneNumber(viewModel.formattedPhone())
        .setTimeout(60L, TimeUnit.SECONDS)
        .setActivity(activity)
        .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                viewModel.onAutoVerified(credential)
            }
            override fun onVerificationFailed(e: com.google.firebase.FirebaseException) {
                val msg = when {
                    e.message?.contains("quota", ignoreCase = true) == true ->
                        "Demasiados intentos. Espera un momento e intenta de nuevo."
                    e.message?.contains("network", ignoreCase = true) == true ||
                    e.message?.contains("connection", ignoreCase = true) == true ->
                        "Sin conexión. Verifica tu internet e intenta de nuevo."
                    else -> "Algo salió mal. Intenta de nuevo."
                }
                viewModel.onError(msg)
            }
            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                PhoneAuthTokenHolder.resendToken = token
                viewModel.onCodeSent(verificationId)
            }
        })
        .build()
    PhoneAuthProvider.verifyPhoneNumber(options)
}

private fun signInWithPhoneCredential(
    credential: PhoneAuthCredential,
    navController: NavController,
    viewModel: PhoneAuthViewModel,
) {
    FirebaseAuth.getInstance().signInWithCredential(credential)
        .addOnSuccessListener {
            navController.navigate(Screen.ProfileSetup.route) {
                popUpTo(Screen.PhoneAuth.route) { inclusive = true }
            }
        }
        .addOnFailureListener { e ->
            viewModel.onError(e.message ?: "Algo salió mal. Intenta de nuevo.")
        }
}
