package com.example.kibasin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.domain.HasilMK
import com.example.kibasin.domain.StatusMK
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class FilterStatus(val label: String) {
    SEMUA("Semua"),
    AMAN("Aman"),
    WASPADA("Waspada"),
    HARUS_DIKIBAS("Harus Dikibas"),
    TIDAK_REALISTIS("Tidak Realistis"),
    SELESAI("Selesai");

    fun cocok(s: StatusMK): Boolean = when (this) {
        SEMUA -> true
        AMAN -> s == StatusMK.AMAN
        WASPADA -> s == StatusMK.WASPADA
        HARUS_DIKIBAS -> s == StatusMK.HARUS_DIKIBAS
        TIDAK_REALISTIS -> s == StatusMK.TIDAK_REALISTIS
        SELESAI -> s.selesai
    }
}

data class DaftarUiState(
    val query: String = "",
    val semester: Int? = null,
    val status: FilterStatus = FilterStatus.SEMUA,
    val daftarSemester: List<Int> = emptyList(),
    val item: List<HasilMK> = emptyList(),
    val totalSemua: Int = 0
)

class DaftarViewModel(repo: KibasinRepository) : ViewModel() {

    private val query = MutableStateFlow("")
    private val semester = MutableStateFlow<Int?>(null)
    private val status = MutableStateFlow(FilterStatus.SEMUA)

    val uiState: StateFlow<DaftarUiState> =
        combine(repo.hasilSemua, query, semester, status, repo.daftarSemester) { semua, q, smt, st, daftar ->
            val kataKunci = q.trim()
            DaftarUiState(
                query = q,
                semester = smt,
                status = st,
                daftarSemester = daftar,
                totalSemua = semua.size,
                item = semua.filter { h ->
                    (smt == null || h.mataKuliah.semester == smt) &&
                        st.cocok(h.status) &&
                        (kataKunci.isEmpty() ||
                            h.mataKuliah.nama.contains(kataKunci, ignoreCase = true) ||
                            h.mataKuliah.dosen.contains(kataKunci, ignoreCase = true))
                }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DaftarUiState())

    fun ubahQuery(q: String) { query.value = q }
    fun pilihSemester(s: Int?) { semester.value = s }
    fun pilihStatus(s: FilterStatus) { status.value = s }
}
