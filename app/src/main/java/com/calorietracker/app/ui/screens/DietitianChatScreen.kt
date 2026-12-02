package com.calorietracker.app.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.data.local.MemoryEntity
import com.calorietracker.app.domain.model.ChatImage
import com.calorietracker.app.domain.model.ChatRole
import com.calorietracker.app.domain.model.ProfileProposal
import com.calorietracker.app.domain.usecase.ProposalReview
import com.calorietracker.app.presentation.ChatMessageUi
import com.calorietracker.app.presentation.MealCardState
import com.calorietracker.app.ui.components.KeyValueRow
import com.calorietracker.app.ui.components.PillRow
import com.calorietracker.app.ui.components.Rule
import com.calorietracker.app.ui.components.SubText
import com.calorietracker.app.ui.components.TiffinButton
import com.calorietracker.app.ui.components.TiffinChip
import com.calorietracker.app.ui.components.TiffinPanel
import com.calorietracker.app.ui.components.TiffinSegmented
import com.calorietracker.app.ui.components.TiffinTextField
import com.calorietracker.app.ui.components.TouchTarget
import com.calorietracker.app.ui.theme.Tiffin

/** The three views of the Dietitian tab. */
enum class DietitianView(val label: String) {
  Chat("Chat"),
  Setup("Profile setup"),
  Memory("Memory")
}

private val QUICK_ACTIONS =
  listOf("How am I doing today?", "What should I eat next?", "Review my week", "I weighed in today")

/** What the banner above the conversation asks the user to do first, if anything. */
enum class SetupHint {
  AddApiKey,
  SetUpProfile,
  UpdateProfile
}

/** Inputs and callbacks for the Dietitian tab; the three views share one frame and one composer. */
@Composable
fun DietitianScreen(
  view: DietitianView,
  onViewChange: (DietitianView) -> Unit,
  messages: List<ChatMessageUi>,
  isLoading: Boolean,
  pendingImage: ChatImage?,
  memories: List<MemoryEntity>,
  providerName: String,
  setupHint: SetupHint?,
  onHintClick: () -> Unit,
  onSend: (String) -> Unit,
  onTakePhoto: () -> Unit,
  onPickFromGallery: () -> Unit,
  onClearImage: () -> Unit,
  onSaveMeal: (Long) -> Unit,
  onApplyProposal: (Long) -> Unit,
  onNewChat: () -> Unit,
  onAddMemory: (category: String, content: String) -> Unit,
  onEditMemory: (id: Long, category: String, content: String) -> Unit,
  onDeleteMemory: (Long) -> Unit
) {
  Column(modifier = Modifier.fillMaxSize().imePadding()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 12.dp, top = 22.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      TiffinSegmented(
        options = DietitianView.entries.map { it.label },
        selectedIndex = view.ordinal,
        onSelect = { onViewChange(DietitianView.entries[it]) },
        modifier = Modifier.weight(1f, fill = false)
      )
      if (view != DietitianView.Memory && messages.isNotEmpty()) {
        Box(
          modifier =
            Modifier.heightIn(min = TouchTarget)
              .clip(RoundedCornerShape(22.dp))
              .clickable(enabled = !isLoading, onClick = onNewChat)
              .padding(horizontal = 12.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            if (view == DietitianView.Setup) "Restart" else "New chat",
            color = if (isLoading) Tiffin.colors.line else Tiffin.colors.ink2,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }

    if (view == DietitianView.Memory) {
      MemoryContent(
        memories = memories,
        onAdd = onAddMemory,
        onEdit = onEditMemory,
        onDelete = onDeleteMemory,
        modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 14.dp)
      )
    } else {
      Conversation(
        view = view,
        messages = messages,
        isLoading = isLoading,
        providerName = providerName,
        setupHint = setupHint,
        onHintClick = onHintClick,
        onSend = onSend,
        onSaveMeal = onSaveMeal,
        onApplyProposal = onApplyProposal,
        modifier = Modifier.weight(1f).fillMaxWidth()
      )
      ChatComposer(
        view = view,
        isLoading = isLoading,
        pendingImage = pendingImage,
        onSend = onSend,
        onTakePhoto = onTakePhoto,
        onPickFromGallery = onPickFromGallery,
        onClearImage = onClearImage
      )
    }
  }
}

@Composable
private fun Conversation(
  view: DietitianView,
  messages: List<ChatMessageUi>,
  isLoading: Boolean,
  providerName: String,
  setupHint: SetupHint?,
  onHintClick: () -> Unit,
  onSend: (String) -> Unit,
  onSaveMeal: (Long) -> Unit,
  onApplyProposal: (Long) -> Unit,
  modifier: Modifier = Modifier
) {
  val listState = rememberLazyListState()
  LaunchedEffect(messages.size, isLoading) {
    val count = messages.size + if (isLoading) 1 else 0
    if (count > 0) listState.animateScrollToItem(count - 1)
  }

  LazyColumn(
    state = listState,
    modifier = modifier,
    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 18.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    if (setupHint != null) {
      item { HintBanner(setupHint, providerName, onHintClick) }
    }
    if (messages.isEmpty() && !isLoading) {
      item { Welcome(view) }
    }
    items(messages, key = { it.id }) { msg ->
      if (msg.role == ChatRole.USER) {
        UserMessage(msg)
      } else {
        BotMessage(
          msg = msg,
          showOptions = msg.id == messages.last().id && !isLoading,
          onOption = onSend,
          onSaveMeal = { onSaveMeal(msg.id) },
          onApplyProposal = { onApplyProposal(msg.id) }
        )
      }
    }
    if (isLoading) {
      item { Thinking() }
    }
  }
}

@Composable
private fun HintBanner(hint: SetupHint, providerName: String, onClick: () -> Unit) {
  val c = Tiffin.colors
  val shape = RoundedCornerShape(14.dp)
  val (title, body) =
    when (hint) {
      SetupHint.AddApiKey ->
        "Add your $providerName API key" to "Your dietitian needs it to reply. Tap to open Profile."
      SetupHint.SetUpProfile ->
        "Set up your profile" to
          "Your dietitian will ask a few questions and work out your daily targets. Tap to start."
      SetupHint.UpdateProfile ->
        "Time to update your profile?" to
          "It has been a while since your last weigh-in. Tap to update your weight and targets."
    }
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(c.surface, shape)
        .border(1.dp, c.accent, shape)
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp)
  ) {
    Text(title, color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    SubText(body, size = 13)
  }
}

