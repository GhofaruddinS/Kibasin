package com.example.kibasin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.data.settings.SettingsRepository
import com.example.kibasin.domain.RingkasanIpk
import com.example.kibasin.domain.RingkasanSemester
import com.example.kibasin.domain.RiwayatCalculator
import com.example.kibasin.domain.SemesterLogic
import com.example.kibasin.domain.TitikTren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RiwayatUiState(
    val memuat: Boolean = true,
    val semester: List<RingkasanSemester> = emptyList(),
    val ipk: RingkasanIpk = RingkasanIpk(0, null, null),
    val tren: List<TitikTren> = emptyList(),
    val aktif: Int = 1
)

class RiwayatViewModel(
    private val repo: KibasinRepository,
    private val setelan: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<RiwayatUiState> =
        combine(repo.hasilSemua, repo.daftarSemester, setelan.settings) { semua, daftar, s ->
            val ringkasan = RiwayatCalculator.susun(semua, daftar)
            RiwayatUiState(
                memuat = false,
                semester = ringkasan.sortedByDescending { it.semester },
                ipk = RiwayatCalculator.ipk(semua),
                tren = RiwayatCalculator.tren(ringkasan),
                aktif = SemesterLogic.tentukanAktif(daftar, s.semesterAktif)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RiwayatUiState())

    val pesan = MutableStateFlow<String?>(null)

    fun tambahSemester(nomor: Int) {
        viewModelScope.launch {
            repo.tambahSemester(nomor)
            setelan.setSemesterAktif(nomor)
            pesan.value = "Semester $nomor ditambahkan dan dijadikan semester aktif."
        }
    }

    fun jadikanAktif(nomor: Int) {
        viewModelScope.launch { setelan.setSemesterAktif(nomor) }
    }

    fun hapusSemester(nomor: Int) {
        viewModelScope.launch {
            pesan.value = if (repo.hapusSemesterKosong(nomor)) "Semester $nomor dihapus dari daftar."
            else "Semester $nomor masih punya mata kuliah, hapus mata kuliahnya dulu."
        }
    }

    fun pesanDibaca() {
        pesan.value = null
    }
}
