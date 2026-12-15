package com.example.kibasin.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kibasin.ui.screen.component.GradientButton
import com.example.kibasin.ui.theme.kibas
import kotlinx.coroutines.delay

/**
 * Layar pembuka: "Kita Balas Semester Depan" -> kata "Depan" dicoret -> "Ini".
 * Tahap 0: kalimat awal. 1: "Depan" dicoret. 2: "Ini" muncul + tombol.
 */
@Composable
fun SplashScreen(onSelesai: () -> Unit) {
    val k = MaterialTheme.kibas
    var tahap by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        delay(900); tahap = 1
        delay(800); tahap = 2
        delay(2200); onSelesai()
    }

    val warnaDepan by animateColorAsState(
        if (tahap >= 1) k.onHeader.copy(alpha = 0.45f) else k.onHeader,
        animationSpec = tween(500), label = "depan"
    )
    val warnaIni by animateColorAsState(
        if (tahap >= 2) MaterialTheme.colorScheme.secondary else k.onHeader.copy(alpha = 0f),
        animationSpec = tween(600), label = "ini"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(k.headerTop, k.headerBottom)))
            .clickable { onSelesai() }
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(
                Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.School,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(64.dp)
                )
            }
            Spacer(Modifier.height(24.dp))
            Text("Kibasin", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = k.onHeader)
            Spacer(Modifier.height(8.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = k.onHeader)) { append("Kita Balas Semester ") }
                    withStyle(
                        SpanStyle(
                            color = warnaDepan,
                            textDecoration = if (tahap >= 1) TextDecoration.LineThrough else TextDecoration.None
                        )
                    ) { append("Depan") }
                    withStyle(SpanStyle(color = warnaIni, fontWeight = FontWeight.ExtraBold)) { append(" Ini") }
                },
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(36.dp))
            Text(
                "Semester depan? Nggak.\nKibasin sekarang.",
                color = k.onHeader,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(32.dp))
            if (tahap >= 2) GradientButton("MULAI", onClick = onSelesai)
        }
    }
}
