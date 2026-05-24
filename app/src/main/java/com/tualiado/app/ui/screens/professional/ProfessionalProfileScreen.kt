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
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.screens.search.MOCK_PROFESSIONALS
import com.tualiado.app.ui.theme.*

// ── Mock reviews ──────────────────────────────────────────────────────────────

private data class Review(val author: String, val rating: Float, val text: String, val date: String, val initials: String, val avatarColor: Color)

private val MOCK_REVIEWS = listOf(
    Review("Lorena P.", 5f, "Excelente servicio, llegó puntual y resolvió el problema rápidamente. Muy profesional.", "hace 3 días",   "LP", Color(0xFF7C3AED)),
    Review("Marco R.",  5f, "Muy buen trabajo, dejó todo limpio. Lo recomiendo ampliamente.",                          "hace 1 semana", "MR", Color(0xFF059669)),
    Review("Sandra T.", 4f, "Buen profesional, resolvió el problema aunque tardó un poco más de lo esperado.",         "hace 2 semanas","ST", Color(0xFFDC2626)),
    Review("Juan C.",   5f, "Increíble trabajo, solucionó una fuga que otros no pudieron arreglar. 10/10.",            "hace 1 mes",    "JC", Color(0xFF2563EB)),
    Review("Patricia M.", 4f, "Buen servicio en general, precio justo y trabajo garantizado.",                         "hace 1 mes",    "PM", Color(0xFFD97706)),
)

