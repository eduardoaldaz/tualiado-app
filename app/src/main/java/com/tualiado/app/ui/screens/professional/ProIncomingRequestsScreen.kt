package com.tualiado.app.ui.screens.professional

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

@Composable
fun ProIncomingRequestsScreen(navController: NavController, modifier: Modifier = Modifier) {
    val urgencyFilters = listOf("Todas", "Emergencia", "Urgente", "Normal", "Baja prioridad")
    var selectedUrgency by remember { mutableStateOf("Todas") }

    val filtered = if (selectedUrgency == "Todas") MOCK_PRO_REQUESTS
    else MOCK_PRO_REQUESTS.filter { it.urgency.label == selectedUrgency }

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
                Text(
                    "Solicitudes entrantes",
                    style      = MaterialTheme.typography.titleLarge,
                    color      = SurfaceWhite,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "${MOCK_PRO_REQUESTS.size} solicitudes en tu zona",
                    style = MaterialTheme.typography.bodySmall,
                    color = SurfaceWhite.copy(alpha = 0.8f),
                )
            }
        }

        // ── Urgency filter chips ──────────────────────────────────────────────
        Row(
            modifier            = Modifier
                .fillMaxWidth()
                .background(SurfaceWhite)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            urgencyFilters.forEach { filter ->
                val selected = filter == selectedUrgency
                Surface(
                    shape    = RoundedCornerShape(20.dp),
                    color    = if (selected) TealPrimary else AppBackground,
                    modifier = Modifier.clickable { selectedUrgency = filter },
                ) {
                    Text(
                        filter,
                        style      = MaterialTheme.typography.labelSmall,
                        color      = if (selected) SurfaceWhite else TextSecondary,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        modifier   = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        HorizontalDivider(color = DividerGray)

        if (filtered.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 48.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Sin solicitudes para este filtro", style = MaterialTheme.typography.titleMedium, color = CarbonText)
                }
            }
        } else {
            LazyColumn(
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(filtered, key = { it.id }) { req ->
                    ProRequestCard(
                        req     = req,
                        onClick = { navController.navigate(Screen.ProRequestDetail.createRoute(req.id)) },
                    )
                }
            }
        }
    }
}

// ── Extended request card for incoming list ───────────────────────────────────

@Composable
private fun ProRequestCard(req: ProServiceRequest, onClick: () -> Unit) {
    Surface(
        modifier        = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape           = RoundedCornerShape(16.dp),
        color           = SurfaceWhite,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(req.categoryEmoji, fontSize = 20.sp, lineHeight = 20.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(req.category, style = MaterialTheme.typography.labelMedium, color = TealPrimary)
                }
                ProUrgencyBadge(req.urgency)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                req.title,
                style      = MaterialTheme.typography.titleSmall,
                color      = CarbonText,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                req.description,
                style    = MaterialTheme.typography.bodySmall,
                color    = TextSecondary,
                maxLines = 2,
                lineHeight = 19.sp,
            )

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = DividerGray)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, tint = TealPrimary, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(req.distance, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(10.dp))
                    Icon(Icons.Outlined.Schedule, null, tint = TextHint, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(req.postedAgo, style = MaterialTheme.typography.labelSmall, color = TextHint, fontSize = 11.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { i ->
                        Text("★", color = if (i < req.clientRating.toInt()) AmberSecondary else DividerGray, fontSize = 10.sp, lineHeight = 10.sp)
                    }
                    Spacer(Modifier.width(3.dp))
                    Text(req.clientName, style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 10.sp)
                }
            }
        }
    }
}
