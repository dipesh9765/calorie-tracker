package com.calorietracker.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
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

/** What the title bar shows while rows are being picked. */
class SelectionHeader(
  val count: Int,
  val total: Int,
  val onCancel: () -> Unit,
  val onToggleAll: () -> Unit,
)

/**
 * The large title of a tab: it collapses as the list scrolls. While selecting it shows the count,
 * Cancel and Select all in place of the usual [actions].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListBar(
  title: String,
  scrollBehavior: TopAppBarScrollBehavior,
  selection: SelectionHeader? = null,
  actions: @Composable RowScope.() -> Unit = {},
) {
  MediumTopAppBar(
    title = {
      Text(
        when {
          selection == null -> title
          selection.count == 0 -> "Select items"
          else -> "${selection.count} selected"
        },
        fontWeight = FontWeight.Bold,
      )
    },
    navigationIcon = {
      if (selection != null) TextButton(onClick = selection.onCancel) { Text("Cancel") }
    },
    actions = {
      if (selection != null) {
        TextButton(onClick = selection.onToggleAll) {
          Text(if (selection.count == selection.total) "Deselect all" else "Select all")
        }
      } else {
        actions()
      }
    },
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = BackgroundDark,
      ),
    scrollBehavior = scrollBehavior,
  )
}

/** The bar of a pushed screen: a back chevron and the screen's name. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackBar(title: String, onBack: () -> Unit, actions: @Composable RowScope.() -> Unit = {}) {
  TopAppBar(
    title = { Text(title, style = MaterialTheme.typography.titleLarge) },
    navigationIcon = {
      IconButton(onClick = onBack) {
        Icon(
          Icons.AutoMirrored.Filled.ArrowBackIos,
          contentDescription = "Back",
          tint = PrimaryBlue,
        )
      }
    },
    actions = actions,
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = BackgroundDark,
      ),
  )
}

/** Plain text action in a bar ("Select"). */
@Composable
fun BarAction(text: String, enabled: Boolean = true, onClick: () -> Unit) {
  TextButton(onClick = onClick, enabled = enabled) { Text(text) }
}

/** Name of a group of rows, in sentence case. */
@Composable
fun SectionLabel(
  text: String,
  modifier: Modifier = Modifier,
  trailing: @Composable RowScope.() -> Unit = {},
) {
  Row(
    modifier = modifier.fillMaxWidth().padding(start = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text,
      color = TextSecondary,
      style = MaterialTheme.typography.titleSmall,
      modifier = Modifier.weight(1f),
    )
    trailing()
  }
}

/** Rounded corners only on the first and last row of a group, as in iOS inset lists. */
fun groupShape(index: Int, count: Int, radius: Dp = 20.dp): Shape {
  val top = if (index == 0) radius else 0.dp
  val bottom = if (index == count - 1) radius else 0.dp
  return RoundedCornerShape(topStart = top, topEnd = top, bottomEnd = bottom, bottomStart = bottom)
}

@Composable
fun InsetCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
  Box(modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(SurfaceDark)) {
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

/** Empty circle that becomes a filled check when a row is picked. */
@Composable
fun SelectionCircle(selected: Boolean, modifier: Modifier = Modifier) {
  Icon(
    if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
    contentDescription = if (selected) "Selected" else "Not selected",
    tint = if (selected) PrimaryBlue else TextTertiary,
    modifier = modifier.size(24.dp),
  )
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

/** What the bottom bar shows in place of the tabs while rows are picked. */
class SelectionBar(val count: Int, val onDelete: () -> Unit)

/** The screen on top publishes its selection here; the root swaps the tabs for a Delete bar. */
val LocalSelectionBar = compositionLocalOf<MutableState<SelectionBar?>> { mutableStateOf(null) }

/** Asks the root to show a Delete bar for [count] picked rows, or none when [count] is null. */
@Composable
fun PublishSelectionBar(count: Int?, onDelete: () -> Unit) {
  val holder = LocalSelectionBar.current
  val latest = rememberUpdatedState(onDelete)
  DisposableEffect(count) {
    holder.value = count?.let { SelectionBar(it) { latest.value() } }
    onDispose { holder.value = null }
  }
}

/** The glass bar that stands in for the tabs while selecting. */
@Composable
fun DeleteBar(glass: Glass, bar: SelectionBar) {
  Box(
    Modifier.navigationBarsPadding()
      .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
      .glass(glass, RoundedCornerShape(34.dp))
  ) {
    TextButton(
      onClick = bar.onDelete,
      enabled = bar.count > 0,
      colors = ButtonDefaults.textButtonColors(contentColor = DestructiveRed),
      modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
    ) {
      Icon(Icons.Default.Delete, contentDescription = null)
      Spacer(Modifier.width(8.dp))
      Text(
        if (bar.count == 0) "Delete" else "Delete ${bar.count}",
        style = MaterialTheme.typography.titleMedium,
      )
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

/** What an empty screen says: an icon, a title and a sentence. */
@Composable
fun EmptyState(icon: ImageVector, title: String, message: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(48.dp))
    Text(
      title,
      style = MaterialTheme.typography.titleLarge,
      color = TextPrimary,
      textAlign = TextAlign.Center,
    )
    Text(
      message,
      style = MaterialTheme.typography.bodyMedium,
      color = TextSecondary,
      textAlign = TextAlign.Center,
    )
  }
}
