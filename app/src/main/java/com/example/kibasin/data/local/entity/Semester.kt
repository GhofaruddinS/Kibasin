package com.example.kibasin.data.local.entity

import androidx.room.Entity

/**
 * Semester yang didaftarkan sendiri oleh pengguna (mis. semester yang sedang berjalan tapi belum ada
 * mata kuliahnya). Semester yang punya mata kuliah otomatis ikut tampil tanpa perlu didaftarkan.
 */
@Entity(tableName = "semester", primaryKeys = ["ownerUid", "nomor"])
data class Semester(
    val ownerUid: String,
    val nomor: Int
)
