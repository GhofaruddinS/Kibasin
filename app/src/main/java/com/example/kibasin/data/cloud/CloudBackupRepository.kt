package com.example.kibasin.data.cloud

import com.example.kibasin.data.auth.AuthRepository
import com.example.kibasin.data.auth.tunggu
import com.example.kibasin.data.local.repository.KibasinRepository
import com.example.kibasin.domain.SemesterLogic
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException

class CloudException(pesan: String) : Exception(pesan)

/**
 * Cadangan data nilai ke Cloud Firestore, dipisah per akun:
 *   users/{uid}/cadangan/nilai  ->  { diperbarui, jumlah, mataKuliah: [ ... ] }
 * Room tetap menjadi sumber data utama; cloud dipakai untuk cadangan dan pindah perangkat.
 */
class CloudBackupRepository(
    private val auth: AuthRepository,
    private val repo: KibasinRepository
) {
    private fun dokumen(): com.google.firebase.firestore.DocumentReference {
        val uid = auth.penggunaSaatIni()?.uid ?: throw CloudException("Masuk dulu untuk memakai cadangan cloud.")
        return FirebaseFirestore.getInstance()
            .collection("users").document(uid)
            .collection("cadangan").document("nilai")
    }

    /** Mengembalikan jumlah mata kuliah yang dicadangkan. */
    suspend fun cadangkan(): Int = panggil {
        val data = repo.semuaMentah()
        val semester = repo.semesterTerdaftar()
        if (data.isEmpty() && semester.isEmpty()) throw CloudException("Belum ada data untuk dicadangkan.")
        val daftar = CadanganMapper.keDaftarMap(data)
        dokumen().set(
            mapOf(
                "diperbarui" to System.currentTimeMillis(),
                "jumlah" to daftar.size,
                "mataKuliah" to daftar,
                // Semester yang didaftarkan sendiri (termasuk yang belum punya mata kuliah)
                "semester" to semester
            )
        ).tunggu()
        daftar.size
    }

    /** Mengganti data lokal dengan cadangan. Mengembalikan jumlah mata kuliah yang dipulihkan. */
    suspend fun pulihkan(): Int = panggil {
        val snap = dokumen().get().tunggu()
        if (!snap.exists()) throw CloudException("Belum ada cadangan di akun ini.")
        val data = CadanganMapper.dariDaftarMap(snap.get("mataKuliah") as? List<*>)
        val semester = (snap.get("semester") as? List<*>).orEmpty()
            .mapNotNull { (it as? Number)?.toInt() }
            .filter { it in 1..SemesterLogic.MAKS }
        if (data.isEmpty() && semester.isEmpty()) throw CloudException("Cadangan kosong atau formatnya tidak dikenali.")
        repo.gantiSemuaData(data, semester)
        data.size
    }

    private suspend fun <T> panggil(blok: suspend () -> T): T = try {
        blok()
    } catch (e: CancellationException) {
        throw e
    } catch (e: CloudException) {
        throw e
    } catch (e: FirebaseFirestoreException) {
        throw CloudException(
            when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Akses ditolak. Periksa Rules Firestore di Firebase Console."
                FirebaseFirestoreException.Code.UNAVAILABLE -> "Tidak ada koneksi internet."
                FirebaseFirestoreException.Code.FAILED_PRECONDITION,
                FirebaseFirestoreException.Code.NOT_FOUND ->
                    "Firestore belum dibuat. Aktifkan Firestore Database di Firebase Console."
                else -> e.message ?: "Terjadi kesalahan pada Firestore."
            }
        )
    } catch (e: Exception) {
        throw CloudException(e.message ?: "Terjadi kesalahan. Coba lagi.")
    }
}