private val PORTFOLIO_COLORS = listOf(
    Color(0xFF0A7E6A), Color(0xFF0D9B82), Color(0xFF2563EB),
    Color(0xFF059669), Color(0xFF7C3AED), Color(0xFFD97706),
)

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun ProfessionalProfileScreen(
    professionalId: String,
    navController: NavController,
) {
    val pro = MOCK_PROFESSIONALS.find { it.id == professionalId } ?: MOCK_PROFESSIONALS.first()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .verticalScroll(rememberScrollState()),
        ) {
            // ── Hero header ───────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Brush.verticalGradient(listOf(TealDark, TealPrimary))),
            ) {
                IconButton(
                    onClick  = { navController.popBackStack() },
                    modifier = Modifier.padding(top = 48.dp, start = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = SurfaceWhite)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier            = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(pro.avatarColor),
                    ) {
                        Text(pro.initials, style = MaterialTheme.typography.headlineMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(pro.name, style = MaterialTheme.typography.titleLarge, color = SurfaceWhite, fontWeight = FontWeight.SemiBold)

                    Spacer(Modifier.height(2.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(pro.category, style = MaterialTheme.typography.bodyMedium, color = SurfaceWhite.copy(alpha = 0.85f))
                        if (pro.verified) {
                            Spacer(Modifier.width(8.dp))
                            Surface(shape = RoundedCornerShape(6.dp), color = SurfaceWhite.copy(alpha = 0.2f)) {
                                Text("✓ Verificado", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                            }
                        }
                    }
                }
            }

            // ── Stats row ─────────────────────────────────────────────────────
            Surface(color = SurfaceWhite, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier              = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatItem(value = "${pro.rating}", label = "Rating")
                    VerticalDivider(modifier = Modifier.height(36.dp), color = DividerGray)
                    StatItem(value = "${pro.reviews}", label = "Reseñas")
                    VerticalDivider(modifier = Modifier.height(36.dp), color = DividerGray)
                    StatItem(value = pro.distance, label = "Distancia")
                    VerticalDivider(modifier = Modifier.height(36.dp), color = DividerGray)
                    StatItem(value = if (pro.available) "Sí" else "No", label = "Disponible", valueColor = if (pro.available) SuccessGreen else TextSecondary)
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Rating visual ─────────────────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${pro.rating}", style = MaterialTheme.typography.displaySmall, color = CarbonText, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Row {
                                repeat(5) { i ->
                                    Text("★", color = if (i < pro.rating.toInt()) AmberSecondary else DividerGray, fontSize = 22.sp, lineHeight = 22.sp)
                                }
                            }
                            Text("Basado en ${pro.reviews} reseñas", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Rating bars
                    listOf(5 to 0.78f, 4 to 0.14f, 3 to 0.05f, 2 to 0.02f, 1 to 0.01f).forEach { (stars, pct) ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                            Text("$stars ★", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.width(36.dp))
                            LinearProgressIndicator(
                                progress         = { pct },
                                modifier         = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color            = AmberSecondary,
                                trackColor       = DividerGray,
                            )
                            Text("${(pct * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondary, modifier = Modifier.width(32.dp).padding(start = 4.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Badges ────────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BadgeChip(Icons.Outlined.Verified,   "Identidad verificada")
                BadgeChip(Icons.Outlined.Speed,       "Responde rápido")
                BadgeChip(Icons.Outlined.WorkHistory, "${pro.reviews} trabajos")
            }

            Spacer(Modifier.height(12.dp))

            // ── Bio ───────────────────────────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Sobre mí", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Profesional de ${pro.category.lowercase()} con más de 8 años de experiencia en Machala y El Oro. " +
                        "Trabajo con materiales de calidad y ofrezco garantía en todos mis servicios. " +
                        "Atiendo emergencias 24/7 para mis clientes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        lineHeight = 20.sp,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Portafolio ────────────────────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Portafolio", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PORTFOLIO_COLORS.take(3).forEach { color ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier         = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(color),
                            ) {
                                Icon(Icons.Outlined.Build, null, tint = SurfaceWhite.copy(alpha = 0.6f), modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PORTFOLIO_COLORS.drop(3).take(3).forEach { color ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier         = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(color),
                            ) {
                                Icon(Icons.Outlined.Build, null, tint = SurfaceWhite.copy(alpha = 0.6f), modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Reviews ───────────────────────────────────────────────────────
            Surface(color = SurfaceWhite, shape = RoundedCornerShape(16.dp), modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        Text("Reseñas", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                        TextButton(onClick = {}) { Text("Ver todas", style = MaterialTheme.typography.labelSmall, color = TealPrimary) }
                    }

                    Spacer(Modifier.height(8.dp))

                    MOCK_REVIEWS.take(3).forEachIndexed { idx, review ->
                        ReviewItem(review)
                        if (idx < 2) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = DividerGray)
                    }
                }
            }

            // Space for FAB
            Spacer(Modifier.height(88.dp))
        }

        // ── Floating action button ────────────────────────────────────────────
        Button(
            onClick  = { navController.navigate(Screen.CreateRequest.createRoute(professionalId)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .height(52.dp)
                .align(Alignment.BottomCenter),
            shape  = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = SurfaceWhite),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        ) {
            Icon(Icons.Outlined.Build, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Solicitar servicio", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ── Subcomposables ────────────────────────────────────────────────────────────

@Composable
private fun StatItem(value: String, label: String, valueColor: Color = CarbonText) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun BadgeChip(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Surface(shape = RoundedCornerShape(8.dp), color = GreenSoft) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Icon(icon, null, tint = TealPrimary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 10.sp)
        }
    }
}

@Composable
private fun ReviewItem(review: Review) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            contentAlignment = Alignment.Center,
            modifier         = Modifier.size(36.dp).clip(CircleShape).background(review.avatarColor),
        ) {
            Text(review.initials, style = MaterialTheme.typography.labelMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(review.author, style = MaterialTheme.typography.labelMedium, color = CarbonText, fontWeight = FontWeight.SemiBold)
                Text(review.date, style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 10.sp)
            }
            Spacer(Modifier.height(2.dp))
            Row {
                repeat(5) { i -> Text("★", color = if (i < review.rating.toInt()) AmberSecondary else DividerGray, fontSize = 11.sp, lineHeight = 11.sp) }
            }
            Spacer(Modifier.height(4.dp))
            Text(review.text, style = MaterialTheme.typography.bodySmall, color = TextSecondary, lineHeight = 18.sp)
        }
    }
}
