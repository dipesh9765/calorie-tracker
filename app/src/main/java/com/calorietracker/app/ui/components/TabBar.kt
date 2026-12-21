@file:Suppress("MatchingDeclarationName")

package com.calorietracker.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/** One bottom tab. */
data class TabItem(val label: String, val icon: ImageVector)

/**
 * The bottom tabs on a floating pane of glass, with one highlight that slides to the chosen tab.
 */
@Composable
fun TabBar(glass: Glass, items: List<TabItem>, selected: Int, onSelect: (Int) -> Unit) {
  val shape = RoundedCornerShape(28.dp)
  val position by animateFloatAsState(selected.toFloat(), label = "tab position")
  Box(
    Modifier.navigationBarsPadding()
      .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
      .glass(glass, RoundedCornerShape(34.dp))
  ) {
    Box(Modifier.padding(6.dp)) {
      Box(Modifier.matchParentSize()) {
        Box(
          Modifier.fillMaxHeight()
            .fillMaxWidth(1f / items.size)
            .layout { measurable, constraints ->
              val pill = measurable.measure(constraints)
              layout(pill.width, pill.height) {
                pill.placeRelative((position * pill.width).roundToInt(), 0)
              }
            }
            .padding(horizontal = 4.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
        )
      }
      Row(Modifier.fillMaxWidth().selectableGroup()) {
        items.forEachIndexed { index, item ->
          val color by
            animateColorAsState(
              if (index == selected) MaterialTheme.colorScheme.onSecondaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
              label = "tab",
            )
          Column(
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 60.dp)
                .clip(shape)
                .selectable(selected = index == selected, role = Role.Tab) { onSelect(index) }
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
          ) {
            Icon(item.icon, contentDescription = null, tint = color)
            Text(item.label, style = MaterialTheme.typography.labelMedium, color = color)
          }
        }
      }
    }
  }
}
