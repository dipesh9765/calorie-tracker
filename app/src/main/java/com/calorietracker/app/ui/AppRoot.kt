package com.calorietracker.app.ui

import android.Manifest
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.calorietracker.app.domain.model.Meal
import com.calorietracker.app.presentation.DietitianChatViewModel
import com.calorietracker.app.presentation.UiEffect
import com.calorietracker.app.presentation.history.HistoryViewModel
import com.calorietracker.app.presentation.home.HomeUiEvent
import com.calorietracker.app.presentation.home.HomeViewModel
import com.calorietracker.app.presentation.memory.MemoryViewModel
import com.calorietracker.app.presentation.profile.ProfileViewModel
import com.calorietracker.app.ui.components.DeleteBar
import com.calorietracker.app.ui.components.LocalBarInset
import com.calorietracker.app.ui.components.LocalSelectionBar
import com.calorietracker.app.ui.components.SelectionBar
import com.calorietracker.app.ui.components.TabBar
import com.calorietracker.app.ui.components.TabItem
import com.calorietracker.app.ui.components.glassSource
import com.calorietracker.app.ui.components.rememberGlass
import com.calorietracker.app.ui.components.rememberHaptics
import com.calorietracker.app.ui.screens.DietitianChatScreen
import com.calorietracker.app.ui.screens.HistoryScreen
import com.calorietracker.app.ui.screens.HomeScreen
import com.calorietracker.app.ui.screens.MemoryScreen
import com.calorietracker.app.ui.screens.ProfileScreen
import com.calorietracker.app.ui.theme.BackgroundDark
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

private enum class Tab(val label: String, val icon: ImageVector) {
  Today("Today", Icons.Filled.Home),
  Coach("Coach", Icons.Filled.ChatBubble),
  History("History", Icons.Filled.Insights),
  Profile("Profile", Icons.Filled.Person)
}

