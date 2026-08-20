package com.ivinnovations.bmitrack

import com.ivinnovations.bmitrack.domain.usecase.Validators
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun `empty weight is invalid`() {
        assertFalse(Validators.weight("", isKg = true).isValid)
    }

    @Test
    fun `non-numeric weight is invalid`() {
        assertFalse(Validators.weight("abc", isKg = true).isValid)
    }

    @Test
    fun `negative weight is invalid`() {
        assertFalse(Validators.weight("-10", isKg = true).isValid)
    }

    @Test
    fun `unreasonably large weight is invalid`() {
        assertFalse(Validators.weight("900", isKg = true).isValid)
    }

    @Test
    fun `realistic kg weight is valid`() {
        assertTrue(Validators.weight("70.5", isKg = true).isValid)
    }

    @Test
    fun `empty height is invalid`() {
        assertFalse(Validators.height("", isCm = true).isValid)
    }

    @Test
    fun `non-numeric height is invalid`() {
        assertFalse(Validators.height("tall", isCm = true).isValid)
    }

    @Test
    fun `realistic cm height is valid`() {
        assertTrue(Validators.height("175", isCm = true).isValid)
    }

    @Test
    fun `invalid email is rejected`() {
        assertFalse(Validators.email("not-an-email").isValid)
    }

    @Test
    fun `valid email is accepted`() {
        assertTrue(Validators.email("user@example.com").isValid)
    }

    @Test
    fun `password mismatch is rejected`() {
        assertFalse(Validators.confirmPassword("Password1", "Password2").isValid)
    }

    @Test
    fun `matching passwords are accepted`() {
        assertTrue(Validators.confirmPassword("Password1", "Password1").isValid)
    }

    @Test
    fun `weak password is rejected`() {
        assertFalse(Validators.password("abc").isValid)
    }

    @Test
    fun `strong password is accepted`() {
        assertTrue(Validators.password("Password123").isValid)
    }
}
