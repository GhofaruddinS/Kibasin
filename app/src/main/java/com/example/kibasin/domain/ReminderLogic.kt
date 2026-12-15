package com.example.kibasin.domain

import com.example.kibasin.util.Format
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit

data class PesanPengingat(val judul: String, val isi: String)

/** Logika murni (tanpa Android) untuk menyusun isi notifikasi pengingat. */
object ReminderLogic {

    fun hariMenuju(tanggalUjian: Long, hariIni: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(
            hariIni,
            Instant.ofEpochMilli(tanggalUjian).atZone(ZoneOffset.UTC).toLocalDate()
        )

    fun susun(hasil: List<HasilMK>, hariIni: LocalDate = LocalDate.now()): PesanPengingat? {
        // 1. EAS dalam 7 hari ke depan
        val ujian = hasil
            .filter { !it.status.selesai && it.mataKuliah.tanggalUjian != null }
            .map { it to hariMenuju(it.mataKuliah.tanggalUjian!!, hariIni) }
            .filter { it.second in 0..7 }
            .sortedBy { it.second }
        if (ujian.isNotEmpty()) {
            val (h, hari) = ujian.first()
            val judul = if (hari == 0L) "EAS ${h.mataKuliah.nama} hari ini!"
            else "EAS ${h.mataKuliah.nama} $hari hari lagi"
            var isi = h.nilaiMinimal?.let {
                "Butuh minimal ${Format.nilai(it)} di komponen tersisa untuk target ${h.target.label}."
            } ?: "Semangat, kibas sekarang!"
            if (ujian.size > 1) isi += " (+${ujian.size - 1} ujian lain minggu ini)"
            return PesanPengingat(judul, isi)
        }

        // 2. Mata kuliah yang harus dikibas
        val harus = hasil.filter {
            it.status == StatusMK.HARUS_DIKIBAS || it.status == StatusMK.TIDAK_REALISTIS
        }
        if (harus.isNotEmpty()) {
            return PesanPengingat(
                "${harus.size} mata kuliah harus dikibas",
                harus.take(3).joinToString(", ") { it.mataKuliah.nama }
            )
        }

        // 3. Status waspada
        val waspada = hasil.filter { it.status == StatusMK.WASPADA }
        if (waspada.isNotEmpty()) {
            return PesanPengingat(
                "${waspada.size} mata kuliah berstatus waspada",
                waspada.take(3).joinToString(", ") { it.mataKuliah.nama }
            )
        }
        return null
    }
}
