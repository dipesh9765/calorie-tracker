package com.calorietracker.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.Separator
import com.calorietracker.app.ui.theme.SurfaceDark
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary
import com.calorietracker.app.ui.theme.mealStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun mealIcon(category: String): ImageVector =
  when (category.lowercase()) {
    "breakfast" -> Icons.Default.FreeBreakfast
    "lunch" -> Icons.Default.LunchDining
    "dinner" -> Icons.Default.DinnerDining
    "snack" -> Icons.Default.Fastfood
    "supplement" -> Icons.Default.MedicalServices
    else -> Icons.Default.Restaurant
  }

/** The meal type's white glyph on its solid colour, as in the money tracker's category tiles. */
@Composable
fun MealIconTile(category: String, size: Dp = 40.dp) {
  Box(
    modifier =
      Modifier.size(size).background(mealStyle(category).solid, RoundedCornerShape(size / 4)),
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = mealIcon(category),
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(size * 0.55f),
    )
  }
}

private fun formatTime(timestamp: Long): String =
  SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestamp))

/** One meal inside a grouped list: swipe to delete, long-press to start selecting. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MealRowContent(
  meal: Meal,
  showDivider: Boolean,
  selecting: Boolean,
  selected: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(if (selected) PrimaryBlue.copy(alpha = 0.10f) else Color.Transparent)
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .combinedClickable(onClick = onClick, onLongClick = onLongClick)
          .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AnimatedVisibility(
        visible = selecting,
        enter = expandHorizontally() + fadeIn(),
        exit = shrinkHorizontally() + fadeOut(),
      ) {
        Row {
          SelectionCircle(selected)
          Spacer(Modifier.width(12.dp))
        }
      }
      MealIconTile(meal.mealCategory)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          meal.foodName,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          "${meal.mealCategory}, ${formatTime(meal.timestamp)}",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          "Protein ${meal.proteinGrams.toInt()} g, carbs ${meal.carbsGrams.toInt()} g, " +
            "fat ${meal.fatGrams.toInt()} g",
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(8.dp))
      Column(horizontalAlignment = Alignment.End) {
        Text(
          "${meal.calories}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = TextPrimary,
        )
        Text("kcal", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
      }
    }
    if (showDivider) {
      HorizontalDivider(
        modifier = Modifier.padding(start = 68.dp),
        thickness = 0.5.dp,
        color = Separator,
      )
    }
  }
}

/** A group of swipeable, selectable meal rows. Each row is its own lazy item. */
fun LazyListScope.mealItems(
  meals: List<Meal>,
  selection: SelectionState<String>,
  haptics: Haptics,
  onDelete: (Meal) -> Unit,
) {
  itemsIndexed(meals, key = { _, meal -> meal.id }) { index, meal ->
    MealItem(
      meal = meal,
      index = index,
      count = meals.size,
      selection = selection,
      haptics = haptics,
      onDelete = onDelete,
    )
  }
}

@Composable
private fun LazyItemScope.MealItem(
  meal: Meal,
  index: Int,
  count: Int,
  selection: SelectionState<String>,
  haptics: Haptics,
  onDelete: (Meal) -> Unit,
) {
  val shape: Shape = groupShape(index, count)
  SwipeToDeleteRow(
    onDelete = { onDelete(meal) },
    shape = shape,
    enabled = !selection.active,
    modifier = Modifier.animateItem(),
  ) {
    Box(modifier = Modifier.background(SurfaceDark)) {
      MealRowContent(
        meal = meal,
        showDivider = index < count - 1,
        selecting = selection.active,
        selected = meal.id in selection.selected,
        onClick = {
          if (selection.active) {
            haptics.tick()
            selection.toggle(meal.id)
          }
        },
        onLongClick = {
          haptics.impact()
          if (selection.active) selection.toggle(meal.id) else selection.begin(meal.id)
        },
      )
    }
  }
}
