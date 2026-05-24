package com.tualiado.app.ui.screens.request

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.tualiado.app.ui.theme.*

private val CATEGORIES_LIST = listOf(
    "Plomería", "Electricidad", "Albañilería", "Pintura",
    "Carpintería", "Limpieza", "Cerrajería", "A/C y Refrigeración",
    "Jardinería", "Mudanzas", "Electrodomésticos", "Otro",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRequestScreen(
    professionalId: String = "",
    navController: NavController,
    viewModel: CreateRequestViewModel = hiltViewModel(),
) {
    LaunchedEffect(professionalId) {
        if (professionalId.isNotEmpty()) viewModel.initFromProfessional(professionalId)
    }

    var categoryExpanded by remember { mutableStateOf(false) }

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
                .padding(top = 48.dp, bottom = 20.dp, start = 8.dp, end = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = SurfaceWhite)
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Nueva solicitud", style = MaterialTheme.typography.titleLarge, color = SurfaceWhite)
                    Text("Cuéntanos qué necesitas", style = MaterialTheme.typography.bodySmall, color = SurfaceWhite.copy(alpha = 0.8f))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Categoría ─────────────────────────────────────────────────────
            SectionLabel("Categoría del servicio")
            ExposedDropdownMenuBox(
                expanded         = categoryExpanded,
                onExpandedChange = { categoryExpanded = it },
            ) {
                OutlinedTextField(
                    value         = viewModel.category.ifBlank { "Selecciona una categoría" },
                    onValueChange = {},
                    readOnly      = true,
                    leadingIcon   = { Icon(Icons.Outlined.Category, null, tint = TealPrimary) },
                    trailingIcon  = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    shape         = RoundedCornerShape(12.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = TealPrimary,
                        focusedLabelColor    = TealPrimary,
                        unfocusedBorderColor = DividerGray,
                        unfocusedTextColor   = if (viewModel.category.isBlank()) TextHint else CarbonText,
                        focusedTextColor     = CarbonText,
                    ),
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                )
                ExposedDropdownMenu(
                    expanded         = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false },
                ) {
                    CATEGORIES_LIST.forEach { cat ->
                        DropdownMenuItem(
                            text    = { Text(cat, style = MaterialTheme.typography.bodyMedium) },
                            onClick = { viewModel.onCategoryChanged(cat); categoryExpanded = false },
                        )
                    }
                }
            }

            // ── Título ────────────────────────────────────────────────────────
            SectionLabel("Título del problema")
            OutlinedTextField(
                value         = viewModel.title,
                onValueChange = viewModel::onTitleChanged,
                placeholder   = { Text("Ej: Tubería rota en el baño", color = TextHint) },
                leadingIcon   = { Icon(Icons.Outlined.EditNote, null, tint = TealPrimary) },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                supportingText = { Text("${viewModel.title.length}/100", color = TextHint) },
                shape  = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // ── Descripción ───────────────────────────────────────────────────
            SectionLabel("Descripción detallada")
            OutlinedTextField(
                value         = viewModel.description,
                onValueChange = viewModel::onDescriptionChanged,
                placeholder   = { Text("Describe el problema con el mayor detalle posible: cuándo empezó, qué intentaste hacer, etc.", color = TextHint) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                minLines      = 4,
                maxLines      = 8,
                supportingText = { Text("${viewModel.description.length}/1000", color = TextHint) },
                shape  = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // ── Dirección ─────────────────────────────────────────────────────
            SectionLabel("Dirección del servicio")
            OutlinedTextField(
                value         = viewModel.address,
                onValueChange = viewModel::onAddressChanged,
                placeholder   = { Text("Ej: Av. 25 de Junio y Colón, Machala", color = TextHint) },
                leadingIcon   = { Icon(Icons.Outlined.LocationOn, null, tint = TealPrimary) },
                singleLine    = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape  = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    focusedLabelColor    = TealPrimary,
                    unfocusedBorderColor = DividerGray,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            // ── Urgencia ──────────────────────────────────────────────────────
            SectionLabel("Nivel de urgencia")
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                UrgencyLevel.entries.forEach { level ->
                    UrgencyChip(
                        level    = level,
                        selected = viewModel.urgency == level,
                        onClick  = { viewModel.onUrgencySelected(level) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // ── Cuándo ────────────────────────────────────────────────────────
            SectionLabel("¿Cuándo lo necesitas?")
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ScheduleType.entries.forEach { type ->
                    val selected = viewModel.schedule == type
                    Surface(
                        shape    = RoundedCornerShape(12.dp),
                        color    = if (selected) GreenSoft else SurfaceWhite,
                        modifier = Modifier
                            .weight(1f)
                            .border(if (selected) 2.dp else 1.5.dp, if (selected) TealPrimary else DividerGray, RoundedCornerShape(12.dp))
                            .clickable { viewModel.onScheduleSelected(type) },
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier            = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                        ) {
                            Icon(
                                if (type == ScheduleType.ASAP) Icons.Outlined.FlashOn else Icons.Outlined.CalendarMonth,
                                null,
                                tint     = if (selected) TealPrimary else TextSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                type.label,
                                style    = MaterialTheme.typography.labelSmall,
                                color    = if (selected) TealPrimary else TextSecondary,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }

            // ── Nota informativa ──────────────────────────────────────────────
            Surface(color = GreenSoft, shape = RoundedCornerShape(12.dp)) {
                Row(
                    modifier          = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Outlined.Info, null, tint = TealPrimary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Tu solicitud será enviada a profesionales verificados en tu área. Recibirás respuesta en menos de 30 minutos.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TealPrimary,
                        lineHeight = 18.sp,
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // ── Botón enviar ──────────────────────────────────────────────────
            Button(
                onClick  = {
                    // TODO: submit to backend
                    navController.popBackStack()
                },
                enabled  = viewModel.canSubmit,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(
                    containerColor         = TealPrimary,
                    contentColor           = SurfaceWhite,
                    disabledContainerColor = TealDisabled,
                    disabledContentColor   = SurfaceWhite,
                ),
            ) {
                Icon(Icons.Outlined.Send, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Enviar solicitud", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.titleSmall, color = CarbonText)
}

@Composable
private fun UrgencyChip(
    level: UrgencyLevel,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor     = when {
        !selected        -> SurfaceWhite
        level == UrgencyLevel.EMERGENCY -> androidx.compose.ui.graphics.Color(0xFFFFEDED)
        level == UrgencyLevel.URGENT    -> androidx.compose.ui.graphics.Color(0xFFFFF8E1)
        else             -> GreenSoft
    }
    val borderColor = when {
        !selected        -> DividerGray
        level == UrgencyLevel.EMERGENCY -> ErrorRed
        level == UrgencyLevel.URGENT    -> AmberSecondary
        else             -> TealPrimary
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(if (selected) 2.dp else 1.5.dp, borderColor, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(level.emoji, fontSize = 16.sp)
            Spacer(Modifier.height(2.dp))
            Text(level.label, style = MaterialTheme.typography.labelSmall, color = if (selected) CarbonText else TextSecondary, fontSize = 10.sp)
        }
    }
}
