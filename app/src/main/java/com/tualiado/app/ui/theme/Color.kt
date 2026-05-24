package com.tualiado.app.ui.theme

import androidx.compose.ui.graphics.Color

// ── Marca Tualiado (colores exactos del PROJECT_BRIEF.md) ─────────────────────
val TealPrimary    = Color(0xFF0A7E6A)   // PRIMARY — headers, botones, íconos activos
val TealLight      = Color(0xFF0D9B82)   // Gradientes, hover states
val TealDark       = Color(0xFF055A4A)   // Gradiente oscuro en headers
val AmberSecondary = Color(0xFFE8A838)   // SECONDARY — badges, estrellas, acentos

// ── Neutros ───────────────────────────────────────────────────────────────────
val CarbonText     = Color(0xFF1E2A2D)   // Texto principal, títulos
val AppBackground  = Color(0xFFF0F5F3)   // Fondo general (NO blanco puro)
val GreenSoft      = Color(0xFFE6F5F1)   // Fondo de cards, badges secundarios
val SurfaceWhite   = Color(0xFFFFFFFF)   // Cards elevadas, texto sobre fondos oscuros
val DividerGray    = Color(0xFFD1D5DB)   // Bordes de inputs, divisores
val TextSecondary  = Color(0xFF6B7280)   // Texto secundario, placeholders
val TextHint       = Color(0xFF9CA3AF)   // Hints, ejemplos, texto muy sutil

// ── Estado ────────────────────────────────────────────────────────────────────
val ErrorRed       = Color(0xFFE24B4A)   // Errores, alertas
val SuccessGreen   = Color(0xFF22C55E)   // Confirmaciones, estados positivos
val WarningAmber   = Color(0xFFF57C00)   // Advertencias

// ── Botón deshabilitado: TealPrimary al 60% sobre AppBackground (#F0F5F3) ────
// Opaco para evitar el "verde claro" que da alpha sobre fondo claro
val TealDisabled   = Color(0xFF66ADA0)
