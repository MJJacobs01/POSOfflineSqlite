package com.lupawktu.possqlite.PublicMethod

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.TimeZone

/**
 * Legacy date/time helpers.
 *
 * Phase-02: converted from Java, behaviour-identical. The Java class had
 * static methods + static fields, so this is a Kotlin `object` with
 * `@JvmStatic` functions — Java callers keep using `GetDateNow.getDateNow()`.
 *
 * The GMT+7 hard-coding and the stale-field-on-exception behaviour (methods
 * return the previously computed value when the try block fails) are part of
 * the legacy behaviour and preserved.
 *
 * getDateTimespan() has a legacy bug that phase-02 deliberately keeps —
 * see the comment there.
 */
object GetDateNow {

    private var dateNow: String? = null
    private var dateOnly: String? = null
    private var timeOnly: String? = null
    private var dateTimespan: String? = null
    private var maxTime: String? = null

    @JvmStatic
    @android.annotation.SuppressLint("SimpleDateFormat")
    fun getDateNow(): String? {
        try {
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            sdf.timeZone = TimeZone.getTimeZone("GMT+7")
            dateNow = sdf.format(c.time)
        } catch (e: Exception) {
            println("Cannot Get date now")
        }
        return dateNow
    }

    @JvmStatic
    @android.annotation.SuppressLint("SimpleDateFormat")
    fun getDateOnly(): String? {
        try {
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("yyyy-MM-dd")
            sdf.timeZone = TimeZone.getTimeZone("GMT+7")
            dateOnly = sdf.format(c.time)
        } catch (e: Exception) {
            println("Cannot get date only")
        }
        return dateOnly
    }

    @JvmStatic
    @android.annotation.SuppressLint("SimpleDateFormat")
    fun getTimeOnly(): String? {
        try {
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("HH:mm")
            sdf.timeZone = TimeZone.getTimeZone("GMT+7")
            timeOnly = sdf.format(c.time)
        } catch (e: Exception) {
            println("Cannot get date only")
        }
        return timeOnly
    }

    @JvmStatic
    @android.annotation.SuppressLint("SimpleDateFormat")
    fun getTimeMaxOnly(): String? {
        try {
            val c = Calendar.getInstance()
            c.add(Calendar.MINUTE, 120)
            val sdf = SimpleDateFormat("HH:mm")
            sdf.timeZone = TimeZone.getTimeZone("GMT+7")
            maxTime = sdf.format(c.time)
        } catch (e: Exception) {
            println("Cannot get date only")
        }
        return maxTime
    }

    /**
     * Legacy bug, preserved behaviour-identically (phase-02 rule): the method
     * formats into the static `dateNow` field but RETURNS `dateTimespan`,
     * which is never assigned — so it always returns null (and it is the only
     * method that forgets the GMT+7 zone). No caller uses it (verified by
     * grep); locked in by GetDateNowTest. Cleanup belongs to a later phase —
     * do NOT "fix" it here.
     */
    @JvmStatic
    @android.annotation.SuppressLint("SimpleDateFormat")
    fun getDateTimespan(): String? {
        try {
            val c = Calendar.getInstance()
            val sdf = SimpleDateFormat("MM/dd/yyyy HH:mm:ss")
            dateNow = sdf.format(c.time)
        } catch (e: Exception) {
            println("Cannot get date only")
        }
        return dateTimespan
    }
}
