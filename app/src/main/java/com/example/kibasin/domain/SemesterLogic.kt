package com.example.kibasin.domain

object SemesterLogic {
    const val MAKS = 14

    /**
     * Semester yang tampil sebagai "aktif": pilihan pengguna kalau masih ada di daftar,
     * kalau tidak, semester terbesar. Daftar kosong dianggap semester 1.
     */
    fun tentukanAktif(daftar: List<Int>, pilihan: Int): Int =
        if (pilihan > 0 && pilihan in daftar) pilihan else (daftar.maxOrNull() ?: 1)
}
