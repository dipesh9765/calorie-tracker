package com.calorietracker.app

import com.calorietracker.app.domain.usecase.ProfileFreshness
import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileFreshnessTest {
  private val today = LocalDate.of(2026, 12, 2)

  @Test
  fun `a recent weigh-in keeps the profile fresh`() {
    assertFalse(ProfileFreshness.isStale("2026-11-25", today))
    assertFalse(ProfileFreshness.isStale("2026-12-02", today))
  }

  @Test
  fun `a weigh-in two weeks old makes it stale`() {
    assertTrue(ProfileFreshness.isStale("2026-11-18", today))
    assertTrue(ProfileFreshness.isStale("2026-06-01", today))
  }

  @Test
  fun `no weigh-in or an unreadable date counts as stale`() {
    assertTrue(ProfileFreshness.isStale(null, today))
    assertTrue(ProfileFreshness.isStale("not a date", today))
  }
}
