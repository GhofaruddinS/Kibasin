package com.example.kibasin.data.cloud

import com.example.kibasin.data.local.entity.KomponenNilai
import com.example.kibasin.data.local.entity.MataKuliah
import com.example.kibasin.data.local.entity.MataKuliahWithKomponen

/**
 * Konversi data Room <-> struktur Map yang disimpan di Firestore.
 * Murni Kotlin (tanpa kelas Firebase) supaya bisa dites. ID Room tidak ikut disimpan:
 * saat dipulihkan, ID dibuat ulang oleh database di perangkat tujuan.
 */
object CadanganMapper {

    fun keDaftarMap(data: List<MataKuliahWithKomponen>): List<Map<String, Any?>> =
        data.sortedWith(compareBy({ it.mataKuliah.semester }, { it.mataKuliah.nama })).map { item ->
            val mk = item.mataKuliah
            mapOf(
                "nama" to mk.nama,
                "sks" to mk.sks,
                "dosen" to mk.dosen,
                "semester" to mk.semester,
                "targetHuruf" to mk.targetHuruf,
                "tanggalUjian" to mk.tanggalUjian,
                "komponen" to item.komponen.sortedBy { it.id }.map { k ->
                    mapOf(
                        "nama" to k.nama,
                        "bobot" to k.bobot,
                        "nilai" to k.nilai,
                        "perkiraan" to k.perkiraan
                    )
                }
            )
        }

    /** Entri yang rusak (nama kosong, SKS/semester tidak masuk akal) dilewati, bukan menggagalkan semuanya. */
    fun dariDaftarMap(mentah: List<*>?): List<Pair<MataKuliah, List<KomponenNilai>>> =
        mentah.orEmpty().mapNotNull { entri ->
            val m = entri as? Map<*, *> ?: return@mapNotNull null
            val nama = (m["nama"] as? String)?.trim().orEmpty()
            val sks = (m["sks"] as? Number)?.toInt()
            val semester = (m["semester"] as? Number)?.toInt()
            if (nama.isEmpty() || sks == null || sks < 1 || semester == null || semester < 1) return@mapNotNull null

            val mk = MataKuliah(
                nama = nama,
                sks = sks,
                dosen = (m["dosen"] as? String).orEmpty(),
                semester = semester,
                targetHuruf = (m["targetHuruf"] as? String) ?: "A",
                tanggalUjian = (m["tanggalUjian"] as? Number)?.toLong()
            )
            val komponen = (m["komponen"] as? List<*>).orEmpty().mapNotNull { kEntri ->
                val k = kEntri as? Map<*, *> ?: return@mapNotNull null
                val namaK = (k["nama"] as? String)?.trim().orEmpty()
                val bobot = (k["bobot"] as? Number)?.toDouble()
                if (namaK.isEmpty() || bobot == null) return@mapNotNull null
                KomponenNilai(
                    mataKuliahId = 0,
                    nama = namaK,
                    bobot = bobot,
                    nilai = (k["nilai"] as? Number)?.toDouble(),
                    perkiraan = (k["perkiraan"] as? Number)?.toDouble()
                )
            }
            mk to komponen
        }
}
