package com.example.kibasin.domain

import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.util.Format

/**
 * Skenario "kalau perkiraanku benar": dipakai ketika sebagian komponen yang belum keluar
 * sudah diberi perkiraan nilai oleh pengguna.
 *
 * Masih ada komponen yang belum diperkirakan -> [butuhDicari] berisi nilai minimal yang diperlukan di sana.
 * Semua komponen sisa sudah diperkirakan   -> [proyeksiNilai] dan [proyeksiHuruf] berisi prediksi nilai akhir.
 */
data class Skenario(
    val komponenDicari: List<String>,
    val butuhDicari: Double?,
    val proyeksiNilai: Double?,
    val proyeksiHuruf: Huruf?
)

/** Hasil perhitungan satu mata kuliah. Semua angka dalam skala 0-100. */
data class HasilMK(
    val mataKuliah: MataKuliah,
    val komponen: List<KomponenNilai>,
    val target: Huruf,
    /** Nilai batas bawah huruf target, mis. B = 66. */
    val targetAngka: Double,
    /** Poin yang sudah terkumpul: jumlah (bobot x nilai / 100) komponen yang sudah keluar. */
    val nilaiSaatIni: Double,
    val bobotTotal: Double,
    val bobotTerisi: Double,
    val bobotSisa: Double,
    /** Rata-rata tertimbang komponen yang sudah keluar (skala 0-100). Null kalau belum ada. */
    val rataTerisi: Double?,
    /** Rata-rata minimal yang harus didapat di komponen tersisa. Null kalau sudah selesai / belum diatur. */
    val nilaiMinimal: Double?,
    val status: StatusMK,
    /** Huruf berdasarkan rata-rata yang sudah keluar (estimasi) atau nilai akhir kalau selesai. */
    val hurufSaatIni: Huruf?,
    /** Huruf yang dipakai untuk proyeksi IPS: nilai akhir, target, atau batas maksimal kalau target tak realistis. */
    val hurufProyeksi: Huruf,
    /** Null kalau tidak ada perkiraan yang diisi. */
    val skenario: Skenario? = null
) {
    val sks: Int get() = mataKuliah.sks

    /** Nama komponen yang nilainya belum keluar. */
    val namaSisa: List<String> get() = komponen.filter { it.nilai == null }.map { it.nama }
}

object GradeCalculator {
    private const val EPS = 1e-6

    /** Butuh >= angka ini dianggap "Harus Dikibas". */
    const val AMBANG_KIBAS = 90.0

    /** Pembanding status kalau belum ada komponen yang keluar. */
    const val ACUAN_KOSONG = 70.0

