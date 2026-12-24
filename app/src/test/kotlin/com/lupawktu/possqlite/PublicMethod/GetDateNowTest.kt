package com.lupawktu.possqlite.PublicMethod

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.TimeZone

/**
 * Phase-02 spec: "GetDateNow / GetTimeMiliSecond: format stability
 * (parse-back assertions)."
 *
 * The legacy methods format with GMT+7 hard-coded (except getDateTimespan,
 * see below) but parse with the device default zone, so the tests round-trip
 * with a SimpleDateFormat configured the same way the implementation is.
 */
class GetDateNowTest {

    private val gmt7 = TimeZone.getTimeZone("GMT+7")

    private fun parseBack(pattern: String, value: String, useGmt7: Boolean = true): String {
        val sdf = SimpleDateFormat(pattern)
        if (useGmt7) sdf.timeZone = gmt7
        val parsed = sdf.parse(value) // throws IllegalArgumentException on bad format
        assertNotNull(parsed)
        return sdf.format(parsed!!)
    }

    @Test
    fun `getDateNow is yyyy-MM-dd HH-mm-ss in GMT+7 and parses back unchanged`() {
        val now = GetDateNow.getDateNow()
        assertNotNull(now)
        assertEquals(now, parseBack("yyyy-MM-dd HH:mm:ss", now!!))
    }

    @Test
    fun `getDateOnly is yyyy-MM-dd and parses back unchanged`() {
        val date = GetDateNow.getDateOnly()
        assertNotNull(date)
        assertEquals(date, parseBack("yyyy-MM-dd", date!!))
    }

    @Test
    fun `getTimeOnly is HH-mm and parses back unchanged`() {
        val time = GetDateNow.getTimeOnly()
        assertNotNull(time)
        assertEquals(time, parseBack("HH:mm", time!!))
    }

    @Test
    fun `getTimeMaxOnly is HH-mm about 120 minutes after now`() {
        // Reference is getTimeOnly() (same HH-mm pattern) — parsing a full
        // "yyyy-MM-dd HH:mm:ss" string with an "HH:mm" formatter would throw.
        val now = GetDateNow.getTimeOnly()!!
        val max = GetDateNow.getTimeMaxOnly()
        assertNotNull(max)
        assertEquals(max, parseBack("HH:mm", max!!))

        // Both values are "HH:mm" on the (GMT+7) calendar day; compute the
        // minute difference with a midnight wrap guard. The two calls happen
        // milliseconds apart, so a 119..121 minute window absorbs the skew.
        val fmt = SimpleDateFormat("HH:mm").apply { timeZone = gmt7 }
        val nowMinutes = fmt.parse(now)!!.time
        val maxMinutes = fmt.parse(max)!!.time
        var diffMinutes = (maxMinutes - nowMinutes) / 60_000.0
        if (diffMinutes < 0) diffMinutes += 24 * 60.0
        assertTrue(
            "expected ~120 minutes ahead, got $diffMinutes",
            diffMinutes in 119.0..121.0,
        )
    }

    @Test
    fun `getDateTimespan currently returns null — legacy bug locked in`() {
        // Legacy bug, preserved behaviour-identically in phase-02: the method
        // formats into the static `dateNow` field but RETURNS `dateTimespan`,
        // which is never assigned — so it always returns null (and it is the
        // only method that forgets the GMT+7 zone). No caller uses it
        // (verified by grep). Cleanup belongs to a later phase; noted here so
        // the Kotlin conversion does not "fix" it by accident.
        assertNull(GetDateNow.getDateTimespan())
    }
}
