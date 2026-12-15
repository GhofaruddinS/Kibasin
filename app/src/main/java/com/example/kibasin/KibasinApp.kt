package com.example.kibasin

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.example.kibasin.data.auth.AuthRepository
import com.example.kibasin.data.cloud.CloudBackupRepository
import com.example.kibasin.data.local.database.KibasinDatabase
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.data.remote.KutipanRepository
import com.example.kibasin.data.settings.SettingsRepository
import com.example.kibasin.notification.NotificationHelper

/** Application: tempat sederhana menyimpan singleton (database, repository). */
class KibasinApp : Application() {

    lateinit var repository: KibasinRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var authRepository: AuthRepository
        private set
    lateinit var kutipanRepository: KutipanRepository
        private set
    lateinit var cloudBackup: CloudBackupRepository
        private set

    override fun onCreate() {
        super.onCreate()
        authRepository = AuthRepository(this)
        // Data dipisah per akun: repository hanya membaca dan menulis data milik akun yang sedang masuk.
        repository = KibasinRepository(
            db = KibasinDatabase.get(this),
            pemilikFlow = authRepository.pengguna.map { it?.uid.orEmpty() },
            pemilikSaatIni = { authRepository.penggunaSaatIni()?.uid.orEmpty() }
        )
        settingsRepository = SettingsRepository(this)
        kutipanRepository = KutipanRepository.buat()
        cloudBackup = CloudBackupRepository(authRepository, repository)
        NotificationHelper.buatChannel(this)

        // Akun pertama yang masuk setelah pembaruan ini mewarisi data lama di perangkat.
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            authRepository.pengguna.collect { akun -> akun?.let { repository.klaimDataLama(it.uid) } }
        }
    }
}
