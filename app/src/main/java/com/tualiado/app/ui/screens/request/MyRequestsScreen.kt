package com.tualiado.app.ui.screens.request

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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

// ── Status ────────────────────────────────────────────────────────────────────

enum class RequestStatus(val label: String, val color: Color, val bgColor: Color) {
    PENDING(    "Pendiente",    Color(0xFFD97706), Color(0xFFFEF3C7)),
    ACCEPTED(   "Aceptado",    TealPrimary,       GreenSoft),
    IN_PROGRESS("En progreso", Color(0xFF2563EB), Color(0xFFEFF6FF)),
    COMPLETED(  "Completado",  Color(0xFF059669), Color(0xFFD1FAE5)),
    CANCELLED(  "Cancelado",   Color(0xFF9CA3AF), Color(0xFFF3F4F6)),
}

// ── Mock data ──────────────────────────────────────────────────────────────────

data class ServiceRequest(
    val id: String,
    val title: String,
    val category: String,
    val professionalName: String,
    val professionalInitials: String,
    val professionalAvatarColor: Color,
    val status: RequestStatus,
    val date: String,
    val address: String,
    val description: String = "",
)

val MOCK_REQUESTS = listOf(
    ServiceRequest("r1", "Tubería rota en el baño",        "Plomería",     "Carlos Mendoza",  "CM", Color(0xFF2563EB), RequestStatus.IN_PROGRESS, "hoy, 09:30",      "Av. 25 de Junio y Colón", "Hay fuga de agua en el baño principal desde anoche."),
    ServiceRequest("r2", "Instalación de tomacorrientes",  "Electricidad", "Ana Rodríguez",   "AR", Color(0xFF7C3AED), RequestStatus.ACCEPTED,    "hoy, 08:00",      "Calle Bolívar 220",       "Necesito instalar 4 tomacorrientes dobles en la sala."),
    ServiceRequest("r3", "Reparación de pared",            "Albañilería",  "José Quiñónez",   "JQ", Color(0xFF059669), RequestStatus.PENDING,     "ayer, 16:45",     "Cdla. 9 de Octubre",     "Pared agrietada en la parte trasera de la casa."),
    ServiceRequest("r4", "Pintura de sala y comedor",      "Pintura",      "María Palacios",  "MP", Color(0xFFDC2626), RequestStatus.COMPLETED,   "hace 3 días",     "Urb. Las Brisas",        "Pintura de 2 ambientes, color a definir con el profesional."),
    ServiceRequest("r5", "Limpieza profunda de hogar",     "Limpieza",     "Rosa Mora",       "RM", Color(0xFF0891B2), RequestStatus.COMPLETED,   "hace 1 semana",   "Av. Quito 456",           "Limpieza completa de 3 habitaciones, cocina y baños."),
    ServiceRequest("r6", "Cerradura de puerta principal",  "Cerrajería",   "Pedro Vintimilla","PV", Color(0xFF7C3AED), RequestStatus.CANCELLED,   "hace 2 semanas",  "Calle Sucre 89",          "Cambio de cerradura de seguridad en puerta principal."),
)

private val ACTIVE_STATUSES = setOf(RequestStatus.PENDING, RequestStatus.ACCEPTED, RequestStatus.IN_PROGRESS)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun MyRequestsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    val tabs     = listOf("Activas", "Completadas", "Canceladas")
    var tabIndex by remember { mutableIntStateOf(0) }

    val filtered = when (tabIndex) {
        0    -> MOCK_REQUESTS.filter { it.status in ACTIVE_STATUSES }
        1    -> MOCK_REQUESTS.filter { it.status == RequestStatus.COMPLETED }
        else -> MOCK_REQUESTS.filter { it.status == RequestStatus.CANCELLED }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(top = 56.dp, bottom = 16.dp, start = 20.dp, end = 20.dp),
        ) {
            Text(
                "Mis solicitudes",
                style      = MaterialTheme.typography.titleLarge,
                color      = SurfaceWhite,
                fontWeight = FontWeight.SemiBold,
            )
        }

        TabRow(
            selectedTabIndex = tabIndex,
            containerColor   = SurfaceWhite,
            contentColor     = TealPrimary,
            indicator        = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[tabIndex]),
                    height   = 3.dp,
                    color    = TealPrimary,
                )
            },
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = tabIndex == idx,
                    onClick  = { tabIndex = idx },
                    text     = {
                        Text(
                            title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (tabIndex == idx) TealPrimary else TextSecondary,
                        )
                    },
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyState(tabIndex)
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.id }) { req ->
                    RequestCard(
                        req     = req,
                        onClick = { navController.navigate(Screen.RequestDetail.createRoute(req.id)) },
                    )
                }
            }
        }
    }
}

// ── Request card ──────────────────────────────────────────────────────────────

@Composable
private fun RequestCard(req: ServiceRequest, onClick: () -> Unit) {
    Surface(
        color    = SurfaceWhite,
        shape    = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier.size(44.dp).clip(CircleShape).background(req.professionalAvatarColor),
                ) {
                    Text(req.professionalInitials, style = MaterialTheme.typography.labelLarge, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(req.professionalName, style = MaterialTheme.typography.bodyMedium, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Text(req.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }

                StatusBadge(req.status)
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = DividerGray)
            Spacer(Modifier.height(12.dp))

            Text(req.title, style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, null, tint = TextHint, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(req.address, style = MaterialTheme.typography.bodySmall, color = TextSecondary, fontSize = 11.sp)
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, null, tint = TextHint, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(req.date, style = MaterialTheme.typography.bodySmall, color = TextHint, fontSize = 11.sp)
                }
                Icon(Icons.Outlined.ChevronRight, null, tint = TextHint, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun StatusBadge(status: RequestStatus) {
    Surface(shape = RoundedCornerShape(6.dp), color = status.bgColor) {
        Text(
            status.label,
            style    = MaterialTheme.typography.labelSmall,
            color    = status.color,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun EmptyState(tabIndex: Int) {
    val (emoji, message) = when (tabIndex) {
        0    -> "📋" to "No tienes solicitudes activas"
        1    -> "✅" to "No tienes solicitudes completadas"
        else -> "❌" to "No tienes solicitudes canceladas"
    }
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.titleMedium, color = CarbonText)
            Spacer(Modifier.height(4.dp))
            Text("Aquí verás el estado de tus servicios.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
