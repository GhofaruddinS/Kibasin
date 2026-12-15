package com.example.kibasin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.data.settings.SettingsRepository
import com.example.kibasin.domain.HasilMK
import com.example.kibasin.domain.IpsCalculator
import com.example.kibasin.domain.SemesterLogic
import com.example.kibasin.domain.StatusMK
import com.example.kibasin.domain.TitikTren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatistikUiState(
    val semester: Int = 1,
    val daftarSemester: List<Int> = emptyList(),
    val hasil: List<HasilMK> = emptyList(),
    val jumlahStatus: Map<StatusMK, Int> = emptyMap(),
    val tren: List<TitikTren> = emptyList(),
    val ipsProyeksi: Double? = null,
    val ipsEstimasi: Double? = null
)

class StatistikViewModel(
    repo: KibasinRepository,
    setelan: SettingsRepository
) : ViewModel() {

    private val semesterDipilih = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<StatistikUiState> =
        combine(repo.hasilSemua, setelan.settings, semesterDipilih, repo.daftarSemester) { semua, s, smt, ada ->
            val aktif = smt ?: SemesterLogic.tentukanAktif(ada, s.semesterAktif)
            val hasil = semua.filter { it.mataKuliah.semester == aktif }.sortedBy { it.mataKuliah.nama }
            StatistikUiState(
                semester = aktif,
                daftarSemester = (ada + aktif).distinct().sorted(),
                hasil = hasil,
                jumlahStatus = hasil.groupingBy { it.status }.eachCount(),
                tren = semua.map { it.mataKuliah.semester }.distinct().sorted().map { n ->
                    val perSemester = semua.filter { it.mataKuliah.semester == n }
                    TitikTren(n, IpsCalculator.proyeksi(perSemester), IpsCalculator.estimasi(perSemester))
                },
                ipsProyeksi = IpsCalculator.proyeksi(hasil),
                ipsEstimasi = IpsCalculator.estimasi(hasil)
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatistikUiState())

    fun pilihSemester(s: Int) {
        semesterDipilih.value = s
    }
}
