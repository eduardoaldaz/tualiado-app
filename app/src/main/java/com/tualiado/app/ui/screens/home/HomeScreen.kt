package com.tualiado.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.screens.chat.ChatListScreen
import com.tualiado.app.ui.screens.request.MyRequestsScreen
import com.tualiado.app.ui.screens.search.MOCK_PROFESSIONALS
import com.tualiado.app.ui.screens.search.ProfessionalSummary
import com.tualiado.app.ui.screens.settings.SettingsScreen
import com.tualiado.app.ui.theme.*

private data class Category(val emoji: String, val label: String)

private val CATEGORIES = listOf(
    Category("🔧", "Plomería"),
    Category("⚡", "Electricidad"),
    Category("🧱", "Albañilería"),
    Category("🖌️", "Pintura"),
    Category("🪚", "Carpintería"),
    Category("🧹", "Limpieza"),
    Category("🔑", "Cerrajería"),
    Category("❄️", "A/C"),
)

@Composable
fun HomeScreen(navController: NavController) {
    val viewModel: HomeViewModel = hiltViewModel()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val navItems = listOf(
        Triple(Icons.Outlined.Home,                    "Inicio",      0),
        Triple(Icons.Outlined.Search,                  "Buscar",      1),
        Triple(Icons.AutoMirrored.Outlined.Assignment, "Solicitudes", 2),
        Triple(Icons.AutoMirrored.Outlined.Chat,       "Chat",        3),
        Triple(Icons.Outlined.Person,                  "Perfil",      4),
    )
    var selectedTab by remember { mutableIntStateOf(0) }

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
            0    -> HomeTab(navController = navController, userName = userName, modifier = Modifier.padding(padding))
            1    -> { navController.navigate(Screen.Search.createRoute()); selectedTab = 0 }
            2    -> MyRequestsScreen(navController = navController, modifier = Modifier.padding(padding))
            3    -> ChatListScreen(navController = navController, modifier = Modifier.padding(padding))
            4    -> SettingsScreen(navController = navController, modifier = Modifier.padding(padding))
            else -> PlaceholderTab(label = navItems[selectedTab].second, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun HomeTab(navController: NavController, userName: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Header con búsqueda ───────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Column {
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text(
                        "Hola, $userName 👋",
                        style      = MaterialTheme.typography.headlineMedium,
                        color      = SurfaceWhite,
                        fontWeight = FontWeight.SemiBold,
                    )
                    IconButton(onClick = { navController.navigate(Screen.Notifications.route) }) {
                        Icon(Icons.Outlined.Notifications, null, tint = SurfaceWhite, modifier = Modifier.size(26.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "¿Qué servicio necesitas hoy?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SurfaceWhite.copy(alpha = 0.85f),
                )
                Spacer(Modifier.height(20.dp))

                Surface(
                    shape    = RoundedCornerShape(12.dp),
                    color    = SurfaceWhite,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.Search.createRoute()) },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier          = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Icon(Icons.Outlined.Search, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("¿Qué servicio necesitas?", style = MaterialTheme.typography.bodyMedium, color = TextHint)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── Categorías ────────────────────────────────────────────────────────
        Text("Categorías", style = MaterialTheme.typography.titleMedium, color = CarbonText, modifier = Modifier.padding(horizontal = 24.dp))
        Spacer(Modifier.height(12.dp))

        LazyRow(
            contentPadding        = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(CATEGORIES) { cat ->
                Surface(
                    shape           = RoundedCornerShape(12.dp),
                    color           = SurfaceWhite,
                    shadowElevation = 1.dp,
                    modifier        = Modifier.clickable { navController.navigate(Screen.Search.createRoute(cat.label)) },
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier            = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(cat.emoji, fontSize = 24.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(cat.label, style = MaterialTheme.typography.labelSmall, color = CarbonText)
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // ── Profesionales cerca ───────────────────────────────────────────────
        Row(
            modifier              = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Text("Profesionales cerca de ti", style = MaterialTheme.typography.titleMedium, color = CarbonText)
            Text(
                "Ver todos",
                style    = MaterialTheme.typography.bodySmall,
                color    = TealPrimary,
                modifier = Modifier.clickable { navController.navigate(Screen.Search.createRoute()) },
            )
        }

        Spacer(Modifier.height(12.dp))

        MOCK_PROFESSIONALS.forEach { pro ->
            ProfessionalCard(
                pro      = pro,
                onClick  = { navController.navigate(Screen.ProfessionalProfile.createRoute(pro.id)) },
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ProfessionalCard(pro: ProfessionalSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape           = RoundedCornerShape(16.dp),
        color           = SurfaceWhite,
        shadowElevation = 2.dp,
        modifier        = modifier.fillMaxWidth().clickable { onClick() },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier.size(56.dp).clip(CircleShape).background(pro.avatarColor),
            ) {
                Text(pro.initials, style = MaterialTheme.typography.titleMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pro.name, style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    if (pro.verified) {
                        Spacer(Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(4.dp), color = GreenSoft) {
                            Text("✓ Verificado", style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(pro.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { i -> Text("★", color = if (i < pro.rating.toInt()) AmberSecondary else DividerGray, fontSize = 13.sp, lineHeight = 13.sp) }
                    Spacer(Modifier.width(4.dp))
                    Text("${pro.rating} (${pro.reviews})", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 11.sp)
                }
            }

            Spacer(Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Icon(Icons.Outlined.LocationOn, null, tint = TealPrimary, modifier = Modifier.size(14.dp))
                Text(pro.distance, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun PlaceholderTab(label: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier         = modifier.fillMaxSize().background(AppBackground),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🚧", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text("$label en construcción", style = MaterialTheme.typography.titleMedium, color = CarbonText)
            Spacer(Modifier.height(4.dp))
            Text("Próximamente disponible.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}
