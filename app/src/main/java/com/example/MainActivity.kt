package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppLanguage
import com.example.ui.AppViewModel
import com.example.ui.LocalAppLanguage
import com.example.ui.TaekwondoAudioService
import com.example.ui.YmytApp
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    try {
      enableEdgeToEdge()
    } catch (e: Throwable) {
      Log.e("MainActivity", "Error enabling edge to edge", e)
    }

    try {
      TaekwondoAudioService.initialize(this)
    } catch (e: Throwable) {
      Log.e("MainActivity", "Error initializing TaekwondoAudioService", e)
    }

    // Set uncaught exception handler to prevent hard crashes and log issues
    val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      Log.e("MainActivity", "Uncaught exception in thread ${thread.name}", throwable)
      defaultHandler?.uncaughtException(thread, throwable)
    }

    setContent {
      val viewModel: AppViewModel = viewModel()
      val isDarkMode by viewModel.isDarkMode.collectAsState()
      val appLanguage by viewModel.appLanguage.collectAsState()

      CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
        MyApplicationTheme(darkTheme = isDarkMode) {
          Surface(modifier = Modifier.fillMaxSize()) {
            YmytApp(viewModel = viewModel)
          }
        }
      }
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    TaekwondoAudioService.shutdown()
  }
}


