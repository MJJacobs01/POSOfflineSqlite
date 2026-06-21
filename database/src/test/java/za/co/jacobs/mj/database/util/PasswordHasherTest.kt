package za.co.jacobs.mj.database.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Unit tests for [PasswordHasher]. */
class PasswordHasherTest {

    @Test
    fun `verify accepts the original password`() {
        val stored = PasswordHasher.hash("s3cret")
        assertTrue(PasswordHasher.verify("s3cret", stored))
    }

    @Test
    fun `verify rejects a wrong password`() {
        val stored = PasswordHasher.hash("s3cret")
        assertFalse(PasswordHasher.verify("wrong", stored))
    }

    @Test
    fun `hashing the same password twice yields different salted values`() {
        //  Random salt means two hashes of the same password must differ, yet both must verify.
        val a = PasswordHasher.hash("samePassword")
        val b = PasswordHasher.hash("samePassword")
        assertNotEquals(a, b)
        assertTrue(PasswordHasher.verify("samePassword", a))
        assertTrue(PasswordHasher.verify("samePassword", b))
    }

    @Test
    fun `verify returns false for a malformed stored value`() {
        assertFalse(PasswordHasher.verify("anything", "not-a-valid-hash"))
    }
}
