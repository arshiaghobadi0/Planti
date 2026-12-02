package com.arshiaexplains.planti.ui.theme

import androidx.compose.ui.graphics.Color

// Planti Signature Brand Palette (#E68A42 Warm Tangerine)
val PlantiPrimary = Color(0xFFE68A42)
val PlantiPrimaryDark = Color(0xFFC76E28)
val PlantiPrimaryLight = Color(0xFFF3A76A)

// Light Theme — Warm Alabaster & Soft Sand
val LightBackground = Color(0xFFFAF7F2)
val LightSurface = Color(0xFFFAF7F2)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFF6F1EA)
val LightSurfaceContainer = Color(0xFFF0E9DF)
val LightSurfaceContainerHigh = Color(0xFFE9E0D4)
val LightSurfaceContainerHighest = Color(0xFFE0D5C7)
val LightOnBackground = Color(0xFF1D1916)
val LightOnSurface = Color(0xFF1D1916)
val LightOnSurfaceVariant = Color(0xFF6B6058)
val LightOutline = Color(0xFFC7BBB0)
val LightOutlineVariant = Color(0xFFE3D9CE)
val LightPrimaryContainer = Color(0xFFFFE5D0)
val LightOnPrimaryContainer = Color(0xFF3E1D04)
val LightSecondary = Color(0xFF6E5B4B)
val LightSecondaryContainer = Color(0xFFF2E2D4)
val LightOnSecondaryContainer = Color(0xFF281B10)

// Dark Theme — ZedSecure-inspired Deep Charcoal & Warm Obsidian
val DarkBackground = Color(0xFF121214)
val DarkSurface = Color(0xFF121214)
val DarkSurfaceContainerLowest = Color(0xFF0E0E10)
val DarkSurfaceContainerLow = Color(0xFF18181C)
val DarkSurfaceContainer = Color(0xFF1E1E23)
val DarkSurfaceContainerHigh = Color(0xFF26262C)
val DarkSurfaceContainerHighest = Color(0xFF303038)
val DarkOnBackground = Color(0xFFF5F2EE)
val DarkOnSurface = Color(0xFFF5F2EE)
val DarkOnSurfaceVariant = Color(0xFFA8A099)
val DarkOutline = Color(0xFF544F4B)
val DarkOutlineVariant = Color(0xFF2E2D33)
val DarkPrimaryContainer = Color(0xFF4C2B11)
val DarkOnPrimaryContainer = Color(0xFFFFDEC5)
val DarkSecondary = Color(0xFFD4BEA9)
val DarkSecondaryContainer = Color(0xFF342A22)
val DarkOnSecondaryContainer = Color(0xFFF0DFCE)

// Semantic Priority & Status Colors
val SemanticSuccess = Color(0xFF2EA87E)
val SemanticWarning = Color(0xFFE68A42)
val SemanticDanger = Color(0xFFE05263)
val SemanticInfo = Color(0xFF4B84F8)

fun parseHexColorOrDefault(hex: String?, fallback: Color = PlantiPrimary): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        val cleaned = hex.removePrefix("#")
        val parsed = cleaned.toLong(16)
        when (cleaned.length) {
            6 -> Color(0xFF000000 or parsed)
            8 -> Color(parsed)
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}
