@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.kibasin.ui.screen

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.data.settings.ThemeMode
import com.example.kibasin.notification.NotificationHelper
import com.example.kibasin.ui.screen.component.ConfirmDialog
import com.example.kibasin.ui.screen.component.DialogTambahSemester
import com.example.kibasin.ui.screen.component.KibasChip
import com.example.kibasin.ui.screen.component.SemesterChips
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.viewmodel.PengaturanViewModel
import com.example.kibasin.viewmodel.VmFactory

@Composable
fun PengaturanScreen(onKembali: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as KibasinApp
    val vm: PengaturanViewModel = viewModel(
        factory = VmFactory.of { PengaturanViewModel(app, app.repository, app.settingsRepository, app.authRepository, app.cloudBackup) }
    )
    val s by vm.settings.collectAsStateWithLifecycle()
    val daftarSemester by vm.daftarSemester.collectAsStateWithLifecycle()
    val akun by vm.akun.collectAsStateWithLifecycle()
    val pesanCloud by vm.pesanCloud.collectAsStateWithLifecycle()
    val sibukCloud by vm.sibukCloud.collectAsStateWithLifecycle()
    val k = MaterialTheme.kibas

    var dialogJam by remember { mutableStateOf(false) }
    var konfirmasiHapus by remember { mutableStateOf(false) }
    var konfirmasiKeluar by remember { mutableStateOf(false) }
    var dialogSemester by remember { mutableStateOf(false) }
    var konfirmasiPulihkan by remember { mutableStateOf(false) }
    var aksiTertunda by remember { mutableStateOf<(() -> Unit)?>(null) }

    val peluncurIzin = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
        if (diizinkan) aksiTertunda?.invoke()
        else Toast.makeText(context, "Izin notifikasi ditolak. Aktifkan lewat pengaturan sistem.", Toast.LENGTH_LONG).show()
        aksiTertunda = null
    }

    fun denganIzin(aksi: () -> Unit) {
        if (NotificationHelper.punyaIzin(context)) {
            aksi()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            aksiTertunda = aksi
            peluncurIzin.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onKembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = k.onHeader)
                    }
                }
                Text("Pengaturan", style = MaterialTheme.typography.headlineMedium, color = k.onHeader)
            }
        }

        item {
            Kartu("Akun") {
                val a = akun
                if (a != null) {
                    Text(a.nama, style = MaterialTheme.typography.titleSmall)
                    Text(
                        a.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = { konfirmasiKeluar = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Keluar", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Text(
                        if (vm.authTersedia) "Belum masuk."
                        else "Login Firebase belum aktif. Letakkan google-services.json di folder app/ lalu build ulang (lihat README).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (akun != null) {
            item {
                Kartu("Cadangan cloud") {
                    Text(
                        "Simpan data nilaimu ke akun ini di Firebase, lalu pulihkan di HP lain setelah masuk dengan akun yang sama.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = vm::cadangkan,
                        enabled = !sibukCloud,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Cadangkan ke cloud") }
                    OutlinedButton(
                        onClick = { konfirmasiPulihkan = true },
                        enabled = !sibukCloud,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Pulihkan dari cloud") }
                    if (sibukCloud) Text("Memproses...", style = MaterialTheme.typography.bodySmall)
                    pesanCloud?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }

        item {
            Kartu("Tampilan") {
                Text("Tema aplikasi", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        KibasChip(mode.label, s.themeMode == mode, { vm.ubahTema(mode) })
                    }
                }
            }
        }

        item {
            Kartu("Semester aktif") {
                Text(
                    "Semester yang tampil di Beranda, Simulasi, dan Statistik.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SemesterChips(
                    semester = daftarSemester,
                    terpilih = if (s.semesterAktif == 0) null else s.semesterAktif,
                    onPilih = { vm.ubahSemesterAktif(it ?: 0) },
                    semuaLabel = "Otomatis",
                    onTambah = { dialogSemester = true }
                )
            }
        }

        item {
            Kartu("Pengingat") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Pengingat harian", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Ingatkan EAS yang dekat dan mata kuliah yang perlu dikibas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = s.reminderEnabled,
                        onCheckedChange = { aktif ->
                            if (aktif) denganIzin { vm.aturPengingat(true) } else vm.aturPengingat(false)
                        }
                    )
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Jam pengingat", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    OutlinedButton(onClick = { dialogJam = true }) {
                        Text("%02d:%02d".format(s.reminderHour, s.reminderMinute))
                    }
                }
                OutlinedButton(
                    onClick = { denganIzin { vm.kirimNotifikasiTes() } },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null)
                    Text("  Kirim notifikasi tes")
                }
            }
        }

        item {
            Kartu("Data") {
                OutlinedButton(onClick = vm::isiDataContoh, modifier = Modifier.fillMaxWidth()) {
                    Text("Isi data contoh")
                }
                OutlinedButton(
                    onClick = { konfirmasiHapus = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Hapus semua data", color = MaterialTheme.colorScheme.error) }
            }
        }

        item {
            Kartu("Tentang") {
                Text("Kibasin (Kita Balas Semester Ini)", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Versi 1.0. Skala nilai mengikuti acuan ITS: A ≥ 86, AB ≥ 76, B ≥ 66, BC ≥ 61, C ≥ 56, D ≥ 41. " +
                        "Batas bisa diubah di berkas domain/Huruf.kt.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (dialogJam) {
        val st = rememberTimePickerState(initialHour = s.reminderHour, initialMinute = s.reminderMinute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { dialogJam = false },
            text = { TimePicker(state = st) },
            confirmButton = {
                TextButton(onClick = { vm.aturJam(st.hour, st.minute); dialogJam = false }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { dialogJam = false }) { Text("Batal") } }
        )
    }

    if (dialogSemester) {
        DialogTambahSemester(
            sudahAda = daftarSemester,
            nomorAwal = if (s.semesterAktif > 0) s.semesterAktif else (daftarSemester.maxOrNull() ?: 1),
            onSimpan = { vm.tambahSemester(it); dialogSemester = false },
            onBatal = { dialogSemester = false }
        )
    }

    if (konfirmasiPulihkan) {
        ConfirmDialog(
            judul = "Pulihkan dari cloud?",
            pesan = "Semua data di perangkat ini akan diganti dengan cadangan terakhir di cloud. Data lokal yang belum dicadangkan akan hilang.",
            teksYa = "Pulihkan",
            onYa = { konfirmasiPulihkan = false; vm.pulihkan() },
            onBatal = { konfirmasiPulihkan = false }
        )
    }

    if (konfirmasiKeluar) {
        ConfirmDialog(
            judul = "Keluar dari akun?",
            pesan = "Data mata kuliah di perangkat ini tetap tersimpan. Kamu bisa masuk lagi kapan saja.",
            teksYa = "Keluar",
            onYa = { konfirmasiKeluar = false; vm.keluar() },
            onBatal = { konfirmasiKeluar = false }
        )
    }

    if (konfirmasiHapus) {
        ConfirmDialog(
            judul = "Hapus semua data?",
            pesan = "Seluruh mata kuliah dan komponen nilai di semua semester akan dihapus. Tindakan ini tidak bisa dibatalkan.",
            teksYa = "Hapus semua",
            onYa = { vm.hapusSemuaData(); konfirmasiHapus = false },
            onBatal = { konfirmasiHapus = false }
        )
    }
}

@Composable
private fun Kartu(judul: String, isi: @Composable () -> Unit) {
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
