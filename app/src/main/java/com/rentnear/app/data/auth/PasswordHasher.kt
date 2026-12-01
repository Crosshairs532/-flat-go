package com.rentnear.app.data.auth

import android.os.Build
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class PasswordDigest(
    val salt: ByteArray,
    val hash: ByteArray,
    val algorithm: String,
    val iterations: Int,
)

class PasswordHasher @Inject constructor() {
    private val random = SecureRandom()

    internal suspend fun create(password: String): PasswordDigest = withContext(Dispatchers.Default) {
        val salt = ByteArray(16).also(random::nextBytes)
        val supportsSha256 = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        val algorithm = if (supportsSha256) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"
        val iterations = if (supportsSha256) 600_000 else 1_300_000
        PasswordDigest(salt, derive(password, salt, algorithm, iterations), algorithm, iterations)
    }

    internal suspend fun matches(password: String, digest: PasswordDigest): Boolean =
        withContext(Dispatchers.Default) {
            val computed = derive(password, digest.salt, digest.algorithm, digest.iterations)
            try {
                MessageDigest.isEqual(digest.hash, computed)
            } finally {
                computed.fill(0)
            }
        }

    private fun derive(password: String, salt: ByteArray, algorithm: String, iterations: Int): ByteArray {
        val characters = password.toCharArray()
        val spec = PBEKeySpec(characters, salt, iterations, 256)
        characters.fill('\u0000')
        return try {
            SecretKeyFactory.getInstance(algorithm).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
