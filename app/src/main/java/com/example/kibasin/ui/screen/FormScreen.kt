@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.example.kibasin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kibasin.KibasinApp
import com.example.kibasin.domain.Huruf
import com.example.kibasin.ui.screen.component.GradientButton
import com.example.kibasin.ui.screen.component.KibasChip
import com.example.kibasin.ui.screen.component.StepperField
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.viewmodel.KomponenInput
import com.example.kibasin.util.Format
import com.example.kibasin.viewmodel.FormViewModel
import com.example.kibasin.viewmodel.VmFactory

/** id = 0 untuk tambah baru, selain itu ubah. [onSelesai] menerima id mata kuliah yang tersimpan. */
@Composable
fun FormScreen(id: Long, onKembali: () -> Unit, onSelesai: (Long) -> Unit) {
    val app = LocalContext.current.applicationContext as KibasinApp
    val vm: FormViewModel = viewModel(
        key = "form_$id",
        factory = VmFactory.of { FormViewModel(id, app.repository, app.settingsRepository) }
    )
    val k = MaterialTheme.kibas
    var tampilTanggal by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        WaveHeader(bawah = 36.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onKembali) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = k.onHeader)
                }
            }
            Text(
                if (vm.modeUbah) "Ubah Mata Kuliah" else "Tambah Mata Kuliah",
                style = MaterialTheme.typography.headlineMedium,
                color = k.onHeader
            )
        }

        Column(
            Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = vm.nama,
                onValueChange = { vm.nama = it; vm.namaKosong = false },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nama mata kuliah") },
                singleLine = true,
                isError = vm.namaKosong,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                supportingText = if (vm.namaKosong) ({ Text("Nama mata kuliah wajib diisi") }) else null
            )
            OutlinedTextField(
                value = vm.dosen,
                onValueChange = { vm.dosen = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Dosen pengampu (opsional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            StepperField("SKS", vm.sks, { vm.sks = it }, 1..6)
            StepperField("Semester", vm.semester, { vm.semester = it }, 1..14)

            Text("Target nilai akhir", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Huruf.pilihanTarget.forEach { huruf ->
                    KibasChip(
                        "${huruf.label} (≥ ${Format.nilai(huruf.batasBawah)})",
                        terpilih = vm.target == huruf,
                        onClick = { vm.target = huruf }
                    )
                }
            }

            Text("Tanggal EAS (untuk pengingat)", style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { tampilTanggal = true }) {
                    Icon(Icons.Default.DateRange, contentDescription = null)
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text(vm.tanggalUjian?.let { Format.tanggal(it) } ?: "Pilih tanggal")
                }
                if (vm.tanggalUjian != null) {
                    IconButton(onClick = { vm.tanggalUjian = null }) {
                        Icon(Icons.Default.Close, contentDescription = "Hapus tanggal")
                    }
                }
            }

            if (!vm.modeUbah) {
                BagianKomponen(vm)
            } else {
                Text(
                    "Komponen nilai dan bobotnya diubah lewat layar detail mata kuliah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            GradientButton(
                "Simpan",
                onClick = { vm.simpan(onSelesai) },
                icon = Icons.Default.Check,
                enabled = !vm.memuat,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (tampilTanggal) {
        val st = rememberDatePickerState(initialSelectedDateMillis = vm.tanggalUjian)
        DatePickerDialog(
            onDismissRequest = { tampilTanggal = false },
            confirmButton = {
                TextButton(onClick = {
                    st.selectedDateMillis?.let { vm.tanggalUjian = it }
                    tampilTanggal = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { tampilTanggal = false }) { Text("Batal") } }
        ) { DatePicker(state = st) }
    }
}


/** Input komponen penilaian dan bobotnya, sesuai RPS dosen. Total bobot harus 100%. */
@Composable
private fun BagianKomponen(vm: FormViewModel) {
    val k = MaterialTheme.kibas
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Komponen penilaian dan bobot", style = MaterialTheme.typography.titleSmall)
        Text(
            "Isi sesuai RPS dari dosen mata kuliah ini. Nama dan bobot bebas diubah, total harus 100%.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        vm.komponen.forEach { item ->
            BarisKomponen(
                item = item,
                tampilkanError = vm.sudahCoba,
                bisaDihapus = vm.komponen.size > 1,
                onHapus = { vm.hapusKomponen(item.key) }
            )
        }

        TextButton(onClick = vm::tambahKomponen) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("Tambah komponen lain")
        }

        val total = vm.totalBobot
        val warna = when {
            vm.bobotPas -> k.aman
            vm.sudahCoba -> MaterialTheme.colorScheme.error
            else -> k.waspada
        }
        Text(
            when {
                vm.bobotPas -> "Total bobot ${Format.nilai(total)}%  ✓"
                total > 100.0 -> "Total bobot ${Format.nilai(total)}%, kelebihan ${Format.nilai(total - 100.0)}%"
                else -> "Total bobot ${Format.nilai(total)}%, kurang ${Format.nilai(100.0 - total)}%"
            },
            color = warna,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun BarisKomponen(
    item: KomponenInput,
    tampilkanError: Boolean,
    bisaDihapus: Boolean,
    onHapus: () -> Unit
) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = item.nama,
            onValueChange = { item.nama = it },
            modifier = Modifier.weight(1.5f),
            label = { Text("Komponen") },
            singleLine = true,
            isError = tampilkanError && !item.namaValid,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )
        OutlinedTextField(
            value = item.bobot,
            onValueChange = { item.bobot = it },
            modifier = Modifier.weight(1f),
            label = { Text("Bobot %") },
            singleLine = true,
            isError = tampilkanError && !item.bobotValid,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
        )
        IconButton(onClick = onHapus, enabled = bisaDihapus, modifier = Modifier.padding(top = 4.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Hapus komponen")
        }
    }
}
