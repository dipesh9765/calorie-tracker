package com.calorietracker.app.ui

import android.Manifest
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calorietracker.app.domain.usecase.ProfileFreshness
import com.calorietracker.app.presentation.DietitianChatViewModel
import com.calorietracker.app.presentation.UiEffect
import com.calorietracker.app.presentation.history.HistoryViewModel
import com.calorietracker.app.presentation.home.HomeUiEvent
import com.calorietracker.app.presentation.home.HomeViewModel
import com.calorietracker.app.presentation.memory.MemoryViewModel
import com.calorietracker.app.presentation.profile.ProfileViewModel
import com.calorietracker.app.ui.components.Rule
import com.calorietracker.app.ui.screens.AnalyticsScreen
import com.calorietracker.app.ui.screens.DietitianScreen
import com.calorietracker.app.ui.screens.DietitianView
import com.calorietracker.app.ui.screens.HomeScreen
import com.calorietracker.app.ui.screens.LogHistoryScreen
import com.calorietracker.app.ui.screens.ProfileScreen
import com.calorietracker.app.ui.screens.SetupHint
import com.calorietracker.app.ui.theme.Tiffin
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.merge

private enum class Tab(val label: String, val icon: ImageVector) {
  Today("Today", Icons.Default.Home),
  Dietitian("Dietitian", Icons.Default.Chat),
  Analytics("Analytics", Icons.Default.BarChart),
  Logs("Logs", Icons.Default.History),
  Profile("Profile", Icons.Default.Person)
}

private val DarkSnackbarAction = Color(0xFF8A5A00)

/** Top-level screen: bottom navigation, snackbar host and the one-shot effect plumbing. */
@Composable
fun AppRoot() {
  val context = LocalContext.current
  val c = Tiffin.colors
  var selectedTab by rememberSaveable { mutableIntStateOf(Tab.Today.ordinal) }
  var showMemory by rememberSaveable { mutableStateOf(false) }
  val snackbarHostState = remember { SnackbarHostState() }

  val homeViewModel: HomeViewModel = hiltViewModel()
  val historyViewModel: HistoryViewModel = hiltViewModel()
  val profileViewModel: ProfileViewModel = hiltViewModel()
  val chatViewModel: DietitianChatViewModel = hiltViewModel()

  RequestNotificationPermission()
  CollectEffects(
    effects =
      remember { merge(homeViewModel.effects, historyViewModel.effects, profileViewModel.effects) },
    snackbarHostState = snackbarHostState,
    onUndo = { meal ->
      // Both screens write to the same table, so either ViewModel can restore the meal.
      homeViewModel.onEvent(HomeUiEvent.UndoDelete(meal))
    },
    onMessage = { text, long ->
      Toast.makeText(context, text, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
    }
  )

  // Photos can start from Today or from the Dietitian tab; either way the chat reads them.
  val photoPicker =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) chatViewModel.attachImage(uri)
    }
  // The camera app can outlive our process, so the target Uri must survive recreation.
  var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
  val takePicture =
    rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
      val uri = cameraUri
      if (saved && uri != null) chatViewModel.attachImage(uri)
      cameraUri = null
    }
  val openChatForPhoto = {
    selectedTab = Tab.Dietitian.ordinal
    showMemory = false
    chatViewModel.showChat()
  }
  val takePhoto = {
    openChatForPhoto()
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    dir.listFiles()?.forEach { it.delete() } // drop photos from earlier sessions
    val file = File.createTempFile("meal_", ".jpg", dir)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    cameraUri = uri
    takePicture.launch(uri)
  }
  val pickPhoto = {
    openChatForPhoto()
    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
  }

  Scaffold(
    containerColor = c.bg,
    snackbarHost = {
      SnackbarHost(snackbarHostState) { data ->
        Snackbar(
          snackbarData = data,
          containerColor = c.ink,
          contentColor = c.bg,
          actionColor = if (c.isDark) DarkSnackbarAction else c.accent
        )
      }
    },
    bottomBar = { BottomBar(selected = selectedTab, onSelect = { selectedTab = it }) }
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding).background(c.bg)) {
      when (Tab.entries[selectedTab]) {
        Tab.Today -> {
          val state by homeViewModel.uiState.collectAsStateWithLifecycle()
          HomeScreen(
            state = state,
            onEvent = homeViewModel::onEvent,
            onTakePhoto = takePhoto,
            onPickPhoto = pickPhoto
          )
        }
        Tab.Dietitian ->
          DietitianTab(
            chatViewModel = chatViewModel,
            profileViewModel = profileViewModel,
            showMemory = showMemory,
            onShowMemory = { showMemory = it },
            onOpenProfile = { selectedTab = Tab.Profile.ordinal },
            onTakePhoto = takePhoto,
            onPickPhoto = pickPhoto
          )
        Tab.Analytics -> {
          val state by historyViewModel.uiState.collectAsStateWithLifecycle()
          val weights by profileViewModel.weightHistory.collectAsStateWithLifecycle()
          AnalyticsScreen(
            summaries = state.summaries,
            weights = weights,
            targetCalories = state.profile.targetDailyCalories,
            targetProtein = state.profile.targetDailyProteinGrams
          )
        }
        Tab.Logs -> {
          val state by historyViewModel.uiState.collectAsStateWithLifecycle()
          LogHistoryScreen(
            allMeals = state.allMeals,
            summaries = state.summaries,
            onDeleteMeal = { id ->
              state.allMeals.find { it.id == id }?.let(historyViewModel::deleteMeal)
            }
          )
        }
        Tab.Profile -> {
          val profile by profileViewModel.profile.collectAsStateWithLifecycle()
          val weights by profileViewModel.weightHistory.collectAsStateWithLifecycle()
          ProfileScreen(
            userProfile = profile,
            weightHistory = weights,
            onSaveProfile = profileViewModel::save,
            onSetupWithDietitian = {
              showMemory = false
              selectedTab = Tab.Dietitian.ordinal
              chatViewModel.startProfileSetup()
            },
            onExportJson = profileViewModel::exportJson,
            onExportCsv = profileViewModel::exportCsv
          )
        }
      }
    }
  }
}