@Composable
private fun Welcome(view: DietitianView) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    SubText("Dietitian", size = 13)
    Text(
      if (view == DietitianView.Setup) {
        "I will ask a few short questions, then work out your daily targets. You can check them before anything changes."
      } else {
        "Tell me what you ate, send a photo of the plate, or ask what to eat next. I will ask when something is unclear, and I remember your supplements and habits."
      },
      color = Tiffin.colors.ink,
      fontSize = 15.sp,
      lineHeight = 21.sp
    )
  }
}

@Composable
private fun Thinking() {
  Column {
    SubText("Dietitian", size = 13)
    Text("Thinking…", color = Tiffin.colors.ink2, fontSize = 15.sp)
  }
}

@Composable
private fun UserMessage(msg: ChatMessageUi) {
  val c = Tiffin.colors
  val shape =
    RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp)
  Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
    Column(
      modifier =
        Modifier.widthIn(max = 320.dp)
          .background(c.surface, shape)
          .border(1.dp, c.line, shape)
          .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      msg.image?.let {
        DecodedImage(
          it,
          Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(10.dp))
        )
      }
      if (msg.text.isNotBlank()) {
        Text(msg.text, color = c.ink, fontSize = 15.sp)
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BotMessage(
  msg: ChatMessageUi,
  showOptions: Boolean,
  onOption: (String) -> Unit,
  onSaveMeal: () -> Unit,
  onApplyProposal: () -> Unit
) {
  val c = Tiffin.colors
  Column(
    modifier = Modifier.fillMaxWidth(0.92f),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Column {
      SubText("Dietitian", size = 13)
      if (msg.text.isNotBlank()) {
        Text(
          msg.text,
          color = if (msg.isError) c.over else c.ink,
          fontSize = 15.sp,
          lineHeight = 21.sp
        )
      }
    }
    msg.questions.forEachIndexed { i, q ->
      Text("${i + 1}. $q", color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
    msg.meal?.let { MealEstimateCard(msg, onSaveMeal) }
    val proposal = msg.proposal
    val review = msg.proposalReview
    if (proposal != null && review != null) {
      ProposalCard(proposal, review, msg.proposalState, onApplyProposal)
    }
    msg.memoryNotes.forEach { note -> MemoryNote(note) }
    if (showOptions && msg.options.isNotEmpty()) {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        msg.options.forEach { option -> TiffinChip(option, onClick = { onOption(option) }) }
      }
    }
  }
}

@Composable
private fun MemoryNote(note: String) {
  val c = Tiffin.colors
  val shape = RoundedCornerShape(12.dp)
  Text(
    note,
    color = c.ink2,
    fontSize = 12.5.sp,
    modifier =
      Modifier.background(c.surface, shape)
        .border(1.dp, c.line, shape)
        .padding(horizontal = 10.dp, vertical = 5.dp)
  )
}

@Composable
private fun MealEstimateCard(msg: ChatMessageUi, onSave: () -> Unit) {
  val c = Tiffin.colors
  val meal = msg.meal ?: return
  TiffinPanel {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
      Text(meal.foodName, color = c.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
      SubText(meal.portionDescription)
      Text("${meal.calories} kcal", color = c.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
      SubText(
        "Protein ${"%.0f".format(meal.proteinGrams)} g   Carbs ${"%.0f".format(meal.carbsGrams)} g   " +
          "Fat ${"%.0f".format(meal.fatGrams)} g   ${meal.dateIso}",
        size = 12
      )
    }
    when (msg.mealState) {
      MealCardState.PENDING -> TiffinButton("Save to Today", onSave, primary = true)
      MealCardState.SAVED -> Text("Saved to Today", color = c.protein, fontSize = 14.sp)
      MealCardState.SUPERSEDED -> SubText("Replaced by a newer estimate", size = 13)
    }
  }
}

@Composable
private fun ProposalCard(
  proposal: ProfileProposal,
  review: ProposalReview,
  state: MealCardState,
  onApply: () -> Unit
) {
  val c = Tiffin.colors
  TiffinPanel {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      KeyValueRow("Calories", "${review.calories} kcal")
      KeyValueRow("Protein", "${proposal.proteinGrams.toInt()} g")
      KeyValueRow("Carbs", "${proposal.carbsGrams.toInt()} g")
      KeyValueRow("Fat", "${proposal.fatGrams.toInt()} g")
      KeyValueRow("Water", "${"%.1f".format(proposal.waterLiters)} L")
    }
    SubText(
      "${proposal.gender}, born ${proposal.dateOfBirth}, ${proposal.heightCm.toInt()} cm, " +
        "${"%.1f".format(proposal.weightKg)} kg",
      size = 13
    )
    review.warnings.forEach { Text(it, color = c.over, fontSize = 13.sp) }
    when (state) {
      MealCardState.PENDING -> {
        TiffinButton("Apply to my profile", onApply, primary = true)
        SubText("Not right? Tell me what to change.", size = 13)
      }
      MealCardState.SAVED -> Text("Applied to your profile", color = c.protein, fontSize = 14.sp)
      MealCardState.SUPERSEDED -> SubText("Replaced by a newer suggestion", size = 13)
    }
  }
}

@Composable
private fun ChatComposer(
  view: DietitianView,
  isLoading: Boolean,
  pendingImage: ChatImage?,
  onSend: (String) -> Unit,
  onTakePhoto: () -> Unit,
  onPickFromGallery: () -> Unit,
  onClearImage: () -> Unit
) {
  val c = Tiffin.colors
  var input by remember { mutableStateOf("") }
  val canSend = !isLoading && (input.isNotBlank() || pendingImage != null)
  val submit = {
    if (canSend) {
      onSend(input)
      input = ""
    }
  }

  Column(modifier = Modifier.fillMaxWidth().background(c.bg)) {
    Rule()
    if (view == DietitianView.Chat) {
      PillRow(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 10.dp)) {
        QUICK_ACTIONS.forEach { action ->
          TiffinChip(action, onClick = { onSend(action) }, enabled = !isLoading)
        }
      }
    }
    pendingImage?.let { img ->
      Box(modifier = Modifier.padding(start = 20.dp, top = 10.dp)) {
        DecodedImage(img, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
        Box(
          modifier =
            Modifier.align(Alignment.TopEnd)
              .size(24.dp)
              .clip(CircleShape)
              .background(c.ink)
              .clickable(onClick = onClearImage),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.Close,
            contentDescription = "Remove photo",
            tint = c.bg,
            modifier = Modifier.size(14.dp)
          )
        }
      }
    }
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      PhotoButton(onTakePhoto = onTakePhoto, onPickPhoto = onPickFromGallery, enabled = !isLoading)
      TiffinTextField(
        value = input,
        onValueChange = { input = it },
        placeholder =
          if (view == DietitianView.Setup) "Type your answer" else "Ask what to eat tonight",
        modifier = Modifier.weight(1f),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { submit() })
      )
      SendButton(
        enabled = canSend,
        loading = false,
        onClick = { submit() },
        description = "Send message"
      )
    }
  }
}

@Composable
private fun DecodedImage(image: ChatImage, modifier: Modifier) {
  val bitmap =
    remember(image.base64) {
      runCatching {
          val bytes = Base64.decode(image.base64, Base64.DEFAULT)
          BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }
        .getOrNull()
    }
  if (bitmap != null) {
    Image(
      bitmap = bitmap,
      contentDescription = "Meal photo",
      modifier = modifier,
      contentScale = ContentScale.Crop
    )
  }
}
