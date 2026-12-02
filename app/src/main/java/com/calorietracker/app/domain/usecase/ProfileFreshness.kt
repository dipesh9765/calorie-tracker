package com.calorietracker.app.domain.usecase

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Decides when the dietitian should offer to update a profile that has gone stale. */
object ProfileFreshness {
  const val DEFAULT_DAYS = 14L

  /**
   * True when the newest weigh-in is at least [days] old, or there is none at all. A profile built
   * on an old weight gives old targets, so this is the cue to ask again.
   */
  fun isStale(latestWeighInIso: String?, today: LocalDate, days: Long = DEFAULT_DAYS): Boolean {
    val last = latestWeighInIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    return last == null || ChronoUnit.DAYS.between(last, today) >= days
  }
}
