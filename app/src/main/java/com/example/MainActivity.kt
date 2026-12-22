package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.notifications.MostajelNotificationHelper
import com.example.ui.navigation.MostajelApp

class MainActivity : ComponentActivity() {
  private var pendingPushRoute by mutableStateOf<String?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    MostajelNotificationHelper.ensureNotificationChannels(this)
    extractRouteFromIntent(intent)
    setContent {
      MostajelApp(
        pendingPushRoute = pendingPushRoute,
        onConsumePushRoute = { pendingPushRoute = null },
      )
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    extractRouteFromIntent(intent)
  }

  private fun extractRouteFromIntent(intent: Intent?) {
    val route = intent?.getStringExtra(MostajelNotificationHelper.EXTRA_NAV_ROUTE)
    if (!route.isNullOrBlank()) {
      pendingPushRoute = route
    }
  }
}
