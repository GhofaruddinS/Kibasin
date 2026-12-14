package com.example.kibasin.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.kibasin.data.local.dao.KomponenNilaiDao
import com.example.kibasin.data.local.dao.MataKuliahDao
import com.example.kibasin.data.local.dao.SemesterDao
import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.data.local.entity.Semester

@Database(
    entities = [MataKuliah::class, KomponenNilai::class, Semester::class],
    version = 4,
    exportSchema = false
)
abstract class KibasinDatabase : RoomDatabase() {

    abstract fun mataKuliahDao(): MataKuliahDao
    abstract fun komponenNilaiDao(): KomponenNilaiDao
    abstract fun semesterDao(): SemesterDao

    companion object {
        @Volatile
        private var INSTANCE: KibasinDatabase? = null

        /** v2: kolom perkiraan nilai untuk komponen yang belum keluar. */
        private val MIGRASI_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE komponen_nilai ADD COLUMN perkiraan REAL")
            }
        }

        /** v3: tiap mata kuliah punya pemilik (UID akun) supaya data tidak tercampur antar akun. */
        private val MIGRASI_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE mata_kuliah ADD COLUMN ownerUid TEXT NOT NULL DEFAULT ''")
            }
        }

        /** v4: daftar semester yang didaftarkan pengguna (termasuk semester yang belum punya mata kuliah). */
        private val MIGRASI_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `semester` (`ownerUid` TEXT NOT NULL, `nomor` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`ownerUid`, `nomor`))"
                )
            }
        }

        fun get(context: Context): KibasinDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KibasinDatabase::class.java,
                    "kibasin.db"
                ).addMigrations(MIGRASI_1_2, MIGRASI_2_3, MIGRASI_3_4).build().also { INSTANCE = it }
            }
    }
}
