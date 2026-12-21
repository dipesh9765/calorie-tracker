package com.calorietracker.app

import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.ui.components.SelectionState
import com.calorietracker.app.ui.components.appendSpoken
import com.calorietracker.app.ui.screens.buildDayPoints
import com.calorietracker.app.ui.screens.formatDay
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiHelpersTest {
  private val today = LocalDate.of(2026, 12, 20)

  private fun summary(date: String) =
    DailyNutritionSummary(date, 1800, 2000, 100f, 150f, 200f, 60f, false, 3)

  @Test
  fun `dictated text is appended to what was already typed`() {
    assertEquals("two rotis", appendSpoken("", "two rotis"))
    assertEquals("two rotis and dal", appendSpoken("two rotis ", "and dal"))
  }

  @Test
  fun `days read as Today, Yesterday or a short date`() {
    assertEquals("Today", formatDay("2026-12-20", today))
    assertEquals("Yesterday", formatDay("2026-12-19", today))
    assertEquals("Sat, 12 Dec", formatDay("2026-12-12", today))
    assertEquals("not-a-date", formatDay("not-a-date", today))
  }

  @Test
  fun `chart points cover every calendar day and leave gaps where nothing was logged`() {
    val points = buildDayPoints(listOf(summary("2026-12-20"), summary("2026-12-18")), 7, today)

    assertEquals(7, points.size)
    assertEquals(LocalDate.of(2026, 12, 14), points.first().date)
    assertEquals(today, points.last().date)
    assertNotNull(points.last().summary)
    assertNull(points[5].summary.takeIf { points[5].date == LocalDate.of(2026, 12, 19) })
    assertNotNull(points[4].summary)
  }

  @Test
  fun `selection can start, toggle, select all and end`() {
    val selection = SelectionState<String>()
    assertFalse(selection.active)

    selection.begin("a")
    assertTrue(selection.active)
    assertEquals(setOf("a"), selection.selected)

    selection.toggle("b")
    selection.toggle("a")
    assertEquals(setOf("b"), selection.selected)

    selection.selectAll(listOf("a", "b", "c"))
    assertEquals(3, selection.selected.size)

    selection.exit()
    assertFalse(selection.active)
    assertTrue(selection.selected.isEmpty())
  }
}
