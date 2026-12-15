package com.example.kibasin

import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.domain.GradeCalculator
import com.example.kibasin.domain.HasilMK
import com.example.kibasin.domain.RiwayatCalculator
import com.example.kibasin.domain.SemesterLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RiwayatCalculatorTest {

    private fun mk(id: Long, semester: Int, sks: Int, target: String, vararg nilai: Double?): HasilMK {
        val m = MataKuliah(id = id, nama = "MK$id", sks = sks, semester = semester, targetHuruf = target)
        val komponen = listOf("Tugas" to 20.0, "Quiz" to 10.0, "ETS" to 30.0, "EAS" to 40.0)
            .mapIndexed { i, (n, b) -> KomponenNilai(id = id * 10 + i, mataKuliahId = id, nama = n, bobot = b, nilai = nilai.getOrNull(i)) }
        return GradeCalculator.hitung(m, komponen)
    }

    // Smt 1: selesai (A 3 SKS, B 2 SKS). Smt 2: belum selesai. Smt 3: terdaftar tapi kosong.
    private val semua = listOf(
        mk(1, 1, 3, "A", 100.0, 100.0, 100.0, 100.0),
        mk(2, 1, 2, "A", 70.0, 70.0, 70.0, 70.0),
        mk(3, 2, 3, "B", 100.0, 100.0, 100.0, null)
    )

    @Test
    fun `satu entri per semester termasuk yang kosong dan terurut`() {
        val r = RiwayatCalculator.susun(semua, listOf(3))
        assertEquals(listOf(1, 2, 3), r.map { it.semester })
        assertTrue(r[2].kosong)
        assertNull(r[2].ipsEstimasi)
        assertNull(r[2].ipsUtama)
    }

    @Test
    fun `semester selesai memakai IPS final`() {
        val s1 = RiwayatCalculator.susun(semua, emptyList()).first { it.semester == 1 }
        assertTrue(s1.selesai)
        // (4,0 x 3 + 3,0 x 2) / 5 = 3,6
        assertEquals(3.6, s1.ipsUtama!!, 1e-9)
        assertEquals(5, s1.totalSks)
        assertEquals(2, s1.jumlahMk)
    }

    @Test
    fun `semester belum selesai memakai estimasi dan proyeksi berbeda`() {
        val s2 = RiwayatCalculator.susun(semua, emptyList()).first { it.semester == 2 }
        assertFalse(s2.selesai)
        assertEquals(4.0, s2.ipsEstimasi!!, 1e-9)  // rata terisi 100 -> A
        assertEquals(3.0, s2.ipsProyeksi!!, 1e-9)  // target B
        assertEquals(s2.ipsEstimasi, s2.ipsUtama)
    }

    @Test
    fun `IPK dibobot SKS lintas semester`() {
        val ipk = RiwayatCalculator.ipk(semua)
        assertEquals(8, ipk.totalSks)
        assertEquals((12.0 + 6.0 + 12.0) / 8, ipk.ipkEstimasi!!, 1e-9)
        assertEquals((12.0 + 6.0 + 9.0) / 8, ipk.ipkProyeksi!!, 1e-9)
    }

    @Test
    fun `tren hanya memuat semester yang punya mata kuliah`() {
        val tren = RiwayatCalculator.tren(RiwayatCalculator.susun(semua, listOf(3)))
        assertEquals(listOf(1, 2), tren.map { it.semester })
    }

    @Test
    fun `tanpa data IPK kosong`() {
        val ipk = RiwayatCalculator.ipk(emptyList())
        assertEquals(0, ipk.totalSks)
        assertNull(ipk.ipkEstimasi)
    }

    @Test
    fun `semester aktif - pilihan dipakai kalau masih ada, kalau tidak yang terbesar`() {
        assertEquals(2, SemesterLogic.tentukanAktif(listOf(1, 2, 5), 2))
        assertEquals(5, SemesterLogic.tentukanAktif(listOf(1, 2, 5), 0))
        assertEquals(5, SemesterLogic.tentukanAktif(listOf(1, 2, 5), 9))
        assertEquals(1, SemesterLogic.tentukanAktif(emptyList(), 0))
    }
}
