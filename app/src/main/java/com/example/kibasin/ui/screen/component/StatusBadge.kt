package com.example.kibasin.ui.screen.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.kibasin.domain.StatusMK
import com.example.kibasin.ui.theme.kibas

@Composable
fun StatusMK.warna(): Color {
    val k = MaterialTheme.kibas
    return when (this) {
        StatusMK.AMAN -> k.aman
        StatusMK.WASPADA -> k.waspada
        StatusMK.HARUS_DIKIBAS -> k.kibas
        StatusMK.TIDAK_REALISTIS -> k.tidakRealistis
        StatusMK.TERKIBAS -> k.selesai
        StatusMK.BELUM_TERCAPAI -> k.tidakRealistis
        StatusMK.BELUM_DIATUR -> k.belumDiatur
    }
}

@Composable
fun StatusBadge(status: StatusMK, modifier: Modifier = Modifier) {
    val warna = status.warna()
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(warna.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(warna)
        )
        Text(status.label, color = warna, style = MaterialTheme.typography.labelMedium)
    }
}
