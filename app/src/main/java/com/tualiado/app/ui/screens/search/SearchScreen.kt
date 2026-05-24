package com.tualiado.app.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.tualiado.app.ui.navigation.Screen
import com.tualiado.app.ui.theme.*

// ── Mock data compartido ───────────────────────────────────────────────────────

data class ProfessionalSummary(
    val id: String,
    val name: String,
    val category: String,
    val rating: Float,
    val reviews: Int,
    val distance: String,
    val verified: Boolean,
    val initials: String,
    val avatarColor: Color,
    val available: Boolean = true,
)

val MOCK_PROFESSIONALS = listOf(
    ProfessionalSummary("1", "Carlos Mendoza",   "Plomero",        4.9f, 47, "1.2 km", true,  "CM", Color(0xFF2563EB)),
    ProfessionalSummary("2", "Ana Rodríguez",    "Electricista",   4.7f, 33, "2.5 km", true,  "AR", Color(0xFF7C3AED)),
    ProfessionalSummary("3", "José Quiñónez",    "Albañil",        4.8f, 61, "0.8 km", true,  "JQ", Color(0xFF059669)),
    ProfessionalSummary("4", "María Palacios",   "Pintora",        4.6f, 28, "3.1 km", false, "MP", Color(0xFFDC2626), false),
    ProfessionalSummary("5", "Luis Carrión",     "Carpintero",     4.9f, 52, "1.7 km", true,  "LC", Color(0xFFD97706)),
    ProfessionalSummary("6", "Rosa Mora",        "Limpieza",       4.5f, 19, "4.2 km", true,  "RM", Color(0xFF0891B2)),
    ProfessionalSummary("7", "Pedro Vintimilla", "Cerrajero",      4.8f, 36, "2.8 km", true,  "PV", Color(0xFF7C3AED), false),
    ProfessionalSummary("8", "Gabriela Torres",  "Electricista",   4.6f, 44, "1.9 km", true,  "GT", Color(0xFF059669)),
)

private val FILTER_CATEGORIES = listOf("Todos", "Plomería", "Electricidad", "Albañilería", "Pintura", "Limpieza", "Carpintería")

// ── Screen ────────────────────────────────────────────────────────────────────

