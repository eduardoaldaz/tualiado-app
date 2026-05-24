package com.tualiado.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tualiado.app.ui.theme.*

/**
 * Monograma "Ta" — cuadrado redondeado con letras blancas (Poppins Bold).
 * [onDark] = false → caja teal sobre fondo claro (uso general).
 * [onDark] = true  → caja blanco semi-transparente sobre fondo teal (splash, headers).
 */
@Composable
fun TaMonogram(
    size: Dp = 64.dp,
    cornerRadius: Dp = 16.dp,
    onDark: Boolean = false,
) {
    val boxColor = if (onDark) SurfaceWhite.copy(alpha = 0.18f) else TealPrimary
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .background(boxColor, RoundedCornerShape(cornerRadius)),
    ) {
        Text(
            text  = "Ta",
            style = TextStyle(
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.Bold,
                fontSize   = (size.value * 0.42f).sp,
                color      = SurfaceWhite,
            ),
        )
    }
}

/**
 * Wordmark completo: "Tu" en teal + "aliado" en carbón, Poppins SemiBold.
 */
@Composable
fun TualiadoWordmark(
    fontSize: TextUnit = 28.sp,
    onDark: Boolean = false,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text  = "Tu",
            style = TextStyle(
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize   = fontSize,
                color      = if (onDark) SurfaceWhite else TealPrimary,
            ),
        )
        Text(
            text  = "aliado",
            style = TextStyle(
                fontFamily = PoppinsFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize   = fontSize,
                color      = if (onDark) SurfaceWhite.copy(alpha = 0.9f) else CarbonText,
            ),
        )
    }
}
