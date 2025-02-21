package com.davidlukash.bankapp

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import java.time.temporal.TemporalAdjusters
import kotlin.math.ceil

enum class RecurringType {
    /** Weekly on weekday */
    WOW,

    /** Monthly on n-th weekday */
    MONW,

    /** Annually on Date */
    AOD,

    /** Monthly on n-th day */
    MOND;

    companion object {
        fun numberToWords(number: Int): String {
            return when (number) {
                1 -> "first"
                2 -> "second"
                3 -> "third"
                4 -> "fourth"
                5 -> "fifth"
                21 -> "21st"
                22 -> "22nd"
                23 -> "23rd"
                31 -> "31st"
                else -> "${number}th"
            }
        }

        fun getWeekdayOccurrence(date: LocalDate): Int {
            val number = date.dayOfMonth
            return ceil(number.toFloat() / 7f).toInt()
        }

        fun toWords(type: RecurringType, date: LocalDate): String {
            return when (type) {
                WOW -> "Weekly on ${
                    date.dayOfWeek.name
                        .lowercase()
                        .replaceFirstChar { it.uppercaseChar() }
                }"

                MONW -> "Monthly on the ${numberToWords(getWeekdayOccurrence(date))} ${
                    date.dayOfWeek.name
                        .lowercase()
                        .replaceFirstChar { it.uppercaseChar() }
                }"

                MOND -> "Monthly on the ${numberToWords(date.dayOfMonth)}"

                AOD -> "Annually on ${
                    date.month.name
                        .lowercase()
                        .replaceFirstChar { it.uppercaseChar() }
                } ${numberToWords(date.dayOfMonth)}"
            }
        }

        fun isMatchingRecurringType(
            recurringType: RecurringType,
            baseDate: LocalDate,
            checkDate: LocalDate
        ): Boolean {
            if (baseDate > checkDate) return false

            return when (recurringType) {
                WOW -> checkDate.dayOfWeek == baseDate.dayOfWeek
                AOD -> checkDate.month == baseDate.month && checkDate.dayOfMonth == baseDate.dayOfMonth
                MOND -> checkDate.dayOfMonth == baseDate.dayOfMonth
                MONW -> {
                    // Monthly on the n-th weekday (e.g., 2nd Friday of the month)
                    val baseWeekOfMonth = (baseDate.dayOfMonth - 1) / 7
                    val baseDayOfWeek = baseDate.dayOfWeek
                    val firstDayOfMonth = LocalDate(checkDate.year, checkDate.month, 1)

                    val firstOccurrenceOffset = (baseDayOfWeek.ordinal - firstDayOfMonth.dayOfWeek.ordinal).mod(7)
                    val targetDate = firstDayOfMonth.plus(firstOccurrenceOffset + baseWeekOfMonth * 7, DateTimeUnit.DAY)

                    checkDate == targetDate
                }
            }
        }

        fun generateRecurringDates(
            recurringType: RecurringType,
            baseDate: LocalDate,
            untilDate: LocalDate
        ): List<LocalDate> {
            val dates = mutableListOf<LocalDate>()
            var currentDate = baseDate

            while (currentDate <= untilDate) {
                dates.add(currentDate)
                currentDate = when (recurringType) {
                    WOW -> currentDate.plus(7, DateTimeUnit.DAY) // Weekly
                    MOND -> currentDate.plus(1, DateTimeUnit.MONTH) // Monthly same day
                    AOD -> currentDate.plus(1, DateTimeUnit.YEAR) // Annually same date
                    MONW -> {
                        // Find the next occurrence of the nth weekday
                        val nextMonth = currentDate.plus(1, DateTimeUnit.MONTH)
                        val firstDayOfNextMonth = LocalDate(nextMonth.year, nextMonth.month, 1)
                        val firstOccurrenceOffset = (currentDate.dayOfWeek.ordinal - firstDayOfNextMonth.dayOfWeek.ordinal).mod(7)
                        firstDayOfNextMonth.plus(firstOccurrenceOffset + ((currentDate.dayOfMonth - 1) / 7) * 7, DateTimeUnit.DAY)
                    }
                }
            }
            return dates
        }

    }
}