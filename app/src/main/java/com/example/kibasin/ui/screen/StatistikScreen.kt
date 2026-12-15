package com.example.kibasin.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.ui.screen.component.BarItem
import com.example.kibasin.ui.screen.component.EmptyState
import com.example.kibasin.ui.screen.component.GroupedBarChart
import com.example.kibasin.ui.screen.component.SemesterChips
import com.example.kibasin.ui.screen.component.StatBox
import com.example.kibasin.ui.screen.component.StatusDonut
import com.example.kibasin.ui.screen.component.TrenIpsChart
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.util.Format
import com.example.kibasin.viewmodel.StatistikViewModel
import com.example.kibasin.viewmodel.VmFactory

@Composable
fun StatistikScreen() {
    val app = LocalContext.current.applicationContext as KibasinApp
    val vm: StatistikViewModel = viewModel(
        factory = VmFactory.of { StatistikViewModel(app.repository, app.settingsRepository) }
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val k = MaterialTheme.kibas

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            WaveHeader(bawah = 36.dp) {
                Text("Statistik", style = MaterialTheme.typography.headlineMedium, color = k.onHeader)
                Text(
                    "Perkembangan nilai dibanding target.",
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

        if (state.hasil.isEmpty()) {
            item {
                EmptyState(
                    judul = "Belum ada data",
                    keterangan = "Statistik muncul setelah ada mata kuliah di semester ${state.semester}."
                )
            }
        } else {
            item {
                Row(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox(state.ipsProyeksi?.let { Format.ips(it) } ?: "–", "IPS proyeksi", Modifier.weight(1f))
                    StatBox(state.ipsEstimasi?.let { Format.ips(it) } ?: "–", "IPS estimasi", Modifier.weight(1f))
                    StatBox("${state.hasil.sumOf { it.sks }}", "Total SKS", Modifier.weight(1f))
                }
            }
            item {
                KartuGrafik("Nilai saat ini vs target (semester ${state.semester})") {
                    GroupedBarChart(
                        state.hasil.map {
                            BarItem(it.mataKuliah.nama, it.nilaiSaatIni, it.targetAngka)
                        }
                    )
                }
            }
            item {
                KartuGrafik("Sebaran status") { StatusDonut(state.jumlahStatus) }
            }
            item {
                KartuGrafik("Tren IPS per semester") { TrenIpsChart(state.tren) }
            }
        }
    }
}

@Composable
private fun KartuGrafik(judul: String, isi: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
            isi()
        }
    }
}
