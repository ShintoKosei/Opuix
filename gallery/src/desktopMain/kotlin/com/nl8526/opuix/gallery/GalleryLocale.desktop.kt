package com.nl8526.opuix.gallery

import java.util.Calendar
import java.util.Locale

actual fun isSystemLocaleChinese(): Boolean =
    Locale.getDefault().language.startsWith("zh", ignoreCase = true)

actual fun currentLocalHour(): Int =
    Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

actual fun hasSoftwareIme(): Boolean = false
