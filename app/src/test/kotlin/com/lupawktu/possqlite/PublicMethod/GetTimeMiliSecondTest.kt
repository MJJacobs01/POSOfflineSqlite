package com.lupawktu.possqlite.PublicMethod

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Phase-02 spec: "GetTimeMiliSecond: format stability (parse-back
 * assertions)".
 *
 * The helper parses "yyyy-MM-dd HH:mm:ss" (device default zone/locale, same
 * as GetDateNow) into epoch millis and returns it as a String; unparseable
 * input yields "0" because the ParseException is swallowed.
 */
class GetTimeMiliSecondTest {

    private val helper = GetTimeMiliSecond()

    @Test
    fun `a valid datetime round-trips through milliseconds`() {
        val datetime = "2017-06-01 12:30:45"
        val millis = helper.timeMiliSecond(datetime)
        assertNotNull(millis)
        assertTrue("expected digits, got $millis", millis!!.matches(Regex("\\d+")))
        val back = Date(millis.toLong())
        assertEquals(datetime, SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(back))
    }

    @Test
    fun `a GetDateNow value round-trips through milliseconds`() {
        // Same string in and out — no second clock read, so no flakiness.
        val datetime = GetDateNow.getDateNow()!!
        val millis = helper.timeMiliSecond(datetime)
        val back = Date(millis.toLong())
        assertEquals(datetime, SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(back))
    }

    @Test
    fun `unparseable input returns 0 — the ParseException is swallowed`() {
        assertEquals("0", helper.timeMiliSecond("not-a-date"))
        assertEquals("0", helper.timeMiliSecond(""))
    }

    @Test
    fun `null input throws NullPointerException — only ParseException is caught`() {
        // Legacy behaviour: sdf.parse(null) raises NPE, the catch block only
        // handles ParseException, so the NPE propagates to the caller.
        // Locked in so the Kotlin conversion keeps it (behaviour-identical).
        assertThrows(NullPointerException::class.java) {
            helper.timeMiliSecond(null)
        }
    }
}
