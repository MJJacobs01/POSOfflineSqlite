package com.lupawktu.possqlite.PublicMethod

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Phase-02 spec: "SHA512Password: known-vector test (fixed input -> expected
 * hex digest), empty/null input behaviour."
 *
 * The expected digests were generated independently with Python hashlib:
 * SHA-512 over (salt bytes ++ text bytes), lowercase hex. That matches the
 * legacy Java loop `Integer.toString((bytes[i] & 0xff) + 0x100, 16)
 * .substring(1)`, which is just two-digit lowercase hex per byte.
 *
 * The crypto itself must NOT change in this phase (PBKDF2 upgrade is a
 * later phase) — these tests lock the current algorithm in.
 */
class SHA512PasswordTest {

    private val sha = SHA512Password()

    @Test
    fun `acak returns the fixed legacy secret`() {
        assertEquals("Xdc\$ag67#@a", sha.acak())
    }

    @Test
    fun `Hash matches the known SHA-512 vector for a fixed input`() {
        // SHA-512("Xdc$ag67#@a" ++ "secret123"), lowercase hex.
        assertEquals(
            "66f46893477734eb672e823062bb1ab252a7c1ebb1a76a700e271a8535c3908" +
                "30f580308b3ad862d97cb85ef9499657ea448e780483a924298ffbb353a9c7a3f",
            sha.Hash("secret123", "Xdc\$ag67#@a"),
        )
    }

    @Test
    fun `Hash matches the known vector when the salt comes from acak`() {
        // SHA-512(acak() ++ "Password1") — the exact combination
        // UserProses uses for password hashing.
        assertEquals(
            "2e094ef78912c584f319ce43fc8cb4f991e71cbe3b8b8176d6f3c43c9568d81c" +
                "c42bd6cc6bfc34cb1786448deb07752be3a7518fc7d90fd59f7366341bf0d34c",
            sha.Hash("Password1", sha.acak()),
        )
    }

    @Test
    fun `empty text hashes just the salt`() {
        // SHA-512("Xdc$ag67#@a" ++ "") == SHA-512 of the salt alone.
        assertEquals(
            "b40672463920e18458523c50d86ea940314704cd403b4895c0bc1cb3c8dfcf9" +
                "115cf95ff5d47124853f91eee81eab12bea63ff101630bd01da5bf02a7c325b71",
            sha.Hash("", sha.acak()),
        )
    }

    @Test
    fun `null text returns null — the NPE is caught inside Hash`() {
        // Legacy behaviour: text.getBytes() throws NPE for null, the broad
        // `catch (Exception)` swallows it and the method returns null.
        // Locked in here so the Kotlin conversion keeps it (phase-02 rule:
        // behaviour-identical).
        assertNull(sha.Hash(null, sha.acak()))
    }

    @Test
    fun `null salt returns null — same caught-NPE path`() {
        assertNull(sha.Hash("text", null))
    }

    @Test
    fun `Hash is deterministic and salt-sensitive`() {
        assertEquals(sha.Hash("abc", "salt1"), sha.Hash("abc", "salt1"))
        assertNotEquals(sha.Hash("abc", "salt1"), sha.Hash("abc", "salt2"))
        assertNotEquals(sha.Hash("abc", "salt1"), sha.Hash("abd", "salt1"))
    }
}
