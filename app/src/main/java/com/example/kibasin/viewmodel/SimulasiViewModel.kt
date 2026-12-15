package com.example.kibasin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.data.settings.SettingsRepository
import com.example.kibasin.domain.GradeCalculator
import com.example.kibasin.domain.HasilMK
import com.example.kibasin.domain.Huruf
import com.example.kibasin.domain.IpsCalculator
import com.example.kibasin.domain.SemesterLogic
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Satu baris simulasi: [asli] memakai target tersimpan, [simulasi] memakai huruf yang sedang dicoba. */
data class BarisSimulasi(
    val asli: HasilMK,
    val pilihan: Huruf,
    val simulasi: HasilMK
) {
    val terkunci: Boolean get() = asli.status.selesai
}

data class SimulasiUiState(
    val semester: Int = 1,
    val daftarSemester: List<Int> = emptyList(),
    val baris: List<BarisSimulasi> = emptyList(),
    val ipsTarget: Double? = null,
    val ipsSimulasi: Double? = null,
    val adaPerubahan: Boolean = false
)

class SimulasiViewModel(
    repo: KibasinRepository,
    setelan: SettingsRepository
) : ViewModel() {

    private val pilihan = MutableStateFlow<Map<Long, Huruf>>(emptyMap())
    private val semesterDipilih = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<SimulasiUiState> =
        combine(repo.hasilSemua, setelan.settings, pilihan, semesterDipilih, repo.daftarSemester) { semua, s, pil, smt, ada ->
            val aktif = smt ?: SemesterLogic.tentukanAktif(ada, s.semesterAktif)
            val hasil = semua.filter { it.mataKuliah.semester == aktif }.sortedBy { it.mataKuliah.nama }

            val baris = hasil.map { h ->
                val huruf = pil[h.mataKuliah.id] ?: h.target
                val sim = if (h.status.selesai) h else GradeCalculator.hitung(h.mataKuliah, h.komponen, huruf)
                BarisSimulasi(h, huruf, sim)
            }
            // IPS memakai huruf yang dipilih (what-if), nilai akhir untuk mata kuliah yang sudah selesai
            val ipsSim = IpsCalculator.ips(baris.map { it.asli.sks to (if (it.terkunci) it.asli.hurufProyeksi else it.pilihan) })
            val ipsTarget = IpsCalculator.ips(baris.map { it.asli.sks to (if (it.terkunci) it.asli.hurufProyeksi else it.asli.target) })
            SimulasiUiState(
                semester = aktif,
                daftarSemester = (ada + aktif).distinct().sorted(),
                baris = baris,
                ipsTarget = ipsTarget,
                ipsSimulasi = ipsSim,
                adaPerubahan = baris.any { !it.terkunci && it.pilihan != it.asli.target }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SimulasiUiState())

    fun pilihSemester(s: Int) {
        semesterDipilih.value = s
        pilihan.value = emptyMap()
    }

    fun pilihHuruf(idMk: Long, huruf: Huruf) {
        pilihan.value = pilihan.value + (idMk to huruf)
    }

    fun reset() {
        pilihan.value = emptyMap()
    }
}
