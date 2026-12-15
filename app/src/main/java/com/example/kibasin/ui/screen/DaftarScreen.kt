package com.example.kibasin.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import com.example.kibasin.ui.screen.component.EmptyState
import com.example.kibasin.ui.screen.component.GradientButton
import com.example.kibasin.ui.screen.component.KibasChip
import com.example.kibasin.ui.screen.component.MataKuliahCard
import com.example.kibasin.ui.screen.component.SearchPill
import com.example.kibasin.ui.screen.component.SemesterChips
import com.example.kibasin.ui.screen.component.WaveHeader
import com.example.kibasin.ui.theme.kibas
import com.example.kibasin.viewmodel.DaftarViewModel
import com.example.kibasin.viewmodel.FilterStatus
import com.example.kibasin.viewmodel.VmFactory

@Composable
fun DaftarScreen(onBukaDetail: (Long) -> Unit, onTambah: () -> Unit) {
    val app = LocalContext.current.applicationContext as KibasinApp
    val vm: DaftarViewModel = viewModel(factory = VmFactory.of { DaftarViewModel(app.repository) })
    val state by vm.uiState.collectAsStateWithLifecycle()
    val k = MaterialTheme.kibas

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                WaveHeader(bawah = 36.dp) {
                    Text("Mata Kuliah", style = MaterialTheme.typography.headlineMedium, color = k.onHeader)
                    Text(
                        "${state.item.size} dari ${state.totalSemua} mata kuliah",
                        style = MaterialTheme.typography.bodySmall,
                        color = k.onHeader
                    )
                    Spacer(Modifier.height(12.dp))
                    SearchPill(state.query, vm::ubahQuery)
                }
            }
            item {
                Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SemesterChips(
                        semester = state.daftarSemester,
                        terpilih = state.semester,
                        onPilih = vm::pilihSemester,
                        semuaLabel = "Semua"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(FilterStatus.entries.toList()) { f ->
                            KibasChip(f.label, state.status == f, { vm.pilihStatus(f) })
                        }
                    }
                }
            }

            if (state.item.isEmpty()) {
                item {
                    if (state.totalSemua == 0) {
                        EmptyState(
                            judul = "Belum ada mata kuliah",
                            keterangan = "Mulai dengan menambahkan mata kuliah semester ini."
                        ) {
                            GradientButton("Tambah Mata Kuliah", onClick = onTambah, icon = Icons.Default.Add)
                        }
                    } else {
                        EmptyState(
                            judul = "Tidak ditemukan",
                            keterangan = "Coba ubah kata kunci atau filter semester dan status."
                        )
                    }
                }
            } else {
                items(state.item, key = { it.mataKuliah.id }) { h ->
                    MataKuliahCard(
                        h,
                        onClick = { onBukaDetail(h.mataKuliah.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onTambah,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Tambah") }
        )
    }
}
