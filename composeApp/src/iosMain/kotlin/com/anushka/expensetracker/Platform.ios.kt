package com.anushka.expensetracker

import platform.UIKit.UIDevice
import platform.Foundation.NSDate
import kotlin.math.floor

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}

actual fun getPlatform(): Platform = IOSPlatform()

actual fun todayUtcEpochDays(): Long {
    // NSDate timeIntervalSince1970 is based on UTC epoch seconds.
    val secondsSinceEpoch = NSDate().timeIntervalSince1970
    return floor(secondsSinceEpoch / 86400.0).toLong()
}