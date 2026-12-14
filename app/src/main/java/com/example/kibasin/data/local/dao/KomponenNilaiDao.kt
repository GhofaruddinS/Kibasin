package com.example.kibasin.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.kibasin.data.local.entity.KomponenNilai

@Dao
interface KomponenNilaiDao {

    @Query("SELECT * FROM komponen_nilai WHERE id = :id")
    suspend fun getById(id: Long): KomponenNilai?

    @Insert
    suspend fun insert(komponen: KomponenNilai): Long

    @Insert
    suspend fun insertAll(komponen: List<KomponenNilai>)

    @Update
    suspend fun update(komponen: KomponenNilai)

    @Query("DELETE FROM komponen_nilai WHERE id = :id")
    suspend fun deleteById(id: Long)
}
