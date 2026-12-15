package com.example.kibasin.domain

/** IPS = jumlah(mutu x SKS) / jumlah SKS. */
object IpsCalculator {

    fun ips(item: List<Pair<Int, Huruf>>): Double? {
        val totalSks = item.sumOf { it.first }
        if (totalSks == 0) return null
        return item.sumOf { it.first * it.second.mutu } / totalSks
    }

    /** IPS kalau semua target tercapai (mata kuliah yang sudah selesai memakai nilai akhir). */
    fun proyeksi(
        hasil: List<HasilMK>,
        pilih: (HasilMK) -> Huruf = { it.hurufProyeksi }
    ): Double? = ips(hasil.map { it.sks to pilih(it) })

    /** IPS estimasi dari nilai yang sudah keluar saat ini. Mata kuliah tanpa nilai tidak dihitung. */
    fun estimasi(hasil: List<HasilMK>): Double? =
        ips(hasil.mapNotNull { h -> h.hurufSaatIni?.let { h.sks to it } })
}

/** Satu titik grafik tren: IPS proyeksi dan estimasi untuk satu semester. */
data class TitikTren(val semester: Int, val proyeksi: Double?, val estimasi: Double?)
