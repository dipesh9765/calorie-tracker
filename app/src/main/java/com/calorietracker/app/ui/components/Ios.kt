package com.calorietracker.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.ui.theme.BackgroundDark
import com.calorietracker.app.ui.theme.DestructiveRed
import com.calorietracker.app.ui.theme.PrimaryBlue
import com.calorietracker.app.ui.theme.SurfaceCard
import com.calorietracker.app.ui.theme.SurfaceDark
import com.calorietracker.app.ui.theme.TextPrimary
import com.calorietracker.app.ui.theme.TextSecondary
import com.calorietracker.app.ui.theme.TextTertiary

/** Light taps for selections, firmer ones for confirmations. */
@Stable
class Haptics(private val feedback: HapticFeedback) {
  fun tick() = feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)

  fun impact() = feedback.performHapticFeedback(HapticFeedbackType.LongPress)
}

@Composable
fun rememberHaptics(): Haptics {
  val feedback = LocalHapticFeedback.current
  return remember(feedback) { Haptics(feedback) }
}

/** Multi-select state: long-press or "Select" starts it; "Done" or back ends it. */
@Stable
class SelectionState<K> {
  var active by mutableStateOf(false)
    private set

  var selected by mutableStateOf(emptySet<K>())
    private set

  fun begin(key: K) {
    active = true
    selected = setOf(key)
  }

  fun enter() {
    active = true
  }

  fun toggle(key: K) {
    selected = if (key in selected) selected - key else selected + key
  }

  fun selectAll(keys: Collection<K>) {
    selected = keys.toSet()
  }

  fun clearSelection() {
    selected = emptySet()
  }

  fun exit() {
    active = false
    selected = emptySet()
  }
}

@Composable fun <K> rememberSelectionState(): SelectionState<K> = remember { SelectionState() }

/** iOS "large title": big bold title, optional small caps line above, actions on the right. */
@Composable
fun LargeTitle(
  title: String,
  modifier: Modifier = Modifier,
  eyebrow: String? = null,
  trailing: @Composable RowScope.() -> Unit = {},
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(top = 8.dp),
    verticalAlignment = Alignment.Bottom,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      if (eyebrow != null) {
        Text(
          eyebrow.uppercase(),
          color = TextSecondary,
          fontSize = 13.sp,
          fontWeight = FontWeight.SemiBold,
        )
      }
      Text(title, color = TextPrimary, fontSize = 34.sp, fontWeight = FontWeight.Bold)
    }
    trailing()
  }
}

/** Plain blue text action in a header ("Select", "Done"). */
@Composable
fun HeaderAction(text: String, onClick: () -> Unit, enabled: Boolean = true) {
  TextButton(onClick = onClick, enabled = enabled) {
    Text(text, fontSize = 17.sp, fontWeight = FontWeight.Medium)
  }
}

/** Small caps label above a group of rows. */
@Composable
fun SectionLabel(
  text: String,
  modifier: Modifier = Modifier,
  trailing: @Composable RowScope.() -> Unit = {},
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(start = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text.uppercase(),
      color = TextSecondary,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.weight(1f),
    )
    trailing()
  }
}

/** Rounded corners only on the first and last row of a group, as in iOS inset lists. */
fun groupShape(index: Int, count: Int, radius: Dp = 16.dp): Shape {
  val top = if (index == 0) radius else 0.dp
  val bottom = if (index == count - 1) radius else 0.dp
  return RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

@Composable
fun InsetCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  Box(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceDark)) {
    content()
  }
}

/** The two- or three-way switch from iOS. */
@Composable
fun SegmentedControl(
  options: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val haptics = rememberHaptics()
  BoxWithConstraints(
    modifier =
      modifier
        .fillMaxWidth()
        .height(36.dp)
        .clip(RoundedCornerShape(10.dp))
        .background(SurfaceCard)
        .padding(2.dp)
  ) {
    val segmentWidth = maxWidth / options.size
    val offset by
      animateDpAsState(
        targetValue = segmentWidth * selectedIndex,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
        label = "segment",
      )
    val thumbShape = RoundedCornerShape(8.dp)
    Box(
      modifier =
        Modifier.offset(x = offset)
          .width(segmentWidth)
          .fillMaxHeight()
          .shadow(2.dp, thumbShape)
          .background(SurfaceDark, thumbShape)
    )
    Row(modifier = Modifier.fillMaxSize()) {
      options.forEachIndexed { index, label ->
        Box(
          modifier =
            Modifier.weight(1f)
              .fillMaxHeight()
              .clip(thumbShape)
              .selectable(
                selected = index == selectedIndex,
                role = Role.Tab,
                onClick = {
                  if (index != selectedIndex) {
                    haptics.tick()
                    onSelect(index)
                  }
                },
              ),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            label,
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Medium,
          )
        }
      }
    }
  }
}

