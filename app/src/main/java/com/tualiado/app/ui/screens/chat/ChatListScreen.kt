package com.tualiado.app.ui.screens.chat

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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

// ── Data models ────────────────────────────────────────────────────────────────

data class ChatMessage(
    val id: String,
    val text: String,
    val isSent: Boolean,
    val time: String,
)

data class Conversation(
    val id: String,
    val professionalName: String,
    val professionalInitials: String,
    val avatarColor: Color,
    val requestTitle: String,
    val lastMessage: String,
    val lastTime: String,
    val unreadCount: Int,
    val isOnline: Boolean,
    val messages: List<ChatMessage>,
)

val MOCK_CONVERSATIONS = listOf(
    Conversation(
        id                   = "r1",
        professionalName     = "Carlos Mendoza",
        professionalInitials = "CM",
        avatarColor          = Color(0xFF2563EB),
        requestTitle         = "Tubería rota en el baño",
        lastMessage          = "Estoy en camino, llego en 15 min",
        lastTime             = "09:45",
        unreadCount          = 2,
        isOnline             = true,
        messages             = listOf(
            ChatMessage("m1", "Hola, recibí tu solicitud sobre la tubería rota.", false, "09:10"),
            ChatMessage("m2", "Hola Carlos! Sí, está bastante mal la fuga.", true, "09:11"),
            ChatMessage("m3", "¿Puedo pasar esta mañana a las 10?", false, "09:12"),
            ChatMessage("m4", "Perfecto, te espero aquí.", true, "09:13"),
            ChatMessage("m5", "¿Tienes acceso al corte de agua principal?", false, "09:30"),
            ChatMessage("m6", "Sí, está en la entrada del departamento.", true, "09:31"),
            ChatMessage("m7", "Perfecto. Lleva materiales para cambiar la tubería?", true, "09:32"),
            ChatMessage("m8", "Sí, llevo todo lo necesario. No te preocupes.", false, "09:40"),
            ChatMessage("m9", "Estoy en camino, llego en 15 min", false, "09:45"),
        ),
    ),
    Conversation(
        id                   = "r2",
        professionalName     = "Ana Rodríguez",
        professionalInitials = "AR",
        avatarColor          = Color(0xFF7C3AED),
        requestTitle         = "Instalación de tomacorrientes",
        lastMessage          = "El presupuesto es de $45 por los 4 puntos",
        lastTime             = "ayer",
        unreadCount          = 0,
        isOnline             = false,
        messages             = listOf(
            ChatMessage("m1", "Buenos días! Vi tu solicitud de tomacorrientes.", false, "08:05"),
            ChatMessage("m2", "Buenos días Ana! Sí, necesito 4 dobles en la sala.", true, "08:10"),
            ChatMessage("m3", "Puedo ir mañana en la mañana, ¿le parece bien?", false, "08:12"),
            ChatMessage("m4", "Sí, perfecto. ¿Cuánto cobraría?", true, "08:15"),
            ChatMessage("m5", "El presupuesto es de \$45 por los 4 puntos", false, "08:20"),
        ),
    ),
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun ChatListScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
) {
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
                "Mensajes",
                style      = MaterialTheme.typography.titleLarge,
                color      = SurfaceWhite,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (MOCK_CONVERSATIONS.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("💬", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Sin mensajes aún", style = MaterialTheme.typography.titleMedium, color = CarbonText)
                    Text("Aquí verás tus conversaciones.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                items(MOCK_CONVERSATIONS, key = { it.id }) { conv ->
                    ConversationItem(
                        conv    = conv,
                        onClick = { navController.navigate(Screen.ChatDetail.createRoute(conv.id)) },
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 78.dp), color = DividerGray)
                }
            }
        }
    }
}

// ── Conversation item ──────────────────────────────────────────────────────────

@Composable
private fun ConversationItem(conv: Conversation, onClick: () -> Unit) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(SurfaceWhite)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier.size(50.dp).clip(CircleShape).background(conv.avatarColor),
            ) {
                Text(conv.professionalInitials, style = MaterialTheme.typography.titleSmall, color = SurfaceWhite, fontWeight = FontWeight.Bold)
            }
            if (conv.isOnline) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen)
                        .align(Alignment.BottomEnd),
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    conv.professionalName,
                    style      = MaterialTheme.typography.bodyMedium,
                    color      = CarbonText,
                    fontWeight = if (conv.unreadCount > 0) FontWeight.Bold else FontWeight.Normal,
                )
                Text(conv.lastTime, style = MaterialTheme.typography.bodySmall, color = if (conv.unreadCount > 0) TealPrimary else TextHint, fontSize = 11.sp)
            }
            Spacer(Modifier.height(2.dp))
            Text(
                conv.requestTitle,
                style    = MaterialTheme.typography.labelSmall,
                color    = TealPrimary,
                fontSize = 10.sp,
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    conv.lastMessage,
                    style    = MaterialTheme.typography.bodySmall,
                    color    = if (conv.unreadCount > 0) CarbonText else TextSecondary,
                    fontWeight = if (conv.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (conv.unreadCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier.size(20.dp).clip(CircleShape).background(TealPrimary),
                    ) {
                        Text("${conv.unreadCount}", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}
