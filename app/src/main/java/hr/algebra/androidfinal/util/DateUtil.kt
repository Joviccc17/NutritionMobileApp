package hr.algebra.androidfinal.util

import hr.algebra.androidfinal.util.Constants.LOG_DATE_FORMAT
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtil {
    private val logDateFmt = SimpleDateFormat(LOG_DATE_FORMAT, Locale.US)

    fun today(): String = logDateFmt.format(Date())

    fun epochToLogDate(epochMs: Long): String = logDateFmt.format(Date(epochMs))
}
