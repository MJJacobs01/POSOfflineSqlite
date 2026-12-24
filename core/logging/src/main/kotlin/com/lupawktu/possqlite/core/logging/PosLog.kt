package com.lupawktu.possqlite.core.logging

import android.util.Log

/**
 * Single entry point for all POSSQLite logging.
 *
 * Every line is prefixed with `POS` so the whole app can be isolated in
 * logcat with one filter:
 *
 * ```
 * adb logcat -s "POS/Nav" "POS/Data"
 * ```
 *
 * Callers pass a short area tag (`Nav`, `Data`, …); this helper builds the
 * full logcat tag as `POS/<area>`.
 *
 * Ported from NotesPiQwen4's `NotesLog` (phase-01 task 3).
 */
object PosLog {

    /** Prefix applied to every POSSQLite logcat tag. */
    private const val TAG_PREFIX = "POS"

    /**
     * Logs an informational message.
     *
     * @param area short area tag, e.g. `Nav` — rendered as `POS/Nav`.
     * @param message the message to log.
     */
    fun i(area: String, message: String) {
        Log.i("$TAG_PREFIX/$area", message)
    }

    /**
     * Logs a warning (recoverable problem, worth surfacing in log triage).
     *
     * @param area short area tag, e.g. `Nav` — rendered as `POS/Nav`.
     * @param message the message to log.
     */
    fun w(area: String, message: String) {
        Log.w("$TAG_PREFIX/$area", message)
    }

    /**
     * Logs an error, optionally with the originating throwable.
     *
     * @param area short area tag, e.g. `Nav` — rendered as `POS/Nav`.
     * @param message the message to log.
     * @param t optional exception whose stack trace should be attached.
     */
    fun e(area: String, message: String, t: Throwable? = null) {
        Log.e("$TAG_PREFIX/$area", message, t)
    }
}