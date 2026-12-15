package com.example.kibasin.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.auth.AkunPengguna
import com.example.kibasin.data.auth.AuthRepository
import com.example.kibasin.data.cloud.CloudBackupRepository
import com.example.kibasin.data.cloud.CloudException
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.data.settings.AppSettings
import com.example.kibasin.data.settings.SettingsRepository
import com.example.kibasin.data.settings.ThemeMode
import com.example.kibasin.domain.PesanPengingat
import com.example.kibasin.domain.ReminderLogic
import com.example.kibasin.domain.SemesterLogic
import com.example.kibasin.notification.NotificationHelper
import com.example.kibasin.notification.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PengaturanViewModel(
    private val appContext: Context,
    private val repo: KibasinRepository,
    private val setelan: SettingsRepository,
    private val auth: AuthRepository,
    private val cloud: CloudBackupRepository
) : ViewModel() {

    /** Pesan hasil cadangkan/pulihkan terakhir dan penanda sedang bekerja. */
    val pesanCloud = MutableStateFlow<String?>(null)
    val sibukCloud = MutableStateFlow(false)

    fun cadangkan() = jalankanCloud { "Berhasil mencadangkan ${cloud.cadangkan()} mata kuliah ke cloud." }
    fun pulihkan() = jalankanCloud { "Berhasil memulihkan ${cloud.pulihkan()} mata kuliah dari cloud." }

    private fun jalankanCloud(blok: suspend () -> String) {
        if (sibukCloud.value) return
        sibukCloud.value = true
        pesanCloud.value = null
        viewModelScope.launch {
            pesanCloud.value = try {
                blok()
            } catch (e: CloudException) {
                e.message
            } finally {
                sibukCloud.value = false
            }
        }
    }

    val authTersedia: Boolean get() = auth.tersedia

    val akun: StateFlow<AkunPengguna?> = auth.pengguna
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), auth.penggunaSaatIni())

    fun keluar() = auth.keluar()

    val settings: StateFlow<AppSettings> = setelan.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    /** Daftar semester yang punya data, untuk memilih semester aktif. */
    val daftarSemester: StateFlow<List<Int>> = repo.daftarSemester
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun ubahTema(mode: ThemeMode) {
        viewModelScope.launch { setelan.setThemeMode(mode) }
    }

    fun tambahSemester(semester: Int) {
        viewModelScope.launch {
            repo.tambahSemester(semester)
            setelan.setSemesterAktif(semester)
        }
    }

    fun ubahSemesterAktif(semester: Int) {
        viewModelScope.launch { setelan.setSemesterAktif(semester) }
    }

    fun aturPengingat(aktif: Boolean) {
        viewModelScope.launch {
            setelan.setReminderEnabled(aktif)
            val s = setelan.settings.first()
            if (aktif) ReminderScheduler.jadwalkan(appContext, s.reminderHour, s.reminderMinute)
            else ReminderScheduler.batalkan(appContext)
        }
    }

    fun aturJam(jam: Int, menit: Int) {
        viewModelScope.launch {
            setelan.setReminderTime(jam, menit)
            if (setelan.settings.first().reminderEnabled) ReminderScheduler.jadwalkan(appContext, jam, menit)
        }
    }

    /** Notifikasi percobaan: berguna untuk demo tanpa menunggu jadwal harian. */
    fun kirimNotifikasiTes() {
        viewModelScope.launch {
            val s = setelan.settings.first()
            val semua = repo.snapshot()
            val semester = if (s.semesterAktif > 0) s.semesterAktif else semua.maxOfOrNull { it.mataKuliah.semester }
            val pesan = ReminderLogic.susun(semua.filter { it.mataKuliah.semester == semester })
                ?: PesanPengingat("Kibasin", "Semua mata kuliah aman. Tetap semangat, kibas terus!")
            NotificationHelper.tampilkan(appContext, pesan)
        }
    }

    fun isiDataContoh() {
        viewModelScope.launch {
            val s = setelan.settings.first()
            repo.isiDataContoh(SemesterLogic.tentukanAktif(repo.daftarSemester.first(), s.semesterAktif))
        }
    }

    fun hapusSemuaData() {
        viewModelScope.launch { repo.hapusSemua() }
    }
}