@Composable
fun SearchScreen(
    initialQuery: String = "",
    navController: NavController,
) {
    var query           by remember { mutableStateOf(initialQuery) }
    var activeCategory  by remember { mutableStateOf("Todos") }
    var minRating       by remember { mutableFloatStateOf(0f) }
    var onlyAvailable   by remember { mutableStateOf(false) }
    var showFilters     by remember { mutableStateOf(false) }

    val keyboard        = LocalSoftwareKeyboardController.current
    val focusRequester  = remember { FocusRequester() }

    val filtered = MOCK_PROFESSIONALS.filter { pro ->
        val matchQuery    = query.isBlank() || pro.name.contains(query, ignoreCase = true) || pro.category.contains(query, ignoreCase = true)
        val matchCategory = activeCategory == "Todos" || pro.category.contains(activeCategory.trimEnd('í','a','e','o','u').take(5), ignoreCase = true)
        val matchRating   = pro.rating >= minRating
        val matchAvail    = !onlyAvailable || pro.available
        matchQuery && matchCategory && matchRating && matchAvail
    }

    LaunchedEffect(Unit) { if (initialQuery.isNotEmpty()) focusRequester.requestFocus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        // ── Search header ─────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(TealDark, TealPrimary)))
                .padding(top = 52.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = SurfaceWhite)
                }
                Spacer(Modifier.width(4.dp))
                Surface(
                    shape    = RoundedCornerShape(12.dp),
                    color    = SurfaceWhite,
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier          = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    ) {
                        Icon(Icons.Outlined.Search, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        TextField(
                            value         = query,
                            onValueChange = { query = it },
                            placeholder   = { Text("¿Qué servicio necesitas?", color = TextHint, style = MaterialTheme.typography.bodyMedium) },
                            singleLine    = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                            colors        = TextFieldDefaults.colors(
                                focusedContainerColor   = SurfaceWhite,
                                unfocusedContainerColor = SurfaceWhite,
                                focusedIndicatorColor   = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium,
                            modifier  = Modifier
                                .weight(1f)
                                .focusRequester(focusRequester),
                        )
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Outlined.Close, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { showFilters = !showFilters },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (showFilters || minRating > 0 || onlyAvailable) SurfaceWhite else SurfaceWhite.copy(alpha = 0.25f)),
                ) {
                    Icon(
                        Icons.Outlined.Tune,
                        null,
                        tint     = if (showFilters || minRating > 0 || onlyAvailable) TealPrimary else SurfaceWhite,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // ── Category filter chips ─────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FILTER_CATEGORIES.forEach { cat ->
                val selected = cat == activeCategory
                Surface(
                    shape    = RoundedCornerShape(20.dp),
                    color    = if (selected) TealPrimary else SurfaceWhite,
                    modifier = Modifier
                        .border(1.5.dp, if (selected) TealPrimary else DividerGray, RoundedCornerShape(20.dp))
                        .clickable { activeCategory = cat },
                ) {
                    Text(
                        cat,
                        style    = MaterialTheme.typography.labelMedium,
                        color    = if (selected) SurfaceWhite else TextSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // ── Filtros expandibles ───────────────────────────────────────────────
        if (showFilters) {
            Surface(
                color  = SurfaceWhite,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        Text("Rating mínimo: ${if (minRating == 0f) "Todos" else "%.1f+".format(minRating)}", style = MaterialTheme.typography.bodySmall, color = CarbonText)
                        if (minRating > 0) TextButton(onClick = { minRating = 0f }) { Text("Limpiar", style = MaterialTheme.typography.labelSmall, color = TealPrimary) }
                    }
                    Slider(
                        value         = minRating,
                        onValueChange = { minRating = it },
                        valueRange    = 0f..5f,
                        steps         = 9,
                        colors        = SliderDefaults.colors(activeTrackColor = TealPrimary, thumbColor = TealPrimary),
                    )
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically,
                    ) {
                        Text("Solo disponibles", style = MaterialTheme.typography.bodySmall, color = CarbonText)
                        Switch(
                            checked         = onlyAvailable,
                            onCheckedChange = { onlyAvailable = it },
                            colors          = SwitchDefaults.colors(checkedThumbColor = SurfaceWhite, checkedTrackColor = TealPrimary),
                        )
                    }
                }
            }
            HorizontalDivider(color = DividerGray)
        }

        // ── Results ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Text(
                "${filtered.size} profesionales encontrados",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

        if (filtered.isEmpty()) {
            EmptySearchState(query)
        } else {
            LazyColumn(
                contentPadding        = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement   = Arrangement.spacedBy(10.dp),
                modifier              = Modifier.fillMaxSize(),
            ) {
                items(filtered, key = { it.id }) { pro ->
                    SearchResultCard(
                        pro       = pro,
                        onClick   = { navController.navigate(Screen.ProfessionalProfile.createRoute(pro.id)) },
                    )
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
    }
}

// ── Result card ───────────────────────────────────────────────────────────────

@Composable
private fun SearchResultCard(pro: ProfessionalSummary, onClick: () -> Unit) {
    Surface(
        shape           = RoundedCornerShape(16.dp),
        color           = SurfaceWhite,
        shadowElevation = 2.dp,
        modifier        = Modifier.fillMaxWidth().clickable { onClick() },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.padding(14.dp),
        ) {
            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier         = Modifier.size(56.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier         = Modifier.fillMaxSize().clip(CircleShape).background(pro.avatarColor),
                ) {
                    Text(pro.initials, style = MaterialTheme.typography.titleMedium, color = SurfaceWhite, fontWeight = FontWeight.Bold)
                }
                // Availability dot
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(SurfaceWhite)
                        .padding(2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(if (pro.available) SuccessGreen else TextSecondary),
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pro.name, style = MaterialTheme.typography.titleSmall, color = CarbonText, fontWeight = FontWeight.SemiBold)
                    if (pro.verified) {
                        Spacer(Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(4.dp), color = GreenSoft) {
                            Text("✓", style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                        }
                    }
                }
                Text(pro.category, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { i ->
                        Text("★", color = if (i < pro.rating.toInt()) AmberSecondary else DividerGray, fontSize = 12.sp, lineHeight = 12.sp)
                    }
                    Spacer(Modifier.width(4.dp))
                    Text("${pro.rating} (${pro.reviews})", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontSize = 11.sp)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, tint = TealPrimary, modifier = Modifier.size(13.dp))
                    Text(pro.distance, style = MaterialTheme.typography.labelSmall, color = TealPrimary, fontSize = 11.sp)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (pro.available) "Disponible" else "Ocupado",
                    style    = MaterialTheme.typography.labelSmall,
                    color    = if (pro.available) SuccessGreen else TextSecondary,
                    fontSize = 10.sp,
                )
            }
        }
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
private fun EmptySearchState(query: String) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(32.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔍", fontSize = 48.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                if (query.isBlank()) "Busca un profesional" else "Sin resultados para \"$query\"",
                style = MaterialTheme.typography.titleMedium,
                color = CarbonText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Intenta con otro término o categoría.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }
    }
}
