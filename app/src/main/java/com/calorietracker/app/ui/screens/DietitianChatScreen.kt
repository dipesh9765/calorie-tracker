package com.calorietracker.app.ui.screens

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.domain.model.ChatImage
import com.calorietracker.app.domain.model.ChatRole
import com.calorietracker.app.domain.model.ProfileProposal
import com.calorietracker.app.domain.usecase.ProposalReview
import com.calorietracker.app.presentation.ChatMessageUi
import com.calorietracker.app.presentation.MealCardState
import com.calorietracker.app.ui.components.GlassScaffold
import com.calorietracker.app.ui.components.LocalBarInset
import com.calorietracker.app.ui.components.appendSpoken
import com.calorietracker.app.ui.components.rememberVoiceInput
import com.calorietracker.app.ui.theme.*

private val QUICK_ACTIONS =
  listOf("How am I doing today?", "What should I eat next?", "Review my week", "I weighed in today")

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DietitianChatScreen(
  messages: List<ChatMessageUi>,
  isLoading: Boolean,
  pendingImage: ChatImage?,
  userName: String,
  setupHint: String?,
  onSetupClick: () -> Unit,
  onSend: (String) -> Unit,
  onTakePhoto: () -> Unit,
  onPickFromGallery: () -> Unit,
  onClearImage: () -> Unit,
  onSaveMeal: (Long) -> Unit,
  onApplyProposal: (Long) -> Unit,
  onStartSetup: () -> Unit,
  onOpenMemory: () -> Unit,
  onNewChat: () -> Unit,
) {
  var input by remember { mutableStateOf("") }
  val listState = rememberLazyListState()

  LaunchedEffect(messages.size, isLoading) {
    val last = messages.size + if (isLoading) 1 else 0
    if (last > 0) listState.animateScrollToItem(last - 1)
  }

  val imeVisible = WindowInsets.isImeVisible
  GlassScaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            "Coach",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
          )
        },
        actions = {
          IconButton(onClick = onStartSetup, enabled = !isLoading) {
            Icon(
              Icons.Default.Person,
              contentDescription = "Set up my profile with the dietitian",
              tint = PrimaryBlue,
            )
          }
          IconButton(onClick = onOpenMemory) {
            Icon(Icons.Default.Psychology, contentDescription = "Memory", tint = PrimaryBlue)
          }
          IconButton(onClick = onNewChat, enabled = !isLoading && messages.isNotEmpty()) {
            Icon(Icons.Default.Refresh, contentDescription = "New chat", tint = TextSecondary)
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
      )
    }
  ) { padding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .imePadding()
          .padding(bottom = if (imeVisible) 0.dp else LocalBarInset.current)
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding =
          PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = padding.calculateTopPadding() + 8.dp,
            bottom = 16.dp,
          ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (setupHint != null) {
          item {
            Card(
              colors = CardDefaults.cardColors(containerColor = AccentOrange.copy(alpha = 0.15f)),
              modifier = Modifier.fillMaxWidth().clickable(onClick = onSetupClick),
            ) {
              Text(
                setupHint,
                color = AccentOrange,
                fontSize = 13.sp,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
        }
        if (messages.isEmpty()) {
          item { EmptyState(userName = userName) }
        }
        items(messages, key = { it.id }) { msg ->
          MessageBubble(
            msg = msg,
            onSaveMeal = { onSaveMeal(msg.id) },
            onApplyProposal = { onApplyProposal(msg.id) },
          )
        }
        if (isLoading) {
          item {
            Row(verticalAlignment = Alignment.CenterVertically) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = PrimaryBlue,
              )
              Spacer(Modifier.width(8.dp))
              Text("Dietitian is thinking", color = TextSecondary, fontSize = 13.sp)
            }
          }
        }
      }

      pendingImage?.let { img ->
        Box(modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)) {
          DecodedImage(img, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
          IconButton(
            onClick = onClearImage,
            modifier =
              Modifier.align(Alignment.TopEnd)
                .size(22.dp)
                .background(Color.Black.copy(alpha = 0.6f), CircleShape),
          ) {
            Icon(
              Icons.Default.Close,
              contentDescription = "Remove photo",
              tint = Color.White,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }

      Row(
        modifier =
          Modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        QUICK_ACTIONS.forEach { action ->
          AssistChip(
            onClick = { onSend(action) },
            enabled = !isLoading,
            label = { Text(action, fontSize = 13.sp) },
            shape = RoundedCornerShape(50),
            border = null,
            colors =
              AssistChipDefaults.assistChipColors(
                containerColor = SurfaceDark,
                labelColor = PrimaryBlue,
              ),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.Bottom,
      ) {
        var attachMenuOpen by remember { mutableStateOf(false) }
        Box {
          IconButton(onClick = { attachMenuOpen = true }, enabled = !isLoading) {
            Icon(
              Icons.Default.AddPhotoAlternate,
              contentDescription = "Attach photo",
              tint = PrimaryBlue,
            )
          }
          DropdownMenu(expanded = attachMenuOpen, onDismissRequest = { attachMenuOpen = false }) {
            DropdownMenuItem(
              text = { Text("Take a photo") },
              leadingIcon = { Icon(Icons.Default.PhotoCamera, contentDescription = null) },
              onClick = {
                attachMenuOpen = false
                onTakePhoto()
              },
            )
            DropdownMenuItem(
              text = { Text("Choose from gallery") },
              leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null) },
              onClick = {
                attachMenuOpen = false
                onPickFromGallery()
              },
            )
          }
        }
        val speak =
          rememberVoiceInput(prompt = "Say it to your dietitian") { spoken ->
            input = appendSpoken(input, spoken)
          }
        Row(
          modifier =
            Modifier.weight(1f)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.surfaceContainerHighest),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Describe a meal or answer…", color = TextTertiary) },
            maxLines = 4,
            colors =
              TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
              ),
          )
          IconButton(onClick = speak, enabled = !isLoading) {
            Icon(Icons.Default.Mic, contentDescription = "Speak", tint = PrimaryBlue)
          }
        }
        val canSend = !isLoading && (input.isNotBlank() || pendingImage != null)
        IconButton(
          onClick = {
            onSend(input)
            input = ""
          },
          enabled = canSend,
          modifier =
            Modifier.padding(start = 6.dp, bottom = 4.dp)
              .size(40.dp)
              .background(
                if (canSend) PrimaryBlue else MaterialTheme.colorScheme.surfaceContainerHighest,
                CircleShape,
              ),
        ) {
          Icon(
            Icons.Default.ArrowUpward,
            contentDescription = "Send",
            tint = if (canSend) Color.White else TextTertiary,
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyState(userName: String) {
  Column(
    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text("Hi $userName", color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(6.dp))
    Text(
      "Tell me what you ate or snap a photo of your plate. I'll ask if something's unclear, and I remember your supplements and habits. Try one of the shortcuts below.",
      color = TextSecondary,
      fontSize = 14.sp,
    )
  }
}

@Composable
private fun MessageBubble(msg: ChatMessageUi, onSaveMeal: () -> Unit, onApplyProposal: () -> Unit) {
  val isUser = msg.role == ChatRole.USER
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    val bubbleColor =
      when {
        msg.isError -> DestructiveRed.copy(alpha = 0.18f)
        isUser -> PrimaryBlue
        else -> SurfaceDark
      }
    Column(
      modifier =
        Modifier.widthIn(max = 320.dp)
          .clip(
            RoundedCornerShape(
              topStart = 20.dp,
              topEnd = 20.dp,
              bottomStart = if (isUser) 20.dp else 6.dp,
              bottomEnd = if (isUser) 6.dp else 20.dp,
            )
          )
          .background(bubbleColor)
          .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      msg.image?.let {
        DecodedImage(
          it,
          Modifier.fillMaxWidth().heightIn(max = 220.dp).clip(RoundedCornerShape(10.dp)),
        )
      }
      if (msg.text.isNotBlank()) {
        Text(msg.text, color = if (isUser) Color.White else TextPrimary, fontSize = 15.sp)
      }
      if (msg.questions.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          msg.questions.forEachIndexed { i, q ->
            Text(
              "${i + 1}. $q",
              color = AccentOrange,
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
            )
          }
        }
      }
    }

    msg.meal?.let { meal ->
      Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(0.92f),
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(meal.foodName, color = TextPrimary, fontWeight = FontWeight.Bold)
          Text(meal.portionDescription, color = TextSecondary, fontSize = 12.sp)
          Text(
            "${meal.calories} kcal",
            color = AccentEmerald,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
          )
          Text(
            "P ${"%.0f".format(meal.proteinGrams)}g · C ${"%.0f".format(meal.carbsGrams)}g · F ${"%.0f".format(meal.fatGrams)}g · ${meal.dateIso}",
            color = TextSecondary,
            fontSize = 12.sp,
          )
          Spacer(Modifier.height(4.dp))
          when (msg.mealState) {
            MealCardState.PENDING ->
              Button(onClick = onSaveMeal, modifier = Modifier.fillMaxWidth()) {
                Text("Save to log")
              }
            MealCardState.SAVED ->
              Text("✓ Saved to your log", color = AccentEmerald, fontSize = 13.sp)
            MealCardState.SUPERSEDED ->
              Text("Replaced by a newer estimate", color = TextSecondary, fontSize = 13.sp)
          }
        }
      }
    }

    val proposal = msg.proposal
    val review = msg.proposalReview
    if (proposal != null && review != null) {
      ProposalCard(proposal, review, msg.proposalState, onApplyProposal)
    }

    msg.memoryNotes.forEach { note ->
      Row(
        modifier =
          Modifier.clip(RoundedCornerShape(12.dp))
            .background(AccentPurple.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          Icons.Default.Psychology,
          contentDescription = null,
          tint = AccentPurple,
          modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(note, color = AccentPurple, fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun ProposalCard(
  proposal: ProfileProposal,
  review: ProposalReview,
  state: MealCardState,
  onApply: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
    modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(0.92f),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text("Suggested daily targets", color = TextPrimary, fontWeight = FontWeight.Bold)
      Text(
        "${review.calories} kcal",
        color = AccentEmerald,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
      )
      Text(
        "Protein ${proposal.proteinGrams.toInt()} g · Carbs ${proposal.carbsGrams.toInt()} g · " +
          "Fat ${proposal.fatGrams.toInt()} g · Water ${"%.1f".format(proposal.waterLiters)} L",
        color = TextSecondary,
        fontSize = 12.sp,
      )
      Text(
        "${proposal.gender}, born ${proposal.dateOfBirth}, ${proposal.heightCm.toInt()} cm, " +
          "${"%.1f".format(proposal.weightKg)} kg",
        color = TextSecondary,
        fontSize = 12.sp,
      )
      review.warnings.forEach { Text("• $it", color = AccentOrange, fontSize = 12.sp) }
      Spacer(Modifier.height(4.dp))
      when (state) {
        MealCardState.PENDING -> {
          Button(onClick = onApply, modifier = Modifier.fillMaxWidth()) {
            Text("Apply to my profile")
          }
          Text("Not right? Tell me what to change.", color = TextSecondary, fontSize = 12.sp)
        }
        MealCardState.SAVED ->
          Text("✓ Applied to your profile", color = AccentEmerald, fontSize = 13.sp)
        MealCardState.SUPERSEDED ->
          Text("Replaced by a newer suggestion", color = TextSecondary, fontSize = 13.sp)
      }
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
      contentScale = ContentScale.Crop,
    )
  }
}
