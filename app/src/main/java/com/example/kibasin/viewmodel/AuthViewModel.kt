package com.example.kibasin.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kibasin.data.auth.AuthException
import com.example.kibasin.data.auth.AuthRepository
import com.example.kibasin.domain.AuthValidator
import kotlinx.coroutines.launch

/** State layar masuk/daftar. Setelah berhasil, navigasi berpindah otomatis lewat status login. */
class AuthViewModel(private val auth: AuthRepository) : ViewModel() {

    var modeDaftar by mutableStateOf(false)
        private set
    var nama by mutableStateOf("")
    var email by mutableStateOf("")
    var sandi by mutableStateOf("")
    var lihatSandi by mutableStateOf(false)
    var memuat by mutableStateOf(false)
        private set
    var galat by mutableStateOf<String?>(null)
        private set
    var info by mutableStateOf<String?>(null)
        private set
    var sudahCoba by mutableStateOf(false)
        private set

    val namaGalat get() = sudahCoba && modeDaftar && !AuthValidator.namaValid(nama)
    val emailGalat get() = sudahCoba && !AuthValidator.emailValid(email)
    val sandiGalat get() = sudahCoba && !AuthValidator.sandiValid(sandi)

    fun gantiMode() {
        modeDaftar = !modeDaftar
        sudahCoba = false
        galat = null
        info = null
    }

    fun kirim() {
        sudahCoba = true
        galat = null
        info = null
        if (namaGalat || emailGalat || sandiGalat) return
        jalankan {
            if (modeDaftar) auth.daftar(nama, email, sandi) else auth.masuk(email, sandi)
        }
    }

    fun masukGoogle(activity: Context) {
        galat = null
        info = null
        jalankan { auth.masukDenganGoogle(activity) }
    }

    fun lupaSandi() {
        galat = null
        info = null
        if (!AuthValidator.emailValid(email)) {
            sudahCoba = true
            galat = "Isi email yang valid dulu, lalu ketuk \"Lupa kata sandi?\"."
            return
        }
        jalankan {
            auth.kirimResetSandi(email)
            info = "Tautan reset kata sandi sudah dikirim ke ${email.trim()}."
        }
    }

    private fun jalankan(blok: suspend () -> Unit) {
        if (memuat) return
        memuat = true
        viewModelScope.launch {
            try {
                blok()
            } catch (e: AuthException) {
                galat = e.message
            } finally {
                memuat = false
            }
        }
    }
}
