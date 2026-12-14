package com.example.kibasin.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Komponen penilaian (Tugas, Quiz, ETS, EAS, ...) milik satu mata kuliah.
 * Nama dan bobot ditentukan sendiri oleh pengguna sesuai RPS dosen.
 *
 * bobot     : persen terhadap nilai akhir (0-100).
 * nilai     : nilai yang sudah keluar. null = belum keluar.
 * perkiraan : tebakan pengguna untuk komponen yang belum keluar (dipakai untuk skenario).
 */
@Entity(
    tableName = "komponen_nilai",
    foreignKeys = [
        ForeignKey(
            entity = MataKuliah::class,
            parentColumns = ["id"],
            childColumns = ["mataKuliahId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("mataKuliahId")]
)
data class KomponenNilai(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mataKuliahId: Long,
    val nama: String,
    val bobot: Double,
    val nilai: Double? = null,
    val perkiraan: Double? = null
)