/** Five tabs; the selected one sits in a turmeric pill. */
@Composable
private fun BottomBar(selected: Int, onSelect: (Int) -> Unit) {
  val c = Tiffin.colors
  Column(modifier = Modifier.fillMaxWidth().background(c.surface)) {
    Rule()
    Row(
      modifier =
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 10.dp)
    ) {
      Tab.entries.forEach { tab ->
        val active = selected == tab.ordinal
        Column(
          modifier =
            Modifier.weight(1f).heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).clickable(
              role = Role.Tab
            ) {
              onSelect(tab.ordinal)
            },
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Box(
            modifier =
              Modifier.width(58.dp)
                .heightIn(min = 30.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(if (active) c.accent else Color.Transparent),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              tab.icon,
              contentDescription = null,
              tint = if (active) c.onAccent else c.ink2,
              modifier = Modifier.size(22.dp)
            )
          }
          Text(
            tab.label,
            color = if (active) c.ink else c.ink2,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(top = 3.dp)
          )
        }
      }
    }
  }
}

@Composable
private fun DietitianTab(
  chatViewModel: DietitianChatViewModel,
  profileViewModel: ProfileViewModel,
  showMemory: Boolean,
  onShowMemory: (Boolean) -> Unit,
  onOpenProfile: () -> Unit,
  onTakePhoto: () -> Unit,
  onPickPhoto: () -> Unit
) {
  val memoryViewModel: MemoryViewModel = hiltViewModel()
  val profile by profileViewModel.profile.collectAsStateWithLifecycle()
  val messages by chatViewModel.messages.collectAsStateWithLifecycle()
  val loading by chatViewModel.isLoading.collectAsStateWithLifecycle()
  val pendingImage by chatViewModel.pendingImage.collectAsStateWithLifecycle()
  val setupActive by chatViewModel.profileSetup.collectAsStateWithLifecycle()
  val memories by memoryViewModel.memories.collectAsStateWithLifecycle()
  val weights by profileViewModel.weightHistory.collectAsStateWithLifecycle()

  val hasKey = profile.activeApiKey.isNotBlank()
  // A new user is interviewed straight away; later visits only show a hint.
  var interviewOffered by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(hasKey, profile.profileConfigured) {
    if (!interviewOffered && hasKey && !profile.profileConfigured && messages.isEmpty()) {
      interviewOffered = true
      if (!setupActive && !loading) chatViewModel.startProfileSetup()
    }
  }

  val view =
    when {
      showMemory -> DietitianView.Memory
      setupActive -> DietitianView.Setup
      else -> DietitianView.Chat
    }
  val hint =
    when {
      !hasKey -> SetupHint.AddApiKey
      !profile.profileConfigured && !setupActive -> SetupHint.SetUpProfile
      !setupActive && ProfileFreshness.isStale(weights.firstOrNull()?.dateIso, LocalDate.now()) ->
        SetupHint.UpdateProfile
      else -> null
    }

  DietitianScreen(
    view = view,
    onViewChange = { target ->
      when (target) {
        DietitianView.Chat -> {
          onShowMemory(false)
          chatViewModel.showChat()
        }
        DietitianView.Setup -> {
          onShowMemory(false)
          chatViewModel.showSetup()
        }
        DietitianView.Memory -> onShowMemory(true)
      }
    },
    messages = messages,
    isLoading = loading,
    pendingImage = pendingImage,
    memories = memories,
    providerName = profile.provider.displayName,
    setupHint = hint,
    onHintClick = { if (!hasKey) onOpenProfile() else chatViewModel.startProfileSetup() },
    onSend = chatViewModel::send,
    onTakePhoto = onTakePhoto,
    onPickFromGallery = onPickPhoto,
    onClearImage = chatViewModel::clearImage,
    onSaveMeal = chatViewModel::saveMeal,
    onApplyProposal = chatViewModel::applyProposal,
    onNewChat = chatViewModel::newChat,
    onAddMemory = memoryViewModel::add,
    onEditMemory = memoryViewModel::edit,
    onDeleteMemory = memoryViewModel::delete
  )
}

/** Android 13+ needs a runtime grant before the coach can post notifications. */
@Composable
private fun RequestNotificationPermission() {
  val context = LocalContext.current
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
  LaunchedEffect(Unit) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        androidx.core.content.ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
      if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }
}

@Composable
private fun CollectEffects(
  effects: Flow<UiEffect>,
  snackbarHostState: SnackbarHostState,
  onUndo: (com.calorietracker.app.domain.model.Meal) -> Unit,
  onMessage: (text: String, long: Boolean) -> Unit
) {
  LaunchedEffect(effects) {
    effects.collect { effect ->
      when (effect) {
        is UiEffect.Message -> onMessage(effect.text, effect.long)
        is UiEffect.MealDeleted -> {
          val result =
            snackbarHostState.showSnackbar(
              message = "Deleted: ${effect.meal.foodName}",
              actionLabel = "UNDO",
              duration = SnackbarDuration.Short
            )
          if (result == SnackbarResult.ActionPerformed) onUndo(effect.meal)
        }
      }
    }
  }
}
