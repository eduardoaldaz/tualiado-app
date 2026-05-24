package com.tualiado.app.ui.screens.professional

import androidx.compose.ui.graphics.Color
import com.tualiado.app.ui.theme.*

enum class RequestUrgency(val label: String, val color: Color, val bgColor: Color) {
    EMERGENCY("Emergencia",     Color(0xFFDC2626), Color(0xFFFEE2E2)),
    URGENT(   "Urgente",        Color(0xFFD97706), Color(0xFFFEF3C7)),
    NORMAL(   "Normal",         TealPrimary,       GreenSoft),
    LOW(      "Baja prioridad", Color(0xFF9CA3AF), Color(0xFFF3F4F6)),
}

data class ProServiceRequest(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val categoryEmoji: String,
    val urgency: RequestUrgency,
    val address: String,
    val distance: String,
    val postedAgo: String,
    val clientName: String,
    val clientInitials: String,
    val clientAvatarColor: Color,
    val clientRating: Float,
    val clientReviews: Int,
    val clientPhone: String,
)

val MOCK_PRO_REQUESTS = listOf(
    ProServiceRequest(
        id = "pr1", title = "Tubería rota en el baño principal",
        description = "Hay fuga de agua constante desde la madrugada. El agua está inundando el piso del baño principal. Necesito solución urgente, ya que el agua ya está llegando a la sala.",
        category = "Plomería", categoryEmoji = "🔧",
        urgency = RequestUrgency.EMERGENCY,
        address = "Av. 25 de Junio y Colón, Machala", distance = "1.2 km", postedAgo = "hace 5 min",
        clientName = "Luis García", clientInitials = "LG", clientAvatarColor = Color(0xFF2563EB),
        clientRating = 4.8f, clientReviews = 12, clientPhone = "+593 991 234 567",
    ),
    ProServiceRequest(
        id = "pr2", title = "Revisión de presión de agua baja",
        description = "En toda la casa baja la presión del agua desde hace unos días, especialmente en la mañana. Necesito que revisen el sistema completo.",
        category = "Plomería", categoryEmoji = "🔧",
        urgency = RequestUrgency.URGENT,
        address = "Calle Sucre 340, Machala", distance = "2.1 km", postedAgo = "hace 22 min",
        clientName = "Sofía Méndez", clientInitials = "SM", clientAvatarColor = Color(0xFF7C3AED),
        clientRating = 4.5f, clientReviews = 8, clientPhone = "+593 989 876 543",
    ),
    ProServiceRequest(
        id = "pr3", title = "Instalación de lavamanos nuevo",
        description = "Compré un lavamanos nuevo y necesito que lo instalen. Tengo los materiales completos: lavamanos, llaves, sifón y sellante.",
        category = "Plomería", categoryEmoji = "🔧",
        urgency = RequestUrgency.NORMAL,
        address = "Cdla. 9 de Octubre Mz. 5", distance = "3.4 km", postedAgo = "hace 1 hora",
        clientName = "Ricardo Mora", clientInitials = "RM", clientAvatarColor = Color(0xFF059669),
        clientRating = 5.0f, clientReviews = 3, clientPhone = "+593 993 112 233",
    ),
    ProServiceRequest(
        id = "pr4", title = "Mantenimiento preventivo de calefón",
        description = "El calefón no calienta bien el agua. Tiene unos 3 años y nunca ha recibido mantenimiento. Quiero hacer revisión general.",
        category = "Plomería", categoryEmoji = "🔧",
        urgency = RequestUrgency.LOW,
        address = "Urb. Las Brisas, Machala", distance = "4.8 km", postedAgo = "hace 2 horas",
        clientName = "Carmen López", clientInitials = "CL", clientAvatarColor = Color(0xFFDC2626),
        clientRating = 4.2f, clientReviews = 21, clientPhone = "+593 995 667 788",
    ),
)
