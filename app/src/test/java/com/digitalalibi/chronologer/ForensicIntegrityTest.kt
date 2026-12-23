package com.digitalalibi.chronologer

import org.junit.Assert.*
import org.junit.Test
import java.security.MessageDigest

class ForensicIntegrityTest {

    @Test
    fun testSha256DigestConsistency() {
        val testBytes = "FORENSIC_EXAMINATION_DATA_STREAM_2026".toByteArray(Charsets.UTF_8)
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(testBytes).joinToString("") { "%02x".format(it) }

        // Recalculate and ensure bitwise consistency
        val digest2 = MessageDigest.getInstance("SHA-256")
        val hash2 = digest2.digest(testBytes).joinToString("") { "%02x".format(it) }

        assertEquals(hash, hash2)
        assertEquals(64, hash.length) // SHA-256 is 64 hex characters (256 bits)
    }

    @Test
    fun testSha256MismatchDetection() {
        val originalBytes = "AUTHENTIC_CAMERA_JPEG_BITSTREAM".toByteArray(Charsets.UTF_8)
        val tamperedBytes = "TAMPERED_CAMERA_JPEG_BITSTREAM".toByteArray(Charsets.UTF_8)

        val hashOriginal = MessageDigest.getInstance("SHA-256").digest(originalBytes).joinToString("") { "%02x".format(it) }
        val hashTampered = MessageDigest.getInstance("SHA-256").digest(tamperedBytes).joinToString("") { "%02x".format(it) }

        assertNotEquals(hashOriginal, hashTampered)
    }
}
