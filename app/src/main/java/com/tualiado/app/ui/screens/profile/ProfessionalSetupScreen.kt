package com.tualiado.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tualiado.app.ui.components.TaMonogram
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

@Composable
fun ProfessionalSetupScreen(
    navController: NavController,
    viewModel: ProfessionalSetupViewModel = hiltViewModel(),
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        // ── Header ───────────────────────────────────────────────────────────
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
                    "Tu perfil profesional",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SurfaceWhite,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
        ) {
            Text(
                "Configura cómo te verán tus clientes.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(Modifier.height(24.dp))

            // ── Categorías ───────────────────────────────────────────────────
            Text(
                "¿Qué servicios ofreces?",
                style = MaterialTheme.typography.titleMedium,
                color = CarbonText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Selecciona uno o más.",
                style = MaterialTheme.typography.bodySmall,
                color = TextHint,
            )
            Spacer(Modifier.height(12.dp))

            // Chips en flow layout (manual 2-column wrapping via FlowRow emulation)
            ALL_CATEGORIES.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    row.forEach { cat ->
                        val selected = cat.id in viewModel.selectedCategories
                        CategoryChip(
                            category = cat,
                            selected = selected,
                            onClick  = { viewModel.toggleCategory(cat.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(24.dp))

            // ── Biografía ────────────────────────────────────────────────────
            Text(
                "Cuéntanos sobre ti",
                style = MaterialTheme.typography.titleMedium,
                color = CarbonText,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value         = viewModel.bio,
                onValueChange = viewModel::onBioChanged,
                label         = { Text("Biografía") },
                placeholder   = { Text("Ej: Soy plomero con 8 años de experiencia en Machala. Trabajo con materiales de calidad y garantía en todos mis servicios.", color = TextHint) },
                minLines      = 4,
                maxLines      = 6,
                shape         = RoundedCornerShape(12.dp),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                supportingText = {
                    Text(
                        "${viewModel.bio.length}/500",
                        color = if (viewModel.bio.length < 20) TextHint else TextSecondary,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            // ── Años de experiencia ──────────────────────────────────────────
            OutlinedTextField(
                value         = viewModel.experienceYears,
                onValueChange = viewModel::onExperienceChanged,
                label         = { Text("Años de experiencia") },
                leadingIcon   = { Icon(Icons.Outlined.WorkspacePremium, null, tint = TealPrimary) },
                placeholder   = { Text("0", color = TextHint) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine    = true,
                shape         = RoundedCornerShape(12.dp),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(36.dp))

            Button(
                onClick  = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                enabled  = viewModel.canCreate,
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
                Text("Crear perfil", style = MaterialTheme.typography.labelLarge, color = SurfaceWhite)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CategoryChip(
    category: ServiceCategory,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) TealPrimary else SurfaceWhite)
            .border(
                width = if (selected) 0.dp else 1.5.dp,
                color = if (selected) TealPrimary else DividerGray,
                shape = RoundedCornerShape(12.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(category.emoji, fontSize = 18.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                category.label,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) SurfaceWhite else CarbonText,
            )
        }
    }
}
