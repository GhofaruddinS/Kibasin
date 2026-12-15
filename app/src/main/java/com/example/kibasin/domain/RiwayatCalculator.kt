package com.example.kibasin.domain

/** Ringkasan satu semester untuk layar Riwayat. */
data class RingkasanSemester(
    val semester: Int,
    val jumlahMk: Int,
    val totalSks: Int,
    /** IPS dari nilai yang sudah keluar. Null kalau belum ada nilai sama sekali. */
    val ipsEstimasi: Double?,
    /** IPS kalau semua target tercapai (nilai akhir dipakai untuk mata kuliah yang sudah selesai). */
    val ipsProyeksi: Double?,
    /** Semua mata kuliah di semester ini sudah punya nilai akhir. */
    val selesai: Boolean,
    val jumlahAman: Int,
    val jumlahWaspada: Int,
    val jumlahKibas: Int
) {
    val kosong: Boolean get() = jumlahMk == 0

    /** IPS yang paling pantas ditampilkan: final kalau semester selesai, kalau belum pakai estimasi. */
    val ipsUtama: Double? get() = if (selesai) ipsProyeksi else ipsEstimasi
}

data class RingkasanIpk(
    val totalSks: Int,
    val ipkEstimasi: Double?,
    val ipkProyeksi: Double?
)

object RiwayatCalculator {

    /** Satu entri per semester di [daftarSemester] (termasuk yang kosong), terurut naik. */
    fun susun(semua: List<HasilMK>, daftarSemester: List<Int>): List<RingkasanSemester> {
        val nomor = (daftarSemester + semua.map { it.mataKuliah.semester }).distinct().sorted()
        return nomor.map { n ->
            val hasil = semua.filter { it.mataKuliah.semester == n }
            val status = hasil.groupingBy { it.status }.eachCount()
            RingkasanSemester(
                semester = n,
                jumlahMk = hasil.size,
                totalSks = hasil.sumOf { it.sks },
                ipsEstimasi = IpsCalculator.estimasi(hasil),
                ipsProyeksi = IpsCalculator.proyeksi(hasil),
                selesai = hasil.isNotEmpty() && hasil.all { it.status.selesai },
                jumlahAman = (status[StatusMK.AMAN] ?: 0) + (status[StatusMK.TERKIBAS] ?: 0),
                jumlahWaspada = status[StatusMK.WASPADA] ?: 0,
                jumlahKibas = (status[StatusMK.HARUS_DIKIBAS] ?: 0) + (status[StatusMK.TIDAK_REALISTIS] ?: 0)
            )
        }
    }

    /** IPK kumulatif: seluruh mata kuliah di semua semester, dibobot SKS. */
    fun ipk(semua: List<HasilMK>) = RingkasanIpk(
        totalSks = semua.sumOf { it.sks },
        ipkEstimasi = IpsCalculator.estimasi(semua),
        ipkProyeksi = IpsCalculator.proyeksi(semua)
    )

    fun tren(ringkasan: List<RingkasanSemester>): List<TitikTren> =
        ringkasan.filter { !it.kosong }.map { TitikTren(it.semester, it.ipsProyeksi, it.ipsEstimasi) }
}
