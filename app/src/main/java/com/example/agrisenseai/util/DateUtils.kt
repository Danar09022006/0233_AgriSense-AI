package com.example.agrisenseai.util

import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val indonesianLocale: Locale = Locale.forLanguageTag("id-ID")
    private val apiDateFormatter: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val displayDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", indonesianLocale)
    private val displayDateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", indonesianLocale)

    /**
     * Mengambil tanggal hari ini dalam format YYYY-MM-DD untuk default form jadwal.
     */
    fun todayApiFormat(): String = LocalDate.now().format(apiDateFormatter)

    /**
     * Menormalisasi string tanggal dari PostgreSQL (bisa "2026-12-15" atau "2026-12-15T00:00:00.000Z")
     * menjadi format ketat "YYYY-MM-DD" yang diwajibkan backend pada POST/PATCH schedules.
     */
    fun normalizeToApiDate(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return todayApiFormat()
        val trimmed = rawDate.trim()
        return if (trimmed.length >= 10 && Regex("^\\d{4}-\\d{2}-\\d{2}").containsMatchIn(trimmed)) {
            trimmed.substring(0, 10)
        } else {
            todayApiFormat()
        }
    }

    /**
     * Mengubah tanggal API ("2026-12-15" atau ISO) menjadi tampilan lokal ("15 Des 2026").
     */
    fun formatDisplayDate(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return "-"
        return try {
            val normalized = normalizeToApiDate(rawDate)
            LocalDate.parse(normalized, apiDateFormatter).format(displayDateFormatter)
        } catch (_: Exception) {
            rawDate
        }
    }

    /**
     * Mengubah timestamp TIMESTAMPTZ PostgreSQL (misal scan_date / created_at)
     * menjadi "15 Des 2026, 14:30".
     */
    fun formatDisplayDateTime(isoTimestamp: String?): String {
        if (isoTimestamp.isNullOrBlank()) return "-"
        return try {
            val instant = OffsetDateTime.parse(isoTimestamp).toInstant()
            instant.atZone(ZoneId.systemDefault()).format(displayDateTimeFormatter)
        } catch (_: Exception) {
            formatDisplayDate(isoTimestamp)
        }
    }

    /**
     * Mengubah millisecond UTC dari Material 3 DatePicker menjadi string "YYYY-MM-DD".
     */
    fun millisToApiDate(utcMillis: Long): String {
        val localDate = Instant.ofEpochMilli(utcMillis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
        return localDate.format(apiDateFormatter)
    }

    /**
     * Mengubah string "YYYY-MM-DD" menjadi millisecond UTC untuk initialSelectedDateMillis DatePicker.
     */
    fun apiDateToMillis(apiDate: String?): Long {
        return try {
            val localDate = LocalDate.parse(normalizeToApiDate(apiDate), apiDateFormatter)
            localDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        } catch (_: Exception) {
            LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
    }
}