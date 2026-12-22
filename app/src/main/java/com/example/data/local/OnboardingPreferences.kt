package com.example.data.local

import android.content.Context

/**
 * Synchronous first-install onboarding preference store so app startup
 * renders the tutorial splash without flashing the home screen.
 */
object OnboardingPreferences {
  private const val PREFS_NAME = "mostajel_onboarding_prefs"
  private const val KEY_COMPLETED = "first_install_onboarding_completed"

  fun isOnboardingCompleted(context: Context): Boolean {
    return context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getBoolean(KEY_COMPLETED, false)
  }

  fun setOnboardingCompleted(context: Context, completed: Boolean) {
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putBoolean(KEY_COMPLETED, completed)
      .commit()
  }
}
