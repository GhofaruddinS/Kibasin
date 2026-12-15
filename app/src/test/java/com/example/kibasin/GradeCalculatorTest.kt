package com.example.kibasin

import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.domain.GradeCalculator
import com.example.kibasin.domain.Huruf
import com.example.kibasin.domain.IpsCalculator
import com.example.kibasin.domain.ReminderLogic
import com.example.kibasin.domain.StatusMK
import com.example.kibasin.util.Format
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class GradeCalculatorTest {

    private fun mk(target: String = "B", sks: Int = 3, ujian: Long? = null) =
        MataKuliah(id = 1, nama = "Kalkulus", sks = sks, semester = 3, targetHuruf = target, tanggalUjian = ujian)

    private fun komponen(vararg nilai: Double?) =
        listOf("Tugas" to 20.0, "Quiz" to 10.0, "ETS" to 30.0, "EAS" to 40.0)
            .mapIndexed { i, (n, b) -> KomponenNilai(id = i + 1L, mataKuliahId = 1, nama = n, bobot = b, nilai = nilai.getOrNull(i)) }

    @Test
    fun `contoh perhitungan - EAS minimal untuk target B`() {
        // 70x0,2 + 60x0,1 + 65x0,3 = 14 + 6 + 19,5 = 39,5 ; target B = 66
        val h = GradeCalculator.hitung(mk("B"), komponen(70.0, 60.0, 65.0, null))
        assertEquals(39.5, h.nilaiSaatIni, 1e-9)
        assertEquals(40.0, h.bobotSisa, 1e-9)
        assertEquals(66.25, h.nilaiMinimal!!, 1e-9) // (66 - 39,5) / 0,4
        assertEquals(StatusMK.WASPADA, h.status)     // 66,25 > rata terisi 65,83
    }

    @Test
    fun `target A tidak realistis`() {
        val h = GradeCalculator.hitung(mk("A"), komponen(70.0, 60.0, 65.0, null))
        assertEquals(116.25, h.nilaiMinimal!!, 1e-9)
        assertEquals(StatusMK.TIDAK_REALISTIS, h.status)
        // nilai maksimal = 39,5 + 40 = 79,5 -> AB
        assertEquals(Huruf.AB, h.hurufProyeksi)
    }

    @Test
    fun `status aman kalau butuh lebih kecil dari rata-rata`() {
        val h = GradeCalculator.hitung(mk("AB"), komponen(90.0, 85.0, 78.0, null))
        assertEquals(StatusMK.AMAN, h.status)
    }

    @Test
    fun `status harus dikibas kalau butuh sangat tinggi`() {
        val h = GradeCalculator.hitung(mk("AB"), komponen(75.0, 60.0, 50.0, null))
        assertEquals(100.0, h.nilaiMinimal!!, 1e-9)
        assertEquals(StatusMK.HARUS_DIKIBAS, h.status)
    }

    @Test
    fun `semua komponen terisi - terkibas atau belum tercapai`() {
        val ok = GradeCalculator.hitung(mk("B"), komponen(80.0, 85.0, 78.0, 82.0))
        assertEquals(StatusMK.TERKIBAS, ok.status)
        assertNull(ok.nilaiMinimal)
        assertEquals(80.7, ok.nilaiSaatIni, 1e-9)
        assertEquals(Huruf.AB, ok.hurufSaatIni)

        val gagal = GradeCalculator.hitung(mk("A"), komponen(80.0, 85.0, 78.0, 82.0))
        assertEquals(StatusMK.BELUM_TERCAPAI, gagal.status)
    }

    @Test
    fun `belum ada komponen`() {
        val h = GradeCalculator.hitung(mk(), emptyList())
        assertEquals(StatusMK.BELUM_DIATUR, h.status)
        assertNull(h.nilaiMinimal)
    }

    @Test
    fun `target sudah pasti tercapai`() {
        // sudah 50 poin dari bobot 60 -> target C (56) hanya butuh 15 di EAS... target D (41) sudah lewat
        val h = GradeCalculator.hitung(mk("C"), komponen(100.0, 100.0, 100.0, null)) // 60 poin
        assertTrue(h.nilaiMinimal!! < 0)
        assertEquals(StatusMK.AMAN, h.status)
    }

    @Test
    fun `batas huruf`() {
        assertEquals(Huruf.A, Huruf.dariNilai(86.0))
        assertEquals(Huruf.AB, Huruf.dariNilai(85.99))
        assertEquals(Huruf.E, Huruf.dariNilai(0.0))
        assertEquals(Huruf.E, Huruf.dariNilai(-5.0))
    }

    @Test
    fun `IPS tertimbang SKS`() {
        // (3 x 4,0 + 3 x 3,0 + 2 x 3,5) / 8 = 28 / 8 = 3,5
        val ips = IpsCalculator.ips(listOf(3 to Huruf.A, 3 to Huruf.B, 2 to Huruf.AB))
        assertEquals(3.5, ips!!, 1e-9)
        assertNull(IpsCalculator.ips(emptyList()))
    }

    @Test
    fun `IPS proyeksi dan estimasi`() {
        val a = GradeCalculator.hitung(mk("A", 3), komponen(95.0, 90.0, 88.0, null))     // aman -> proyeksi A
        val b = GradeCalculator.hitung(mk("A", 3), komponen(70.0, 60.0, 65.0, null))     // tidak realistis -> AB
        val proyeksi = IpsCalculator.proyeksi(listOf(a, b))!!
        assertEquals((3 * 4.0 + 3 * 3.5) / 6, proyeksi, 1e-9)
        assertNotNull(IpsCalculator.estimasi(listOf(a, b)))
    }

    @Test
    fun `pengingat EAS dalam seminggu diprioritaskan`() {
        val hariIni = LocalDate.of(2026, 12, 13)
        val tgl = hariIni.plusDays(3).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val h = GradeCalculator.hitung(mk("B", ujian = tgl), komponen(70.0, 60.0, 65.0, null))
        val pesan = ReminderLogic.susun(listOf(h), hariIni)!!
        assertTrue(pesan.judul.contains("3 hari lagi"))
        assertTrue(pesan.isi.contains("66,25"))
    }

    @Test
    fun `pengingat kosong kalau semua aman`() {
        val h = GradeCalculator.hitung(mk("AB"), komponen(90.0, 85.0, 78.0, null))
        assertNull(ReminderLogic.susun(listOf(h), LocalDate.of(2026, 12, 13)))
    }

    @Test
    fun `format angka`() {
        assertEquals("66,25", Format.nilai(66.25))
        assertEquals("66", Format.nilai(66.0))
        assertEquals("100", Format.nilai(100.0))
        assertEquals("3,50", Format.ips(3.5))
        assertEquals(66.5, Format.parseAngka("66,5")!!, 1e-9)
        assertEquals(66.5, Format.parseAngka("66.5")!!, 1e-9)
        assertNull(Format.parseAngka("abc"))
    }

    private fun k(id: Long, nama: String, bobot: Double, nilai: Double? = null, perkiraan: Double? = null) =
        KomponenNilai(id = id, mataKuliahId = 1, nama = nama, bobot = bobot, nilai = nilai, perkiraan = perkiraan)

    @Test
    fun `bobot dan nama komponen bebas sesuai RPS`() {
        // RPS: Tugas 25, Quiz 15, ETS 30, EAS 30. ETS = 70 sudah keluar, target B (66)
        val daftar = listOf(
            k(1, "Tugas", 25.0, 80.0), k(2, "Quiz", 15.0, 60.0),
            k(3, "ETS", 30.0, 70.0), k(4, "EAS", 30.0)
        )
        val h = GradeCalculator.hitung(mk("B"), daftar)
        // 20 + 9 + 21 = 50 ; EAS minimal = (66 - 50) / 0,3 = 53,33
        assertEquals(50.0, h.nilaiSaatIni, 1e-9)
        assertEquals(16.0 / 0.3, h.nilaiMinimal!!, 1e-9)
        assertEquals(listOf("EAS"), h.namaSisa)
        assertNull(h.skenario)
    }

    @Test
    fun `skenario - perkiraan sebagian komponen mengubah kebutuhan komponen lain`() {
        // Tugas 80 (20%), Quiz belum (10%) diperkirakan 80, ETS 70 (30%), EAS belum (40%)
        val daftar = listOf(
            k(1, "Tugas", 20.0, 80.0), k(2, "Quiz", 10.0, null, 80.0),
            k(3, "ETS", 30.0, 70.0), k(4, "EAS", 40.0)
        )
        val h = GradeCalculator.hitung(mk("B"), daftar)
        assertEquals(37.0, h.nilaiSaatIni, 1e-9)
        // tanpa perkiraan: (66 - 37) / 0,5 = 58 untuk Quiz dan EAS
        assertEquals(58.0, h.nilaiMinimal!!, 1e-9)
        // dengan perkiraan Quiz 80 (poin 8): EAS minimal = (66 - 37 - 8) / 0,4 = 52,5
        val sk = h.skenario!!
        assertEquals(52.5, sk.butuhDicari!!, 1e-9)
        assertEquals(listOf("EAS"), sk.komponenDicari)
        assertNull(sk.proyeksiNilai)
    }

    @Test
    fun `skenario - semua komponen sisa diperkirakan memberi prediksi nilai akhir`() {
        val daftar = listOf(
            k(1, "Tugas", 20.0, 80.0), k(2, "Quiz", 10.0, null, 80.0),
            k(3, "ETS", 30.0, 70.0), k(4, "EAS", 40.0, null, 60.0)
        )
        val sk = GradeCalculator.hitung(mk("B"), daftar).skenario!!
        // 37 + 8 + 24 = 69 -> B
        assertEquals(69.0, sk.proyeksiNilai!!, 1e-9)
        assertEquals(Huruf.B, sk.proyeksiHuruf)
        assertNull(sk.butuhDicari)
    }

    @Test
    fun `perkiraan diabaikan kalau nilai sudah keluar`() {
        val daftar = listOf(
            k(1, "Tugas", 50.0, 80.0, perkiraan = 10.0), k(2, "EAS", 50.0)
        )
        val h = GradeCalculator.hitung(mk("B"), daftar)
        assertEquals(40.0, h.nilaiSaatIni, 1e-9)
        assertNull(h.skenario)
    }
}
