package com.calorietracker.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calorietracker.app.data.local.WeightEntity
import com.calorietracker.app.data.model.UserProfile
import com.calorietracker.app.ui.theme.*
import com.calorietracker.app.ui.theme.Ink
import com.calorietracker.app.ui.theme.InkSoft
import com.calorietracker.app.ui.theme.Ok
import com.calorietracker.app.ui.theme.Panel
import com.calorietracker.app.ui.theme.Paper
import com.calorietracker.app.ui.theme.Raised
import com.calorietracker.app.ui.theme.Signal
import com.calorietracker.app.ui.theme.Warn

@Composable
fun ProfileScreen(
  userProfile: UserProfile,
  weightHistory: List<WeightEntity>,
  onSaveProfile: (UserProfile) -> Unit,
  onExportJson: () -> Unit,
  onExportCsv: () -> Unit
) {
  var selectedProvider by remember { mutableStateOf(userProfile.primaryAiProvider) }
  var geminiKey by remember { mutableStateOf(userProfile.geminiApiKey) }
  var openAiKey by remember { mutableStateOf(userProfile.openAiApiKey) }
  var claudeKey by remember { mutableStateOf(userProfile.claudeApiKey) }
  var deepSeekKey by remember { mutableStateOf(userProfile.deepSeekApiKey) }

  var geminiModel by remember { mutableStateOf(userProfile.geminiModel) }
  var openAiModel by remember { mutableStateOf(userProfile.openAiModel) }
  var claudeModel by remember { mutableStateOf(userProfile.claudeModel) }
  var deepSeekModel by remember { mutableStateOf(userProfile.deepSeekModel) }

  LazyColumn(
    modifier = Modifier.fillMaxSize().background(Paper).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    item {
      Text(text = "Profile & Settings", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
      Text(text = "Your details, daily targets and AI settings", color = InkSoft, fontSize = 13.sp)
    }

    item {
      ProfileDetailsCard(
        profile = userProfile,
        weightHistory = weightHistory,
        onSave = onSaveProfile
      )
    }

    // AI Provider Settings Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Key, contentDescription = "AI Keys", tint = Warn)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              "AI Handshake & Provider Keys",
              color = Ink,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
          }

          Text(
            text = "Select active AI provider and enter your API Key:",
            color = InkSoft,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
          )

          val providers = listOf("Gemini", "OpenAI", "Claude", "DeepSeek")
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            providers.forEach { provider ->
              FilterChip(
                selected = selectedProvider == provider,
                onClick = { selectedProvider = provider },
                label = { Text(provider, fontSize = 12.sp) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Signal,
                    selectedLabelColor = Ink
                  )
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
                  singleLine = true
                )
                OutlinedTextField(
                  value = geminiModel,
                  onValueChange = { geminiModel = it },
                  label = { Text("Gemini Model Name") },
                  placeholder = { Text("e.g. gemini-3.6-flash, gemini-3.5-flash") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
              }
            "OpenAI" ->
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = openAiKey,
                  onValueChange = { openAiKey = it },
                  label = { Text("OpenAI API Key") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
                OutlinedTextField(
                  value = openAiModel,
                  onValueChange = { openAiModel = it },
                  label = { Text("OpenAI Model Name") },
                  placeholder = { Text("e.g. gpt-4o-mini, gpt-4o") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
              }
            "Claude" ->
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = claudeKey,
                  onValueChange = { claudeKey = it },
                  label = { Text("Claude API Key") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
                OutlinedTextField(
                  value = claudeModel,
                  onValueChange = { claudeModel = it },
                  label = { Text("Claude Model Name") },
                  placeholder = { Text("e.g. claude-3-5-sonnet-20240620") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
              }
            "DeepSeek" ->
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = deepSeekKey,
                  onValueChange = { deepSeekKey = it },
                  label = { Text("DeepSeek API Key") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
                )
                OutlinedTextField(
                  value = deepSeekModel,
                  onValueChange = { deepSeekModel = it },
                  label = { Text("DeepSeek Model Name") },
                  placeholder = { Text("e.g. deepseek-chat") },
                  modifier = Modifier.fillMaxWidth(),
                  singleLine = true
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
                  deepSeekApiKey = deepSeekKey,
                  geminiModel = geminiModel,
                  openAiModel = openAiModel,
                  claudeModel = claudeModel,
                  deepSeekModel = deepSeekModel
                )
              onSaveProfile(updated)
            },
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Signal)
          ) {
            Text("Save Configuration", color = Ink, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Data Export Section Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(6.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = Icons.Default.Download, contentDescription = "Export", tint = Ok)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              "Local Data Backup & Export",
              color = Ink,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
          }

          Text(
            text = "Export all your meal logs & nutrition records to device storage:",
            color = InkSoft,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Button(
              onClick = onExportJson,
              modifier = Modifier.weight(1f),
              colors = ButtonDefaults.buttonColors(containerColor = Raised)
            ) {
              Text("Export JSON", color = Ink)
            }

            Button(
              onClick = onExportCsv,
              modifier = Modifier.weight(1f),
              colors = ButtonDefaults.buttonColors(containerColor = Raised)
            ) {
              Text("Export CSV", color = Ink)
            }
          }
        }
      }
    }
  }
}
