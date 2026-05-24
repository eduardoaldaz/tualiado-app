package com.tualiado.app.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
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
import com.google.firebase.auth.FirebaseAuth
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

@Composable
fun SettingsScreen(
    navController: NavController,
    modifier: Modifier = Modifier,
    isProfessionalMode: Boolean = false,
) {
    val user = FirebaseAuth.getInstance().currentUser
    val displayName = user?.displayName?.takeIf { it.isNotBlank() } ?: "Eduardo"
    val phone       = user?.phoneNumber ?: "+593 999 000 111"
    val initials    = displayName.split(" ").take(2).joinToString("") { it.first().uppercase() }

    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Profile header ────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(top = 56.dp, bottom = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier.size(80.dp).clip(CircleShape).background(SurfaceWhite.copy(alpha = 0.25f)),
                ) {
                    Text(initials, style = MaterialTheme.typography.headlineMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text(displayName, style = MaterialTheme.typography.titleLarge, color = SurfaceWhite, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(phone, style = MaterialTheme.typography.bodyMedium, color = SurfaceWhite.copy(alpha = 0.8f))
                Spacer(Modifier.height(12.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = SurfaceWhite.copy(alpha = 0.2f)) {
                    Text(
                        "⭐  Cliente verificado",
                        style    = MaterialTheme.typography.labelSmall,
                        color    = SurfaceWhite,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── Account section ───────────────────────────────────────────────────
        SectionHeader("Cuenta")
        SettingsGroup {
            SettingsItem(Icons.Outlined.Person,           "Editar perfil",         "Nombre y foto")
            SettingsItem(Icons.Outlined.Phone,            "Número de teléfono",    phone, showDivider = false)
        }

        Spacer(Modifier.height(12.dp))

        // ── Preferences ───────────────────────────────────────────────────────
        SectionHeader("Preferencias")
        SettingsGroup {
            SettingsItem(Icons.Outlined.Notifications,    "Notificaciones",        "Activadas")
            SettingsItem(Icons.Outlined.LocationOn,       "Ubicación",             "Machala, El Oro")
            SettingsItem(Icons.Outlined.Language,         "Idioma",                "Español", showDivider = false)
        }

        Spacer(Modifier.height(12.dp))

        // ── Support section ───────────────────────────────────────────────────
        SectionHeader("Soporte")
        SettingsGroup {
            SettingsItem(Icons.AutoMirrored.Outlined.HelpOutline, "Centro de ayuda", "Preguntas frecuentes", onClick = { navController.navigate(Screen.Help.route) })
            SettingsItem(Icons.Outlined.Policy,           "Privacidad",            "Política de privacidad")
            SettingsItem(Icons.Outlined.Info,             "Acerca de Tualiado",    "Versión 1.0.0", showDivider = false)
        }

        Spacer(Modifier.height(12.dp))

        // ── Professional mode ─────────────────────────────────────────────────
        SectionHeader("Modo Profesional")
        SettingsGroup {
            if (isProfessionalMode) {
                SettingsItem(Icons.Outlined.Person, "Cambiar a vista cliente", "Ver panel de cliente", showDivider = false,
                    onClick = { navController.navigate(Screen.Home.route) { popUpTo(Screen.Home.route) { inclusive = true } } })
            } else {
                SettingsItem(Icons.Outlined.Engineering, "Cambiar a vista profesional", "Ver panel de profesional", showDivider = false,
                    onClick = { navController.navigate(Screen.ProfessionalHome.route) })
            }
        }

        Spacer(Modifier.height(12.dp))

        // ── Danger zone ───────────────────────────────────────────────────────
        Surface(
            color    = SurfaceWhite,
            shape    = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            shadowElevation = 1.dp,
        ) {
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutDialog = true }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFFFEDED)),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ExitToApp, null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(14.dp))
                Text("Cerrar sesión", style = MaterialTheme.typography.bodyMedium, color = ErrorRed, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(32.dp))

        Text(
            "Tualiado v1.0.0 · Machala, Ecuador",
            style    = MaterialTheme.typography.bodySmall,
            color    = TextHint,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )

        Spacer(Modifier.height(24.dp))
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title            = { Text("Cerrar sesión") },
            text             = { Text("¿Estás seguro que deseas cerrar sesión?") },
            confirmButton    = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Screen.PhoneAuth.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }) {
                    Text("Sí, cerrar sesión", color = ErrorRed)
                }
            },
            dismissButton    = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            },
            containerColor = SurfaceWhite,
            shape          = RoundedCornerShape(16.dp),
        )
    }
}

// ── Sub-composables ────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style    = MaterialTheme.typography.labelMedium,
        color    = TextSecondary,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
    )
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color    = SurfaceWhite,
        shape    = RoundedCornerShape(16.dp),
        modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
        shadowElevation = 1.dp,
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    showDivider: Boolean = true,
    onClick: () -> Unit = {},
) {
    Column {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier         = Modifier.size(36.dp).clip(CircleShape).background(GreenSoft),
            ) {
                Icon(icon, null, tint = TealPrimary, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title,    style = MaterialTheme.typography.bodyMedium, color = CarbonText)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,  color = TextSecondary, fontSize = 11.sp)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = TextHint, modifier = Modifier.size(18.dp))
        }
        if (showDivider) HorizontalDivider(modifier = Modifier.padding(start = 66.dp), color = DividerGray)
    }
}
