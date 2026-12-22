package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.OnboardingPreferences
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Marks first-install onboarding as already seen before [MainActivity] launches
 * for feature/regression tests that start directly on the main app screens.
 */
class SkipOnboardingRule : TestWatcher() {
  override fun starting(description: Description) {
    val context = ApplicationProvider.getApplicationContext<Context>()
    OnboardingPreferences.setOnboardingCompleted(context, true)
  }
}

/**
 * Clears first-install onboarding completion before [MainActivity] launches
 * so onboarding tests start deterministically in fresh-install state.
 */
class ResetOnboardingRule : TestWatcher() {
  override fun starting(description: Description) {
    val context = ApplicationProvider.getApplicationContext<Context>()
    OnboardingPreferences.setOnboardingCompleted(context, false)
  }
}
