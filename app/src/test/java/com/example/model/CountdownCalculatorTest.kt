package com.example.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class CountdownCalculatorTest {

    @Test
    fun civilEpochDayRoundTripHandlesLeapYears() {
        val leapDay = CountdownCalculator.daysFromCivil(2024, 2, 29)
        assertEquals(Triple(2024, 2, 29), CountdownCalculator.civilFromDays(leapDay))

        val nextDay = CountdownCalculator.daysFromCivil(2024, 3, 1)
        assertEquals(1L, nextDay - leapDay)

        val epochOrigin = CountdownCalculator.daysFromCivil(1970, 1, 1)
        assertEquals(0L, epochOrigin)
    }

    @Test
    fun datePickerUtcMillisRoundTripIsExact() {
        val targetDay = CountdownCalculator.daysFromCivil(2026, 12, 25)
        val utcMillis = CountdownCalculator.epochDayToUtcMillis(targetDay)
        assertEquals(targetDay, CountdownCalculator.utcMillisToEpochDay(utcMillis))
    }

    @Test
    fun calculateDisplayHandlesUpcomingSingleAndMultipleDays() {
        val today = CountdownCalculator.daysFromCivil(2026, 12, 19)
        val tomorrow = CountdownCalculator.daysFromCivil(2026, 12, 20)
        val christmas = CountdownCalculator.daysFromCivil(2026, 12, 25)

        val oneDayDisplay = CountdownCalculator.calculateDisplay(
            targetEpochDay = tomorrow,
            label = "Launch",
            todayEpochDay = today,
            locale = Locale.US,
        )
        assertEquals("1", oneDayDisplay.primaryText)
        assertEquals("day left", oneDayDisplay.unitText)
        assertEquals("Launch", oneDayDisplay.subtitleText)
        assertFalse(oneDayDisplay.isToday)
        assertFalse(oneDayDisplay.isPast)

        val sixDayDisplay = CountdownCalculator.calculateDisplay(
            targetEpochDay = christmas,
            label = "  ",
            todayEpochDay = today,
            locale = Locale.US,
        )
        assertEquals("6", sixDayDisplay.primaryText)
        assertEquals("days left", sixDayDisplay.unitText)
        assertEquals("Dec 25", sixDayDisplay.subtitleText)
    }

    @Test
    fun calculateDisplayHandlesTodayState() {
        val today = CountdownCalculator.daysFromCivil(2026, 12, 19)
        val display = CountdownCalculator.calculateDisplay(
            targetEpochDay = today,
            label = "Demo Day",
            todayEpochDay = today,
            locale = Locale.US,
        )
        assertTrue(display.isToday)
        assertFalse(display.isPast)
        assertEquals("Today", display.primaryText)
        assertEquals("Demo Day", display.subtitleText)
    }

    @Test
    fun calculateDisplayHandlesPastDatesInBothModes() {
        val today = CountdownCalculator.daysFromCivil(2026, 12, 19)
        val pastDay = CountdownCalculator.daysFromCivil(2026, 12, 14)

        val countSince = CountdownCalculator.calculateDisplay(
            targetEpochDay = pastDay,
            label = "Anniversary",
            pastBehavior = PastDateBehavior.COUNT_SINCE,
            todayEpochDay = today,
            locale = Locale.US,
        )
        assertTrue(countSince.isPast)
        assertEquals("5", countSince.primaryText)
        assertEquals("days since", countSince.unitText)

        val showPassed = CountdownCalculator.calculateDisplay(
            targetEpochDay = pastDay,
            label = "Concert",
            pastBehavior = PastDateBehavior.SHOW_PASSED,
            todayEpochDay = today,
            locale = Locale.US,
        )
        assertTrue(showPassed.isPast)
        assertEquals("Passed", showPassed.primaryText)
        assertEquals("5 days ago", showPassed.unitText)
    }

    @Test
    fun millisUntilNextLocalMidnightIsWithinDayBounds() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 19, 23, 50, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val delay = CountdownCalculator.millisUntilNextLocalMidnight(now)
        // 10 minutes + 2 seconds = 602,000 ms
        assertEquals(602_000L, delay)
    }
}
