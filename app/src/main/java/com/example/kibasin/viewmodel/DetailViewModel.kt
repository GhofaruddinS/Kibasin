package com.example.kibasin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.domain.HasilMK
import com.example.kibasin.domain.Huruf
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailState {
    data object Memuat : DetailState
    data object TidakAda : DetailState
    data class Ada(val hasil: HasilMK) : DetailState
}

class DetailViewModel(
    private val id: Long,
    private val repo: KibasinRepository
) : ViewModel() {

    val state: StateFlow<DetailState> = repo.observeHasil(id)
        .map { if (it == null) DetailState.TidakAda else DetailState.Ada(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailState.Memuat)

    private fun saatIni(): HasilMK? = (state.value as? DetailState.Ada)?.hasil

    fun ubahTarget(huruf: Huruf) {
        val mk = saatIni()?.mataKuliah ?: return
        viewModelScope.launch { repo.simpanMataKuliah(mk.copy(targetHuruf = huruf.label)) }
    }

    /** Perkiraan hanya berlaku selama nilai belum keluar, jadi dikosongkan kalau nilai diisi. */
    fun simpanKomponen(idKomponen: Long, nama: String, bobot: Double, nilai: Double?, perkiraan: Double?) {
        viewModelScope.launch {
            repo.simpanKomponen(
                KomponenNilai(
                    id = idKomponen,
                    mataKuliahId = id,
                    nama = nama.trim(),
                    bobot = bobot,
                    nilai = nilai,
                    perkiraan = if (nilai == null) perkiraan else null
                )
            )
        }
    }

    fun hapusKomponen(idKomponen: Long) {
        viewModelScope.launch { repo.hapusKomponen(idKomponen) }
    }

    /** Setelah dihapus, [state] menjadi TidakAda dan layar menutup dirinya sendiri. */
    fun hapusMataKuliah() {
        viewModelScope.launch { repo.hapusMataKuliah(id) }
    }
}
