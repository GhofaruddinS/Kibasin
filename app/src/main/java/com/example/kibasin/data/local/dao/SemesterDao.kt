package com.example.kibasin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.kibasin.data.local.entity.Semester
import kotlinx.coroutines.flow.Flow

@Dao
interface SemesterDao {

    @Query("SELECT nomor FROM semester WHERE ownerUid = :owner ORDER BY nomor")
    fun observe(owner: String): Flow<List<Int>>

    @Query("SELECT nomor FROM semester WHERE ownerUid = :owner ORDER BY nomor")
    suspend fun getAllOnce(owner: String): List<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(semester: Semester)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(semester: List<Semester>)

    @Query("DELETE FROM semester WHERE ownerUid = :owner AND nomor = :nomor")
    suspend fun delete(owner: String, nomor: Int)

    @Query("DELETE FROM semester WHERE ownerUid = :owner")
    suspend fun deleteAll(owner: String)

    /** Data lama tanpa pemilik diberikan ke akun [owner]; baris yang bentrok kunci dibiarkan. */
    @Query("UPDATE OR IGNORE semester SET ownerUid = :owner WHERE ownerUid = ''")
    suspend fun klaimTanpaPemilik(owner: String): Int
}
