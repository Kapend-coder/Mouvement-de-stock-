package com.arsene.stockcaisse.utils

import com.arsene.stockcaisse.data.model.WeekDaySummary
import kotlin.math.roundToLong

object Formatters {
    private val JOURS_FR = listOf(
        "Dimanche", "Lundi", "Mardi", "Mercredi", "Jeudi", "Vendredi", "Samedi"
    )

    fun formatFC(amount: Double): String {
        if (amount.isNaN() || amount.isInfinite()) return "0 FC"
        val rounded = amount.roundToLong()
        val str = formatGroupedInteger(rounded)
        return "$str FC"
    }

    fun formatUSD(amount: Double): String {
        if (amount.isNaN() || amount.isInfinite()) return "0,00 $"
        val cents = (amount * 100.0).roundToLong()
        val sign = if (cents < 0) "-" else ""
        val absCents = kotlin.math.abs(cents)
        val whole = absCents / 100
        val frac = (absCents % 100).toString().padStart(2, '0')
        return "$sign${formatGroupedInteger(whole)},$frac $"
    }

    private fun formatGroupedInteger(value: Long): String {
        val negative = value < 0
        val digits = kotlin.math.abs(value).toString()
        val sb = StringBuilder()
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) {
                sb.append(' ')
            }
            sb.append(digits[i])
            count++
        }
        if (negative) sb.append('-')
        return sb.reverse().toString()
    }

    fun formatDateFull(isoDate: String): String {
        val parts = parseIsoDateParts(isoDate) ?: return isoDate
        val (y, m, d) = parts
        return "${d.toString().padStart(2, '0')}/${m.toString().padStart(2, '0')}/$y"
    }

    fun getDayOfWeekIndex(year: Int, month: Int, day: Int): Int {
        val t = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
        val y = if (month < 3) year - 1 else year
        return (y + y / 4 - y / 100 + y / 400 + t[month - 1] + day) % 7
    }

    fun getDayNameFrench(isoDate: String): String {
        val (y, m, d) = parseIsoDateParts(isoDate) ?: return ""
        val idx = getDayOfWeekIndex(y, m, d)
        return JOURS_FR.getOrElse(idx) { "" }
    }

    fun formatDateFullWithDay(isoDate: String): String {
        val dayName = getDayNameFrench(isoDate)
        val full = formatDateFull(isoDate)
        if (dayName.isEmpty()) return full
        return if (dayName.equals("Samedi", ignoreCase = true)) {
            "Samedi $full (Clôture)"
        } else {
            "$dayName $full"
        }
    }

    fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun daysInMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }
    }

    fun addDays(isoDate: String, deltaDays: Int): String {
        val parts = parseIsoDateParts(isoDate) ?: return isoDate
        var y = parts.first
        var m = parts.second
        var d = parts.third + deltaDays
        while (d > daysInMonth(y, m)) {
            d -= daysInMonth(y, m)
            m++
            if (m > 12) {
                m = 1
                y++
            }
        }
        while (d < 1) {
            m--
            if (m < 1) {
                m = 12
                y--
            }
            d += daysInMonth(y, m)
        }
        return "${y.toString().padStart(4, '0')}-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
    }

    fun getCurrentWeekMondayToSaturday(todayIso: String): List<WeekDaySummary> {
        val parts = parseIsoDateParts(todayIso) ?: return emptyList()
        val dow = getDayOfWeekIndex(parts.first, parts.second, parts.third)
        val offsetToMonday = if (dow == 0) -6 else 1 - dow
        val mondayIso = addDays(todayIso, offsetToMonday)
        return (0 until 6).map { i ->
            val date = addDays(mondayIso, i)
            val dayName = getDayNameFrench(date)
            WeekDaySummary(
                dayName = dayName,
                isoDate = date,
                fullDateFr = formatDateFull(date),
                isSaturday = i == 5,
                isToday = date == todayIso,
                piecesSold = 0,
                totalFC = 0.0
            )
        }
    }

    fun parseIsoDateParts(isoDate: String): Triple<Int, Int, Int>? {
        val segs = isoDate.trim().split("-")
        if (segs.size != 3) return null
        val y = segs[0].toIntOrNull() ?: return null
        val m = segs[1].toIntOrNull() ?: return null
        val d = segs[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return Triple(y, m, d)
    }
}
