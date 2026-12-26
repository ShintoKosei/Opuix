package com.nl8526.opuix.gallery

@JsFun("() => ((navigator.languages && navigator.languages[0]) || navigator.language || '').toLowerCase()")
private external fun browserLanguage(): String

@JsFun("() => new Date().getHours()")
private external fun browserLocalHour(): Int

actual fun isSystemLocaleChinese(): Boolean = browserLanguage().startsWith("zh")

actual fun currentLocalHour(): Int = browserLocalHour().coerceIn(0, 23)

actual fun hasSoftwareIme(): Boolean = false
