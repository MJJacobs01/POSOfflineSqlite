package com.lupawktu.possqlite.PublicMethod

import java.security.MessageDigest

/**
 * Legacy SHA-512 password hashing.
 *
 * Phase-02: converted from Java, behaviour-identical. The PBKDF2 + per-user
 * salt security upgrade is a LATER phase — do not change the algorithm here
 * (specs/plan phase-02 rules).
 *
 * Hash() semantics preserved exactly: on any exception — including the NPE
 * thrown for null input, which the broad catch swallows — the method returns
 * null. The parameters are nullable on purpose so Kotlin callers reproduce
 * the legacy null→null behaviour too (locked in by SHA512PasswordTest).
 */
class SHA512Password {

    fun acak(): String = "Xdc\$ag67#@a"

    @Suppress("FunctionNaming") // "Hash" is the legacy Java method name — kept for Java interop.
    fun Hash(text: String?, salt: String?): String? {
        var generatePassword: String? = null
        try {
            val md = MessageDigest.getInstance("SHA-512")
            // Legacy null behaviour: a null text/salt raises NPE right here,
            // the catch below swallows it and the method returns null. The
            // `!!` reproduces that exactly (the NPE only ever reaches the
            // swallowed path); see the null-input tests.
            // toByteArray(UTF-8) == the legacy getBytes("UTF-8"); "UTF-8" is
            // always a valid charset, so the caught UnsupportedEncoding path
            // was unreachable there and stays unreachable here.
            md.update(salt!!.toByteArray(Charsets.UTF_8))
            val bytes = md.digest(text!!.toByteArray(Charsets.UTF_8))
            val sb = StringBuilder()
            for (b in bytes) {
                sb.append(Integer.toString((b.toInt() and 0xff) + 0x100, 16).substring(1))
            }
            generatePassword = sb.toString()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return generatePassword
    }
}
