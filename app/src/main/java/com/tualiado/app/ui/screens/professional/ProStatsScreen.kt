package com.tualiado.app.ui.screens.professional

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.tualiado.app.ui.theme.*

private data class ProRating(val clientName: String, val clientInitials: String, val avatarColor: Color, val rating: Int, val comment: String, val date: String)

private val RECENT_RATINGS = listOf(
    ProRating("Luis García",   "LG", Color(0xFF2563EB), 5, "Excelente trabajo, muy rápido y profesional. Resolvió el problema en menos de 1 hora.", "hace 2 días"),
    ProRating("Sofía Méndez",  "SM", Color(0xFF7C3AED), 4, "Buen trabajo, puntual y ordenado. Lo recomiendo.", "hace 1 semana"),
    ProRating("Carmen López",  "CL", Color(0xFFDC2626), 5, "Muy profesional, dejó todo limpio. Definitivamente lo volvería a contratar.", "hace 2 semanas"),
)

private val VIEW_DATA     = listOf("Ene" to 87,  "Feb" to 102, "Mar" to 134, "Abr" to 98,  "May" to 156, "Jun" to 245)
private val RECEIVED_DATA = listOf("Ene" to 8,   "Feb" to 10,  "Mar" to 13,  "Abr" to 9,   "May" to 15,  "Jun" to 22)
private val ACCEPTED_DATA = listOf("Ene" to 6,   "Feb" to 8,   "Mar" to 11,  "Abr" to 7,   "May" to 13,  "Jun" to 18)

@Composable
fun ProStatsScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(top = 56.dp, bottom = 16.dp, start = 20.dp, end = 20.dp),
        ) {
            Column {
                Text("Estadísticas", style = MaterialTheme.typography.titleLarge, color = SurfaceWhite, fontWeight = FontWeight.SemiBold)
                Text("Últimos 6 meses", style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.8f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            // ── Summary cards ─────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryCard(Modifier.weight(1f), "245",  "Vistas",       Icons.Outlined.Visibility,  TealPrimary,   GreenSoft)
                SummaryCard(Modifier.weight(1f), "77",   "Solicitudes",  Icons.Outlined.Inbox,       AmberSecondary, Color(0xFFFEF3C7))
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SummaryCard(Modifier.weight(1f), "63",   "Aceptadas",   Icons.Outlined.CheckCircle,  Color(0xFF059669), Color(0xFFD1FAE5))
                SummaryCard(Modifier.weight(1f), "4.9★", "Rating",      Icons.Outlined.Star,         AmberSecondary,    Color(0xFFFEF3C7))
            }

            Spacer(Modifier.height(20.dp))

            // ── Acceptance rate ───────────────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Tasa de aceptación", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("81.8%", style = MaterialTheme.typography.displaySmall, color = TealPrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text("63 de 77 solicitudes aceptadas", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text("Muy por encima del promedio", style = MaterialTheme.typography.labelSmall, color = Color(0xFF059669))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(DividerGray),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(0.818f).fillMaxHeight().clip(RoundedCornerShape(5.dp)).background(TealPrimary),
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Profile views bar chart ───────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Vistas del perfil", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Visitas únicas a tu perfil", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(16.dp))
                    val maxVal = VIEW_DATA.maxOf { it.second }
                    VIEW_DATA.forEach { (month, value) ->
                        HorizontalBar(label = month, value = value, max = maxVal, color = TealPrimary)
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Solicitudes chart ─────────────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Solicitudes recibidas vs. aceptadas", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        LegendDot("Recibidas", AmberSecondary)
                        LegendDot("Aceptadas", TealPrimary)
                    }
                    Spacer(Modifier.height(12.dp))
                    val maxR = RECEIVED_DATA.maxOf { it.second }
                    RECEIVED_DATA.indices.forEach { i ->
                        val (month, received) = RECEIVED_DATA[i]
                        val accepted = ACCEPTED_DATA[i].second
                        DualHorizontalBar(label = month, value1 = received, value2 = accepted, max = maxR, color1 = AmberSecondary, color2 = TealPrimary)
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Recent ratings ────────────────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Últimas calificaciones", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(12.dp))
                    RECENT_RATINGS.forEachIndexed { idx, rating ->
                        RatingRow(rating)
                        if (idx < RECENT_RATINGS.lastIndex) {
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider(color = DividerGray)
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

// ── Shared composables ─────────────────────────────────────────────────────────

@Composable
private fun SummaryCard(modifier: Modifier, value: String, label: String, icon: ImageVector, iconColor: Color, bgColor: Color) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = SurfaceWhite, shadowElevation = 2.dp) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(bgColor),
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(value, style = MaterialTheme.typography.titleLarge, color = CarbonText, fontWeight = FontWeight.Bold, lineHeight = 26.sp)
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun HorizontalBar(label: String, value: Int, max: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.width(30.dp))
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f).height(20.dp)) {
            Box(modifier = Modifier.fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(AppBackground).fillMaxWidth())
            Box(modifier = Modifier.fillMaxHeight().clip(RoundedCornerShape(4.dp)).background(color).fillMaxWidth(value.toFloat() / max))
        }
        Spacer(Modifier.width(8.dp))
        Text("$value", style = MaterialTheme.typography.labelSmall, color = CarbonText, modifier = Modifier.width(30.dp))
    }
}

@Composable
private fun DualHorizontalBar(label: String, value1: Int, value2: Int, max: Int, color1: Color, color2: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.width(30.dp))
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                Box(modifier = Modifier.fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(AppBackground).fillMaxWidth())
                Box(modifier = Modifier.fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(color1).fillMaxWidth(value1.toFloat() / max))
            }
            Box(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                Box(modifier = Modifier.fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(AppBackground).fillMaxWidth())
                Box(modifier = Modifier.fillMaxHeight().clip(RoundedCornerShape(3.dp)).background(color2).fillMaxWidth(value2.toFloat() / max))
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.width(24.dp), horizontalAlignment = Alignment.End) {
            Text("$value1", style = MaterialTheme.typography.labelSmall, color = CarbonText, fontSize = 10.sp)
            Text("$value2", style = MaterialTheme.typography.labelSmall, color = CarbonText, fontSize = 10.sp)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun RatingRow(r: ProRating) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            contentAlignment = Alignment.Center,
            modifier         = Modifier.size(40.dp).clip(CircleShape).background(r.avatarColor),
        ) {
            Text(r.clientInitials, style = MaterialTheme.typography.labelMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(r.clientName, style = MaterialTheme.typography.bodyMedium, color = CarbonText, fontWeight = FontWeight.SemiBold)
                Text(r.date, style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 10.sp)
            }
            Row {
                repeat(5) { i -> Text("★", color = if (i < r.rating) AmberSecondary else DividerGray, fontSize = 12.sp, lineHeight = 12.sp) }
            }
            Spacer(Modifier.height(4.dp))
            Text(r.comment, style = MaterialTheme.typography.bodySmall, color = TextSecondary, lineHeight = 18.sp)
        }
    }
}
