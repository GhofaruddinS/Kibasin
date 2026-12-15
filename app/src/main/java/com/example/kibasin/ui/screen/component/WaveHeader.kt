package com.example.kibasin.ui.screen.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.kibasin.ui.theme.kibas

/** Bentuk header dengan tepi bawah bergelombang (mengikuti gaya referensi). */
object WaveShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            lineTo(w, h * 0.80f)
            cubicTo(w * 0.78f, h * 1.00f, w * 0.52f, h * 0.58f, w * 0.28f, h * 0.80f)
            cubicTo(w * 0.17f, h * 0.90f, w * 0.07f, h * 0.90f, 0f, h * 0.84f)
            close()
        }
        return Outline.Generic(path)
    }
}

/** Header kuning bergradien + gelombang. Isi otomatis turun di bawah status bar. */
@Composable
fun WaveHeader(
    modifier: Modifier = Modifier,
    bawah: Dp = 40.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val k = MaterialTheme.kibas
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(WaveShape)
            .background(Brush.verticalGradient(listOf(k.headerTop, k.headerBottom)))
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = bawah),
        content = content
    )
}
