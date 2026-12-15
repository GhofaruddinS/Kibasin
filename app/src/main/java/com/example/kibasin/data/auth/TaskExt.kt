package com.example.kibasin.data.auth

import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Menunggu Task Firebase/Google Play Services tanpa dependency coroutines-play-services. */
internal suspend fun <T> Task<T>.tunggu(): T = suspendCancellableCoroutine { lanjut ->
    addOnCompleteListener { t ->
        if (t.isSuccessful) lanjut.resume(t.result)
        else lanjut.resumeWithException(t.exception ?: Exception("Operasi gagal"))
    }
}
