package com.tualiado.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tualiado.app.ui.components.TaMonogram
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

@Composable
fun RoleSelectionScreen(
    navController: NavController,
    viewModel: RoleSelectionViewModel = hiltViewModel(),
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Brush.verticalGradient(listOf(TealDark, TealPrimary))),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TaMonogram(size = 56.dp, cornerRadius = 14.dp, onDark = true)
                Spacer(Modifier.height(10.dp))
                Text(
                    "¿Cómo usarás Tualiado?",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SurfaceWhite,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 32.dp),
        ) {
            Text(
                "Elige tu rol. Podrás cambiarlo luego.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(Modifier.height(28.dp))

            RoleCard(
                emoji    = "🔍",
                title    = "Busco servicios",
                subtitle = "Encuentra y contrata profesionales verificados cerca de ti.",
                selected = viewModel.selectedRole == UserRole.CLIENT,
                onClick  = { viewModel.selectRole(UserRole.CLIENT) },
            )

            Spacer(Modifier.height(16.dp))

            RoleCard(
                emoji    = "🔧",
                title    = "Ofrezco mis servicios",
                subtitle = "Recibe solicitudes de trabajo y haz crecer tu negocio.",
                selected = viewModel.selectedRole == UserRole.PROFESSIONAL,
                onClick  = { viewModel.selectRole(UserRole.PROFESSIONAL) },
            )

            Spacer(Modifier.height(16.dp))

            RoleCard(
                emoji    = "🔄",
                title    = "Ambos",
                subtitle = "Busca servicios y también ofrece los tuyos.",
                selected = viewModel.selectedRole == UserRole.BOTH,
                onClick  = { viewModel.selectRole(UserRole.BOTH) },
            )

            Spacer(Modifier.weight(1f))

            Button(
                onClick  = {
                    val dest = if (viewModel.selectedRole == UserRole.CLIENT)
                        Screen.Home.route else Screen.ProfessionalSetup.route
                    navController.navigate(dest) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                enabled  = viewModel.selectedRole != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape  = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor         = TealPrimary,
                    contentColor           = SurfaceWhite,
                    disabledContainerColor = TealDisabled,
                    disabledContentColor   = SurfaceWhite,
                ),
            ) {
                Text("Continuar", style = MaterialTheme.typography.labelLarge, color = SurfaceWhite)
            }
        }
    }
}

@Composable
private fun RoleCard(
    emoji: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgColor     = if (selected) GreenSoft else SurfaceWhite
    val borderColor = if (selected) TealPrimary else DividerGray
    val borderWidth = if (selected) 2.dp else 1.5.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 36.sp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (selected) TealPrimary else CarbonText,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            if (selected) {
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(TealPrimary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("✓", color = SurfaceWhite, fontSize = 12.sp)
                }
            }
        }
    }
}
