package com.example.kibasin.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

/** Endpoint REST: GET https://zenquotes.io/api/random -> [{"q": "...", "a": "..."}] */
interface ZenQuotesApi {
    @GET("api/random")
    suspend fun acak(): List<ZenQuoteDto>
}

data class ZenQuoteDto(
    @SerializedName("q") val teks: String? = null,
    @SerializedName("a") val penulis: String? = null
)

/** Kutipan yang ditampilkan di Beranda. [daring] = true kalau berasal dari API. */
data class Kutipan(val teks: String, val penulis: String, val daring: Boolean)
