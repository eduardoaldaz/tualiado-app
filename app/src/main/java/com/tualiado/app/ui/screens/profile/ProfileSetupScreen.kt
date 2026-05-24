package com.tualiado.app.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.tualiado.app.ui.components.TaMonogram
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

@Composable
fun ProfileSetupScreen(
    navController: NavController,
    viewModel: ProfileSetupViewModel = hiltViewModel(),
) {
    var attemptedContinue by remember { mutableStateOf(false) }
    val photoMissing = attemptedContinue && viewModel.photoUri == null

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.onPhotoSelected(it) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        // ── Cabecera teal ──────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary))),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TaMonogram(size = 56.dp, cornerRadius = 14.dp, onDark = true)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Tu perfil",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SurfaceWhite,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                "Cuéntanos sobre ti",
                style = MaterialTheme.typography.headlineMedium,
                color = CarbonText,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Tu foto y nombre son lo primero que verán los profesionales.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(Modifier.height(28.dp))

            // ── Avatar selector ───────────────────────────────────────────────
            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier.size(100.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(if (photoMissing) ErrorRed.copy(alpha = 0.08f) else GreenSoft)
                        .border(
                            width = if (photoMissing) 2.dp else 2.dp,
                            color = if (photoMissing) ErrorRed else TealPrimary.copy(alpha = 0.3f),
                            shape = CircleShape,
                        )
                        .clickable { photoPicker.launch("image/*") },
                ) {
                    if (viewModel.photoUri != null) {
                        AsyncImage(
                            model             = viewModel.photoUri,
                            contentDescription = "Foto de perfil",
                            contentScale      = ContentScale.Crop,
                            modifier          = Modifier.fillMaxSize().clip(CircleShape),
                        )
                    } else {
                        Icon(
                            Icons.Outlined.Person,
                            contentDescription = null,
                            tint   = if (photoMissing) ErrorRed.copy(alpha = 0.6f)
                                     else TealPrimary.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp),
                        )
                    }
                }
                // Botón cámara
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (photoMissing) ErrorRed else TealPrimary)
                        .clickable { photoPicker.launch("image/*") },
                ) {
                    Icon(
                        Icons.Outlined.CameraAlt,
                        contentDescription = "Agregar foto",
                        tint     = SurfaceWhite,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if (photoMissing) {
                Text(
                    "La foto de perfil es obligatoria",
                    style    = MaterialTheme.typography.bodySmall,
                    color    = ErrorRed,
                    modifier = Modifier.padding(top = 6.dp),
                )
            } else {
                Text(
                    if (viewModel.photoUri != null) "✓ Foto seleccionada" else "Toca para añadir foto *",
                    style    = MaterialTheme.typography.bodySmall,
                    color    = if (viewModel.photoUri != null) SuccessGreen else TextHint,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Nombre ────────────────────────────────────────────────────────
            OutlinedTextField(
                value         = viewModel.name,
                onValueChange = viewModel::onNameChanged,
                label         = { Text("Nombre completo") },
                leadingIcon   = {
                    Icon(Icons.Outlined.Person, null, tint = TealPrimary)
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction      = ImeAction.Next,
                ),
                singleLine      = true,
                isError         = viewModel.name.isNotEmpty() && !viewModel.isNameValid,
                supportingText  = {
                    if (viewModel.name.isNotEmpty() && !viewModel.isNameValid)
                        Text("Ingresa tu nombre completo", color = ErrorRed)
                },
                shape  = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            // ── Email ─────────────────────────────────────────────────────────
            OutlinedTextField(
                value         = viewModel.email,
                onValueChange = viewModel::onEmailChanged,
                label         = { Text("Correo electrónico") },
                leadingIcon   = {
                    Icon(Icons.Outlined.Email, null, tint = TealPrimary)
                },
                placeholder    = { Text("Opcional", color = TextHint) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction    = ImeAction.Done,
                ),
                singleLine      = true,
                isError         = viewModel.email.isNotEmpty() && !viewModel.isEmailValid,
                supportingText  = {
                    if (viewModel.email.isNotEmpty() && !viewModel.isEmailValid)
                        Text("Correo inválido", color = ErrorRed)
                },
                shape  = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick  = {
                    attemptedContinue = true
                    if (viewModel.canContinue) {
                        viewModel.saveProfile { navController.navigate(Screen.CedulaUpload.route) }
                    }
                },
                enabled  = viewModel.isNameValid && viewModel.isEmailValid,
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
                Text("Continuar", style = MaterialTheme.typography.labelLarge, color = SurfaceWhite)
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Tu información es segura y nunca se comparte sin tu permiso.",
                style     = MaterialTheme.typography.bodySmall,
                color     = TextHint,
                textAlign = TextAlign.Center,
                modifier  = Modifier.fillMaxWidth(),
            )
        }
    }
}
