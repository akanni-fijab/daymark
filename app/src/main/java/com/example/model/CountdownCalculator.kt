package com.example.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Pure, timezone-safe, DST-safe calendar day arithmetic compatible with API 24+.
 *
 * Dates are represented as civil epoch days (days since 1970-01-01, matching java.time.LocalDate.toEpochDay()).
 * Material 3 DatePicker uses UTC midnight milliseconds, which map directly to epoch days without
 * local timezone offset distortion.
 */
object CountdownCalculator {

    private const val MILLIS_PER_DAY = 86_400_000L
    private val utcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

    /**
     * Returns today's civil epoch day in the user's current local timezone.
     */
    fun todayEpochDay(now: Calendar = Calendar.getInstance()): Long {
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1 // Calendar.MONTH is 0-based
        val day = now.get(Calendar.DAY_OF_MONTH)
        return daysFromCivil(year, month, day)
    }

    /**
     * Converts a Gregorian civil date (year, month 1..12, day 1..31) into days since 1970-01-01.
     * Uses Howard Hinnant's civil calendar algorithm (exact across all leap years and centuries).
     */
    fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        val y = year.toLong() - if (month <= 2) 1L else 0L
        val era = if (y >= 0) y / 400L else (y - 399L) / 400L
        val yoe = y - era * 400L // [0, 399]
        val m = month.toLong()
        val doy = (153L * (m + if (m > 2) -3L else 9L) + 2L) / 5L + day.toLong() - 1L // [0, 365]
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy // [0, 146096]
        return era * 146_097L + doe - 719_468L
    }

    /**
     * Converts a civil epoch day back into Triple(year, month 1..12, day 1..31).
     */
    fun civilFromDays(epochDay: Long): Triple<Int, Int, Int> {
        val z = epochDay + 719_468L
        val era = if (z >= 0) z / 146_097L else (z - 146_096L) / 146_097L
        val doe = z - era * 146_097L
        val yoe = (doe - doe / 1_460L + doe / 36_524L - doe / 146_096L) / 365L
        val y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = (doy - (153L * mp + 2L) / 5L + 1L).toInt()
        val m = (mp + if (mp < 10L) 3L else -9L).toInt()
        val year = (y + if (m <= 2) 1L else 0L).toInt()
        return Triple(year, m, d)
    }

    /**
     * Converts Material 3 DatePicker UTC milliseconds into a civil epoch day.
     */
    fun utcMillisToEpochDay(utcMillis: Long): Long = floorDiv(utcMillis, MILLIS_PER_DAY)

    /**
     * Converts a civil epoch day into UTC midnight milliseconds for Material 3 DatePicker.
     */
    fun epochDayToUtcMillis(epochDay: Long): Long = epochDay * MILLIS_PER_DAY

    /**
     * Formats an epoch day concisely (e.g. "Dec 25" or "Dec 25, 2027" if in another year).
     */
    fun formatShortDate(
        epochDay: Long,
        referenceEpochDay: Long = todayEpochDay(),
        locale: Locale = Locale.getDefault(),
    ): String {
        val (targetYear, _, _) = civilFromDays(epochDay)
        val (refYear, _, _) = civilFromDays(referenceEpochDay)
        val pattern = if (targetYear == refYear) "MMM d" else "MMM d, yyyy"
        val formatter = SimpleDateFormat(pattern, locale).apply {
            timeZone = utcTimeZone
        }
        return formatter.format(Date(epochDayToUtcMillis(epochDay)))
    }

    /**
     * Formats an epoch day with weekday and full year (e.g. "Fri, Dec 25, 2026").
     */
    fun formatFullDate(
        epochDay: Long,
        locale: Locale = Locale.getDefault(),
    ): String {
        val formatter = SimpleDateFormat("EEE, MMM d, yyyy", locale).apply {
            timeZone = utcTimeZone
        }
        return formatter.format(Date(epochDayToUtcMillis(epochDay)))
    }

    /**
     * Calculates the complete display representation for a target date relative to local today.
     */
    fun calculateDisplay(
        targetEpochDay: Long,
        label: String,
        pastBehavior: PastDateBehavior = PastDateBehavior.COUNT_SINCE,
        todayEpochDay: Long = todayEpochDay(),
        locale: Locale = Locale.getDefault(),
    ): CountdownDisplay {
        val delta = targetEpochDay - todayEpochDay
        val shortDate = formatShortDate(targetEpochDay, todayEpochDay, locale)
        val fullDate = formatFullDate(targetEpochDay, locale)
        val cleanLabel = label.trim()
        val subtitle = cleanLabel.ifEmpty { shortDate }

        return when {
            delta > 0L -> CountdownDisplay(
                status = CountdownStatus.Upcoming(delta),
                primaryText = delta.toString(),
                unitText = if (delta == 1L) "day left" else "days left",
                subtitleText = subtitle,
                formattedShortDate = shortDate,
                formattedFullDate = fullDate,
                isToday = false,
                isPast = false,
            )

            delta == 0L -> CountdownDisplay(
                status = CountdownStatus.Today,
                primaryText = "Today",
                unitText = "The day is here",
                subtitleText = subtitle,
                formattedShortDate = shortDate,
                formattedFullDate = fullDate,
                isToday = true,
                isPast = false,
            )

            else -> {
                val elapsed = -delta
                when (pastBehavior) {
                    PastDateBehavior.COUNT_SINCE -> CountdownDisplay(
                        status = CountdownStatus.DaysSince(elapsed),
                        primaryText = elapsed.toString(),
                        unitText = if (elapsed == 1L) "day since" else "days since",
                        subtitleText = subtitle,
                        formattedShortDate = shortDate,
                        formattedFullDate = fullDate,
                        isToday = false,
                        isPast = true,
                    )

                    PastDateBehavior.SHOW_PASSED -> CountdownDisplay(
                        status = CountdownStatus.Passed,
                        primaryText = "Passed",
                        unitText = if (elapsed == 1L) "1 day ago" else "$elapsed days ago",
                        subtitleText = subtitle,
                        formattedShortDate = shortDate,
                        formattedFullDate = fullDate,
                        isToday = false,
                        isPast = true,
                    )
                }
            }
        }
    }

    /**
     * Computes milliseconds remaining until 00:00:02 of the next local calendar day.
     * Adding a 2-second buffer ensures the local date has definitely rolled over when work fires.
     */
    fun millisUntilNextLocalMidnight(now: Calendar = Calendar.getInstance()): Long {
        val nextMidnight = (now.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 2)
            set(Calendar.MILLISECOND, 0)
        }
        return (nextMidnight.timeInMillis - now.timeInMillis).coerceAtLeast(1_000L)
    }

    private fun floorDiv(a: Long, b: Long): Long {
        var r = a / b
        if ((a xor b) < 0L && r * b != a) {
            r--
        }
        return r
    }
}
