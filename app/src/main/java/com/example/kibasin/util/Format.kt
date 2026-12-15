package com.example.kibasin.util

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Format angka dan tanggal bergaya Indonesia (koma desimal). */
object Format {
    private val LOCALE: Locale = Locale.forLanguageTag("id-ID")

    /** Maksimal 2 desimal, nol di belakang koma dibuang: 66,25 | 66 */
    fun nilai(v: Double): String {
        val s = String.format(LOCALE, "%.2f", v)
        return if (s.contains(',')) s.trimEnd('0').trimEnd(',') else s
    }

    /** Selalu 2 desimal: 3,50 */
    fun ips(v: Double): String = String.format(LOCALE, "%.2f", v)

    /** Tanggal EAS disimpan sebagai UTC midnight (hasil DatePicker). */
    fun tanggal(epochMillis: Long): String =
        DateTimeFormatter.ofPattern("d MMM yyyy", LOCALE)
            .format(Instant.ofEpochMilli(epochMillis).atZone(ZoneOffset.UTC))

    /** Menerima "66,5" maupun "66.5". */
    fun parseAngka(teks: String): Double? = teks.trim().replace(',', '.').toDoubleOrNull()
}
