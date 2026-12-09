
package com.example.pichaev.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 120_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    fun hash(password: String): Pair<String, String> {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val result = derive(password, salt)

        return Base64.encodeToString(result, Base64.NO_WRAP) to
                Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun verify(password: String, hash: String, salt: String): Boolean {
        val savedHash = Base64.decode(hash, Base64.NO_WRAP)
        val saltBytes = Base64.decode(salt, Base64.NO_WRAP)
        return MessageDigest.isEqual(derive(password, saltBytes), savedHash)
    }
}
