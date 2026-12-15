package com.example.kibasin

import com.example.kibasin.data.remote.KutipanRepository
import com.example.kibasin.data.remote.ZenQuoteDto
import com.example.kibasin.data.remote.ZenQuotesApi
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class KutipanRepositoryTest {

    private fun api(blok: () -> List<ZenQuoteDto>) = object : ZenQuotesApi {
        override suspend fun acak(): List<ZenQuoteDto> = blok()
    }

    @Test
    fun respons_valid_dipakai_dan_ditandai_daring() = runBlocking {
        val repo = KutipanRepository(api { listOf(ZenQuoteDto("  Kerja keras.  ", "Seseorang")) })
        val k = repo.ambil()
        assertEquals("Kerja keras.", k.teks)
        assertEquals("Seseorang", k.penulis)
        assertTrue(k.daring)
        assertEquals(k, repo.terakhir())
    }

    @Test
    fun jaringan_gagal_memakai_kutipan_lokal() = runBlocking {
        val repo = KutipanRepository(api { throw IOException("offline") })
        val k = repo.ambil()
        assertFalse(k.daring)
        assertTrue(k in KutipanRepository.KUTIPAN_LOKAL)
    }

    @Test
    fun batas_permintaan_zenquotes_dianggap_gagal() = runBlocking {
        val repo = KutipanRepository(
            api { listOf(ZenQuoteDto("Too many requests. Obtain an auth key for unlimited access.", "zenquotes.io")) }
        )
        assertFalse(repo.ambil().daring)
    }

    @Test
    fun daftar_kosong_atau_teks_kosong_memakai_lokal() = runBlocking {
        assertFalse(KutipanRepository(api { emptyList() }).ambil().daring)
        assertFalse(KutipanRepository(api { listOf(ZenQuoteDto("", "A")) }).ambil().daring)
    }

    @Test
    fun kutipan_lokal_berganti_tiap_gagal() = runBlocking {
        val repo = KutipanRepository(api { throw IOException() })
        val a = repo.ambil()
        val b = repo.ambil()
        assertTrue(a != b)
    }

    @Test
    fun belum_pernah_memuat_terakhir_null() {
        assertNull(KutipanRepository(api { emptyList() }).terakhir())
    }
}
