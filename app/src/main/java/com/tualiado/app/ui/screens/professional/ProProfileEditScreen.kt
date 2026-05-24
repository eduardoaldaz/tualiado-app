package com.tualiado.app.ui.screens.professional

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.theme.*

private val ALL_CATEGORIES = listOf(
    "🔧" to "Plomería",
    "⚡" to "Electricidad",
    "🧱" to "Albañilería",
    "🖌️" to "Pintura",
    "🪚" to "Carpintería",
    "🧹" to "Limpieza",
    "🔑" to "Cerrajería",
    "❄️" to "A/C",
)

@Composable
fun ProProfileEditScreen(navController: NavController, modifier: Modifier = Modifier) {
    var name          by remember { mutableStateOf("Carlos Mendoza") }
    var bio           by remember { mutableStateOf("Plomero con más de 8 años de experiencia en Machala. Especializado en instalaciones residenciales y reparaciones de emergencia.") }
    var experience    by remember { mutableStateOf("8") }
    var selectedCats  by remember { mutableStateOf(setOf("Plomería")) }
    var saved         by remember { mutableStateOf(false) }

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
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Mi perfil profesional", style = MaterialTheme.typography.titleLarge, color = SurfaceWhite, fontWeight = FontWeight.SemiBold)
                    Text("Así te ven los clientes", style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.8f))
                }
                if (saved) {
                    Surface(shape = RoundedCornerShape(20.dp), color = SurfaceWhite.copy(alpha = 0.2f)) {
                        Text("✓ Guardado", style = MaterialTheme.typography.labelSmall, color = SurfaceWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // ── Avatar ────────────────────────────────────────────────────────
            Box(contentAlignment = Alignment.BottomEnd, modifier = Modifier.size(96.dp)) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier.size(96.dp).clip(CircleShape).background(TealPrimary.copy(alpha = 0.8f)),
                ) {
                    Text("CM", style = MaterialTheme.typography.headlineMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier.size(30.dp).clip(CircleShape).background(TealPrimary).clickable { },
                ) {
                    Icon(Icons.Outlined.CameraAlt, null, tint = SurfaceWhite, modifier = Modifier.size(16.dp))
                }
            }
            Text("Cambiar foto", style = MaterialTheme.typography.bodySmall, color = TealPrimary, modifier = Modifier.padding(top = 6.dp))

            Spacer(Modifier.height(24.dp))

            // ── Name ──────────────────────────────────────────────────────────
            OutlinedTextField(
                value         = name,
                onValueChange = { name = it },
                label         = { Text("Nombre completo") },
                leadingIcon   = { Icon(Icons.Outlined.Person, null, tint = TealPrimary) },
                singleLine    = true,
                shape         = RoundedCornerShape(12.dp),
                colors        = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary, focusedLabelColor = TealPrimary, unfocusedBorderColor = DividerGray),
                modifier      = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))

            // ── Experience ────────────────────────────────────────────────────
            OutlinedTextField(
                value         = experience,
                onValueChange = { if (it.length <= 2 && it.all(Char::isDigit)) experience = it },
                label         = { Text("Años de experiencia") },
                leadingIcon   = { Icon(Icons.Outlined.WorkHistory, null, tint = TealPrimary) },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape         = RoundedCornerShape(12.dp),
                colors        = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary, focusedLabelColor = TealPrimary, unfocusedBorderColor = DividerGray),
                modifier      = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(14.dp))

            // ── Bio ───────────────────────────────────────────────────────────
            OutlinedTextField(
                value         = bio,
                onValueChange = { if (it.length <= 500) bio = it },
                label         = { Text("Biografía profesional") },
                minLines      = 4,
                maxLines      = 6,
                supportingText = { Text("${bio.length}/500", color = TextHint) },
                shape         = RoundedCornerShape(12.dp),
                colors        = OutlinedTextFieldDefaults.colors(focusedBorderColor = TealPrimary, focusedLabelColor = TealPrimary, unfocusedBorderColor = DividerGray),
                modifier      = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(20.dp))

            // ── Categories ────────────────────────────────────────────────────
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("Categorías de servicio", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text("Selecciona todos los servicios que ofreces", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(12.dp))

                val rows = ALL_CATEGORIES.chunked(4)
                rows.forEach { rowItems ->
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowItems.forEach { (emoji, label) ->
                            val isSelected = label in selectedCats
                            Surface(
                                shape    = RoundedCornerShape(20.dp),
                                color    = if (isSelected) TealPrimary else AppBackground,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        selectedCats = if (isSelected) selectedCats - label else selectedCats + label
                                    },
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier            = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                ) {
                                    Text(emoji, fontSize = 18.sp, lineHeight = 18.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        label,
                                        style     = MaterialTheme.typography.labelSmall,
                                        color     = if (isSelected) SurfaceWhite else TextSecondary,
                                        fontSize  = 9.sp,
                                        maxLines  = 1,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Portfolio ─────────────────────────────────────────────────────
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Portafolio de trabajos", style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    Text("${5} fotos", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Spacer(Modifier.height(10.dp))

                val portfolioSlots = 5
                val columns = 3
                val rows2 = (portfolioSlots + 1 + columns - 1) / columns
                (0 until rows2).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (0 until columns).forEach { col ->
                            val index = row * columns + col
                            Box(modifier = Modifier.weight(1f)) {
                                when {
                                    index < portfolioSlots -> {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier         = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(GreenSoft),
                                        ) {
                                            Icon(Icons.Outlined.Build, null, tint = TealPrimary.copy(alpha = 0.6f), modifier = Modifier.size(28.dp))
                                        }
                                    }
                                    index == portfolioSlots -> {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier         = Modifier
                                                .fillMaxWidth()
                                                .aspectRatio(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(AppBackground)
                                                .clickable { },
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Icon(Icons.Outlined.AddAPhoto, null, tint = TealPrimary, modifier = Modifier.size(24.dp))
                                                Spacer(Modifier.height(4.dp))
                                                Text("Agregar", style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 9.sp)
                                            }
                                        }
                                    }
                                    else -> Spacer(modifier = Modifier.fillMaxWidth().aspectRatio(1f))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Coverage zone ─────────────────────────────────────────────────
            Surface(
                color    = SurfaceWhite,
                shape    = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 1.dp,
            ) {
                Row(
                    modifier          = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier         = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(GreenSoft),
                    ) {
                        Icon(Icons.Outlined.Map, null, tint = TealPrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Zona de cobertura", style = MaterialTheme.typography.bodyMedium, color = CarbonText, fontWeight = FontWeight.SemiBold)
                        Text("Machala, El Oro · Radio: 10 km", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = TextHint, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick  = { saved = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(14.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = SurfaceWhite),
            ) {
                Icon(Icons.Outlined.Save, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Guardar cambios", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
