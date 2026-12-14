package com.example.kibasin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.data.local.entity.MataKuliahWithKomponen
import kotlinx.coroutines.flow.Flow

@Dao
interface MataKuliahDao {

    @Transaction
    @Query("SELECT * FROM mata_kuliah WHERE ownerUid = :owner ORDER BY semester DESC, nama ASC")
    fun observeAll(owner: String): Flow<List<MataKuliahWithKomponen>>

    @Transaction
    @Query("SELECT * FROM mata_kuliah WHERE id = :id")
    fun observeById(id: Long): Flow<MataKuliahWithKomponen?>

    @Transaction
    @Query("SELECT * FROM mata_kuliah WHERE ownerUid = :owner")
    suspend fun getAllOnce(owner: String): List<MataKuliahWithKomponen>

    @Query("SELECT * FROM mata_kuliah WHERE id = :id")
    suspend fun getById(id: Long): MataKuliah?

    @Query("SELECT DISTINCT semester FROM mata_kuliah WHERE ownerUid = :owner ORDER BY semester")
    fun observeSemesterAda(owner: String): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM mata_kuliah WHERE ownerUid = :owner AND semester = :semester")
    suspend fun jumlahDiSemester(owner: String, semester: Int): Int

    @Query("SELECT MAX(semester) FROM mata_kuliah WHERE ownerUid = :owner")
    suspend fun semesterTerakhir(owner: String): Int?

    @Insert
    suspend fun insert(mataKuliah: MataKuliah): Long

    @Update
    suspend fun update(mataKuliah: MataKuliah)

    @Query("DELETE FROM mata_kuliah WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM mata_kuliah WHERE ownerUid = :owner")
    suspend fun deleteAll(owner: String)

    /** Data lama (sebelum ada pemisahan per akun) diberikan ke akun yang pertama kali masuk. */
    @Query("UPDATE mata_kuliah SET ownerUid = :owner WHERE ownerUid = ''")
    suspend fun klaimTanpaPemilik(owner: String): Int
}
