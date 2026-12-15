package com.example.kibasin.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.domain.RingkasanSemester
import com.example.kibasin.ui.screen.component.ConfirmDialog
import com.example.kibasin.ui.screen.component.DialogTambahSemester
import com.example.kibasin.ui.screen.component.EmptyState
import com.example.kibasin.ui.screen.component.GradientButton
import com.example.kibasin.ui.screen.component.KibasChip
import com.example.kibasin.ui.screen.component.SectionTitle
import com.example.kibasin.ui.screen.component.TrenIpsChart
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.util.Format
import com.example.kibasin.viewmodel.RiwayatViewModel
import com.example.kibasin.viewmodel.VmFactory

@Composable
fun RiwayatScreen(onBukaBeranda: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as KibasinApp
    val vm: RiwayatViewModel = viewModel(
        factory = VmFactory.of { RiwayatViewModel(app.repository, app.settingsRepository) }
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val pesan by vm.pesan.collectAsStateWithLifecycle()
    val k = MaterialTheme.kibas

    var dialogTambah by remember { mutableStateOf(false) }
    var hapusSemester by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(pesan) {
        pesan?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            vm.pesanDibaca()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            WaveHeader(bawah = 36.dp) {
                Text("Riwayat Semester", style = MaterialTheme.typography.headlineMedium, color = k.onHeader)
                Text(
                    "IPS tiap semester dan IPK kumulatifmu",
                    style = MaterialTheme.typography.bodySmall,
                    color = k.onHeader
                )
            }
        }

        item {
            GradientButton(
                text = "Tambah semester",
                onClick = { dialogTambah = true },
                icon = Icons.Default.Add,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            )
        }

        if (state.semester.isEmpty() && !state.memuat) {
            item {
                EmptyState(
                    judul = "Belum ada semester",
                    keterangan = "Tambahkan semester yang sedang kamu jalani, lalu isi mata kuliahnya."
                )
            }
        } else {
            item { KartuIpk(state.ipk.totalSks, state.ipk.ipkEstimasi, state.ipk.ipkProyeksi) }

            if (state.tren.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Tren IPS per semester", style = MaterialTheme.typography.titleMedium)
                            TrenIpsChart(state.tren)
                        }
                    }
                }
            }

            item { SectionTitle("Per semester", Modifier.padding(horizontal = 16.dp)) }
            items(state.semester, key = { it.semester }) { r ->
                KartuSemester(
                    r = r,
                    aktif = r.semester == state.aktif,
                    onKlik = { vm.jadikanAktif(r.semester); onBukaBeranda() },
                    onHapus = { hapusSemester = r.semester }
                )
            }
        }
    }

    if (dialogTambah) {
        DialogTambahSemester(
            sudahAda = state.semester.map { it.semester },
            nomorAwal = (state.semester.maxOfOrNull { it.semester } ?: 0) + 1,
            onSimpan = { vm.tambahSemester(it); dialogTambah = false },
            onBatal = { dialogTambah = false }
        )
    }

    hapusSemester?.let { n ->
        ConfirmDialog(
            judul = "Hapus semester $n?",
            pesan = "Semester ini kosong dan hanya dihapus dari daftar. Kamu bisa menambahkannya lagi kapan saja.",
            teksYa = "Hapus",
            onYa = { vm.hapusSemester(n); hapusSemester = null },
            onBatal = { hapusSemester = null }
        )
    }
}

@Composable
private fun KartuIpk(totalSks: Int, estimasi: Double?, proyeksi: Double?) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("IPK kumulatif", style = MaterialTheme.typography.titleMedium)
            Text(
                estimasi?.let { Format.ips(it) } ?: "–",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                "Estimasi dari nilai yang sudah keluar",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Kecil("Proyeksi (target tercapai)", proyeksi?.let { Format.ips(it) } ?: "–")
                Kecil("Total SKS", "$totalSks")
            }
        }
    }
}

@Composable
private fun KartuSemester(r: RingkasanSemester, aktif: Boolean, onKlik: () -> Unit, onHapus: () -> Unit) {
    val k = MaterialTheme.kibas
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onKlik),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            if (aktif) 2.dp else 1.dp,
            if (aktif) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Semester ${r.semester}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (aktif) KibasChip("Aktif", true, {})
                if (r.selesai) KibasChip("Selesai", false, {})
                if (r.kosong) {
                    IconButton(onClick = onHapus) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus semester ${r.semester}")
                    }
                }
            }
            if (r.kosong) {
                Text(
                    "Belum ada mata kuliah. Ketuk untuk menjadikannya semester aktif lalu tambahkan mata kuliah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text(
                            if (r.selesai) "IPS" else "IPS sementara",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            r.ipsUtama?.let { Format.ips(it) } ?: "–",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    if (!r.selesai) Kecil("Proyeksi", r.ipsProyeksi?.let { Format.ips(it) } ?: "–")
                    Kecil("SKS", "${r.totalSks}")
                    Kecil("Mata kuliah", "${r.jumlahMk}")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Aman ${r.jumlahAman}", style = MaterialTheme.typography.labelMedium, color = k.aman)
                    Text("Waspada ${r.jumlahWaspada}", style = MaterialTheme.typography.labelMedium, color = k.waspada)
                    Text("Dikibas ${r.jumlahKibas}", style = MaterialTheme.typography.labelMedium, color = k.kibas)
                }
            }
        }
    }
}

@Composable
private fun Kecil(label: String, nilai: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(nilai, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
    }
}
