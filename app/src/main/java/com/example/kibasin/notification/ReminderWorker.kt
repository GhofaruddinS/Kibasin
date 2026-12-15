package com.example.kibasin.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.kibasin.KibasinApp
import com.example.kibasin.domain.ReminderLogic
import com.example.kibasin.domain.SemesterLogic
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** Dijalankan tiap hari pada jam pilihan pengguna. Hanya menampilkan notifikasi kalau ada yang perlu diingatkan. */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as KibasinApp
        val setelan = app.settingsRepository.settings.first()
        val semuaHasil = app.repository.snapshot()
        val semester = SemesterLogic.tentukanAktif(app.repository.daftarSemester.first(), setelan.semesterAktif)
        val hasil = semuaHasil.filter { it.mataKuliah.semester == semester }

        ReminderLogic.susun(hasil)?.let { NotificationHelper.tampilkan(applicationContext, it) }
        return Result.success()
    }
}

object ReminderScheduler {
    private const val NAMA_KERJA = "kibasin_pengingat_harian"

    fun jadwalkan(context: Context, jam: Int, menit: Int) {
        val sekarang = LocalDateTime.now()
        var target = sekarang.withHour(jam).withMinute(menit).withSecond(0).withNano(0)
        if (!target.isAfter(sekarang)) target = target.plusDays(1)
        val tunda = Duration.between(sekarang, target).toMillis()

        val permintaan = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(tunda, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(NAMA_KERJA, ExistingPeriodicWorkPolicy.UPDATE, permintaan)
    }

    fun batalkan(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(NAMA_KERJA)
    }
}
