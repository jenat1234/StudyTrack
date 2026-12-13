package com.studytrack.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

object DateTimeUtils {

    fun localZone(): ZoneId = ZoneId.systemDefault()

    fun today(): LocalDate = LocalDate.now(localZone())

    fun epochMillisToLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(localZone()).toLocalDate()

    fun epochMillisToLocalDateTime(millis: Long): LocalDateTime =
        Instant.ofEpochMilli(millis).atZone(localZone()).toLocalDateTime()

    fun combineDateAndTimeToMillis(date: LocalDate, time: LocalTime): Long =
        LocalDateTime.of(date, time).atZone(localZone()).toInstant().toEpochMilli()

    fun daysUntilExam(examEpochDay: Long, referenceDate: LocalDate = today()): Long {
        val examDate = LocalDate.ofEpochDay(examEpochDay)
        return ChronoUnit.DAYS.between(referenceDate, examDate)
    }

    fun formatFullDate(date: LocalDate, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale)
        return date.format(formatter)
    }

    fun formatMediumDate(date: LocalDate, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale)
        return date.format(formatter)
    }

    fun formatTime(millis: Long, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
        return epochMillisToLocalDateTime(millis).toLocalTime().format(formatter)
    }

    fun formatDateTime(millis: Long, locale: Locale = Locale.getDefault()): String {
        val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
            .withLocale(locale)
        return epochMillisToLocalDateTime(millis).format(formatter)
    }

    fun formatDurationSeconds(totalSeconds: Long): String {
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
