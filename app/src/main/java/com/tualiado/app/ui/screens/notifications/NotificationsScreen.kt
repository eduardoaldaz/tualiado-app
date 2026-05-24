package com.tualiado.app.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

// ── Notification model ─────────────────────────────────────────────────────────

enum class NotifType(val icon: ImageVector, val iconColor: Color, val iconBg: Color) {
    MESSAGE(  Icons.AutoMirrored.Outlined.Chat,  Color(0xFF2563EB), Color(0xFFEFF6FF)),
    ACCEPTED( Icons.Outlined.CheckCircle,         TealPrimary,       GreenSoft),
    UPDATE(   Icons.Outlined.Sync,                Color(0xFFD97706), Color(0xFFFEF3C7)),
    COMPLETED(Icons.Outlined.Star,                Color(0xFF059669), Color(0xFFD1FAE5)),
    CANCELLED(Icons.Outlined.Cancel,              Color(0xFF9CA3AF), Color(0xFFF3F4F6)),
}

data class AppNotification(
    val id: String,
    val type: NotifType,
    val title: String,
    val body: String,
    val time: String,
    val isRead: Boolean,
    val targetId: String = "",
)

private val MOCK_NOTIFICATIONS = listOf(
    AppNotification("n1", NotifType.MESSAGE,   "Carlos Mendoza",             "Estoy en camino, llego en 15 min",                              "09:45",          false, "r1"),
    AppNotification("n2", NotifType.UPDATE,    "Solicitud actualizada",      "Carlos Mendoza actualizó el estado a En progreso",              "09:30",          false, "r1"),
    AppNotification("n3", NotifType.ACCEPTED,  "¡Solicitud aceptada!",       "Ana Rodríguez aceptó tu solicitud de Electricidad",             "hoy, 08:05",     true,  "r2"),
    AppNotification("n4", NotifType.MESSAGE,   "Ana Rodríguez",              "El presupuesto es de \$45 por los 4 puntos",                     "ayer, 20:15",    true,  "r2"),
    AppNotification("n5", NotifType.COMPLETED, "¡Servicio completado!",      "María Palacios completó la Pintura de sala. ¡Deja una reseña!", "hace 3 días",    true,  "r4"),
    AppNotification("n6", NotifType.CANCELLED, "Solicitud cancelada",        "Tu solicitud de Cerrajería fue cancelada.",                     "hace 2 semanas", true,  "r6"),
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun NotificationsScreen(navController: NavController) {
    var notifications by remember { mutableStateOf(MOCK_NOTIFICATIONS) }
    val unreadCount = notifications.count { !it.isRead }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(top = 48.dp, bottom = 12.dp, start = 8.dp, end = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = SurfaceWhite)
                }
                Text(
                    "Notificaciones",
                    style      = MaterialTheme.typography.titleLarge,
                    color      = SurfaceWhite,
                    fontWeight = FontWeight.SemiBold,
                    modifier   = Modifier.weight(1f),
                )
                if (unreadCount > 0) {
                    TextButton(
                        onClick = { notifications = notifications.map { it.copy(isRead = true) } },
                    ) {
                        Text("Marcar todas", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite.copy(alpha = 0.8f))
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔔", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Sin notificaciones", style = MaterialTheme.typography.titleMedium, color = CarbonText)
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                items(notifications, key = { it.id }) { notif ->
                    NotificationItem(
                        notif   = notif,
                        onRead  = { notifications = notifications.map { if (it.id == notif.id) it.copy(isRead = true) else it } },
                        onClick = {
                            notifications = notifications.map { if (it.id == notif.id) it.copy(isRead = true) else it }
                            if (notif.targetId.isNotBlank()) {
                                when (notif.type) {
                                    NotifType.MESSAGE   -> navController.navigate(Screen.ChatDetail.createRoute(notif.targetId))
                                    NotifType.COMPLETED -> navController.navigate(Screen.RateService.createRoute(notif.targetId))
                                    else                -> navController.navigate(Screen.RequestDetail.createRoute(notif.targetId))
                                }
                            }
                        },
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 72.dp), color = DividerGray)
                }
            }
        }
    }
}

// ── Notification item ──────────────────────────────────────────────────────────

@Composable
private fun NotificationItem(notif: AppNotification, onRead: () -> Unit, onClick: () -> Unit = onRead) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .background(if (notif.isRead) SurfaceWhite else GreenSoft.copy(alpha = 0.5f))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier         = Modifier.size(44.dp).clip(CircleShape).background(notif.type.iconBg),
        ) {
            Icon(notif.type.icon, null, tint = notif.type.iconColor, modifier = Modifier.size(22.dp))
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    notif.title,
                    style      = MaterialTheme.typography.bodyMedium,
                    color      = CarbonText,
                    fontWeight = if (!notif.isRead) FontWeight.Bold else FontWeight.SemiBold,
                    modifier   = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(notif.time, style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 10.sp)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                notif.body,
                style    = MaterialTheme.typography.bodySmall,
                color    = if (notif.isRead) TextSecondary else CarbonText,
                lineHeight = 18.sp,
            )
        }

        if (!notif.isRead) {
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(TealPrimary).align(Alignment.CenterVertically))
        }
    }
}
