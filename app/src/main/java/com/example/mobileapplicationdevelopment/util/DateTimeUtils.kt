package com.example.mobileapplicationdevelopment.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

private val UTC_TIME_ZONE: TimeZone = TimeZone.getTimeZone("UTC")
private val RU_LOCALE: Locale = Locale.forLanguageTag("ru-RU")
private const val MILLIS_PER_DAY = 86_400_000L

/**
 * Returns today's date as epoch days (days since 1970-01-01) in the device's local timezone.
 */
fun todayEpochDay(): Long {
    val local = Calendar.getInstance()
    val utc = Calendar.getInstance(UTC_TIME_ZONE).apply {
        clear()
        set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH)
        )
    }
    return TimeUnit.MILLISECONDS.toDays(utc.timeInMillis)
}

/**
 * Converts epoch days to UTC midnight milliseconds (compatible with Material 3 DatePicker).
 */
fun epochDayToUtcMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

/**
 * Converts UTC midnight milliseconds (from Material 3 DatePicker) to epoch days.
 */
fun utcMillisToEpochDay(utcMillis: Long): Long = TimeUnit.MILLISECONDS.toDays(utcMillis)

/**
 * Formats an epoch day as a short label (e.g. "26 нояб.") or relative label ("Сегодня", "Завтра").
 */
fun formatDateShort(epochDay: Long, today: Long = todayEpochDay()): String {
    return when (epochDay) {
        today -> "Сегодня"
        today + 1 -> "Завтра"
        else -> {
            val sdf = SimpleDateFormat("d MMM", RU_LOCALE).apply {
                timeZone = UTC_TIME_ZONE
            }
            sdf.format(Date(epochDayToUtcMillis(epochDay)))
        }
    }
}

/**
 * Formats an epoch day as a day-of-week abbreviation (e.g. "Чт").
 */
fun formatDayOfWeek(epochDay: Long): String {
    val sdf = SimpleDateFormat("EE", RU_LOCALE).apply {
        timeZone = UTC_TIME_ZONE
    }
    return sdf.format(Date(epochDayToUtcMillis(epochDay)))
}

/**
 * Formats an epoch day as day-of-month number (e.g. "26").
 */
fun formatDayNumber(epochDay: Long): String {
    val sdf = SimpleDateFormat("d", RU_LOCALE).apply {
        timeZone = UTC_TIME_ZONE
    }
    return sdf.format(Date(epochDayToUtcMillis(epochDay)))
}

/**
 * Formats an epoch day as a full readable date (e.g. "26 ноября 2026").
 */
fun formatDateFull(epochDay: Long): String {
    val sdf = SimpleDateFormat("d MMMM yyyy", RU_LOCALE).apply {
        timeZone = UTC_TIME_ZONE
    }
    return sdf.format(Date(epochDayToUtcMillis(epochDay)))
}

/**
 * Formats minutes since midnight (0..1439) as "HH:mm".
 */
fun formatTimeMinutes(timeMinutes: Int): String {
    val safeMinutes = timeMinutes.coerceIn(0, 23 * 60 + 59)
    val hours = safeMinutes / 60
    val minutes = safeMinutes % 60
    return String.format(RU_LOCALE, "%02d:%02d", hours, minutes)
}
