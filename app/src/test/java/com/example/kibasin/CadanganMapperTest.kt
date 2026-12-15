package com.example.kibasin

import com.example.kibasin.data.cloud.CadanganMapper
import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.data.local.entity.MataKuliahWithKomponen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CadanganMapperTest {

    private val contoh = MataKuliahWithKomponen(
        MataKuliah(id = 7, nama = "Kalkulus", sks = 3, dosen = "Bu Sari", semester = 3, targetHuruf = "B", tanggalUjian = 1_800_000_000_000),
        listOf(
            KomponenNilai(id = 1, mataKuliahId = 7, nama = "Tugas", bobot = 20.0, nilai = 60.0),
            KomponenNilai(id = 2, mataKuliahId = 7, nama = "EAS", bobot = 80.0, nilai = null, perkiraan = 70.0)
        )
    )

    @Test
    fun bolak_balik_menjaga_isi_tanpa_id() {
        val hasil = CadanganMapper.dariDaftarMap(CadanganMapper.keDaftarMap(listOf(contoh)))
        assertEquals(1, hasil.size)
        val (mk, komponen) = hasil[0]
        assertEquals(0L, mk.id)
        assertEquals("Kalkulus", mk.nama)
        assertEquals(3, mk.sks)
        assertEquals("B", mk.targetHuruf)
        assertEquals(1_800_000_000_000, mk.tanggalUjian)
        assertEquals(listOf("Tugas", "EAS"), komponen.map { it.nama })
        assertEquals(60.0, komponen[0].nilai!!, 1e-9)
        assertNull(komponen[1].nilai)
        assertEquals(70.0, komponen[1].perkiraan!!, 1e-9)
    }

    @Test
    fun angka_dari_firestore_bisa_Long_atau_Int_atau_Double() {
        val mentah = listOf(
            mapOf(
                "nama" to "Basis Data", "sks" to 3L, "semester" to 2.0, "targetHuruf" to "AB",
                "komponen" to listOf(mapOf("nama" to "ETS", "bobot" to 40L, "nilai" to 75))
            )
        )
        val (mk, komponen) = CadanganMapper.dariDaftarMap(mentah).single()
        assertEquals(3, mk.sks)
        assertEquals(2, mk.semester)
        assertEquals(40.0, komponen.single().bobot, 1e-9)
        assertEquals(75.0, komponen.single().nilai!!, 1e-9)
    }

    @Test
    fun entri_rusak_dilewati_tanpa_menggagalkan_yang_lain() {
        val mentah = listOf(
            "bukan map",
            mapOf("nama" to "", "sks" to 3, "semester" to 1),
            mapOf("nama" to "Tanpa SKS", "semester" to 1),
            mapOf("nama" to "Valid", "sks" to 2, "semester" to 1, "komponen" to listOf("rusak", mapOf("nama" to "Quiz")))
        )
        val hasil = CadanganMapper.dariDaftarMap(mentah)
        assertEquals(1, hasil.size)
        assertEquals("Valid", hasil[0].first.nama)
        assertTrue(hasil[0].second.isEmpty())
    }

    @Test
    fun null_atau_kosong_menghasilkan_daftar_kosong() {
        assertTrue(CadanganMapper.dariDaftarMap(null).isEmpty())
        assertTrue(CadanganMapper.dariDaftarMap(emptyList<Any>()).isEmpty())
    }
}
