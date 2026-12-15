package com.example.kibasin.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf

data class AkunPengguna(val uid: String, val email: String, val nama: String)

/** Pesan galat yang sudah berbahasa Indonesia, siap ditampilkan di layar. */
class AuthException(pesan: String) : Exception(pesan)

/**
 * Pembungkus Firebase Authentication (email + kata sandi).
 * [tersedia] = false kalau google-services.json belum dipasang: aplikasi tetap jalan tanpa login.
 */
class AuthRepository(private val context: Context) {

    val tersedia: Boolean by lazy { FirebaseApp.getApps(context).isNotEmpty() }

    private val auth: FirebaseAuth get() = FirebaseAuth.getInstance()

    fun penggunaSaatIni(): AkunPengguna? = if (tersedia) auth.currentUser?.keAkun() else null

    /** Emisi tiap status login berubah (masuk, keluar, token dicabut). */
    val pengguna: Flow<AkunPengguna?> = if (!tersedia) flowOf(null) else callbackFlow {
        val pendengar = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.keAkun()) }
        auth.addAuthStateListener(pendengar)
        awaitClose { auth.removeAuthStateListener(pendengar) }
    }

    suspend fun masuk(email: String, sandi: String) = panggil {
        auth.signInWithEmailAndPassword(email.trim(), sandi).tunggu()
    }

    suspend fun daftar(nama: String, email: String, sandi: String) = panggil {
        val hasil = auth.createUserWithEmailAndPassword(email.trim(), sandi).tunggu()
        val ubah = UserProfileChangeRequest.Builder().setDisplayName(nama.trim()).build()
        hasil.user?.updateProfile(ubah)?.tunggu()
        // Muat ulang supaya displayName yang baru diset ikut terbaca.
        hasil.user?.reload()?.tunggu()
    }

    /**
     * Login Google: ambil ID token lewat Credential Manager, tukar jadi kredensial Firebase.
     * [activity] harus Context Activity karena memunculkan pemilih akun Google.
     */
    suspend fun masukDenganGoogle(activity: Context) = panggil {
        val idKlien = webClientId()
            ?: throw AuthException(
                "Login Google belum dikonfigurasi. Aktifkan Google di Firebase, daftarkan SHA-1, " +
                    "lalu unduh ulang google-services.json."
            )
        val opsi = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(idKlien)
            .build()
        val permintaan = GetCredentialRequest.Builder().addCredentialOption(opsi).build()
        val kredensial = CredentialManager.create(activity).getCredential(activity, permintaan).credential
        if (kredensial !is CustomCredential ||
            kredensial.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw AuthException("Jenis kredensial tidak didukung.")
        }
        val token = GoogleIdTokenCredential.createFrom(kredensial.data).idToken
        auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).tunggu()
    }

    /**
     * default_web_client_id dibuat otomatis oleh plugin Google Services setelah Google diaktifkan
     * di Firebase. Dicari lewat nama supaya project tetap bisa dibuild tanpa google-services.json.
     */
    private fun webClientId(): String? {
        val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (id == 0) null else context.getString(id)
    }

    suspend fun kirimResetSandi(email: String) = panggil {
        auth.sendPasswordResetEmail(email.trim()).tunggu()
    }

    fun keluar() {
        if (tersedia) auth.signOut()
    }

    private suspend fun panggil(blok: suspend () -> Unit) {
        if (!tersedia) throw AuthException("Firebase belum dikonfigurasi. Tambahkan google-services.json.")
        try {
            blok()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw AuthException(terjemahkan(e))
        }
    }

    private fun terjemahkan(e: Exception): String = when (e) {
        is AuthException -> e.message ?: "Terjadi kesalahan."
        is GetCredentialCancellationException -> "Login Google dibatalkan."
        is NoCredentialException ->
            "Tidak ada akun Google di perangkat ini. Tambahkan akun Google di Pengaturan HP, lalu coba lagi."
        is GetCredentialException ->
            "Login Google gagal. Pastikan SHA-1 sudah didaftarkan di Firebase dan Google Play Services aktif."
        is FirebaseAuthInvalidUserException -> "Akun dengan email ini tidak ditemukan."
        is FirebaseAuthInvalidCredentialsException -> "Email atau kata sandi salah."
        is FirebaseAuthUserCollisionException -> "Email ini sudah terdaftar. Silakan masuk."
        is FirebaseAuthWeakPasswordException -> "Kata sandi terlalu lemah. Pakai minimal 6 karakter."
        is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan. Coba lagi beberapa saat lagi."
        is FirebaseNetworkException -> "Tidak ada koneksi internet."
        else -> e.message?.takeIf { it.isNotBlank() } ?: "Terjadi kesalahan. Coba lagi."
    }

    private fun FirebaseUser.keAkun() = AkunPengguna(
        uid = uid,
        email = email.orEmpty(),
        nama = displayName?.takeIf { it.isNotBlank() } ?: email?.substringBefore('@').orEmpty()
    )
}
