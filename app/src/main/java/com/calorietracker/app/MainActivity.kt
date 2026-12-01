package com.calorietracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.calorietracker.app.domain.repository.IUserProfileRepository
import com.calorietracker.app.notification.NotificationHelper
import com.calorietracker.app.notification.NotificationScheduler
import com.calorietracker.app.ui.AppRoot
import com.calorietracker.app.ui.theme.CalorieTrackerTheme
import com.calorietracker.app.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** Hosts the Compose UI; all state lives in ViewModels and all wiring in Hilt. */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  @Inject lateinit var profileRepository: IUserProfileRepository

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    NotificationHelper.createNotificationChannel(this)
    NotificationScheduler.schedulePeriodicCoachNotifications(this)
    setContent {
      val profile by profileRepository.profile.collectAsState()
      CalorieTrackerTheme(themeMode = ThemeMode.fromName(profile.themeMode)) { AppRoot() }
    }
  }
}
