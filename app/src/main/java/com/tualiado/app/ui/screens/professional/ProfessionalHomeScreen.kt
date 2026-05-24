package com.tualiado.app.ui.screens.professional

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.screens.home.HomeViewModel
import com.tualiado.app.ui.screens.settings.SettingsScreen
import com.tualiado.app.ui.theme.*

@Composable
fun ProfessionalHomeScreen(navController: NavController) {
    val viewModel: HomeViewModel = hiltViewModel()
    val userName by viewModel.userName.collectAsStateWithLifecycle()

    var selectedTab  by remember { mutableIntStateOf(0) }
    var isAvailable  by remember { mutableStateOf(true) }

    val navItems = listOf(
        Triple(Icons.Outlined.Home,                     "Inicio",      0),
        Triple(Icons.AutoMirrored.Outlined.Assignment,  "Solicitudes", 1),
        Triple(Icons.Outlined.Person,                   "Perfil",      2),
        Triple(Icons.Outlined.BarChart,                 "Stats",       3),
        Triple(Icons.Outlined.Settings,                 "Config",      4),
    )

    Scaffold(
        containerColor = AppBackground,
        bottomBar = {
            NavigationBar(containerColor = SurfaceWhite, tonalElevation = 0.dp) {
                navItems.forEach { (icon, label, index) ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick  = { selectedTab = index },
                        icon     = { Icon(icon, label, modifier = Modifier.size(24.dp)) },
                        label    = { Text(label, fontSize = 11.sp, style = MaterialTheme.typography.labelSmall) },
                        colors   = NavigationBarItemDefaults.colors(
                            selectedIconColor   = TealPrimary,
                            selectedTextColor   = TealPrimary,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary,
                            indicatorColor      = GreenSoft,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        when (selectedTab) {
            0 -> ProDashboardTab(
                navController = navController,
                userName      = userName,
                isAvailable   = isAvailable,
                onToggle      = { isAvailable = it },
                modifier      = Modifier.padding(padding),
            )
            1 -> ProIncomingRequestsScreen(navController = navController, modifier = Modifier.padding(padding))
            2 -> ProProfileEditScreen(navController = navController, modifier = Modifier.padding(padding))
            3 -> ProStatsScreen(modifier = Modifier.padding(padding))
            4 -> SettingsScreen(navController = navController, modifier = Modifier.padding(padding), isProfessionalMode = true)
        }
    }
}

// ── Dashboard tab (Pantalla 16) ───────────────────────────────────────────────

@Composable
private fun ProDashboardTab(
    navController: NavController,
    userName: String,
    isAvailable: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Header teal ───────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(horizontal = 20.dp, vertical = 24.dp),
        ) {
            Column {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            "Hola, $userName 👷",
                            style      = MaterialTheme.typography.headlineMedium,
                            color      = SurfaceWhite,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Panel profesional",
                            style = MaterialTheme.typography.bodySmall,
                            color = SurfaceWhite.copy(alpha = 0.8f),
                        )
                    }
                    IconButton(onClick = { navController.navigate(Screen.Notifications.route) }) {
                        Icon(Icons.Outlined.Notifications, null, tint = SurfaceWhite, modifier = Modifier.size(26.dp))
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Availability toggle
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceWhite.copy(alpha = 0.18f),
                ) {
                    Row(
                        modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isAvailable) Color(0xFF22C55E) else Color(0xFF9CA3AF)),
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    if (isAvailable) "Disponible" else "No disponible",
                                    style      = MaterialTheme.typography.bodyMedium,
                                    color      = SurfaceWhite,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    if (isAvailable) "Recibes nuevas solicitudes" else "No recibes solicitudes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SurfaceWhite.copy(alpha = 0.75f),
                                )
                            }
                        }
                        Switch(
                            checked        = isAvailable,
                            onCheckedChange = onToggle,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor   = SurfaceWhite,
                                checkedTrackColor   = Color(0xFF22C55E),
                                uncheckedThumbColor = SurfaceWhite,
                                uncheckedTrackColor = TextSecondary.copy(alpha = 0.5f),
                            ),
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Dashboard stats ───────────────────────────────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ProStatCard(
                modifier    = Modifier.weight(1f),
                value       = "${MOCK_PRO_REQUESTS.size}",
                label       = "Nuevas",
                icon        = Icons.Outlined.Inbox,
                iconColor   = AmberSecondary,
                bgColor     = Color(0xFFFEF3C7),
            )
            ProStatCard(
                modifier    = Modifier.weight(1f),
                value       = "1",
                label       = "En curso",
                icon        = Icons.Outlined.Build,
                iconColor   = TealPrimary,
                bgColor     = GreenSoft,
            )
            ProStatCard(
                modifier    = Modifier.weight(1f),
                value       = "4.9",
                label       = "Rating",
                icon        = Icons.Outlined.Star,
                iconColor   = AmberSecondary,
                bgColor     = Color(0xFFFEF3C7),
            )
        }

        Spacer(Modifier.height(24.dp))

        // ── Nuevas solicitudes ────────────────────────────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Text("Nuevas solicitudes", style = MaterialTheme.typography.titleMedium, color = CarbonText, fontWeight = FontWeight.SemiBold)
            Text(
                "Ver todas",
                style    = MaterialTheme.typography.bodySmall,
                color    = TealPrimary,
                modifier = Modifier.clickable { /* switch to tab 1 */ },
            )
        }

        Spacer(Modifier.height(12.dp))

        MOCK_PRO_REQUESTS.take(3).forEach { req ->
            ProRequestPreviewCard(
                req     = req,
                onClick = { navController.navigate(Screen.ProRequestDetail.createRoute(req.id)) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(8.dp))
    }
}

// ── Stat card ─────────────────────────────────────────────────────────────────

@Composable
private fun ProStatCard(
    modifier: Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    iconColor: Color,
    bgColor: Color,
) {
    Surface(
        modifier        = modifier,
        shape           = RoundedCornerShape(14.dp),
        color           = SurfaceWhite,
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier            = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(bgColor),
            ) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = CarbonText, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

// ── Request preview card ──────────────────────────────────────────────────────

@Composable
fun ProRequestPreviewCard(req: ProServiceRequest, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier        = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape           = RoundedCornerShape(14.dp),
        color           = SurfaceWhite,
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(req.categoryEmoji, fontSize = 18.sp, lineHeight = 18.sp)
                    Spacer(Modifier.width(6.dp))
                    Text(req.category, style = MaterialTheme.typography.labelSmall, color = TealPrimary)
                }
                ProUrgencyBadge(req.urgency)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                req.title,
                style      = MaterialTheme.typography.bodyMedium,
                color      = CarbonText,
                fontWeight = FontWeight.SemiBold,
                maxLines   = 2,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.LocationOn, null, tint = TextHint, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(
                    req.address,
                    style    = MaterialTheme.typography.bodySmall,
                    color    = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(req.distance, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 11.sp)
            }
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Schedule, null, tint = TextHint, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(3.dp))
                Text(req.postedAgo, style = MaterialTheme.typography.bodySmall, color = TextHint, fontSize = 11.sp)
            }
        }
    }
}

// ── Urgency badge (shared) ────────────────────────────────────────────────────

@Composable
fun ProUrgencyBadge(urgency: RequestUrgency) {
    Surface(shape = RoundedCornerShape(6.dp), color = urgency.bgColor) {
        Text(
            urgency.label,
            style      = MaterialTheme.typography.labelSmall,
            color      = urgency.color,
            fontWeight = FontWeight.SemiBold,
            fontSize   = 10.sp,
            modifier   = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
