package com.example.util

import java.util.Calendar

object BengaliFormatter {
    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val bengaliWeekdays = arrayOf(
        "",
        "রবিবার",
        "সোমবার",
        "মঙ্গলবার",
        "বুধবার",
        "বৃহস্পতিবার",
        "শুক্রবার",
        "শনিবার"
    )

    private val bengaliMonths = arrayOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর"
    )

    fun toBengaliDigits(number: Int): String = toBengaliDigits(number.toString())

    fun toBengaliDigits(text: String): String {
        val builder = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                builder.append(bengaliDigits[ch - '0'])
            } else {
                builder.append(ch)
            }
        }
        return builder.toString()
    }

    fun greetingForHour(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String {
        return when (hourOfDay) {
            in 5..11 -> "শুভ সকাল"
            in 12..14 -> "শুভ দুপুর"
            in 15..17 -> "শুভ বিকেল"
            in 18..20 -> "শুভ সন্ধ্যা"
            else -> "শুভ রাত্রি"
        }
    }

    fun formattedTodayDate(calendar: Calendar = Calendar.getInstance()): String {
        val dayOfWeek = bengaliWeekdays.getOrElse(calendar.get(Calendar.DAY_OF_WEEK)) { "" }
        val day = toBengaliDigits(calendar.get(Calendar.DAY_OF_MONTH))
        val month = bengaliMonths.getOrElse(calendar.get(Calendar.MONTH)) { "" }
        val year = toBengaliDigits(calendar.get(Calendar.YEAR))
        return "$dayOfWeek, $day $month $year"
    }

    fun formatRelativeDate(timestampMillis: Long): String {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply { timeInMillis = timestampMillis }

        val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
        val dayDiff = now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR)

        return when {
            sameYear && dayDiff == 0 -> {
                val hour = target.get(Calendar.HOUR)
                val displayHour = if (hour == 0) 12 else hour
                val minute = target.get(Calendar.MINUTE).toString().padStart(2, '0')
                val period = when (target.get(Calendar.HOUR_OF_DAY)) {
                    in 5..11 -> "সকাল"
                    in 12..14 -> "দুপুর"
                    in 15..17 -> "বিকেল"
                    in 18..20 -> "সন্ধ্যা"
                    else -> "রাত"
                }
                "আজ, $period ${toBengaliDigits(displayHour)}:${toBengaliDigits(minute)}"
            }
            sameYear && dayDiff == 1 -> "গতকাল"
            else -> {
                val day = toBengaliDigits(target.get(Calendar.DAY_OF_MONTH))
                val month = bengaliMonths.getOrElse(target.get(Calendar.MONTH)) { "" }
                "$day $month"
            }
        }
    }
}
