package com.lupawktu.possqlite.PublicMethod

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Legacy "datetime string -> epoch millis string" helper.
 *
 * Phase-02: converted from Java, behaviour-identical. Unparseable input
 * yields "0" (the ParseException is swallowed); null input raises NPE,
 * because only ParseException is caught — both locked in by
 * GetTimeMiliSecondTest. The parameter stays nullable to match the legacy
 * Java contract (Java callers could pass null; the NPE is the behaviour).
 */
class GetTimeMiliSecond {

    @android.annotation.SuppressLint("SimpleDateFormat")
    fun timeMiliSecond(datetime: String?): String {
        var timeInMilliseconds = 0L
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        try {
            // `!!` on both ends reproduces the legacy NPE-on-null exactly:
            // a null datetime threw inside parse() (propagates — only
            // ParseException is caught), and a null parse result would have
            // thrown at mDate.getTime(). Neither is reachable for valid input.
            val mDate: Date? = sdf.parse(datetime!!)
            timeInMilliseconds = mDate!!.time
            println("Date in milli :: $timeInMilliseconds")
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return timeInMilliseconds.toString()
    }
}
