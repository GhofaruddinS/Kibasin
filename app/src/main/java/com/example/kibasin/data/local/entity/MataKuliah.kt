package com.example.kibasin.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Satu mata kuliah di satu semester.
 * targetHuruf  : target nilai akhir (A, AB, B, ...).
 * tanggalUjian : tanggal EAS (UTC midnight, opsional) untuk pengingat.
 * ownerUid    : UID akun Firebase pemilik data ("" = belum dimiliki akun mana pun / mode tanpa login).
 */
@Entity(tableName = "mata_kuliah")
data class MataKuliah(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val sks: Int,
    val dosen: String = "",
    val semester: Int,
    val targetHuruf: String = "A",
    val tanggalUjian: Long? = null,
    @ColumnInfo(defaultValue = "''") val ownerUid: String = ""
)
