package com.tualiado.app.ui.screens.request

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
import androidx.compose.material.icons.outlined.Star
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
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

// ── Timeline steps ─────────────────────────────────────────────────────────────

private data class TimelineStep(
    val label: String,
    val subtitle: String,
    val done: Boolean,
    val active: Boolean = false,
)

private fun buildTimeline(status: RequestStatus): List<TimelineStep> {
    val order = listOf(
        RequestStatus.PENDING,
        RequestStatus.ACCEPTED,
        RequestStatus.IN_PROGRESS,
        RequestStatus.COMPLETED,
    )
    val statusIndex = order.indexOf(status).coerceAtLeast(0)
    val isCancelled = status == RequestStatus.CANCELLED

    return listOf(
        TimelineStep("Solicitud enviada",    "Esperando respuesta del profesional", done = true),
        TimelineStep("Solicitud aceptada",   "El profesional confirmó la visita",   done = if (isCancelled) false else statusIndex >= 1, active = !isCancelled && statusIndex == 1),
        TimelineStep("Trabajo en progreso",  "El profesional está trabajando",       done = if (isCancelled) false else statusIndex >= 2, active = !isCancelled && statusIndex == 2),
        TimelineStep("Trabajo completado",   "Servicio finalizado exitosamente",    done = if (isCancelled) false else statusIndex >= 3, active = !isCancelled && statusIndex == 3),
    )
}

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun RequestDetailScreen(
    requestId: String,
    navController: NavController,
) {
    val req = MOCK_REQUESTS.find { it.id == requestId } ?: MOCK_REQUESTS.first()
    val timeline = buildTimeline(req.status)
    val isActive = req.status in setOf(RequestStatus.ACCEPTED, RequestStatus.IN_PROGRESS)
    val isCompleted = req.status == RequestStatus.COMPLETED
    val hasBottomButton = isActive || isCompleted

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
                        Text(req.category, style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.8f))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Professional card ─────────────────────────────────────────────
            Surface(
                color    = SurfaceWhite,
                shape    = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shadowElevation = 1.dp,
            ) {
                Row(
                    modifier          = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier.size(52.dp).clip(CircleShape).background(req.professionalAvatarColor),
                    ) {
                        Text(req.professionalInitials, style = MaterialTheme.typography.titleMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(req.professionalName, style = MaterialTheme.typography.bodyLarge, color = CarbonText, fontWeight = FontWeight.SemiBold)
                        Text(req.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    StatusBadgeLarge(req.status)
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Request info ──────────────────────────────────────────────────
            Surface(
                color    = SurfaceWhite,
                shape    = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shadowElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Detalle del servicio", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))

                    InfoRow(Icons.Outlined.Build,       "Servicio",   req.title)
                    Spacer(Modifier.height(8.dp))
                    InfoRow(Icons.Outlined.LocationOn,  "Dirección",  req.address)
                    Spacer(Modifier.height(8.dp))
                    InfoRow(Icons.Outlined.Schedule,    "Fecha",      req.date)

                    if (req.description.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        HorizontalDivider(color = DividerGray)
                        Spacer(Modifier.height(12.dp))
                        Text("Descripción", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        Spacer(Modifier.height(4.dp))
                        Text(req.description, style = MaterialTheme.typography.bodySmall, color = CarbonText, lineHeight = 20.sp)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Timeline ──────────────────────────────────────────────────────
            Surface(
                color    = SurfaceWhite,
                shape    = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                shadowElevation = 1.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Estado del servicio", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(16.dp))

                    if (req.status == RequestStatus.CANCELLED) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier         = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFF3F4F6)),
                            ) {
                                Icon(Icons.Outlined.Close, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Solicitud cancelada", style = MaterialTheme.typography.bodyMedium, color = CarbonText, fontWeight = FontWeight.SemiBold)
                                Text("Esta solicitud fue cancelada", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    } else {
                        timeline.forEachIndexed { idx, step ->
                            TimelineItem(step = step, isLast = idx == timeline.lastIndex)
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (hasBottomButton) 88.dp else 24.dp))
        }

        // ── Bottom action button ──────────────────────────────────────────────
        if (hasBottomButton) {
            Button(
                onClick = {
                    if (isActive) navController.navigate(Screen.ChatDetail.createRoute(req.id))
                    else navController.navigate(Screen.RateService.createRoute(req.id))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
                    .height(52.dp)
                    .align(Alignment.BottomCenter),
                shape  = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = SurfaceWhite),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            ) {
                if (isActive) {
                    Icon(Icons.AutoMirrored.Outlined.Chat, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Abrir chat", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(Icons.Outlined.Star, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Calificar servicio", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

// ── Sub-composables ───────────────────────────────────────────────────────────

@Composable
private fun StatusBadgeLarge(status: RequestStatus) {
    Surface(shape = RoundedCornerShape(8.dp), color = status.bgColor) {
        Text(
            status.label,
            style      = MaterialTheme.typography.labelMedium,
            color      = status.color,
            fontWeight = FontWeight.SemiBold,
            modifier   = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, null, tint = TealPrimary, modifier = Modifier.size(16.dp).padding(top = 1.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 10.sp)
            Text(value, style = MaterialTheme.typography.bodySmall, color = CarbonText)
        }
    }
}

@Composable
private fun TimelineItem(step: TimelineStep, isLast: Boolean) {
    val dotColor  = when {
        step.active -> TealPrimary
        step.done   -> Color(0xFF059669)
        else        -> DividerGray
    }
    val textColor = if (step.done || step.active) CarbonText else TextHint

    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier.size(24.dp).clip(CircleShape).background(if (step.done || step.active) dotColor.copy(alpha = 0.15f) else DividerGray.copy(alpha = 0.3f)),
            ) {
                if (step.done && !step.active) {
                    Icon(Icons.Outlined.Check, null, tint = dotColor, modifier = Modifier.size(14.dp))
                } else {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(dotColor))
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(32.dp)
                        .background(if (step.done) Color(0xFF059669).copy(alpha = 0.4f) else DividerGray),
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 8.dp)) {
            Text(step.label, style = MaterialTheme.typography.bodyMedium, color = textColor, fontWeight = if (step.active) FontWeight.SemiBold else FontWeight.Normal)
            Text(step.subtitle, style = MaterialTheme.typography.bodySmall, color = TextHint, fontSize = 11.sp, lineHeight = 16.sp)
            if (!isLast) Spacer(Modifier.height(8.dp))
        }
    }
}
