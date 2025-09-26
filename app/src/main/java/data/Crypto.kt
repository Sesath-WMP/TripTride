package data

import java.security.MessageDigest
import java.security.SecureRandom

object Crypto {
    private val rnd = SecureRandom()

    fun generateSalt(bytes: Int = 16): String {
        val b = ByteArray(bytes)
        rnd.nextBytes(b)
        return b.joinToString("") { "%02x".format(it) }
    }

    private fun sha256(input: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        return md.digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }

    fun hashPassword(password: String, saltHex: String): String =
        sha256("$saltHex:$password")
}
