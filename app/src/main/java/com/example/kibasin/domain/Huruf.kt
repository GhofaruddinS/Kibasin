package com.example.kibasin.domain

/**
 * Skala nilai huruf (acuan skala ITS).
 * batasBawah = nilai angka minimal untuk mendapat huruf tersebut.
 * Kalau kampus memakai batas lain, cukup ubah angka di sini.
 */
enum class Huruf(val label: String, val mutu: Double, val batasBawah: Double) {
    A("A", 4.0, 86.0),
    AB("AB", 3.5, 76.0),
    B("B", 3.0, 66.0),
    BC("BC", 2.5, 61.0),
    C("C", 2.0, 56.0),
    D("D", 1.0, 41.0),
    E("E", 0.0, 0.0);

    companion object {
        /** Pilihan target yang masuk akal untuk dikejar. */
        val pilihanTarget: List<Huruf> = listOf(A, AB, B, BC, C)

        fun dari(label: String): Huruf = entries.firstOrNull { it.label == label } ?: A

        fun dariNilai(nilai: Double): Huruf {
            val n = nilai.coerceAtLeast(0.0)
            return entries.first { n >= it.batasBawah }
        }
    }
}
