package com.anushka.expensetracker

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

/**
 * Returns the current UTC date as epoch days (number of days since 1970-01-01 UTC).
 * Implemented per-platform to avoid relying on a specific kotlinx-datetime Clock API.
 */
expect fun todayUtcEpochDays(): Long