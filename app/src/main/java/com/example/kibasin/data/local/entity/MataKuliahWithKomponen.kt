package com.example.kibasin.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/** Relasi one-to-many: satu mata kuliah punya banyak komponen nilai. */
data class MataKuliahWithKomponen(
    @Embedded val mataKuliah: MataKuliah,
    @Relation(parentColumn = "id", entityColumn = "mataKuliahId")
    val komponen: List<KomponenNilai>
)
