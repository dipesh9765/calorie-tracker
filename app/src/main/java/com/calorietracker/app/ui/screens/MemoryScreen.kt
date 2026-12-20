package com.calorietracker.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.data.local.MemoryCategory
import com.calorietracker.app.data.local.MemoryEntity
import com.calorietracker.app.ui.components.ConfirmDeleteSheet
import com.calorietracker.app.ui.components.EmptyState
import com.calorietracker.app.ui.components.HeaderAction
import com.calorietracker.app.ui.components.InsetCard
import com.calorietracker.app.ui.components.LargeTitle
import com.calorietracker.app.ui.components.SelectionCircle
import com.calorietracker.app.ui.components.SelectionToolbar
import com.calorietracker.app.ui.components.SwipeToDeleteRow
import com.calorietracker.app.ui.components.groupShape
import com.calorietracker.app.ui.components.rememberHaptics
import com.calorietracker.app.ui.components.rememberSelectionState
import com.calorietracker.app.ui.theme.*

/** Lets the user see, add, edit and delete everything the dietitian remembers about them. */
@Composable
fun MemoryScreen(
  memories: List<MemoryEntity>,
  onAdd: (category: String, content: String) -> Unit,
  onEdit: (id: Long, category: String, content: String) -> Unit,
  onDelete: (List<Long>) -> Unit,
  onBack: () -> Unit,
) {
  var editing by remember { mutableStateOf<MemoryEntity?>(null) }
  var showNew by remember { mutableStateOf(false) }
  var pendingDelete by remember { mutableStateOf<List<MemoryEntity>?>(null) }
  val selection = rememberSelectionState<Long>()
  val haptics = rememberHaptics()

  BackHandler { if (selection.active) selection.exit() else onBack() }

  Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding =
        PaddingValues(
          start = 16.dp,
          end = 16.dp,
          top = 4.dp,
          bottom = if (selection.active) 110.dp else 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBack) {
            Icon(
              Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back",
              tint = PrimaryBlue,
            )
          }
          Spacer(Modifier.weight(1f))
          if (memories.isNotEmpty()) {
            HeaderAction(
              text = if (selection.active) "Done" else "Select",
              onClick = {
                haptics.tick()
                if (selection.active) selection.exit() else selection.enter()
              },
            )
          }
          IconButton(onClick = { showNew = true }) {
            Icon(Icons.Default.Add, contentDescription = "Add memory", tint = PrimaryBlue)
          }
        }
        LargeTitle(title = "Memory")
        Text(
          "Your dietitian uses this in every reply. Swipe a row to forget it.",
          color = TextSecondary,
          fontSize = 14.sp,
          modifier = Modifier.padding(top = 2.dp, start = 2.dp),
        )
      }

      if (memories.isEmpty()) {
        item {
          InsetCard {
            EmptyState(
              emoji = "🧠",
              title = "Nothing remembered yet",
              message =
                "Add your protein powder and scoop size, supplements, allergies or habits, or just mention them in chat.",
            )
          }
        }
      } else {
        itemsIndexed(memories, key = { _, m -> m.id }) { index, memory ->
          SwipeToDeleteRow(
            onDelete = { pendingDelete = listOf(memory) },
            shape = groupShape(index, memories.size),
            enabled = !selection.active,
            dismissOnSwipe = false,
            modifier = Modifier.animateItem(),
          ) {
            MemoryRow(
              memory = memory,
              showDivider = index < memories.size - 1,
              selecting = selection.active,
              selected = memory.id in selection.selected,
              onClick = {
                if (selection.active) {
                  haptics.tick()
                  selection.toggle(memory.id)
                } else {
                  editing = memory
                }
              },
              onLongClick = {
                haptics.impact()
                if (selection.active) selection.toggle(memory.id) else selection.begin(memory.id)
              },
            )
          }
        }
      }
    }

    SelectionToolbar(
      visible = selection.active,
      selectedCount = selection.selected.size,
      totalCount = memories.size,
      onSelectAll = {
        haptics.tick()
        selection.selectAll(memories.map { it.id })
      },
      onDeselectAll = {
        haptics.tick()
        selection.clearSelection()
      },
      onDelete = { pendingDelete = memories.filter { it.id in selection.selected } },
      modifier = Modifier.align(Alignment.BottomCenter),
    )
  }

  if (showNew) {
    MemoryEditDialog(
      initial = null,
      onDismiss = { showNew = false },
      onSave = { category, content ->
        onAdd(category, content)
        showNew = false
      },
    )
  }
  editing?.let { m ->
    MemoryEditDialog(
      initial = m,
      onDismiss = { editing = null },
      onSave = { category, content ->
        onEdit(m.id, category, content)
        editing = null
      },
    )
  }
  pendingDelete?.let { items ->
    ConfirmDeleteSheet(
      title = if (items.size == 1) "Forget this?" else "Forget ${items.size} things?",
      message =
        if (items.size == 1) items.first().content else "Your dietitian won't use them any more.",
      confirmLabel = "Forget",
      onConfirm = {
        onDelete(items.map { it.id })
        selection.exit()
        pendingDelete = null
      },
      onDismiss = { pendingDelete = null },
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MemoryRow(
  memory: MemoryEntity,
  showDivider: Boolean,
  selecting: Boolean,
  selected: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(SurfaceDark)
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
      Column(modifier = Modifier.weight(1f)) {
        Text(
          memory.category.uppercase(),
          color = AccentPurple,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
        )
        Text(memory.content, color = TextPrimary, fontSize = 16.sp)
      }
    }
    if (showDivider) {
      HorizontalDivider(
        modifier = Modifier.padding(start = 16.dp),
        thickness = 0.5.dp,
        color = Separator,
      )
    }
  }
}

@Composable
private fun MemoryEditDialog(
  initial: MemoryEntity?,
  onDismiss: () -> Unit,
  onSave: (category: String, content: String) -> Unit,
) {
  var category by remember { mutableStateOf(initial?.category ?: MemoryCategory.SUPPLEMENT) }
  var content by remember { mutableStateOf(initial?.content ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (initial == null) "Add memory" else "Edit memory") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          MemoryCategory.all.forEach { c ->
            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
          }
        }
        OutlinedTextField(
          value = content,
          onValueChange = { content = it },
          modifier = Modifier.fillMaxWidth(),
          placeholder = { Text("e.g. Protein powder: <brand>, 1 scoop = 33 g, after workouts") },
          minLines = 2,
          maxLines = 5,
          shape = RoundedCornerShape(12.dp),
        )
      }
    },
    confirmButton = {
      TextButton(onClick = { onSave(category, content) }, enabled = content.isNotBlank()) {
        Text("Save")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
