package com.example.kibasin.data.local.repository

import androidx.room.withTransaction
import com.example.kibasin.data.local.database.KibasinDatabase
import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.data.local.entity.MataKuliahWithKomponen
import com.example.kibasin.data.local.entity.Semester
import com.example.kibasin.domain.GradeCalculator
import com.example.kibasin.domain.HasilMK
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Semua data dibatasi ke akun yang sedang masuk.
 * [pemilikFlow]  : UID akun aktif ("" kalau tidak ada login), berubah saat ganti akun.
 * [pemilikSaatIni]: UID akun aktif saat ini, dipakai untuk operasi tulis.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class KibasinRepository(
    private val db: KibasinDatabase,
    private val pemilikFlow: Flow<String>,
    private val pemilikSaatIni: () -> String
) {

    private val mkDao = db.mataKuliahDao()
    private val komponenDao = db.komponenNilaiDao()
    private val semesterDao = db.semesterDao()

    private fun MataKuliahWithKomponen.toHasil(): HasilMK =
        GradeCalculator.hitung(mataKuliah, komponen.sortedBy { it.id })

    /** Semua mata kuliah (semua semester) beserta hasil perhitungannya. */
    val hasilSemua: Flow<List<HasilMK>> =
        pemilikFlow.distinctUntilChanged()
            .flatMapLatest { mkDao.observeAll(it) }
            .map { daftar -> daftar.map { it.toHasil() } }

    /** Semester yang didaftarkan pengguna digabung dengan semester yang sudah punya mata kuliah, terurut. */
    val daftarSemester: Flow<List<Int>> =
        pemilikFlow.distinctUntilChanged().flatMapLatest { owner ->
            combine(semesterDao.observe(owner), mkDao.observeSemesterAda(owner)) { terdaftar, ada ->
                (terdaftar + ada).distinct().sorted()
            }
        }

    suspend fun tambahSemester(nomor: Int) = semesterDao.insert(Semester(pemilikSaatIni(), nomor))

    /** Menghapus semester dari daftar. Hanya berhasil kalau tidak ada mata kuliah di dalamnya. */
    suspend fun hapusSemesterKosong(nomor: Int): Boolean {
        val pemilik = pemilikSaatIni()
        if (mkDao.jumlahDiSemester(pemilik, nomor) > 0) return false
        semesterDao.delete(pemilik, nomor)
        return true
    }

    suspend fun semesterTerdaftar(): List<Int> = semesterDao.getAllOnce(pemilikSaatIni())

    fun observeHasil(id: Long): Flow<HasilMK?> =
        mkDao.observeById(id).map { it?.toHasil() }

    suspend fun snapshot(): List<HasilMK> = mkDao.getAllOnce(pemilikSaatIni()).map { it.toHasil() }

    /** Data mentah (entity) untuk dicadangkan ke cloud. */
    suspend fun semuaMentah(): List<MataKuliahWithKomponen> = mkDao.getAllOnce(pemilikSaatIni())

    /** Ganti seluruh data lokal dengan [data] (dipakai saat pulihkan dari cloud), dalam satu transaksi. */
    suspend fun gantiSemuaData(
        data: List<Pair<MataKuliah, List<KomponenNilai>>>,
        semester: List<Int> = emptyList()
    ) = db.withTransaction {
        val pemilik = pemilikSaatIni()
        mkDao.deleteAll(pemilik)
        semesterDao.deleteAll(pemilik)
        semesterDao.insertAll(semester.map { Semester(pemilik, it) })
        data.forEach { (mk, komponen) ->
            val id = mkDao.insert(mk.copy(id = 0, ownerUid = pemilik))
            komponenDao.insertAll(komponen.map { it.copy(id = 0, mataKuliahId = id) })
        }
    }

    suspend fun getMataKuliah(id: Long): MataKuliah? = mkDao.getById(id)

    suspend fun semesterTerakhir(): Int? = mkDao.semesterTerakhir(pemilikSaatIni())

    /** Memberikan data lama yang belum bertuan ke akun [uid]. Mengembalikan jumlah baris yang diklaim. */
    suspend fun klaimDataLama(uid: String): Int {
        if (uid.isEmpty()) return 0
        semesterDao.klaimTanpaPemilik(uid)
        return mkDao.klaimTanpaPemilik(uid)
    }

    // ---------- Mata kuliah ----------

    /** Insert kalau id = 0, update kalau sudah ada. Mengembalikan id. */
    suspend fun simpanMataKuliah(mk: MataKuliah): Long {
        val milik = mk.copy(ownerUid = pemilikSaatIni())
        return if (milik.id == 0L) mkDao.insert(milik) else {
            mkDao.update(milik)
            milik.id
        }
    }

    /**
     * Mata kuliah baru sekaligus komponen penilaiannya (nama dan bobot diisi pengguna sesuai RPS).
     * Disimpan dalam satu transaksi supaya tidak ada mata kuliah tanpa komponen kalau gagal di tengah.
     */
    suspend fun tambahMataKuliahBaru(mk: MataKuliah, komponen: List<Pair<String, Double>>): Long =
        db.withTransaction {
            val id = mkDao.insert(mk.copy(ownerUid = pemilikSaatIni()))
            komponenDao.insertAll(
                komponen.map { (nama, bobot) -> KomponenNilai(mataKuliahId = id, nama = nama, bobot = bobot) }
            )
            id
        }

    suspend fun hapusMataKuliah(id: Long) = mkDao.deleteById(id)

    suspend fun hapusSemua() = db.withTransaction {
        val pemilik = pemilikSaatIni()
        mkDao.deleteAll(pemilik)
        semesterDao.deleteAll(pemilik)
    }

    // ---------- Komponen nilai ----------

    suspend fun getKomponen(id: Long): KomponenNilai? = komponenDao.getById(id)

    suspend fun simpanKomponen(k: KomponenNilai) {
        if (k.id == 0L) komponenDao.insert(k) else komponenDao.update(k)
    }

    suspend fun hapusKomponen(id: Long) = komponenDao.deleteById(id)

    // ---------- Data contoh (untuk demo) ----------

    suspend fun isiDataContoh(semester: Int) = db.withTransaction {
        val pemilik = pemilikSaatIni()
        fun ujianDalam(hari: Long): Long =
            LocalDate.now().plusDays(hari).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        suspend fun buat(
            nama: String, sks: Int, dosen: String, target: String, hariUjian: Long?,
            vararg nilai: Double?   // Tugas, Quiz, ETS, EAS
        ) {
            val id = mkDao.insert(
                MataKuliah(
                    nama = nama, sks = sks, dosen = dosen, semester = semester,
                    targetHuruf = target, tanggalUjian = hariUjian?.let { ujianDalam(it) },
                    ownerUid = pemilik
                )
            )
            komponenDao.insertAll(
                BOBOT_CONTOH.mapIndexed { i, (namaK, bobot) ->
                    KomponenNilai(mataKuliahId = id, nama = namaK, bobot = bobot, nilai = nilai.getOrNull(i))
                }
            )
        }

        buat("Pemrograman Perangkat Bergerak", 3, "Bu Rina", "A", 12, 95.0, 90.0, 88.0, null)
        buat("Teori Graf", 3, "Pak Dedi", "AB", null, 90.0, 85.0, 78.0, null)
        buat("Kalkulus", 3, "Bu Sari", "B", 5, 60.0, 55.0, 65.0, null)
        buat("Basis Data", 3, "Pak Anto", "AB", 9, 75.0, 60.0, 50.0, null)
        buat("Struktur Data", 3, "Bu Mega", "A", null, 80.0, 70.0, 65.0, null)
        buat("Pancasila", 2, "Pak Hadi", "B", null, 80.0, 85.0, 78.0, 82.0)
    }

    companion object {
        /** Hanya untuk data contoh (demo). Aplikasi sendiri tidak memaksakan bobot apa pun. */
        private val BOBOT_CONTOH: List<Pair<String, Double>> =
            listOf("Tugas" to 20.0, "Quiz" to 10.0, "ETS" to 30.0, "EAS" to 40.0)
    }
}
