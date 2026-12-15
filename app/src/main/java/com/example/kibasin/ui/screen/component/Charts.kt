package com.example.kibasin.ui.screen.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kibasin.domain.StatusMK
import com.example.kibasin.domain.TitikTren
import com.example.kibasin.util.Format

// ---------------------------------------------------------------- Gauge (cincin IPS)

@Composable
fun IpsGauge(
    nilai: Double?,
    modifier: Modifier = Modifier,
    ukuran: Dp = 128.dp,
    label: String = "IPS proyeksi"
) {
    val progres by animateFloatAsState(
        targetValue = (((nilai ?: 0.0) / 4.0).toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(900),
        label = "gauge"
    )
    val track = MaterialTheme.colorScheme.surfaceVariant
    val warna = MaterialTheme.colorScheme.primary
    Box(modifier.size(ukuran), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val tebal = 14.dp.toPx()
            val topLeft = Offset(tebal / 2, tebal / 2)
            val arc = Size(size.width - tebal, size.height - tebal)
            drawArc(track, -90f, 360f, false, topLeft, arc, style = Stroke(tebal))
            drawArc(warna, -90f, 360f * progres, false, topLeft, arc, style = Stroke(tebal, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                nilai?.let { Format.ips(it) } ?: "–",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// ---------------------------------------------------------------- Bar chart: nilai saat ini vs target

data class BarItem(val label: String, val nilai: Double, val target: Double)

@Composable
fun GroupedBarChart(
    item: List<BarItem>,
    modifier: Modifier = Modifier,
    tinggi: Dp = 180.dp
) {
    val warnaNilai = MaterialTheme.colorScheme.primary
    val warnaTarget = MaterialTheme.colorScheme.secondary
    Column(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Legenda(warnaNilai, "Nilai saat ini")
            Legenda(warnaTarget, "Target")
        }
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item.forEach { b ->
                Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        Modifier.height(tinggi),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Batang(b.nilai, warnaNilai, tinggi)
                        Batang(b.target, warnaTarget, tinggi)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        b.label,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun Batang(nilai: Double, warna: Color, tinggiMaks: Dp) {
    val pecahan by animateFloatAsState(
        targetValue = (nilai / 100.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(800),
        label = "batang"
    )
    val area = tinggiMaks - 16.dp
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
        Text(Format.nilai(nilai), fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            Modifier
                .width(26.dp)
                .height((area * pecahan).coerceAtLeast(2.dp))
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(warna)
        )
    }
}

@Composable
private fun Legenda(warna: Color, teks: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(warna)
        )
        Text(teks, style = MaterialTheme.typography.labelMedium)
    }
}

// ---------------------------------------------------------------- Donut: sebaran status

@Composable
fun StatusDonut(jumlah: Map<StatusMK, Int>, modifier: Modifier = Modifier) {
    val data = StatusMK.entries.mapNotNull { s -> jumlah[s]?.takeIf { it > 0 }?.let { s to it } }
    val warna = data.map { (s, _) -> s to s.warna() }.toMap()
    val total = data.sumOf { it.second }
    val track = MaterialTheme.colorScheme.surfaceVariant

    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        Box(Modifier.size(128.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val tebal = 22.dp.toPx()
                val topLeft = Offset(tebal / 2, tebal / 2)
                val arc = Size(size.width - tebal, size.height - tebal)
                if (total == 0) {
                    drawArc(track, 0f, 360f, false, topLeft, arc, style = Stroke(tebal))
                } else {
                    var mulai = -90f
                    data.forEach { (s, n) ->
                        val sapuan = 360f * n / total
                        val celah = if (data.size > 1) 2f else 0f
                        drawArc(
                            warna.getValue(s), mulai, sapuan - celah, false, topLeft, arc,
                            style = Stroke(tebal)
                        )
                        mulai += sapuan
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$total", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Text("mata kuliah", style = MaterialTheme.typography.labelSmall)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (data.isEmpty()) Text("Belum ada data", style = MaterialTheme.typography.bodySmall)
            data.forEach { (s, n) -> Legenda(warna.getValue(s), "${s.label}: $n") }
        }
    }
}

// ---------------------------------------------------------------- Garis: tren IPS per semester

@Composable
fun TrenIpsChart(titik: List<TitikTren>, modifier: Modifier = Modifier, tinggi: Dp = 160.dp) {
    val warnaProyeksi = MaterialTheme.colorScheme.secondary
    val warnaEstimasi = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant

    Column(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Legenda(warnaProyeksi, "IPS proyeksi")
            Legenda(warnaEstimasi, "IPS estimasi")
        }
        Spacer(Modifier.height(10.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(tinggi)
        ) {
            val n = titik.size
            if (n == 0) return@Canvas
            val atas = 8.dp.toPx()
            val area = size.height - atas * 2
            fun y(v: Double) = (atas + area * (1f - (v / 4.0).toFloat().coerceIn(0f, 1f)))
            fun x(i: Int) = size.width * (i + 0.5f) / n

            for (garis in 0..4) {
                val gy = y(garis.toDouble())
                drawLine(grid, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1.dp.toPx())
            }
            fun gambar(ambil: (TitikTren) -> Double?, warna: Color) {
                var sebelumnya: Offset? = null
                titik.forEachIndexed { i, t ->
                    val v = ambil(t)
                    if (v == null) {
                        sebelumnya = null
                    } else {
                        val p = Offset(x(i), y(v))
                        sebelumnya?.let { drawLine(warna, it, p, strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round) }
                        drawCircle(warna, 5.dp.toPx(), p)
                        sebelumnya = p
                    }
                }
            }
            gambar({ it.estimasi }, warnaEstimasi)
            gambar({ it.proyeksi }, warnaProyeksi)
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            titik.forEach {
                Text(
                    "Smt ${it.semester}",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Text(
            "Skala 0 - 4",
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
