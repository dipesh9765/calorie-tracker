package com.calorietracker.app.domain.util

import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit

/** Parses a strict `YYYY-MM-DD` date, or returns null for anything else (including 30 Feb). */
fun parseIsoDate(value: String): LocalDate? =
  try {
    LocalDate.parse(value.trim())
  } catch (_: DateTimeParseException) {
    null
  }

/**
 * Whole years between [dateOfBirthIso] and [today], or null when the date is blank, malformed or in
 * the future. A birthday counts on the day itself; a 29 Feb birthday is reached on 1 Mar in
 * non-leap years.
 */
fun ageOn(dateOfBirthIso: String, today: LocalDate): Int? {
  val dob = parseIsoDate(dateOfBirthIso) ?: return null
  if (dob.isAfter(today)) return null
  return ChronoUnit.YEARS.between(dob, today).toInt()
}
