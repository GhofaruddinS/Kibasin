package com.example.kibasin

import com.example.kibasin.domain.AuthValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {
    @Test
    fun email_valid_dan_tidak_valid() {
        assertTrue(AuthValidator.emailValid("la.ode@student.its.ac.id"))
        assertTrue(AuthValidator.emailValid("  a@b.co  "))
        assertFalse(AuthValidator.emailValid("tanpa-at.com"))
        assertFalse(AuthValidator.emailValid("a@b"))
        assertFalse(AuthValidator.emailValid(""))
    }

    @Test
    fun sandi_minimal_enam_karakter() {
        assertFalse(AuthValidator.sandiValid("12345"))
        assertTrue(AuthValidator.sandiValid("123456"))
    }

    @Test
    fun nama_minimal_dua_karakter_setelah_dipangkas() {
        assertFalse(AuthValidator.namaValid(" A "))
        assertTrue(AuthValidator.namaValid("Al"))
    }
}
