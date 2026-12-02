package com.calorietracker.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.calorietracker.app.data.local.WeightEntity
import com.calorietracker.app.data.model.UserProfile
import com.calorietracker.app.ui.components.ScreenPadding
import com.calorietracker.app.ui.components.ScreenTitle
import com.calorietracker.app.ui.components.SectionTitle
import com.calorietracker.app.ui.components.SubText
import com.calorietracker.app.ui.components.TiffinButton
import com.calorietracker.app.ui.components.TiffinSegmented
import com.calorietracker.app.ui.theme.ThemeMode

/**
 * Profile: the user's details and daily targets, which AI provider and key to use, appearance and
 * data export. The dietitian can fill most of it in from a short interview.
 */
@Composable
fun ProfileScreen(
  userProfile: UserProfile,
  weightHistory: List<WeightEntity>,
  onSaveProfile: (UserProfile) -> Unit,
  onSetupWithDietitian: () -> Unit,
  onExportJson: () -> Unit,
  onExportCsv: () -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = ScreenPadding,
    verticalArrangement = Arrangement.spacedBy(28.dp)
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        ScreenTitle("Profile")
        SubText(
          "Your dietitian fills these in from a short interview. You can still edit any field.",
          size = 14
        )
      }
    }
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TiffinButton(
          text =
            if (userProfile.profileConfigured) "Re-profile with your dietitian"
            else "Set up with your dietitian",
          onClick = onSetupWithDietitian,
          primary = true
        )
        SubText(
          "Weight, goal or training changed? Your dietitian asks a few questions and proposes " +
            "new targets. Nothing changes until you apply them."
        )
      }
    }
    item { DetailsAndTargets(userProfile, weightHistory, onSaveProfile, onSetupWithDietitian) }
    item { ProviderSection(userProfile, onSaveProfile) }
    item { AppearanceSection(userProfile, onSaveProfile) }
    item { DataSection(onExportJson, onExportCsv) }
  }
}

@Composable
private fun AppearanceSection(profile: UserProfile, onSave: (UserProfile) -> Unit) {
  val modes = ThemeMode.entries
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionTitle("Appearance")
    TiffinSegmented(
      options = modes.map { it.label },
      selectedIndex = modes.indexOf(ThemeMode.fromName(profile.themeMode)),
      onSelect = { onSave(profile.copy(themeMode = modes[it].name)) }
    )
  }
}

@Composable
private fun DataSection(onExportJson: () -> Unit, onExportCsv: () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    SectionTitle("Your data")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      TiffinButton("Export CSV", onExportCsv)
      TiffinButton("Export JSON", onExportJson)
    }
    SubText("Everything stays on this phone. There is no account and no analytics.")
  }
}