    fun hitung(
        mk: MataKuliah,
        komponen: List<KomponenNilai>,
        target: Huruf = Huruf.dari(mk.targetHuruf)
    ): HasilMK {
        val terisi = komponen.filter { it.nilai != null }
        val bobotTotal = komponen.sumOf { it.bobot }
        val bobotTerisi = terisi.sumOf { it.bobot }
        val nilaiSaatIni = terisi.sumOf { it.bobot * (it.nilai ?: 0.0) / 100.0 }
        val bobotSisa = (100.0 - bobotTerisi).coerceAtLeast(0.0)
        val selesai = komponen.isNotEmpty() && bobotSisa < EPS
        val rata = if (bobotTerisi > EPS) nilaiSaatIni / bobotTerisi * 100.0 else null
        val targetAngka = target.batasBawah

        // Rumus inti: nilaiSaatIni + (bobotSisa/100) x X = target  ->  X = (target - nilaiSaatIni) / (bobotSisa/100)
        val butuh: Double? =
            if (komponen.isEmpty() || selesai) null
            else (targetAngka - nilaiSaatIni) / (bobotSisa / 100.0)

        val status = when {
            komponen.isEmpty() -> StatusMK.BELUM_DIATUR
            selesai -> if (nilaiSaatIni + EPS >= targetAngka) StatusMK.TERKIBAS else StatusMK.BELUM_TERCAPAI
            butuh!! > 100.0 + EPS -> StatusMK.TIDAK_REALISTIS
            butuh <= 0.0 -> StatusMK.AMAN
            butuh >= AMBANG_KIBAS -> StatusMK.HARUS_DIKIBAS
            butuh <= (rata ?: ACUAN_KOSONG) -> StatusMK.AMAN
            else -> StatusMK.WASPADA
        }

        val maksimalMungkin = nilaiSaatIni + bobotSisa // semua komponen sisa dapat 100
        val hurufProyeksi = when {
            selesai -> Huruf.dariNilai(nilaiSaatIni)
            status == StatusMK.TIDAK_REALISTIS -> Huruf.dariNilai(maksimalMungkin)
            else -> target
        }
        val hurufSaatIni = when {
            selesai -> Huruf.dariNilai(nilaiSaatIni)
            else -> rata?.let { Huruf.dariNilai(it) }
        }

        // Skenario: sebagian komponen sisa sudah diberi perkiraan oleh pengguna
        val sisaKomponen = komponen.filter { it.nilai == null }
        val diperkirakan = sisaKomponen.filter { it.perkiraan != null }
        val skenario: Skenario? =
            if (komponen.isEmpty() || selesai || diperkirakan.isEmpty()) null
            else {
                val bobotPerkiraan = diperkirakan.sumOf { it.bobot }
                val poinPerkiraan = diperkirakan.sumOf { it.bobot * (it.perkiraan ?: 0.0) / 100.0 }
                val bobotDicari = (bobotSisa - bobotPerkiraan).coerceAtLeast(0.0)
                val dicari = sisaKomponen.filter { it.perkiraan == null }.map { it.nama }
                if (bobotDicari > EPS) {
                    Skenario(
                        komponenDicari = dicari,
                        butuhDicari = (targetAngka - nilaiSaatIni - poinPerkiraan) / (bobotDicari / 100.0),
                        proyeksiNilai = null,
                        proyeksiHuruf = null
                    )
                } else {
                    val akhir = nilaiSaatIni + poinPerkiraan
                    Skenario(emptyList(), null, akhir, Huruf.dariNilai(akhir))
                }
            }

        return HasilMK(
            mataKuliah = mk,
            komponen = komponen,
            target = target,
            targetAngka = targetAngka,
            nilaiSaatIni = nilaiSaatIni,
            bobotTotal = bobotTotal,
            bobotTerisi = bobotTerisi,
            bobotSisa = bobotSisa,
            rataTerisi = rata,
            nilaiMinimal = butuh,
            status = status,
            hurufSaatIni = hurufSaatIni,
            hurufProyeksi = hurufProyeksi,
            skenario = skenario
        )
    }
}

/** Kalimat ringkas untuk kartu dan notifikasi. */
fun HasilMK.ringkasan(): String = when (status) {
    StatusMK.BELUM_DIATUR -> "Tambahkan komponen nilai dulu."
    StatusMK.TERKIBAS -> "Nilai akhir ${Format.nilai(nilaiSaatIni)} (${hurufSaatIni?.label}). Target tercapai!"
    StatusMK.BELUM_TERCAPAI -> "Nilai akhir ${Format.nilai(nilaiSaatIni)} (${hurufSaatIni?.label}), belum mencapai target ${target.label}."
    StatusMK.TIDAK_REALISTIS ->
        "Butuh ${Format.nilai(nilaiMinimal ?: 0.0)} (lebih dari 100). Realistisnya ${hurufProyeksi.label}."
    else -> {
        val butuh = nilaiMinimal ?: 0.0
        if (butuh <= 0.0) "Target sudah aman, berapa pun nilai sisanya."
        else "Butuh minimal ${Format.nilai(butuh)} di komponen tersisa (${Format.nilai(bobotSisa)}%)."
    }
}
