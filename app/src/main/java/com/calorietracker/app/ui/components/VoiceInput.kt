package com.calorietracker.app.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext

/**
 * Returns a function that opens the system speech recogniser and hands back what was said. The
 * system dialog asks for the microphone itself, so the app needs no extra permission.
 */
@Composable
fun rememberVoiceInput(prompt: String, onResult: (String) -> Unit): () -> Unit {
  val context = LocalContext.current
  val latest = rememberUpdatedState(onResult)
  val launcher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
      if (result.resultCode == Activity.RESULT_OK) {
        val spoken =
          result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            ?.trim()
            .orEmpty()
        if (spoken.isNotEmpty()) latest.value(spoken)
      }
    }
  return remember(launcher, context, prompt) {
    {
      val intent =
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
          putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
          putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
        }
      try {
        launcher.launch(intent)
      } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Voice input isn't available on this device", Toast.LENGTH_LONG)
          .show()
      }
    }
  }
}

/** Joins dictated text onto whatever is already typed. */
fun appendSpoken(existing: String, spoken: String): String =
  if (existing.isBlank()) spoken else existing.trimEnd() + " " + spoken
