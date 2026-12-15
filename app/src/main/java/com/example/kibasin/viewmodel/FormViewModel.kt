package com.example.kibasin.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.data.settings.SettingsRepository
import com.example.kibasin.domain.Huruf
import com.example.kibasin.domain.SemesterLogic
import com.example.kibasin.util.Format
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

/** Satu baris isian komponen di form. Teks disimpan apa adanya supaya mudah divalidasi. */
class KomponenInput(val key: Int, nama: String, bobot: String = "") {
    var nama by mutableStateOf(nama)
    var bobot by mutableStateOf(bobot)

    val bobotAngka: Double? get() = Format.parseAngka(bobot)
    val namaValid: Boolean get() = nama.isNotBlank()
    val bobotValid: Boolean get() = bobotAngka?.let { it > 0.0 && it <= 100.0 } ?: false
}

/** State form tambah/ubah mata kuliah. id = 0 berarti tambah baru. */
class FormViewModel(
    private val id: Long,
    private val repo: KibasinRepository,
    private val setelan: SettingsRepository
) : ViewModel() {

    val modeUbah: Boolean = id != 0L

    var nama by mutableStateOf("")
    var dosen by mutableStateOf("")
    var sks by mutableStateOf(3)
    var semester by mutableStateOf(1)
    var target by mutableStateOf(Huruf.A)
    var tanggalUjian by mutableStateOf<Long?>(null)
    var namaKosong by mutableStateOf(false)
    var sudahCoba by mutableStateOf(false)
    var memuat by mutableStateOf(true)
        private set

    // Komponen penilaian (hanya saat tambah baru). Bobot dikosongkan: isi sesuai RPS dosen.
    private var kunciBerikut = 0
    val komponen = mutableStateListOf<KomponenInput>().apply {
        listOf("Tugas", "Quiz", "ETS", "EAS").forEach { add(KomponenInput(kunciBerikut++, it)) }
    }

    val totalBobot: Double get() = komponen.sumOf { it.bobotAngka ?: 0.0 }
    val bobotPas: Boolean get() = abs(totalBobot - 100.0) < 0.01

    init {
        viewModelScope.launch {
            if (modeUbah) {
                repo.getMataKuliah(id)?.let {
                    nama = it.nama
                    dosen = it.dosen
                    sks = it.sks
                    semester = it.semester
                    target = Huruf.dari(it.targetHuruf)
                    tanggalUjian = it.tanggalUjian
                }
            } else {
                semester = SemesterLogic.tentukanAktif(
                    repo.daftarSemester.first(),
                    setelan.settings.first().semesterAktif
                )
            }
            memuat = false
        }
    }

    fun tambahKomponen() {
        komponen.add(KomponenInput(kunciBerikut++, ""))
    }

    fun hapusKomponen(key: Int) {
        if (komponen.size > 1) komponen.removeAll { it.key == key }
    }

    private fun komponenValid(): Boolean =
        komponen.isNotEmpty() && komponen.all { it.namaValid && it.bobotValid } && bobotPas

    fun simpan(onSelesai: (Long) -> Unit) {
        sudahCoba = true
        namaKosong = nama.isBlank()
        if (namaKosong) return
        if (!modeUbah && !komponenValid()) return

        viewModelScope.launch {
            val mk = MataKuliah(
                id = id,
                nama = nama.trim(),
                sks = sks,
                dosen = dosen.trim(),
                semester = semester,
                targetHuruf = target.label,
                tanggalUjian = tanggalUjian
            )
            val hasilId = if (modeUbah) repo.simpanMataKuliah(mk)
            else repo.tambahMataKuliahBaru(mk, komponen.map { it.nama.trim() to (it.bobotAngka ?: 0.0) })
            onSelesai(hasilId)
        }
    }
}
