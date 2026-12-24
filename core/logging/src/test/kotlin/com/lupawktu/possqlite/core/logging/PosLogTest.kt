package com.lupawktu.possqlite.core.logging

import android.util.Log
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowLog

/**
 * Phase-01 test spec: verify PosLog's tag formatting (`POS/<area>`) and
 * message passthrough via Robolectric's ShadowLog — `android.util.Log` is a
 * no-op stub in plain JVM unit tests, so ShadowLog is the only way to
 * observe what the helper actually writes (interview decision 2026-12-24).
 */
@RunWith(RobolectricTestRunner::class)
class PosLogTest {

    @Before
    fun setUp() {
        ShadowLog.reset()
    }

    @Test
    fun `i logs the POS-prefixed area tag and passes the message through`() {
        PosLog.i("Nav", "back stack changed")

        val logs = ShadowLog.getLogs()
        assertEquals(1, logs.size)
        assertEquals("POS/Nav", logs[0].tag)
        assertEquals("back stack changed", logs[0].msg)
        assertEquals(Log.INFO, logs[0].type)
        assertNull(logs[0].throwable)
    }

    @Test
    fun `w logs at warning level with the POS-prefixed tag`() {
        PosLog.w("Data", "slow query")

        val logs = ShadowLog.getLogs()
        assertEquals(1, logs.size)
        assertEquals("POS/Data", logs[0].tag)
        assertEquals("slow query", logs[0].msg)
        assertEquals(Log.WARN, logs[0].type)
    }

    @Test
    fun `e logs at error level and attaches the throwable when given`() {
        val boom = IllegalStateException("boom")
        PosLog.e("Sync", "sync failed", boom)

        val logs = ShadowLog.getLogs()
        assertEquals(1, logs.size)
        assertEquals("POS/Sync", logs[0].tag)
        assertEquals("sync failed", logs[0].msg)
        assertEquals(Log.ERROR, logs[0].type)
        assertSame(boom, logs[0].throwable)
    }

    @Test
    fun `e accepts a missing throwable`() {
        PosLog.e("Sync", "sync failed")

        val logs = ShadowLog.getLogs()
        assertEquals(1, logs.size)
        assertEquals("POS/Sync", logs[0].tag)
        assertNull(logs[0].throwable)
    }

    @Test
    fun `repeated calls accumulate one log item each`() {
        PosLog.i("Nav", "first")
        PosLog.w("Nav", "second")

        val logs = ShadowLog.getLogs()
        assertEquals(2, logs.size)
        assertEquals("POS/Nav", logs[0].tag)
        assertEquals("POS/Nav", logs[1].tag)
    }
}