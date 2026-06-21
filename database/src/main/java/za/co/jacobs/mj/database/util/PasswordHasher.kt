package za.co.jacobs.mj.database.util

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Salted SHA-512 password hashing for the data layer. Kotlin replacement for the legacy
 * `SHA512Password.java` helper.
 *
 * Note: the original Java login was subtly broken – it re-hashed the entered password with a *new*
 * random salt on every attempt, so the hash could never match the stored one. This implementation
 * fixes that by persisting the salt alongside the hash and reusing it during verification.
 *
 * Storage format is `"<hexSalt>:<hexHash>"`, kept in [za.co.jacobs.mj.database.model.User.password].
 */
object PasswordHasher {

    private const val SALT_BYTES = 16
    private const val SEPARATOR = ":"

    /**
     * Hashes [password] with a freshly generated random salt.
     *
     * @return a `"salt:hash"` string suitable for persisting; pass it to [verify] later.
     */
    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val hash = sha512(salt + password.toByteArray(Charsets.UTF_8))
        return salt.toHex() + SEPARATOR + hash.toHex()
    }

    /**
     * Verifies [password] against a value previously produced by [hash].
     *
     * @param password the plain-text password entered by the user.
     * @param stored   the `"salt:hash"` value loaded from the database.
     * @return `true` when the password matches, `false` otherwise (including malformed [stored]).
     */
    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(SEPARATOR)
        if (parts.size != 2) return false
        val salt = parts[0].fromHex() ?: return false
        val expected = parts[1]
        val actual = sha512(salt + password.toByteArray(Charsets.UTF_8)).toHex()
        //  Constant-time comparison to avoid leaking match progress via timing.
        return MessageDigest.isEqual(actual.toByteArray(), expected.toByteArray())
    }

    /**
     * Derives a stable, non-reversible secret key from the username/email pair – retained because
     * the [za.co.jacobs.mj.database.model.User] schema carries a `secretKey` column.
     */
    fun secretKey(username: String, email: String): String =
        sha512("$username&$email".toByteArray(Charsets.UTF_8)).toHex()

    private fun sha512(bytes: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-512").digest(bytes)

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHex(): ByteArray? =
        if (length % 2 != 0) null
        else runCatching { chunked(2).map { it.toInt(16).toByte() }.toByteArray() }.getOrNull()
}
