package com.tualiado.app.ui.screens.help

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.theme.*

private data class FaqItem(val question: String, val answer: String)

private val FAQ_ITEMS = listOf(
    FaqItem(
        "¿Cómo funciona Tualiado?",
        "Tualiado conecta clientes con profesionales de oficios verificados. Como cliente, describes tu problema y los profesionales disponibles en tu zona pueden aceptar el trabajo. Tú recibes notificación cuando alguien acepta y pueden coordinar por chat dentro de la app.",
    ),
    FaqItem(
        "¿Cómo sé que el profesional es confiable?",
        "Todos nuestros profesionales pasan por verificación de identidad con cédula ecuatoriana. Además, cada perfil muestra su calificación promedio basada en reseñas de clientes reales. Busca el badge ✓ Verificado en los perfiles.",
    ),
    FaqItem(
        "¿Cuánto cuesta usar Tualiado?",
        "Tualiado es completamente gratuito tanto para clientes como profesionales durante la Fase 1. El precio del servicio lo negocias directamente con el profesional. Próximamente tendremos una suscripción premium con beneficios adicionales.",
    ),
    FaqItem(
        "¿Qué pasa si el profesional no llega?",
        "Puedes comunicarte directamente con el profesional por el chat de la app. Si no responde o cancela, la solicitud queda disponible para otros profesionales. Reporta cualquier problema usando el botón 'Reportar problema' más abajo.",
    ),
    FaqItem(
        "¿Cómo califico un servicio?",
        "Al finalizar un trabajo, recibirás una notificación para calificar al profesional. También puedes calificarlo desde la sección 'Mis solicitudes' → pestaña 'Completadas' → selecciona el trabajo → botón 'Calificar servicio'.",
    ),
    FaqItem(
        "¿Cómo cancelo una solicitud?",
        "Puedes cancelar una solicitud activa desde 'Mis solicitudes' → selecciona la solicitud → menú opciones. Ten en cuenta que cancelaciones frecuentes pueden afectar tu reputación en la plataforma.",
    ),
    FaqItem(
        "¿Mis datos están seguros?",
        "Sí. Usamos Firebase Auth para la autenticación y todos los datos están cifrados. Tu número de teléfono nunca es visible para profesionales hasta que acepten tu solicitud. Revisa nuestra Política de Privacidad para más detalles.",
    ),
)

@Composable
fun HelpScreen(navController: NavController) {
    val context = LocalContext.current
    var expandedItems by remember { mutableStateOf(emptySet<Int>()) }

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
                .padding(top = 48.dp, bottom = 20.dp, start = 8.dp, end = 20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = SurfaceWhite)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Centro de ayuda", style = MaterialTheme.typography.titleLarge, color = SurfaceWhite)
                    Text("Preguntas frecuentes", style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.8f))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            // ── FAQ section ───────────────────────────────────────────────────
            Text(
                "Preguntas frecuentes",
                style      = MaterialTheme.typography.titleMedium,
                color      = CarbonText,
                fontWeight = FontWeight.SemiBold,
                modifier   = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(12.dp))

            Surface(
                color           = SurfaceWhite,
                shape           = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp,
            ) {
                Column {
                    FAQ_ITEMS.forEachIndexed { idx, item ->
                        val isExpanded = idx in expandedItems
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    expandedItems = if (isExpanded) expandedItems - idx
                                    else expandedItems + idx
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment     = Alignment.CenterVertically,
                            ) {
                                Text(
                                    item.question,
                                    style      = MaterialTheme.typography.bodyMedium,
                                    color      = CarbonText,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier   = Modifier.weight(1f).padding(end = 8.dp),
                                )
                                Icon(
                                    if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                    null,
                                    tint     = TealPrimary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            if (isExpanded) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    item.answer,
                                    style      = MaterialTheme.typography.bodySmall,
                                    color      = TextSecondary,
                                    lineHeight = 20.sp,
                                )
                            }
                        }
                        if (idx < FAQ_ITEMS.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = DividerGray)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Contact section ───────────────────────────────────────────────
            Text(
                "¿Necesitas más ayuda?",
                style      = MaterialTheme.typography.titleMedium,
                color      = CarbonText,
                fontWeight = FontWeight.SemiBold,
                modifier   = Modifier.padding(horizontal = 4.dp),
            )
            Spacer(Modifier.height(12.dp))

            // WhatsApp button
            Button(
                onClick = {
                    val waUrl = "https://wa.me/593999000111?text=Hola%2C%20necesito%20ayuda%20con%20Tualiado"
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(waUrl)))
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366), contentColor = SurfaceWhite),
            ) {
                Icon(Icons.Outlined.Chat, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text("Contactar por WhatsApp", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(12.dp))

            // Report problem button
            OutlinedButton(
                onClick = {
                    val emailUri = Uri.parse("mailto:soporte@tualiado.app?subject=Reporte%20de%20problema%20-%20App%20Android")
                    context.startActivity(Intent(Intent.ACTION_SENDTO, emailUri))
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = TealPrimary),
                border   = androidx.compose.foundation.BorderStroke(1.5.dp, TealPrimary),
            ) {
                Icon(Icons.Outlined.BugReport, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Text("Reportar un problema", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(24.dp))

            // Info footer
            Text(
                "Tualiado v1.0.0 · soporte@tualiado.app\nMachala, El Oro, Ecuador",
                style    = MaterialTheme.typography.bodySmall,
                color    = TextHint,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}
