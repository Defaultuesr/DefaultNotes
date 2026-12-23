package com.defaultnotes.app.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

actual fun currentTimeMillis(): Long = System.currentTimeMillis()

actual fun newId(): String = UUID.randomUUID().toString()

actual fun platformFormatTime(millis: Long): String {
    val now = Calendar.getInstance()
    val then = Calendar.getInstance().apply { timeInMillis = millis }
    val pattern = if (now.get(Calendar.YEAR) == then.get(Calendar.YEAR)) {
        "MM月dd日 HH:mm"
    } else {
        "yyyy年MM月dd日"
    }
    return SimpleDateFormat(pattern, Locale.CHINA).format(Date(millis))
}
