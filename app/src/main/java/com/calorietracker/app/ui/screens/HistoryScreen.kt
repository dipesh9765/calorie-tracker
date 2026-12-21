package com.calorietracker.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.DailyNutritionSummary
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.ui.components.BarAction
import com.calorietracker.app.ui.components.ConfirmDeleteSheet
import com.calorietracker.app.ui.components.DayDetailsSheet
import com.calorietracker.app.ui.components.EmptyState
import com.calorietracker.app.ui.components.GlassScaffold
import com.calorietracker.app.ui.components.Haptics
import com.calorietracker.app.ui.components.InsetCard
import com.calorietracker.app.ui.components.ListBar
import com.calorietracker.app.ui.components.LocalBarInset
import com.calorietracker.app.ui.components.PublishSelectionBar
import com.calorietracker.app.ui.components.SectionLabel
import com.calorietracker.app.ui.components.SegmentedControl
import com.calorietracker.app.ui.components.SelectionHeader
import com.calorietracker.app.ui.components.SelectionState
import com.calorietracker.app.ui.components.groupShape
import com.calorietracker.app.ui.components.mealItems
import com.calorietracker.app.ui.components.rememberHaptics
import com.calorietracker.app.ui.components.rememberSelectionState
import com.calorietracker.app.ui.theme.PrimaryBlue

private const val MODE_LOG = 0
private val RANGES = listOf("7 days", "30 days")
private val RANGE_DAYS = listOf(7, 30)

/** Meal log and trends in one place, switched with a segmented control. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
  allMeals: List<Meal>,
  summaries: List<DailyNutritionSummary>,
  targetCalories: Int,
  maintenanceCalories: Int,
  onDeleteMeals: (List<Meal>) -> Unit,
) {
  var mode by rememberSaveable { mutableIntStateOf(MODE_LOG) }
  var rangeIndex by rememberSaveable { mutableIntStateOf(0) }
  var openDay by remember { mutableStateOf<String?>(null) }
  var pendingDelete by remember { mutableStateOf<List<Meal>?>(null) }
  val selection = rememberSelectionState<String>()
  val haptics = rememberHaptics()

  val days =
    remember(allMeals) {
      allMeals
        .sortedByDescending { it.timestamp }
        .groupBy { it.dateIso }
        .entries
        .sortedByDescending { it.key }
        .map { it.key to it.value }
    }
  val orderedMeals = remember(days) { days.flatMap { it.second } }

  BackHandler(enabled = selection.active) { selection.exit() }

  openDay?.let { iso ->
    summaries
      .find { it.dateIso == iso }
      ?.let { summary ->
        DayDetailsSheet(
          title = formatDay(iso),
          summary = summary,
          dayMeals = allMeals.filter { it.dateIso == iso },
          onDismiss = { openDay = null },
        )
      }
  }

  pendingDelete?.let { toDelete ->
    val noun = if (toDelete.size == 1) "meal" else "meals"
    ConfirmDeleteSheet(
      title = "Delete ${toDelete.size} $noun?",
      message = "This removes them from your history. You can undo right after.",
      confirmLabel = "Delete ${toDelete.size} $noun",
      onConfirm = {
        onDeleteMeals(toDelete)
        selection.exit()
        pendingDelete = null
      },
      onDismiss = { pendingDelete = null },
    )
  }

  val selecting = selection.active && mode == MODE_LOG
  PublishSelectionBar(
    count = if (selecting) selection.selected.size else null,
    onDelete = { pendingDelete = orderedMeals.filter { it.id in selection.selected } },
  )
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
  GlassScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      ListBar(
        title = "History",
        scrollBehavior = scrollBehavior,
        selection =
          if (selecting) {
            SelectionHeader(
              count = selection.selected.size,
              total = orderedMeals.size,
              onCancel = { selection.exit() },
              onToggleAll = {
                haptics.tick()
                if (selection.selected.size == orderedMeals.size) selection.clearSelection()
                else selection.selectAll(orderedMeals.map { it.id })
              },
            )
          } else null,
        actions = {
          if (mode == MODE_LOG && allMeals.isNotEmpty()) BarAction("Select") { selection.enter() }
        },
      )
    },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = padding.calculateTopPadding() + 4.dp,
          bottom = LocalBarInset.current + 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SegmentedControl(
          options = listOf("Meals", "Trends"),
          selectedIndex = mode,
          onSelect = {
            selection.exit()
            mode = it
          },
        )
      }

      if (mode == MODE_LOG) {
        logItems(
          days = days,
          empty = allMeals.isEmpty(),
          summaries = summaries,
          selection = selection,
          haptics = haptics,
          onOpenDay = { openDay = it },
          onSwipeDelete = { onDeleteMeals(listOf(it)) },
        )
      } else {
        item {
          SegmentedControl(
            options = RANGES,
            selectedIndex = rangeIndex,
            onSelect = { rangeIndex = it },
          )
        }
        val points = buildDayPoints(summaries, RANGE_DAYS[rangeIndex])
        item {
          TrendChartCard(
            points = points,
            targetCalories = targetCalories,
            maintenanceCalories = maintenanceCalories,
            onOpenDay = { openDay = it.dateIso },
          )
        }
        item { StatsRow(points, targetCalories) }
        val loggedDays = points.mapNotNull { it.summary }.filter { it.mealsCount > 0 }.reversed()
        if (loggedDays.isNotEmpty()) {
          item { SectionLabel("Days") }
          itemsIndexed(loggedDays, key = { _, s -> "day-${s.dateIso}" }) { index, summary ->
            Box(modifier = Modifier.clip(groupShape(index, loggedDays.size))) {
              DayBreakdownRow(summary, showDivider = index < loggedDays.size - 1) {
                openDay = summary.dateIso
              }
            }
          }
        }
      }
    }
  }
}

private fun LazyListScope.logItems(
  days: List<Pair<String, List<Meal>>>,
  empty: Boolean,
  summaries: List<DailyNutritionSummary>,
  selection: SelectionState<String>,
  haptics: Haptics,
  onOpenDay: (String) -> Unit,
  onSwipeDelete: (Meal) -> Unit,
) {
  if (empty) {
    item {
      InsetCard {
        EmptyState(
          icon = Icons.Default.Restaurant,
          title = "No meals yet",
          message = "Everything you log on the Today tab shows up here.",
        )
      }
    }
    return
  }
  days.forEach { (dateIso, meals) ->
    item(key = "header-$dateIso") {
      val allSelected = meals.all { it.id in selection.selected }
      val kcal = meals.sumOf { it.calories }
      SectionLabel(
        text = "${formatDay(dateIso)}, $kcal kcal",
        modifier = Modifier.padding(top = 8.dp),
      ) {
        if (selection.active) {
          Text(
            if (allSelected) "Deselect day" else "Select day",
            color = PrimaryBlue,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier =
              Modifier.clickable {
                  haptics.tick()
                  val ids = meals.map { it.id }
                  selection.selectAll(
                    if (allSelected) selection.selected - ids.toSet() else selection.selected + ids
                  )
                }
                .padding(8.dp),
          )
        } else if (summaries.any { it.dateIso == dateIso }) {
          Text(
            "Summary",
            color = PrimaryBlue,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.clickable { onOpenDay(dateIso) }.padding(8.dp),
          )
        }
      }
    }
    mealItems(meals = meals, selection = selection, haptics = haptics, onDelete = onSwipeDelete)
  }
}
