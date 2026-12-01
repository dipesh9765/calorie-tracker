package com.calorietracker.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.data.local.MemoryCategory
import com.calorietracker.app.data.local.MemoryEntity
import com.calorietracker.app.ui.components.PillRow
import com.calorietracker.app.ui.components.Rule
import com.calorietracker.app.ui.components.SectionTitle
import com.calorietracker.app.ui.components.SubText
import com.calorietracker.app.ui.components.TiffinButton
import com.calorietracker.app.ui.components.TiffinTextField
import com.calorietracker.app.ui.components.TouchTarget
import com.calorietracker.app.ui.theme.Tiffin

/** What the dietitian remembers: review, add, edit and forget facts about the user. */
@Composable
fun MemoryContent(
  memories: List<MemoryEntity>,
  onAdd: (category: String, content: String) -> Unit,
  onEdit: (id: Long, category: String, content: String) -> Unit,
  onDelete: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  var editing by remember { mutableStateOf<MemoryEntity?>(null) }
  var draft by remember { mutableStateOf("") }

  LazyColumn(
    modifier = modifier,
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionTitle("What your dietitian remembers")
        SubText(
          "It uses these when it estimates a meal. Remove anything that is no longer true.",
          size = 14
        )
      }
    }
    if (memories.isEmpty()) {
      item {
        SubText(
          "Nothing saved yet. Tell the dietitian about your habits and it will remember them.",
          modifier = Modifier.padding(vertical = 18.dp),
          size = 15
        )
      }
    } else {
      items(memories, key = { it.id }) { memory ->
        MemoryRow(memory, onEdit = { editing = memory }, onDelete = { onDelete(memory.id) })
      }
      item { Rule() }
    }
    item {
      Row(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        TiffinTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = "I don't eat onion or garlic on Tuesdays",
          modifier = Modifier.weight(1f)
        )
        TiffinButton(
          text = "Remember",
          primary = true,
          enabled = draft.isNotBlank(),
          onClick = {
            onAdd(MemoryCategory.OTHER, draft)
            draft = ""
          }
        )
      }
    }
  }

  editing?.let { memory ->
    MemoryEditDialog(
      memory = memory,
      onDismiss = { editing = null },
      onSave = { category, content ->
        onEdit(memory.id, category, content)
        editing = null
      }
    )
  }
}

@Composable
private fun MemoryRow(memory: MemoryEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
  val c = Tiffin.colors
  Column {
    Rule()
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f).clickable(onClick = onEdit).padding(vertical = 6.dp)) {
        Text(memory.content, color = c.ink, fontSize = 15.sp)
        SubText(memory.category, size = 12)
      }
      Box(
        modifier = Modifier.size(TouchTarget).clip(CircleShape).clickable(onClick = onDelete),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          Icons.Default.Close,
          contentDescription = "Forget: ${memory.content}",
          tint = c.ink2,
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

@Composable
private fun MemoryEditDialog(
  memory: MemoryEntity,
  onDismiss: () -> Unit,
  onSave: (category: String, content: String) -> Unit
) {
  var category by remember { mutableStateOf(memory.category) }
  var content by remember { mutableStateOf(memory.content) }

  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = Tiffin.colors.surface,
    title = { Text("Edit memory", color = Tiffin.colors.ink) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PillRow {
          MemoryCategory.all.forEach { name ->
            FilterChip(
              selected = category == name,
              onClick = { category = name },
              label = { Text(name) }
            )
          }
        }
        TiffinTextField(
          value = content,
          onValueChange = { content = it },
          placeholder = "e.g. Protein powder: 1 scoop = 33 g, after workouts",
          singleLine = false,
          maxLines = 5
        )
      }
    },
    confirmButton = {
      TextButton(onClick = { onSave(category, content) }, enabled = content.isNotBlank()) {
        Text("Save", color = Tiffin.colors.ink)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel", color = Tiffin.colors.ink2) }
    }
  )
}
