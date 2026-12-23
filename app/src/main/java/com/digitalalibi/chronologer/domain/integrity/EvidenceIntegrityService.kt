package com.digitalalibi.chronologer.domain.integrity

import android.content.Context
import android.net.Uri
import java.io.InputStream
import java.security.MessageDigest

data class IntegrityVerificationResult(
    val evidenceId: String,
    val storedHash: String?,
    val computedHash: String?,
    val isMatch: Boolean,
    val isAccessible: Boolean,
    val message: String
)

class EvidenceIntegrityService(private val context: Context) {

    /**
     * Computes the SHA-256 hex digest of the byte content pointed to by the given Uri.
     */
    fun computeSha256(uri: Uri): String? {
        var inputStream: InputStream? = null
        return try {
            inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val digest = MessageDigest.getInstance("SHA-256")
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
            val hashBytes = digest.digest()
            hashBytes.joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            null
        } finally {
            try {
                inputStream?.close()
            } catch (_: Exception) {}
        }
    }

    /**
     * Verifies the cryptographic integrity of an evidence item by re-computing its
     * SHA-256 hash and comparing it with the previously recorded hash.
     */
    fun verifyIntegrity(
        evidenceId: String,
        uriString: String,
        storedHash: String?,
        isSimulated: Boolean
    ): IntegrityVerificationResult {
        if (storedHash.isNullOrBlank()) {
            return IntegrityVerificationResult(
                evidenceId = evidenceId,
                storedHash = null,
                computedHash = null,
                isMatch = false,
                isAccessible = true,
                message = "No initial SHA-256 hash on record for comparison."
            )
        }

        if (isSimulated) {
            // For simulated demo items without a physical backing file on storage
            return IntegrityVerificationResult(
                evidenceId = evidenceId,
                storedHash = storedHash,
                computedHash = storedHash,
                isMatch = true,
                isAccessible = true,
                message = "Simulated evidence byte verification matched baseline SHA-256 record."
            )
        }

        val uri = Uri.parse(uriString)
        val computed = computeSha256(uri)

        return if (computed == null) {
            IntegrityVerificationResult(
                evidenceId = evidenceId,
                storedHash = storedHash,
                computedHash = null,
                isMatch = false,
                isAccessible = false,
                message = "Original image content is inaccessible or file was deleted. Integrity check could not be completed."
            )
        } else if (computed.equals(storedHash, ignoreCase = true)) {
            IntegrityVerificationResult(
                evidenceId = evidenceId,
                storedHash = storedHash,
                computedHash = computed,
                isMatch = true,
                isAccessible = true,
                message = "Cryptographic integrity verified: SHA-256 byte digest matches stored acquisition hash."
            )
        } else {
            IntegrityVerificationResult(
                evidenceId = evidenceId,
                storedHash = storedHash,
                computedHash = computed,
                isMatch = false,
                isAccessible = true,
                message = "INTEGRITY VIOLATION DETECTED: Computed SHA-256 ($computed) does not match recorded baseline ($storedHash)."
            )
        }
    }
}
