@file:OptIn(ExperimentalLayoutApi::class)

package com.example.kibasin.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.domain.StatusMK
import com.example.kibasin.domain.Huruf
import com.example.kibasin.ui.screen.component.EmptyState
import com.example.kibasin.ui.screen.component.IpsGauge
import com.example.kibasin.ui.screen.component.KibasChip
import com.example.kibasin.ui.screen.component.SemesterChips
import com.example.kibasin.ui.screen.component.StatusBadge
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.screen.component.warna
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.util.Format
import com.example.kibasin.viewmodel.BarisSimulasi
import com.example.kibasin.viewmodel.SimulasiViewModel
import com.example.kibasin.viewmodel.VmFactory
import kotlin.math.abs

@Composable
fun SimulasiScreen() {
    val app = LocalContext.current.applicationContext as KibasinApp
    val vm: SimulasiViewModel = viewModel(
        factory = VmFactory.of { SimulasiViewModel(app.repository, app.settingsRepository) }
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val k = MaterialTheme.kibas

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            WaveHeader(bawah = 36.dp) {
                Text("Simulasi IPS", style = MaterialTheme.typography.headlineMedium, color = k.onHeader)
                Text(
                    "Coba huruf lain per mata kuliah dan lihat dampaknya ke IPS.",
                    style = MaterialTheme.typography.bodySmall,
                    color = k.onHeader
                )
                Spacer(Modifier.height(12.dp))
                SemesterChips(
                    semester = state.daftarSemester,
                    terpilih = state.semester,
                    onPilih = { it?.let(vm::pilihSemester) },
                    diHeader = true
                )
            }
        }

        if (state.baris.isEmpty()) {
            item {
                EmptyState(
                    judul = "Belum ada mata kuliah",
                    keterangan = "Tambahkan mata kuliah di semester ${state.semester} untuk mulai simulasi."
                )
            }
        } else {
            item {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        IpsGauge(state.ipsSimulasi, label = "IPS simulasi")
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("IPS jika semua target tercapai", style = MaterialTheme.typography.labelMedium)
                            Text(
                                state.ipsTarget?.let { Format.ips(it) } ?: "–",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            val selisih = (state.ipsSimulasi ?: 0.0) - (state.ipsTarget ?: 0.0)
                            if (state.adaPerubahan && abs(selisih) >= 0.005) {
                                Text(
                                    (if (selisih > 0) "Naik " else "Turun ") + Format.ips(abs(selisih)) + " dari target",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selisih > 0) k.aman else k.kibas
                                )
                            }
                            if (state.adaPerubahan) {
                                OutlinedButton(onClick = vm::reset) { Text("Reset") }
                            }
                        }
                    }
                }
            }
            items(state.baris, key = { it.asli.mataKuliah.id }) { b ->
                BarisCard(b, onPilih = { vm.pilihHuruf(b.asli.mataKuliah.id, it) }, Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}

@Composable
private fun BarisCard(b: BarisSimulasi, onPilih: (Huruf) -> Unit, modifier: Modifier = Modifier) {
    val sim = b.simulasi
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(b.asli.mataKuliah.nama, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${b.asli.sks} SKS",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (b.terkunci) StatusBadge(b.asli.status)
            }

            if (b.terkunci) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.padding(end = 2.dp))
                    Text(
                        "Nilai akhir ${Format.nilai(b.asli.nilaiSaatIni)} (${b.asli.hurufProyeksi.label}), tidak bisa diubah.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Huruf.pilihanTarget.forEach { huruf ->
                        KibasChip(huruf.label, terpilih = b.pilihan == huruf, onClick = { onPilih(huruf) })
                    }
                }
                val butuh = sim.nilaiMinimal
                val teks = when {
                    sim.status == StatusMK.BELUM_DIATUR -> "Belum ada komponen nilai."
                    butuh == null -> ""
                    butuh <= 0.0 -> "Untuk ${b.pilihan.label}: sudah aman."
                    butuh > 100.0 -> "Untuk ${b.pilihan.label}: butuh ${Format.nilai(butuh)}, tidak realistis."
                    else -> "Untuk ${b.pilihan.label}: butuh ≥ ${Format.nilai(butuh)} di komponen tersisa."
                }
                if (teks.isNotEmpty()) Text(teks, style = MaterialTheme.typography.bodySmall, color = sim.status.warna())
            }
        }
    }
}