/** Top-level screen: bottom navigation, snackbar host and the one-shot effect plumbing. */
@Composable
fun AppRoot() {
  val context = LocalContext.current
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
    onUndo = { meals ->
      // Both screens write to the same table, so either ViewModel can restore a meal.
      meals.forEach { homeViewModel.onEvent(HomeUiEvent.UndoDelete(it)) }
    },
    onMessage = { text, long ->
      Toast.makeText(context, text, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
    },
  )

  // Android back steps out of a sub-screen, then returns to Today, before leaving the app.
  BackHandler(enabled = showMemory || selectedTab != Tab.Today.ordinal) {
    if (showMemory) showMemory = false else selectedTab = Tab.Today.ordinal
  }

  val stateHolder = rememberSaveableStateHolder()
  val glass = rememberGlass()
  val haptics = rememberHaptics()
  val selectionBar = remember { mutableStateOf<SelectionBar?>(null) }
  val picked = selectionBar.value
  val tabItems = remember { Tab.entries.map { TabItem(it.label, it.icon) } }
  CompositionLocalProvider(LocalSelectionBar provides selectionBar) {
    Scaffold(
      containerColor = BackgroundDark,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        when {
          picked != null -> DeleteBar(glass, picked)
          showMemory -> Unit
          else ->
            TabBar(
              glass = glass,
              items = tabItems,
              selected = selectedTab,
              onSelect = {
                if (it != selectedTab) haptics.tick()
                selectedTab = it
              },
            )
        }
      },
    ) { innerPadding ->
      CompositionLocalProvider(LocalBarInset provides innerPadding.calculateBottomPadding()) {
        Box(modifier = Modifier.fillMaxSize().glassSource(glass).background(BackgroundDark)) {
          val tab = Tab.entries[selectedTab]
          // Each tab keeps its own scroll position while you visit the others.
          stateHolder.SaveableStateProvider(tab.name) {
            when (tab) {
              Tab.Today -> {
                val state by homeViewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                  state = state,
                  onEvent = homeViewModel::onEvent,
                  onSetupProfile = {
                    if (state.profile.activeApiKey.isBlank()) {
                      selectedTab = Tab.Profile.ordinal
                    } else {
                      showMemory = false
                      selectedTab = Tab.Coach.ordinal
                      chatViewModel.startProfileSetup()
                    }
                  },
                )
              }
              Tab.Coach ->
                if (showMemory) {
                  val memoryViewModel: MemoryViewModel = hiltViewModel()
                  val memories by memoryViewModel.memories.collectAsStateWithLifecycle()
                  MemoryScreen(
                    memories = memories,
                    onAdd = memoryViewModel::add,
                    onEdit = memoryViewModel::edit,
                    onDelete = memoryViewModel::deleteMany,
                    onBack = { showMemory = false },
                  )
                } else {
                  ChatTab(
                    chatViewModel = chatViewModel,
                    profileViewModel = profileViewModel,
                    onOpenMemory = { showMemory = true },
                  )
                }
              Tab.History -> {
                val state by historyViewModel.uiState.collectAsStateWithLifecycle()
                HistoryScreen(
                  allMeals = state.allMeals,
                  summaries = state.summaries,
                  targetCalories = state.profile.targetDailyCalories,
                  maintenanceCalories = state.profile.tdeeMaintenanceCalories,
                  onDeleteMeals = historyViewModel::deleteMeals,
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
                    selectedTab = Tab.Coach.ordinal
                    chatViewModel.startProfileSetup()
                  },
                  onExportJson = profileViewModel::exportJson,
                  onExportCsv = profileViewModel::exportCsv,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChatTab(
  chatViewModel: DietitianChatViewModel,
  profileViewModel: ProfileViewModel,
  onOpenMemory: () -> Unit,
) {
  val context = LocalContext.current
  val profile by profileViewModel.profile.collectAsStateWithLifecycle()
  val messages by chatViewModel.messages.collectAsStateWithLifecycle()
  val loading by chatViewModel.isLoading.collectAsStateWithLifecycle()
  val pendingImage by chatViewModel.pendingImage.collectAsStateWithLifecycle()
  val setupActive by chatViewModel.profileSetup.collectAsStateWithLifecycle()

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

  DietitianChatScreen(
    messages = messages,
    isLoading = loading,
    pendingImage = pendingImage,
    userName = profile.displayName,
    setupHint =
      when {
        profile.activeApiKey.isBlank() ->
          "Add your ${profile.primaryAiProvider} API key in Profile to start chatting."
        !profile.profileConfigured && !setupActive ->
          "Let your dietitian set up your profile and daily targets. Tap here to start."
        else -> null
      },
    onSetupClick = { if (profile.activeApiKey.isNotBlank()) chatViewModel.startProfileSetup() },
    onSend = chatViewModel::send,
    onTakePhoto = {
      val dir = File(context.cacheDir, "camera").apply { mkdirs() }
      dir.listFiles()?.forEach { it.delete() } // drop photos from earlier sessions
      val file = File.createTempFile("meal_", ".jpg", dir)
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      cameraUri = uri
      takePicture.launch(uri)
    },
    onPickFromGallery = {
      photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    },
    onClearImage = chatViewModel::clearImage,
    onSaveMeal = chatViewModel::saveMeal,
    onApplyProposal = chatViewModel::applyProposal,
    onStartSetup = chatViewModel::startProfileSetup,
    onOpenMemory = onOpenMemory,
    onNewChat = chatViewModel::newChat,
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
          Manifest.permission.POST_NOTIFICATIONS,
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
      if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }
}

@Composable
private fun CollectEffects(
  effects: Flow<UiEffect>,
  snackbarHostState: SnackbarHostState,
  onUndo: (List<Meal>) -> Unit,
  onMessage: (text: String, long: Boolean) -> Unit,
) {
  val scope = rememberCoroutineScope()
  LaunchedEffect(effects) {
    effects.collect { effect ->
      when (effect) {
        is UiEffect.Message -> onMessage(effect.text, effect.long)
        is UiEffect.MealDeleted ->
          scope.offerUndo(snackbarHostState, "Deleted ${effect.meal.foodName}") {
            onUndo(listOf(effect.meal))
          }
        is UiEffect.MealsDeleted ->
          scope.offerUndo(snackbarHostState, "Deleted ${effect.meals.size} meals") {
            onUndo(effect.meals)
          }
      }
    }
  }
}

/** Shows a snackbar with Undo, replacing any that is still on screen. */
private fun kotlinx.coroutines.CoroutineScope.offerUndo(
  host: SnackbarHostState,
  message: String,
  onUndo: () -> Unit,
) {
  host.currentSnackbarData?.dismiss()
  launch {
    val result =
      host.showSnackbar(message = message, actionLabel = "Undo", duration = SnackbarDuration.Short)
    if (result == SnackbarResult.ActionPerformed) onUndo()
  }
}
