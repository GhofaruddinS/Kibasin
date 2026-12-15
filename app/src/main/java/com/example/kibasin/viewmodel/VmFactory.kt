package com.example.kibasin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras

/** Factory kecil supaya ViewModel bisa menerima repository lewat constructor. */
object VmFactory {
    fun <T : ViewModel> of(buat: () -> T): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <V : ViewModel> create(modelClass: Class<V>, extras: CreationExtras): V = buat() as V
    }
}
