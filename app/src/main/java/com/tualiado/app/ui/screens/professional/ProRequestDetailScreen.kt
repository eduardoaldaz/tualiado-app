package com.tualiado.app.ui.screens.professional

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.theme.*

@Composable
fun ProRequestDetailScreen(requestId: String, navController: NavController) {
    val req = MOCK_PRO_REQUESTS.find { it.id == requestId } ?: MOCK_PRO_REQUESTS.first()

    var showAcceptDialog  by remember { mutableStateOf(false) }
    var showRejectDialog  by remember { mutableStateOf(false) }
    var accepted          by remember { mutableStateOf(false) }
    var rejected          by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .verticalScroll(rememberScrollState()),
        ) {
            // ── Header ────────────────────────────────────────────────────────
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
                        Text("Detalle de solicitud", style = MaterialTheme.typography.titleLarge, color = SurfaceWhite)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(req.categoryEmoji, fontSize = 13.sp)
                            Spacer(Modifier.width(4.dp))
                            Text(req.category, style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.8f))
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    ProUrgencyBadge(req.urgency)
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Client card ───────────────────────────────────────────────────
            Surface(
                color           = SurfaceWhite,
                shape           = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp,
                modifier        = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier.size(52.dp).clip(CircleShape).background(req.clientAvatarColor),
                    ) {
                        Text(req.clientInitials, style = MaterialTheme.typography.titleMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(req.clientName, style = MaterialTheme.typography.bodyLarge, color = CarbonText, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(5) { i -> Text("★", color = if (i < req.clientRating.toInt()) AmberSecondary else DividerGray, fontSize = 12.sp, lineHeight = 12.sp) }
                            Spacer(Modifier.width(4.dp))
                            Text("${req.clientRating} (${req.clientReviews} reseñas)", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                    if (accepted) {
                        Column(horizontalAlignment = Alignment.End) {
                            Icon(Icons.Outlined.Phone, null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                            Text(req.clientPhone, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 10.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Request info ──────────────────────────────────────────────────
            Surface(
                color           = SurfaceWhite,
                shape           = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp,
                modifier        = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Detalles del trabajo", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))

                    Text(req.title, style = MaterialTheme.typography.bodyLarge, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(req.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, lineHeight = 20.sp)

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = DividerGray)
                    Spacer(Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocationOn, null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Dirección", style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 10.sp)
                            Text(req.address, style = MaterialTheme.typography.bodySmall, color = CarbonText)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.NearMe, null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Distancia desde tu ubicación", style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 10.sp)
                            Text(req.distance, style = MaterialTheme.typography.bodySmall, color = CarbonText)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Schedule, null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Publicado", style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 10.sp)
                            Text(req.postedAgo, style = MaterialTheme.typography.bodySmall, color = CarbonText)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Map placeholder ───────────────────────────────────────────────
            Surface(
                color           = SurfaceWhite,
                shape           = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp,
                modifier        = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ubicación del servicio", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE8F5E9)),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.LocationOn, null, tint = TealPrimary, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(6.dp))
                            Text(req.address, style = MaterialTheme.typography.bodySmall, color = TealPrimary, fontWeight = FontWeight.Medium)
                            Text(req.distance, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Photos placeholder ────────────────────────────────────────────
            Surface(
                color           = SurfaceWhite,
                shape           = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp,
                modifier        = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Fotos del problema", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(3) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier         = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(AppBackground),
                            ) {
                                Icon(Icons.Outlined.Image, null, tint = DividerGray, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }

            // Status indicator (if already acted)
            if (accepted || rejected) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color    = if (accepted) GreenSoft else Color(0xFFFEE2E2),
                    shape    = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                ) {
                    Row(
                        modifier          = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            if (accepted) Icons.Outlined.CheckCircle else Icons.Outlined.Cancel,
                            null,
                            tint     = if (accepted) TealPrimary else Color(0xFFDC2626),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (accepted) "Solicitud aceptada. El cliente fue notificado." else "Solicitud rechazada.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (accepted) TealPrimary else Color(0xFFDC2626),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (!accepted && !rejected) 100.dp else 24.dp))
        }

        // ── Action buttons ────────────────────────────────────────────────────
        if (!accepted && !rejected) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(SurfaceWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Reject — outlined
                OutlinedButton(
                    onClick  = { showRejectDialog = true },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                    border   = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFDC2626)),
                ) {
                    Icon(Icons.Outlined.Close, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rechazar", style = MaterialTheme.typography.labelLarge)
                }
                // Accept — primary
                Button(
                    onClick  = { showAcceptDialog = true },
                    modifier = Modifier.weight(2f).height(52.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = SurfaceWhite),
                ) {
                    Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Aceptar solicitud", style = MaterialTheme.typography.labelLarge)
                }
            }
        } else if (accepted) {
            Button(
                onClick  = { navController.popBackStack() },
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .height(52.dp),
                shape  = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = SurfaceWhite),
            ) {
                Icon(Icons.AutoMirrored.Outlined.Chat, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Abrir chat con el cliente", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    // ── Accept dialog ─────────────────────────────────────────────────────────
    if (showAcceptDialog) {
        AlertDialog(
            onDismissRequest = { showAcceptDialog = false },
            title            = { Text("Aceptar solicitud") },
            text             = { Text("¿Confirmas que deseas aceptar la solicitud de ${req.clientName}? Se enviará una notificación al cliente.") },
            confirmButton    = {
                Button(
                    onClick = { showAcceptDialog = false; accepted = true },
                    colors  = ButtonDefaults.buttonColors(containerColor = TealPrimary),
                    shape   = RoundedCornerShape(10.dp),
                ) { Text("Sí, aceptar") }
            },
            dismissButton    = {
                TextButton(onClick = { showAcceptDialog = false }) { Text("Cancelar") }
            },
            containerColor = SurfaceWhite,
            shape          = RoundedCornerShape(16.dp),
        )
    }

    // ── Reject dialog ─────────────────────────────────────────────────────────
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title            = { Text("Rechazar solicitud") },
            text             = { Text("¿Seguro que quieres rechazar esta solicitud? El cliente podrá buscar otro profesional.") },
            confirmButton    = {
                Button(
                    onClick = { showRejectDialog = false; rejected = true },
                    colors  = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    shape   = RoundedCornerShape(10.dp),
                ) { Text("Sí, rechazar") }
            },
            dismissButton    = {
                TextButton(onClick = { showRejectDialog = false }) { Text("Cancelar") }
            },
            containerColor = SurfaceWhite,
            shape          = RoundedCornerShape(16.dp),
        )
    }
}
