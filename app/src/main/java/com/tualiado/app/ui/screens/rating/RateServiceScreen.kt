package com.tualiado.app.ui.screens.rating

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.screens.request.MOCK_REQUESTS
import com.tualiado.app.ui.theme.*

@Composable
fun RateServiceScreen(
    requestId: String,
    navController: NavController,
) {
    val req = MOCK_REQUESTS.find { it.id == requestId } ?: MOCK_REQUESTS.first()
    var selectedRating by remember { mutableIntStateOf(0) }
    var comment by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }

    if (submitted) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize().background(AppBackground),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp),
            ) {
                Text("⭐", fontSize = 64.sp)
                Spacer(Modifier.height(16.dp))
                Text(
                    "¡Gracias por tu reseña!",
                    style = MaterialTheme.typography.headlineSmall,
                    color = CarbonText,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Tu opinión ayuda a otros usuarios a encontrar los mejores profesionales.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = SurfaceWhite),
                ) {
                    Text("Volver", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(AppBackground)) {
        // ── Header ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(top = 48.dp, bottom = 20.dp, start = 8.dp, end = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = SurfaceWhite)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Calificar servicio", style = MaterialTheme.typography.titleLarge, color = SurfaceWhite)
                    Text(req.category, style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.8f))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ── Professional avatar ───────────────────────────────────────────
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(80.dp).clip(CircleShape).background(req.professionalAvatarColor),
            ) {
                Text(req.professionalInitials, style = MaterialTheme.typography.headlineMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text(req.professionalName, style = MaterialTheme.typography.titleMedium, color = CarbonText, fontWeight = FontWeight.SemiBold)
            Text(req.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(6.dp))
            Surface(shape = RoundedCornerShape(8.dp), color = GreenSoft) {
                Text(
                    req.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = TealPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            Spacer(Modifier.height(28.dp))
            HorizontalDivider(color = DividerGray)
            Spacer(Modifier.height(28.dp))

            // ── Star rating ───────────────────────────────────────────────────
            Text(
                "¿Cómo fue tu experiencia?",
                style = MaterialTheme.typography.titleMedium,
                color = CarbonText,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                ratingLabel(selectedRating),
                style = MaterialTheme.typography.bodySmall,
                color = if (selectedRating > 0) AmberSecondary else TextHint,
            )
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..5).forEach { i ->
                    Text(
                        "★",
                        fontSize = 48.sp,
                        lineHeight = 48.sp,
                        color = if (i <= selectedRating) AmberSecondary else DividerGray,
                        modifier = Modifier.clickable { selectedRating = i },
                    )
                }
            }

            Spacer(Modifier.height(32.dp))

            // ── Comment ───────────────────────────────────────────────────────
            OutlinedTextField(
                value = comment,
                onValueChange = { if (it.length <= 300) comment = it },
                label = { Text("Comentario (opcional)") },
                placeholder = { Text("Cuéntanos cómo fue el servicio…", color = TextHint) },
                minLines = 4,
                maxLines = 6,
                supportingText = { Text("${comment.length}/300", color = TextHint) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TealPrimary,
                    focusedLabelColor = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = { submitted = true },
                enabled = selectedRating > 0,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TealPrimary,
                    contentColor = SurfaceWhite,
                    disabledContainerColor = TealDisabled,
                    disabledContentColor = SurfaceWhite,
                ),
            ) {
                Text("Enviar calificación", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun ratingLabel(rating: Int) = when (rating) {
    1    -> "Muy malo 😞"
    2    -> "Malo 😕"
    3    -> "Regular 😐"
    4    -> "Bueno 😊"
    5    -> "¡Excelente! 🌟"
    else -> "Toca una estrella para calificar"
}
