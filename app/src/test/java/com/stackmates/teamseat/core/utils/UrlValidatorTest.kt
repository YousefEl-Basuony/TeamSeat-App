package com.stackmates.teamseat.core.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlValidatorTest {

    @Test
    fun `valid urls with and without scheme pass`() {
        assertTrue(UrlValidator.isValidUrl("https://github.com/YousefEl-Basuony/TeamSeat-App"))
        assertTrue(UrlValidator.isValidUrl("http://linkedin.com/in/youssef"))
        assertTrue(UrlValidator.isValidUrl("github.com/user/repo"))
        assertTrue(UrlValidator.isValidUrl("drive.google.com/drive/folders/abc123"))
        assertTrue(UrlValidator.isValidUrl("portfolio.dev/projects"))
        assertTrue(UrlValidator.isValidUrl("university.edu.eg/cs"))
    }

    @Test
    fun `plain text and malformed urls fail`() {
        assertFalse(UrlValidator.isValidUrl("just some text", allowBlank = true))
        assertFalse(UrlValidator.isValidUrl("github", allowBlank = true))
        assertFalse(UrlValidator.isValidUrl("https://github", allowBlank = true))
        assertFalse(UrlValidator.isValidUrl("http://not valid.com", allowBlank = true))
        assertFalse(UrlValidator.isValidUrl("ftp://example.com", allowBlank = true))
        assertFalse(UrlValidator.isValidUrl("", allowBlank = false))
    }

    @Test
    fun `normalizeUrl prepends https when missing`() {
        assertEquals("https://github.com/user/repo", UrlValidator.normalizeUrl("github.com/user/repo"))
        assertEquals("https://linkedin.com/in/me", UrlValidator.normalizeUrl("https://linkedin.com/in/me"))
        assertEquals("", UrlValidator.normalizeUrl("   "))
    }

    @Test
    fun `validateOrError returns arabic error for invalid link`() {
        assertNull(UrlValidator.validateOrError("github.com/teamseat"))
        assertEquals(UrlValidator.INVALID_URL_ERROR, UrlValidator.validateOrError("invalid_link"))
    }
}
