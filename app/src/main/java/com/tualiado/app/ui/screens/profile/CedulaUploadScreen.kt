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
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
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
fun CedulaUploadScreen(
    navController: NavController,
    viewModel: CedulaUploadViewModel = hiltViewModel(),
) {
    val frontalPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.onFotoFrontalSelected(it) } }

    val traseraPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.onFotoTraseraSelected(it) } }

    val selfiePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? -> uri?.let { viewModel.onSelfieSelected(it) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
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
                    "Verifica tu identidad",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SurfaceWhite,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 28.dp),
        ) {
            Text(
                "Para tu seguridad y la de todos, necesitamos verificar tu identidad con tu cédula.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(Modifier.height(24.dp))

            // ── Número de cédula ──────────────────────────────────────────────
            OutlinedTextField(
                value         = viewModel.cedula,
                onValueChange = viewModel::onCedulaChanged,
                label         = { Text("Número de cédula") },
                leadingIcon   = { Icon(Icons.Outlined.Badge, null, tint = TealPrimary) },
                placeholder   = { Text("10 dígitos", color = TextHint) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine    = true,
                isError       = viewModel.cedula.length == 10 && !viewModel.isCedulaValid,
                supportingText = {
                    when {
                        viewModel.cedula.length == 10 && !viewModel.isCedulaValid ->
                            Text("Cédula inválida. Verifica el número.", color = ErrorRed)
                        viewModel.cedula.length == 10 && viewModel.isCedulaValid ->
                            Text("✓ Cédula válida", color = SuccessGreen)
                        else ->
                            Text("Ingresa los 10 dígitos de tu cédula ecuatoriana", color = TextHint)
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

            // ── Fotos de la cédula ────────────────────────────────────────────
            Text(
                "Fotos de la cédula",
                style = MaterialTheme.typography.titleMedium,
                color = CarbonText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Asegúrate de que las fotos sean claras y legibles.",
                style = MaterialTheme.typography.bodySmall,
                color = TextHint,
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FotoCard(
                    label    = "Parte frontal",
                    uri      = viewModel.fotoFrontal,
                    onClick  = { frontalPicker.launch("image/*") },
                    modifier = Modifier.weight(1f),
                )
                FotoCard(
                    label    = "Parte trasera",
                    uri      = viewModel.fotoTrasera,
                    onClick  = { traseraPicker.launch("image/*") },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── Selfie de verificación ────────────────────────────────────────
            Text(
                "Selfie de verificación",
                style = MaterialTheme.typography.titleMedium,
                color = CarbonText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Tómate una foto mirando directamente a la cámara. Usaremos esta imagen para verificar que eres la misma persona de la cédula.",
                style = MaterialTheme.typography.bodySmall,
                color = TextHint,
            )

            Spacer(Modifier.height(16.dp))

            SelfieCard(
                uri     = viewModel.selfieUri,
                onClick = { selfiePicker.launch("image/*") },
            )

            Spacer(Modifier.height(24.dp))

            // ── Aviso privacidad ──────────────────────────────────────────────
            Surface(
                color  = GreenSoft,
                shape  = RoundedCornerShape(12.dp),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint     = TealPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Tu información es confidencial y está protegida. Solo se usa para verificar tu identidad.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TealPrimary,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick  = { navController.navigate(Screen.RoleSelection.route) },
                enabled  = viewModel.canSubmit,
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
                Text("Enviar para verificación", style = MaterialTheme.typography.labelLarge, color = SurfaceWhite)
            }
        }
    }
}

// ── Foto de cédula (frontal / trasera) ────────────────────────────────────────

@Composable
private fun FotoCard(
    label: String,
    uri: Uri?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(0.63f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (uri != null) SurfaceWhite else GreenSoft)
            .border(
                width = if (uri != null) 2.dp else 1.5.dp,
                color = if (uri != null) TealPrimary else DividerGray,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable { onClick() },
    ) {
        if (uri != null) {
            AsyncImage(
                model              = uri,
                contentDescription = label,
                contentScale       = ContentScale.Crop,
                modifier           = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint     = TealPrimary,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, textAlign = TextAlign.Center)
            }
        }
    }
}

// ── Selfie card ───────────────────────────────────────────────────────────────

@Composable
private fun SelfieCard(uri: Uri?, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (uri != null) SurfaceWhite else GreenSoft)
            .border(
                width = if (uri != null) 2.dp else 1.5.dp,
                color = if (uri != null) TealPrimary else DividerGray,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable { onClick() },
    ) {
        if (uri != null) {
            AsyncImage(
                model              = uri,
                contentDescription = "Selfie de verificación",
                contentScale       = ContentScale.Crop,
                modifier           = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
            )
            // Badge "✓ Selfie" en esquina superior derecha
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SuccessGreen)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    "✓ Selfie",
                    style = MaterialTheme.typography.labelSmall,
                    color = SurfaceWhite,
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Icono de cara dentro de círculo
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(TealPrimary.copy(alpha = 0.1f)),
                ) {
                    Icon(
                        Icons.Outlined.Face,
                        contentDescription = null,
                        tint     = TealPrimary,
                        modifier = Modifier.size(36.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Tomar selfie",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CarbonText,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Mira directo a la cámara",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextHint,
                )
            }
        }
    }
}
