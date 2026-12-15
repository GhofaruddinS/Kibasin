package com.example.kibasin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.auth.AuthRepository
import com.example.kibasin.data.remote.Kutipan
import com.example.kibasin.data.remote.KutipanRepository
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.data.settings.SettingsRepository
import com.example.kibasin.domain.HasilMK
import com.example.kibasin.domain.IpsCalculator
import com.example.kibasin.domain.ReminderLogic
import com.example.kibasin.domain.SemesterLogic
import com.example.kibasin.domain.StatusMK
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class UjianMendatang(val hasil: HasilMK, val hariLagi: Long)

data class HomeUiState(
    val memuat: Boolean = true,
    val semesterAktif: Int = 1,
    val daftarSemester: List<Int> = emptyList(),
    val hasil: List<HasilMK> = emptyList(),
    val ipsProyeksi: Double? = null,
    val ipsEstimasi: Double? = null,
    val totalSks: Int = 0,
    val jumlahAman: Int = 0,
    val jumlahWaspada: Int = 0,
    val jumlahKibas: Int = 0,
    val prioritas: List<HasilMK> = emptyList(),
    val ujian: List<UjianMendatang> = emptyList()
)

data class KutipanUiState(val kutipan: Kutipan? = null, val memuat: Boolean = false)

class HomeViewModel(
    private val repo: KibasinRepository,
    private val setelan: SettingsRepository,
    private val kutipanRepo: KutipanRepository,
    auth: AuthRepository
) : ViewModel() {

    val namaPengguna: StateFlow<String?> = auth.pengguna
        .map { it?.nama }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), auth.penggunaSaatIni()?.nama)

    private val _kutipan = MutableStateFlow(KutipanUiState(kutipanRepo.terakhir()))
    val kutipan: StateFlow<KutipanUiState> = _kutipan

    init {
        // Kutipan yang sudah dimuat di sesi ini dipakai ulang supaya tidak memanggil API tiap buka Beranda.
        if (kutipanRepo.terakhir() == null) muatKutipan()
    }

    fun muatKutipan() {
        if (_kutipan.value.memuat) return
        _kutipan.value = _kutipan.value.copy(memuat = true)
        viewModelScope.launch {
            val baru = kutipanRepo.ambil()
            _kutipan.value = KutipanUiState(baru, memuat = false)
        }
    }

    val uiState: StateFlow<HomeUiState> =
        combine(repo.hasilSemua, setelan.settings, repo.daftarSemester) { semua, s, semesterAda ->
            val aktif = SemesterLogic.tentukanAktif(semesterAda, s.semesterAktif)
            val hasil = semua.filter { it.mataKuliah.semester == aktif }.sortedBy { it.mataKuliah.nama }
            val status = hasil.groupingBy { it.status }.eachCount()
            HomeUiState(
                memuat = false,
                semesterAktif = aktif,
                daftarSemester = (semesterAda + aktif).distinct().sorted(),
                hasil = hasil,
                ipsProyeksi = IpsCalculator.proyeksi(hasil),
                ipsEstimasi = IpsCalculator.estimasi(hasil),
                totalSks = hasil.sumOf { it.sks },
                jumlahAman = (status[StatusMK.AMAN] ?: 0) + (status[StatusMK.TERKIBAS] ?: 0),
                jumlahWaspada = status[StatusMK.WASPADA] ?: 0,
                jumlahKibas = (status[StatusMK.HARUS_DIKIBAS] ?: 0) + (status[StatusMK.TIDAK_REALISTIS] ?: 0),
                prioritas = hasil.filter { it.status.perluPerhatian }
                    .sortedByDescending { it.nilaiMinimal ?: 0.0 }
                    .take(3),
                ujian = hasil
                    .filter { !it.status.selesai && it.mataKuliah.tanggalUjian != null }
                    .map { UjianMendatang(it, ReminderLogic.hariMenuju(it.mataKuliah.tanggalUjian!!)) }
                    .filter { it.hariLagi in 0..14 }
                    .sortedBy { it.hariLagi }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Menambah semester ke daftar dan langsung menjadikannya semester aktif. */
    fun tambahSemester(semester: Int) {
        viewModelScope.launch {
            repo.tambahSemester(semester)
            setelan.setSemesterAktif(semester)
        }
    }

    fun pilihSemester(semester: Int) {
        viewModelScope.launch { setelan.setSemesterAktif(semester) }
    }

    fun isiDataContoh() {
        viewModelScope.launch { repo.isiDataContoh(uiState.value.semesterAktif) }
    }
}
