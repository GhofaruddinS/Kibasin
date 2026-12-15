@file:OptIn(ExperimentalLayoutApi::class)

package com.example.kibasin.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.domain.HasilMK
import com.example.kibasin.domain.Huruf
import com.example.kibasin.domain.ReminderLogic
import com.example.kibasin.domain.Skenario
import com.example.kibasin.domain.StatusMK
import com.example.kibasin.ui.screen.component.ConfirmDialog
import com.example.kibasin.ui.screen.component.GradientButton
import com.example.kibasin.ui.screen.component.KibasChip
import com.example.kibasin.ui.screen.component.SectionTitle
import com.example.kibasin.ui.screen.component.StatusBadge
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.screen.component.warna
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.util.Format
import com.example.kibasin.viewmodel.DetailState
import com.example.kibasin.viewmodel.DetailViewModel
import com.example.kibasin.viewmodel.VmFactory

private class DialogKomponen(val komponen: KomponenNilai?)

@Composable
fun DetailScreen(id: Long, onKembali: () -> Unit, onUbah: (Long) -> Unit) {
    val app = LocalContext.current.applicationContext as KibasinApp
    val vm: DetailViewModel = viewModel(
        key = "detail_$id",
        factory = VmFactory.of { DetailViewModel(id, app.repository) }
    )
    val state by vm.state.collectAsStateWithLifecycle()

    when (val s = state) {
        DetailState.Memuat -> Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }

        DetailState.TidakAda -> LaunchedEffect(Unit) { onKembali() }
        is DetailState.Ada -> DetailIsi(s.hasil, vm, onKembali, onUbah)
    }
}

