package com.nl8526.opuix.gallery

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSDate
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.languageCode
import platform.Foundation.preferredLanguages

actual fun isSystemLocaleChinese(): Boolean {
    val preferred = NSLocale.preferredLanguages.firstOrNull() as? String
    val code = preferred ?: NSLocale.currentLocale.languageCode
    return code.startsWith("zh", ignoreCase = true)
}

actual fun currentLocalHour(): Int =
    NSCalendar.currentCalendar.component(NSCalendarUnitHour, fromDate = NSDate()).toInt()

actual fun hasSoftwareIme(): Boolean = false
