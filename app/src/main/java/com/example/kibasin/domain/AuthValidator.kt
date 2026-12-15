package com.example.kibasin.domain

/** Validasi input login/daftar (murni Kotlin, bisa diuji tanpa Android). */
object AuthValidator {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    const val SANDI_MINIMAL = 6

    fun emailValid(email: String) = EMAIL.matches(email.trim())
    fun sandiValid(sandi: String) = sandi.length >= SANDI_MINIMAL
    fun namaValid(nama: String) = nama.trim().length >= 2
}
