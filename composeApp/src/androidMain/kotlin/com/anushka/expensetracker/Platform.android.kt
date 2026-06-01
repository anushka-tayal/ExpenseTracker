package com.anushka.expensetracker

import android.os.Build
import java.time.LocalDate as JavaLocalDate
import java.time.ZoneOffset

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun todayUtcEpochDays(): Long {
    return JavaLocalDate.now(ZoneOffset.UTC).toEpochDay()
}