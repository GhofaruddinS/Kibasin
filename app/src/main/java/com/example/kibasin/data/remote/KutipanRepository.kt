package com.example.kibasin.data.remote

import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Mengambil kutipan semangat dari REST API. Kalau offline, kena rate limit, atau
 * responsnya tidak valid, dipakai kutipan lokal supaya Beranda tidak kosong.
 */
class KutipanRepository(private val api: ZenQuotesApi) {

    private var cache: Kutipan? = null
    private var urutanLokal = 0

    /** Kutipan terakhir yang berhasil dimuat di sesi ini (null kalau belum pernah). */
    fun terakhir(): Kutipan? = cache

    suspend fun ambil(): Kutipan {
        val hasil = try {
            api.acak().firstOrNull()?.let(::keKutipan)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        val akhir = hasil ?: lokal()
        cache = akhir
        return akhir
    }

    private fun keKutipan(dto: ZenQuoteDto): Kutipan? {
        val teks = dto.teks?.trim().orEmpty()
        val penulis = dto.penulis?.trim().orEmpty()
        // ZenQuotes membalas "Too many requests" dengan penulis "zenquotes.io" saat kena batas.
        if (teks.isEmpty() || penulis.equals("zenquotes.io", ignoreCase = true)) return null
        return Kutipan(teks, penulis.ifEmpty { "Anonim" }, daring = true)
    }

    private fun lokal(): Kutipan {
        val k = KUTIPAN_LOKAL[urutanLokal % KUTIPAN_LOKAL.size]
        urutanLokal++
        return k
    }

    companion object {
        val KUTIPAN_LOKAL = listOf(
            Kutipan("Nilai bukan akhir cerita. Usahamu hari ini yang menentukan.", "Kibasin", false),
            Kutipan("Satu komponen yang dikibas lebih baik daripada seribu rencana.", "Kibasin", false),
            Kutipan("Mulai dari yang bobotnya paling besar, sisanya menyusul.", "Kibasin", false),
            Kutipan("Semester depan itu jauh. Semester ini masih bisa dikejar.", "Kibasin", false)
        )

        fun buat(): KutipanRepository {
            val klien = OkHttpClient.Builder()
                .connectTimeout(8, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build()
            val api = Retrofit.Builder()
                .baseUrl("https://zenquotes.io/")
                .client(klien)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ZenQuotesApi::class.java)
            return KutipanRepository(api)
        }
    }
}
