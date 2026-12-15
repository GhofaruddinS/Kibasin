package com.example.kibasin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Warna tambahan di luar skema Material (header gradien, warna status, tombol). */
@Immutable
data class KibasinColors(
    val headerTop: Color,
    val headerBottom: Color,
    val onHeader: Color,
    val buttonStart: Color,
    val buttonEnd: Color,
    val onButton: Color,
    val aman: Color,
    val waspada: Color,
    val kibas: Color,
    val tidakRealistis: Color,
    val selesai: Color,
    val belumDiatur: Color
)

val LightKibasinColors = KibasinColors(
    headerTop = Color(0xFFFFEB66),
    headerBottom = Color(0xFFFFC93C),
    onHeader = Color(0xFF2A2618),
    buttonStart = Color(0xFFFFE95C),
    buttonEnd = Color(0xFFD9E021),
    onButton = Color(0xFF2A2618),
    aman = Color(0xFF1E7F4A),
    waspada = Color(0xFFB26A00),
    kibas = Color(0xFFC62828),
    tidakRealistis = Color(0xFF5F6368),
    selesai = Color(0xFF5B3FBF),
    belumDiatur = Color(0xFF6B6B6B)
)

val DarkKibasinColors = KibasinColors(
    headerTop = Color(0xFF7A5F00),
    headerBottom = Color(0xFF453500),
    onHeader = Color(0xFFFFF3C4),
    buttonStart = Color(0xFFFFD43B),
    buttonEnd = Color(0xFFC8D01E),
    onButton = Color(0xFF2A2618),
    aman = Color(0xFF5ED28B),
    waspada = Color(0xFFFFB74D),
    kibas = Color(0xFFFF7A7A),
    tidakRealistis = Color(0xFFB0B4BA),
    selesai = Color(0xFFC6B6FF),
    belumDiatur = Color(0xFFBDBDBD)
)

val LocalKibasinColors = staticCompositionLocalOf { LightKibasinColors }

val MaterialTheme.kibas: KibasinColors
    @Composable
    @ReadOnlyComposable
    get() = LocalKibasinColors.current
