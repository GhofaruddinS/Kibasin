package com.example.kibasin.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.ui.screen.component.DialogTambahSemester
import com.example.kibasin.ui.screen.component.EmptyState
import com.example.kibasin.ui.screen.component.GradientButton
import com.example.kibasin.ui.screen.component.IpsGauge
import com.example.kibasin.ui.screen.component.KutipanCard
import com.example.kibasin.ui.screen.component.MataKuliahCard
import com.example.kibasin.ui.screen.component.SectionTitle
import com.example.kibasin.ui.screen.component.SemesterChips
import com.example.kibasin.ui.screen.component.StatBox
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.util.Format
import com.example.kibasin.viewmodel.HomeViewModel
import com.example.kibasin.viewmodel.VmFactory

@Composable
fun HomeScreen(
    onBukaDetail: (Long) -> Unit,
    onTambah: () -> Unit,
    onBukaDaftar: () -> Unit,
    onBukaPengaturan: () -> Unit
) {
    val app = LocalContext.current.applicationContext as KibasinApp
    val vm: HomeViewModel = viewModel(
        factory = VmFactory.of {
            HomeViewModel(app.repository, app.settingsRepository, app.kutipanRepository, app.authRepository)
        }
    )
    val state by vm.uiState.collectAsStateWithLifecycle()
    val kutipan by vm.kutipan.collectAsStateWithLifecycle()
    val namaPengguna by vm.namaPengguna.collectAsStateWithLifecycle()
    val k = MaterialTheme.kibas
    var dialogSemester by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            WaveHeader(bawah = 36.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            namaPengguna?.let { "Halo, $it!" } ?: "Halo!",
                            style = MaterialTheme.typography.titleMedium,
                            color = k.onHeader,
                            maxLines = 1
                        )
                        Text("Kibasin", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = k.onHeader)
                        Text(
                            "Semester depan? Nggak. Kibasin sekarang.",
                            style = MaterialTheme.typography.bodySmall,
                            color = k.onHeader
                        )
                    }
                    IconButton(onClick = onBukaPengaturan) {
                        Icon(Icons.Default.Settings, contentDescription = "Pengaturan", tint = k.onHeader)
                    }
                }
                Spacer(Modifier.height(14.dp))
                SemesterChips(
                    semester = state.daftarSemester,
                    terpilih = state.semesterAktif,
                    onPilih = { it?.let(vm::pilihSemester) },
                    diHeader = true,
                    onTambah = { dialogSemester = true }
                )
            }
        }

        item {
            KutipanCard(
                state = kutipan,
                onMuatUlang = vm::muatKutipan,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        if (!state.memuat && state.hasil.isEmpty()) {
            item {
                EmptyState(
                    judul = "Belum ada mata kuliah di semester ${state.semesterAktif}",
                    keterangan = "Tambahkan mata kuliah beserta komponen nilainya, atau isi data contoh untuk melihat cara kerjanya."
                ) {
                    GradientButton("Tambah Mata Kuliah", onClick = onTambah, icon = Icons.Default.Add)
                    OutlinedButton(onClick = { dialogSemester = true }) { Text("Atur semester saya") }
                    OutlinedButton(onClick = vm::isiDataContoh) { Text("Isi data contoh") }
                }
            }
        } else if (state.hasil.isNotEmpty()) {
            // Ringkasan IPS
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
                        IpsGauge(state.ipsProyeksi)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Semester ${state.semesterAktif}", style = MaterialTheme.typography.titleMedium)
                            RingkasBaris("IPS estimasi saat ini", state.ipsEstimasi?.let { Format.ips(it) } ?: "–")
                            RingkasBaris("Total SKS", "${state.totalSks}")
                            RingkasBaris("Mata kuliah", "${state.hasil.size}")
                        }
                    }
                }
            }

            // Hitung status
            item {
                Row(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox("${state.jumlahAman}", "Aman", Modifier.weight(1f), k.aman)
                    StatBox("${state.jumlahWaspada}", "Waspada", Modifier.weight(1f), k.waspada)
                    StatBox("${state.jumlahKibas}", "Harus Dikibas", Modifier.weight(1f), k.kibas)
                }
            }

            // Prioritas
            if (state.prioritas.isNotEmpty()) {
                item {
                    SectionTitle(
                        "Prioritas Dikibas",
                        Modifier.padding(horizontal = 16.dp)
                    ) { TextButton(onClick = onBukaDaftar) { Text("Lihat semua") } }
                }
                items(state.prioritas, key = { it.mataKuliah.id }) { h ->
                    MataKuliahCard(
                        h,
                        onClick = { onBukaDetail(h.mataKuliah.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // EAS terdekat
            if (state.ujian.isNotEmpty()) {
                item { SectionTitle("EAS Terdekat", Modifier.padding(horizontal = 16.dp)) }
                items(state.ujian, key = { "ujian-${it.hasil.mataKuliah.id}" }) { u ->
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onBukaDetail(u.hasil.mataKuliah.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Column(Modifier.weight(1f)) {
                                Text(u.hasil.mataKuliah.nama, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    Format.tanggal(u.hasil.mataKuliah.tanggalUjian!!),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                if (u.hariLagi == 0L) "Hari ini" else "H-${u.hariLagi}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            if (state.prioritas.isEmpty()) {
                item {
                    EmptyState(
                        judul = "Semua aman",
                        keterangan = "Tidak ada mata kuliah yang perlu dikibas mendadak. Tetap pantau tiap ada nilai baru."
                    )
                }
            }
        }
    }

    DialogSemesterHome(
        tampil = dialogSemester,
        sudahAda = state.daftarSemester,
        nomorAwal = state.semesterAktif,
        onSimpan = { vm.tambahSemester(it); dialogSemester = false },
        onBatal = { dialogSemester = false }
    )
}

@Composable
private fun DialogSemesterHome(
    tampil: Boolean,
    sudahAda: List<Int>,
    nomorAwal: Int,
    onSimpan: (Int) -> Unit,
    onBatal: () -> Unit
) {
    if (tampil) DialogTambahSemester(sudahAda, nomorAwal, onSimpan, onBatal)
}

@Composable
private fun RingkasBaris(label: String, nilai: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(nilai, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
    }
}
