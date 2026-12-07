package com.jd.fitness

import com.jd.fitness.data.backup.BackupJsonValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupValidationTest {

    @Test
    fun testValidBackupPassesValidation() {
        val validJson = """
            {
              "app": "Cadence",
              "export_version": 2,
              "exported_at": 1700000000000,
              "user_name": "Alex",
              "habits": [
                { "id": 1, "title": "Hydration", "category": "NUTRITION", "orderIndex": 1, "isDefault": true }
              ]
            }
        """.trimIndent()

        val result = BackupJsonValidator.parseAndValidate(validJson)
        assertTrue(result.isSuccess)
        val parsed = result.getOrThrow()
        assertEquals("Cadence", parsed.app)
        assertEquals(2, parsed.exportVersion)
        assertEquals("Alex", parsed.userName)
        assertEquals(1, parsed.habits.size)
    }

    @Test
    fun testEmptyAndBlankPayloadsRejected() {
        assertTrue(BackupJsonValidator.parseAndValidate("").isFailure)
        assertTrue(BackupJsonValidator.parseAndValidate("   \n\t  ").isFailure)
    }

    @Test
    fun testOversizedPayloadRejected() {
        val padding = "a".repeat(10 * 1024 * 1024 + 64)
        val oversized = """{"app":"Cadence","export_version":2,"user_name":"$padding"}"""
        val result = BackupJsonValidator.parseAndValidate(oversized)
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("10 MB") == true)
    }

    @Test
    fun testUnsupportedExportVersionRejected() {
        val zeroVersion = """{"app":"Cadence","export_version":0,"user_name":"Alex"}"""
        val negativeVersion = """{"app":"Cadence","export_version":-1,"user_name":"Alex"}"""

        assertTrue(BackupJsonValidator.parseAndValidate(zeroVersion).isFailure)
        assertTrue(BackupJsonValidator.parseAndValidate(negativeVersion).isFailure)
    }

    @Test
    fun testMalformedJsonRejected() {
        val malformed = """{"app": "Cadence", "export_version": 2, "habits": [BROKEN"""
        assertTrue(BackupJsonValidator.parseAndValidate(malformed).isFailure)
    }
}