/** Round check that fills in when a row is selected. */
@Composable
fun SelectionCircle(selected: Boolean, modifier: Modifier = Modifier) {
  val fill by
    animateColorAsState(if (selected) PrimaryBlue else Color.Transparent, label = "selection")
  Box(
    modifier =
      modifier
        .size(24.dp)
        .clip(CircleShape)
        .background(fill)
        .then(if (selected) Modifier else Modifier.border(1.5.dp, TextTertiary, CircleShape)),
    contentAlignment = Alignment.Center,
  ) {
    if (selected) {
      Icon(
        Icons.Default.Check,
        contentDescription = "Selected",
        tint = Color.White,
        modifier = Modifier.size(15.dp),
      )
    }
  }
}

/**
 * Swipe a row left to delete it. With [dismissOnSwipe] false the row snaps back and [onDelete] only
 * asks for confirmation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteRow(
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(0.dp),
  enabled: Boolean = true,
  dismissOnSwipe: Boolean = true,
  content: @Composable () -> Unit,
) {
  val haptics = rememberHaptics()
  val state =
    rememberSwipeToDismissBoxState(
      confirmValueChange = { value ->
        if (value == SwipeToDismissBoxValue.EndToStart) {
          haptics.impact()
          onDelete()
          dismissOnSwipe
        } else {
          false
        }
      }
    )
  SwipeToDismissBox(
    state = state,
    modifier = modifier.clip(shape),
    enableDismissFromStartToEnd = false,
    enableDismissFromEndToStart = enabled,
    gesturesEnabled = enabled,
    backgroundContent = {
      if (state.dismissDirection == SwipeToDismissBoxValue.EndToStart) {
        Box(
          modifier = Modifier.fillMaxSize().background(DestructiveRed).padding(end = 24.dp),
          contentAlignment = Alignment.CenterEnd,
        ) {
          Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
        }
      }
    },
    content = { content() },
  )
}

/** Floating bar shown while rows are selected: select all on the left, delete on the right. */
@Composable
fun SelectionToolbar(
  visible: Boolean,
  selectedCount: Int,
  totalCount: Int,
  onSelectAll: () -> Unit,
  onDeselectAll: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = visible,
    modifier = modifier,
    enter = slideInVertically { it } + fadeIn(),
    exit = slideOutVertically { it } + fadeOut(),
  ) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = SurfaceDark,
      shadowElevation = 12.dp,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp).fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val allSelected = totalCount > 0 && selectedCount == totalCount
        TextButton(onClick = if (allSelected) onDeselectAll else onSelectAll) {
          Text(if (allSelected) "Deselect All" else "Select All", fontWeight = FontWeight.Medium)
        }
        Text(
          text = if (selectedCount == 0) "Select items" else "$selectedCount selected",
          color = TextSecondary,
          fontSize = 14.sp,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onDelete, enabled = selectedCount > 0) {
          Icon(
            Icons.Default.Delete,
            contentDescription = null,
            tint = if (selectedCount > 0) DestructiveRed else TextTertiary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            "Delete",
            color = if (selectedCount > 0) DestructiveRed else TextTertiary,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }
  }
}

/** iOS-style action sheet that asks before something is removed. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmDeleteSheet(
  title: String,
  message: String,
  confirmLabel: String,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val haptics = rememberHaptics()
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = BackgroundDark,
  ) {
    Column(
      modifier =
        Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp).navigationBarsPadding(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      InsetCard {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
          Text(
            message,
            color = TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp),
          )
        }
      }
      Button(
        onClick = {
          haptics.impact()
          onConfirm()
        },
        colors =
          ButtonDefaults.buttonColors(containerColor = DestructiveRed, contentColor = Color.White),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp),
      ) {
        Text(confirmLabel, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
      }
      Button(
        onClick = onDismiss,
        colors =
          ButtonDefaults.buttonColors(containerColor = SurfaceDark, contentColor = PrimaryBlue),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp),
      ) {
        Text("Cancel", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

/** Friendly placeholder for a list with nothing in it. */
@Composable
fun EmptyState(emoji: String, title: String, message: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier = Modifier.size(72.dp).clip(CircleShape).background(PrimaryBlue.copy(alpha = 0.12f)),
      contentAlignment = Alignment.Center,
    ) {
      Text(emoji, fontSize = 32.sp)
    }
    Text(
      title,
      color = TextPrimary,
      fontSize = 20.sp,
      fontWeight = FontWeight.SemiBold,
      modifier = Modifier.padding(top = 16.dp),
    )
    Text(
      message,
      color = TextSecondary,
      fontSize = 15.sp,
      textAlign = TextAlign.Center,
      modifier = Modifier.padding(top = 6.dp),
    )
  }
}