@Composable
private fun DetailIsi(
    h: HasilMK,
    vm: DetailViewModel,
    onKembali: () -> Unit,
    onUbah: (Long) -> Unit
) {
    val k = MaterialTheme.kibas
    val mk = h.mataKuliah
    var dialog by remember { mutableStateOf<DialogKomponen?>(null) }
    var hapusMk by remember { mutableStateOf(false) }
    var hapusKomponen by remember { mutableStateOf<KomponenNilai?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            WaveHeader(bawah = 36.dp) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = k.onHeader)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { onUbah(mk.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah", tint = k.onHeader)
                    }
                    IconButton(onClick = { hapusMk = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = k.onHeader)
                    }
                }
                Text(mk.nama, style = MaterialTheme.typography.headlineSmall, color = k.onHeader)
                Text(
                    buildString {
                        append("${mk.sks} SKS  •  Semester ${mk.semester}")
                        if (mk.dosen.isNotBlank()) append("  •  ${mk.dosen}")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = k.onHeader
                )
                mk.tanggalUjian?.let {
                    val hari = ReminderLogic.hariMenuju(it)
                    val ket = when {
                        h.status.selesai -> ""
                        hari == 0L -> "  (hari ini)"
                        hari > 0 -> "  (H-$hari)"
                        else -> "  (sudah lewat)"
                    }
                    Text("EAS: ${Format.tanggal(it)}$ket", style = MaterialTheme.typography.labelMedium, color = k.onHeader)
                }
            }
        }

        item { HasilCard(h, onTurunkan = vm::ubahTarget, modifier = Modifier.padding(horizontal = 16.dp)) }

        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Target nilai akhir", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Huruf.pilihanTarget.forEach { huruf ->
                        KibasChip(
                            "${huruf.label} (≥ ${Format.nilai(huruf.batasBawah)})",
                            terpilih = h.target == huruf,
                            onClick = { vm.ubahTarget(huruf) }
                        )
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                SectionTitle("Komponen Nilai")
                val kurang = 100.0 - h.bobotTotal
                if (h.komponen.isNotEmpty()) {
                    if (kurang > 1e-6) {
                        Text(
                            "Total bobot ${Format.nilai(h.bobotTotal)}% — kurang ${Format.nilai(kurang)}%",
                            color = k.waspada,
                            style = MaterialTheme.typography.labelMedium
                        )
                    } else {
                        Text("Total bobot ${Format.nilai(h.bobotTotal)}%", color = k.aman, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (h.komponen.isEmpty()) {
            item {
                Text(
                    "Belum ada komponen. Tambahkan komponen sesuai RPS (misalnya Tugas, Quiz, ETS, EAS) beserta bobotnya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            val butuhKomponen = h.skenario?.butuhDicari ?: h.nilaiMinimal
            items(h.komponen, key = { it.id }) { komp ->
                KomponenRow(
                    komp,
                    butuh = butuhKomponen,
                    onUbah = { dialog = DialogKomponen(komp) },
                    onHapus = { hapusKomponen = komp },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        item {
            GradientButton(
                "Tambah Komponen",
                onClick = { dialog = DialogKomponen(null) },
                icon = Icons.Default.Add,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
            )
        }
    }

    dialog?.let { d ->
        val bobotLain = h.komponen.filter { it.id != d.komponen?.id }.sumOf { it.bobot }
        KomponenDialog(
            awal = d.komponen,
            bobotMaks = (100.0 - bobotLain).coerceAtLeast(0.0),
            onSimpan = { nama, bobot, nilai, perkiraan ->
                vm.simpanKomponen(d.komponen?.id ?: 0L, nama, bobot, nilai, perkiraan)
                dialog = null
            },
            onTutup = { dialog = null }
        )
    }

    if (hapusMk) {
        ConfirmDialog(
            judul = "Hapus mata kuliah?",
            pesan = "${mk.nama} beserta semua komponen nilainya akan dihapus.",
            teksYa = "Hapus",
            onYa = { hapusMk = false; vm.hapusMataKuliah() },
            onBatal = { hapusMk = false }
        )
    }
    hapusKomponen?.let { komp ->
        ConfirmDialog(
            judul = "Hapus komponen?",
            pesan = "Komponen ${komp.nama} akan dihapus dan nilai dihitung ulang.",
            teksYa = "Hapus",
            onYa = { vm.hapusKomponen(komp.id); hapusKomponen = null },
            onBatal = { hapusKomponen = null }
        )
    }
}

@Composable
private fun HasilCard(h: HasilMK, onTurunkan: (Huruf) -> Unit, modifier: Modifier = Modifier) {
    val warna = h.status.warna()
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, warna.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(h.status)
                Spacer(Modifier.weight(1f))
                Text(
                    "Target ${h.target.label} (≥ ${Format.nilai(h.targetAngka)})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            val butuh = h.nilaiMinimal
            when {
                h.status == StatusMK.BELUM_DIATUR -> Unit
                butuh != null -> {
                    Text("Nilai minimal yang dibutuhkan", style = MaterialTheme.typography.labelMedium)
                    Text(
                        if (butuh <= 0.0) "Aman!" else "≥ ${Format.nilai(butuh)}",
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = warna
                    )
                    Text(
                        if (butuh <= 0.0) "Berapa pun nilai komponen sisa, targetmu tetap tercapai."
                        else "rata-rata di ${h.namaSisa.joinToString(", ").ifEmpty { "komponen tersisa" }} " +
                            "(${Format.nilai(h.bobotSisa)}% dari bobot)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    Text("Nilai akhir", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${Format.nilai(h.nilaiSaatIni)}  (${h.hurufSaatIni?.label})",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = warna
                    )
                }
            }

            if (h.komponen.isNotEmpty()) {
                LinearProgressIndicator(
                    progress = { (h.nilaiSaatIni / h.targetAngka).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = warna,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Mini("Poin terkumpul", Format.nilai(h.nilaiSaatIni))
                    Mini("Rata-rata keluar", h.rataTerisi?.let { Format.nilai(it) } ?: "–")
                    Mini("Bobot keluar", "${Format.nilai(h.bobotTerisi)}%")
                }
            }

            h.skenario?.let { SkenarioBox(h, it) }

            Text(saran(h), style = MaterialTheme.typography.bodyMedium)

            if (h.status == StatusMK.TIDAK_REALISTIS) {
                OutlinedButton(onClick = { onTurunkan(h.hurufProyeksi) }) {
                    Text("Turunkan target ke ${h.hurufProyeksi.label}")
                }
            }
        }
    }
}

@Composable
private fun Mini(label: String, nilai: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(nilai, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun saran(h: HasilMK): String = when (h.status) {
    StatusMK.AMAN -> "Aman. Pertahankan ritme belajarmu."
    StatusMK.WASPADA -> "Waspada. Kamu perlu nilai di atas rata-rata sekarang, mulai cicil belajar dari hari ini."
    StatusMK.HARUS_DIKIBAS -> "Harus dikibas! Butuh nilai nyaris sempurna, jadikan prioritas utama."
    StatusMK.TIDAK_REALISTIS ->
        "Target ${h.target.label} sudah di luar jangkauan. Nilai maksimal yang masih mungkin: ${h.hurufProyeksi.label}."
    StatusMK.TERKIBAS -> "Berhasil dikibas! Targetmu tercapai."
    StatusMK.BELUM_TERCAPAI -> "Semua nilai sudah keluar, tapi target belum tercapai."
    StatusMK.BELUM_DIATUR -> "Tambahkan komponen nilai (Tugas, Quiz, ETS, EAS) beserta bobotnya."
}

@Composable
private fun SkenarioBox(h: HasilMK, sk: Skenario) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Skenario perkiraanmu", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
        val butuh = sk.butuhDicari
        if (butuh != null) {
            val nama = sk.komponenDicari.joinToString(", ").ifEmpty { "komponen lain" }
            Text(
                when {
                    butuh <= 0.0 -> "Kalau perkiraanmu benar, target ${h.target.label} sudah aman."
                    butuh > 100.0 -> "Kalau perkiraanmu benar, kamu butuh ${Format.nilai(butuh)} di $nama. " +
                        "Lebih dari 100, jadi perkiraanmu di komponen lain perlu dinaikkan."
                    else -> "Kalau perkiraanmu benar, kamu perlu minimal ${Format.nilai(butuh)} di $nama."
                },
                style = MaterialTheme.typography.bodyMedium
            )
        } else if (sk.proyeksiNilai != null) {
            val tercapai = sk.proyeksiNilai + 1e-6 >= h.targetAngka
            Text(
                "Perkiraan nilai akhir ${Format.nilai(sk.proyeksiNilai)} (${sk.proyeksiHuruf?.label}). " +
                    if (tercapai) "Target ${h.target.label} tercapai." else "Belum mencapai target ${h.target.label}.",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun KomponenRow(
    komp: KomponenNilai,
    butuh: Double?,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val k = MaterialTheme.kibas
    val bentuk = RoundedCornerShape(16.dp)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(bentuk)
            .clickable(onClick = onUbah),
        shape = bentuk,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(komp.nama, style = MaterialTheme.typography.titleSmall)
                Text(
                    "Bobot ${Format.nilai(komp.bobot)}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                when {
                    komp.nilai != null -> {
                        Text(
                            Format.nilai(komp.nilai),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text("nilai", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    komp.perkiraan != null -> {
                        Text(
                            Format.nilai(komp.perkiraan),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text("perkiraan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    butuh != null && butuh > 0.0 -> {
                        Text(
                            "≥ ${Format.nilai(butuh)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (butuh > 100.0) k.kibas else k.waspada
                        )
                        Text("dibutuhkan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    butuh != null -> Text("Aman", style = MaterialTheme.typography.titleSmall, color = k.aman)
                    else -> Text(
                        "Belum ada",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onUbah) { Icon(Icons.Default.Edit, contentDescription = "Ubah ${komp.nama}") }
            IconButton(onClick = onHapus) { Icon(Icons.Default.Delete, contentDescription = "Hapus ${komp.nama}") }
        }
    }
}

@Composable
private fun KomponenDialog(
    awal: KomponenNilai?,
    bobotMaks: Double,
    onSimpan: (nama: String, bobot: Double, nilai: Double?, perkiraan: Double?) -> Unit,
    onTutup: () -> Unit
) {
    var nama by remember { mutableStateOf(awal?.nama ?: "") }
    var bobot by remember { mutableStateOf(awal?.bobot?.let { Format.nilai(it) } ?: "") }
    var nilai by remember { mutableStateOf(awal?.nilai?.let { Format.nilai(it) } ?: "") }
    var perkiraan by remember { mutableStateOf(awal?.perkiraan?.let { Format.nilai(it) } ?: "") }
    var sudahCoba by remember { mutableStateOf(false) }

    val bobotAngka = Format.parseAngka(bobot)
    val nilaiAngka = Format.parseAngka(nilai)
    val perkiraanAngka = Format.parseAngka(perkiraan)
    val errNama = sudahCoba && nama.isBlank()
    val errBobot = sudahCoba && (bobotAngka == null || bobotAngka <= 0.0 || bobotAngka > bobotMaks + 1e-6)
    val errNilai = sudahCoba && nilai.isNotBlank() && (nilaiAngka == null || nilaiAngka < 0.0 || nilaiAngka > 100.0)
    val perkiraanDipakai = nilai.isBlank()
    val errPerkiraan = sudahCoba && perkiraanDipakai && perkiraan.isNotBlank() &&
        (perkiraanAngka == null || perkiraanAngka < 0.0 || perkiraanAngka > 100.0)

    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(if (awal == null) "Tambah Komponen" else "Nilai dan Bobot") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (awal == null) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Tugas", "Quiz", "ETS", "EAS", "Proyek", "Praktikum").forEach { saran ->
                            AssistChip(onClick = { nama = saran }, label = { Text(saran) })
                        }
                    }
                }
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama komponen") },
                    singleLine = true,
                    isError = errNama,
                    supportingText = if (errNama) ({ Text("Nama tidak boleh kosong") }) else null
                )
                OutlinedTextField(
                    value = bobot,
                    onValueChange = { bobot = it },
                    label = { Text("Bobot (%) sesuai RPS") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = errBobot,
                    supportingText = {
                        Text(
                            if (errBobot) "Isi lebih dari 0 sampai ${Format.nilai(bobotMaks)}"
                            else "Sisa bobot yang tersedia: ${Format.nilai(bobotMaks)}%"
                        )
                    }
                )
                OutlinedTextField(
                    value = nilai,
                    onValueChange = { nilai = it },
                    label = { Text("Nilai yang sudah keluar") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = errNilai,
                    supportingText = {
                        Text(if (errNilai) "Isi angka 0 sampai 100" else "Kosongkan kalau belum keluar")
                    }
                )
                if (perkiraanDipakai) {
                    OutlinedTextField(
                        value = perkiraan,
                        onValueChange = { perkiraan = it },
                        label = { Text("Perkiraan nilai (opsional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        isError = errPerkiraan,
                        supportingText = {
                            Text(
                                if (errPerkiraan) "Isi angka 0 sampai 100"
                                else "Tebakanmu untuk komponen ini. Nilai minimal komponen lain dihitung ulang."
                            )
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                sudahCoba = true
                val bobotOk = bobotAngka != null && bobotAngka > 0.0 && bobotAngka <= bobotMaks + 1e-6
                val nilaiOk = nilai.isBlank() || (nilaiAngka != null && nilaiAngka in 0.0..100.0)
                val perkiraanOk = !perkiraanDipakai || perkiraan.isBlank() ||
                    (perkiraanAngka != null && perkiraanAngka in 0.0..100.0)
                if (nama.isNotBlank() && bobotOk && nilaiOk && perkiraanOk) {
                    onSimpan(
                        nama,
                        bobotAngka!!,
                        if (nilai.isBlank()) null else nilaiAngka,
                        if (perkiraanDipakai && perkiraan.isNotBlank()) perkiraanAngka else null
                    )
                }
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onTutup) { Text("Batal") } }
    )
}
