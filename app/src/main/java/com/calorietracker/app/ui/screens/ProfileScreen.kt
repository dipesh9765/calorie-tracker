package com.calorietracker.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.data.local.WeightEntity
import com.calorietracker.app.data.model.UserProfile
import com.calorietracker.app.ui.components.GlassScaffold
import com.calorietracker.app.ui.components.ListBar
import com.calorietracker.app.ui.components.LocalBarInset
import com.calorietracker.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  userProfile: UserProfile,
  weightHistory: List<WeightEntity>,
  onSaveProfile: (UserProfile) -> Unit,
  onSetupWithDietitian: () -> Unit,
  onExportJson: () -> Unit,
  onExportCsv: () -> Unit,
) {
  var selectedProvider by remember { mutableStateOf(userProfile.provider.displayName) }
  var geminiKey by remember { mutableStateOf(userProfile.geminiApiKey) }
  var openAiKey by remember { mutableStateOf(userProfile.openAiApiKey) }
  var claudeKey by remember { mutableStateOf(userProfile.claudeApiKey) }

  var geminiModel by remember { mutableStateOf(userProfile.geminiModel) }
  var openAiModel by remember { mutableStateOf(userProfile.openAiModel) }
  var claudeModel by remember { mutableStateOf(userProfile.claudeModel) }

  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
  GlassScaffold(
    modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = { ListBar(title = "Profile", scrollBehavior = scrollBehavior) },
  ) { padding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
      contentPadding =
        PaddingValues(
          top = padding.calculateTopPadding() + 4.dp,
          bottom = LocalBarInset.current + 24.dp,
        ),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item {
        ProfileDetailsCard(
          profile = userProfile,
          weightHistory = weightHistory,
          onSave = onSaveProfile,
          onSetupWithDietitian = onSetupWithDietitian,
        )
      }

      // AI Provider Settings Card
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceDark),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Key,
                contentDescription = "AI Keys",
                tint = AccentOrange,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                "AI provider keys",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
            }

            Text(
              text = "Select active AI provider and enter your API Key:",
              color = TextSecondary,
              fontSize = 12.sp,
              modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )

            val providers = listOf("Gemini", "OpenAI", "Claude")
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              providers.forEach { provider ->
                FilterChip(
                  selected = selectedProvider == provider,
                  onClick = { selectedProvider = provider },
                  label = { Text(provider, fontSize = 12.sp) },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = PrimaryBlue,
                      selectedLabelColor = Color.White,
                    ),
                )
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedProvider) {
              "Gemini" ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedTextField(
                    value = geminiKey,
                    onValueChange = { geminiKey = it },
                    label = { Text("Gemini API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                  )
                  OutlinedTextField(
                    value = geminiModel,
                    onValueChange = { geminiModel = it },
                    label = { Text("Gemini Model Name") },
                    placeholder = { Text("e.g. gemini-3.8-flash") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                  )
                }
              "OpenAI" ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedTextField(
                    value = openAiKey,
                    onValueChange = { openAiKey = it },
                    label = { Text("OpenAI API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                  )
                  OutlinedTextField(
                    value = openAiModel,
                    onValueChange = { openAiModel = it },
                    label = { Text("OpenAI Model Name") },
                    placeholder = { Text("e.g. gpt-6-luna") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                  )
                }
              "Claude" ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedTextField(
                    value = claudeKey,
                    onValueChange = { claudeKey = it },
                    label = { Text("Claude API Key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                  )
                  OutlinedTextField(
                    value = claudeModel,
                    onValueChange = { claudeModel = it },
                    label = { Text("Claude Model Name") },
                    placeholder = { Text("e.g. claude-sonnet-5-5") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                  )
                }
            }

            Button(
              onClick = {
                val updated =
                  userProfile.copy(
                    primaryAiProvider = selectedProvider,
                    geminiApiKey = geminiKey,
                    openAiApiKey = openAiKey,
                    claudeApiKey = claudeKey,
                    geminiModel = geminiModel,
                    openAiModel = openAiModel,
                    claudeModel = claudeModel,
                  )
                onSaveProfile(updated)
              },
              modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
              colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            ) {
              Text("Save Configuration", color = Color.White, fontWeight = FontWeight.Bold)
            }
          }
        }
      }

      // Data Export Section Card
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = SurfaceDark),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Export",
                tint = AccentEmerald,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                "Local Data Backup & Export",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
              )
            }

            Text(
              text = "Export all your meal logs & nutrition records to device storage:",
              color = TextSecondary,
              fontSize = 12.sp,
              modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Button(
                onClick = onExportJson,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
              ) {
                Text("Export JSON", color = TextPrimary)
              }

              Button(
                onClick = onExportCsv,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceCard),
              ) {
                Text("Export CSV", color = TextPrimary)
              }
            }
          }
        }
      }
    }
  }
}
